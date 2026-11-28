package com.example.ict602_assignment_wanameeradianah;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;

public class DataHelper extends SQLiteOpenHelper {

    // Database name and version
    private static final String DATABASE_NAME = "wattwise.db";
    private static final int DATABASE_VERSION = 1;

    // Constructor
    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT NOT NULL, " +
                "units INTEGER NOT NULL, " +
                "rebate INTEGER NOT NULL, " +
                "total_charges REAL NOT NULL, " +
                "final_cost REAL NOT NULL)";

        db.execSQL(sql);
    }

    // Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        // Add migration code if database structure changes.
    }

    // INSERT - Save new bill
    public boolean insertBill(String month, int units,
                              int rebate, double totalCharges,
                              double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("rebate", rebate);
        values.put("total_charges", totalCharges);
        values.put("final_cost", finalCost);

        long result = db.insert("bills", null, values);

        return result != -1;
    }

    // SELECT - Get all bills
    public Cursor getAllBills() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bills ORDER BY id DESC",
                null);
    }

    // SELECT - Get specific bill
    public Cursor getBillById(int id) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bills WHERE id = ?",
                new String[]{String.valueOf(id)});
    }

    // UPDATE - Edit existing bill
    public boolean updateBill(int id, String month,
                              int units, int rebate,
                              double totalCharges,
                              double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("rebate", rebate);
        values.put("total_charges", totalCharges);
        values.put("final_cost", finalCost);

        int result = db.update(
                "bills",
                values,
                "id = ?",
                new String[]{String.valueOf(id)});

        return result > 0;
    }

    // DELETE - Remove bill
    public boolean deleteBill(int id) {

        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete(
                "bills",
                "id = ?",
                new String[]{String.valueOf(id)});

        return result > 0;
    }
}
