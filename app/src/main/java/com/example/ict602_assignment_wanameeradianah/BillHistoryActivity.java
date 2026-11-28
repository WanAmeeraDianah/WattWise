package com.example.ict602_assignment_wanameeradianah;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class BillHistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    TextView textEmpty;
    Button buttonBack;

    DataHelper dbHelper;

    ArrayList<HashMap<String, String>> billList;
    ArrayList<Integer> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_history);

        setTitle("WattWise - History");

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    int padding = (int) (24 *
                            getResources().getDisplayMetrics().density);

                    v.setPadding(
                            padding + systemBars.left,
                            padding + systemBars.top,
                            padding + systemBars.right,
                            padding + systemBars.bottom);

                    return insets;
                });

        // Initialize database
        dbHelper = new DataHelper(this);

        // Assign UI components
        listViewBills = findViewById(R.id.listViewBills);
        textEmpty = findViewById(R.id.textEmpty);
        buttonBack = findViewById(R.id.buttonBack);

        listViewBills.setEmptyView(textEmpty);

        // Back button
        buttonBack.setOnClickListener(v -> finish());

        // Open selected bill details
        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    int selectedId = billIds.get(position);

                    Intent intent = new Intent(
                            BillHistoryActivity.this,
                            BillDetailsActivity.class);

                    intent.putExtra("bill_id", selectedId);

                    startActivity(intent);
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        Cursor cursor = dbHelper.getAllBills();

        while (cursor.moveToNext()) {

            int id = cursor.getInt(
                    cursor.getColumnIndexOrThrow("id"));

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month"));

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("final_cost"));

            HashMap<String, String> bill = new HashMap<>();

            bill.put("month", month);

            bill.put("finalCost",
                    String.format(Locale.US,
                            "RM %.2f", finalCost));

            billList.add(bill);
            billIds.add(id);
        }

        cursor.close();

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                billList,
                R.layout.item_bill,
                new String[]{"month", "finalCost"},
                new int[]{R.id.itemMonth, R.id.itemFinalCost}
        );

        listViewBills.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
