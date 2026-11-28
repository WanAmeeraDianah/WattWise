package com.example.ict602_assignment_wanameeradianah;



import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    Spinner spinnerEditMonth;
    EditText editUnit;
    SeekBar seekBarEditRebate;

    TextView textEditRebate, textDetailTotal, textDetailFinal;

    Button buttonEdit, buttonUpdate, buttonDelete, buttonBack;

    DataHelper dbHelper;

    int billId;
    int rebate;

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        setTitle("WattWise - Details");

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        dbHelper = new DataHelper(this);

        // Receive selected bill ID
        billId = getIntent().getIntExtra("bill_id", -1);

        // Assign UI components
        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        editUnit = findViewById(R.id.editUnit);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);

        textEditRebate = findViewById(R.id.textEditRebate);
        textDetailTotal = findViewById(R.id.textDetailTotal);
        textDetailFinal = findViewById(R.id.textDetailFinal);

        buttonEdit = findViewById(R.id.buttonEdit);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonDelete = findViewById(R.id.buttonDelete);
        buttonBack = findViewById(R.id.buttonBack);

        // Month dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerEditMonth.setAdapter(adapter);

        // Rebate slider
        seekBarEditRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        rebate = progress;

                        textEditRebate.setText(
                                "Rebate Percentage: " + rebate + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Display selected record
        loadBillDetails();

        // Edit button
        buttonEdit.setOnClickListener(v -> {

            spinnerEditMonth.setEnabled(true);
            editUnit.setEnabled(true);
            seekBarEditRebate.setEnabled(true);

            buttonEdit.setVisibility(View.GONE);
            buttonUpdate.setVisibility(View.VISIBLE);

            Toast.makeText(this,
                    "You can now edit this record.",
                    Toast.LENGTH_SHORT).show();
        });

        // Update button
        buttonUpdate.setOnClickListener(v -> updateBill());

        // Delete button
        buttonDelete.setOnClickListener(v -> deleteBill());

        // Back button
        buttonBack.setOnClickListener(v -> finish());
    }

    // READ - Display saved bill details
    private void loadBillDetails() {

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor.moveToFirst()) {

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month"));

            int units = cursor.getInt(
                    cursor.getColumnIndexOrThrow("units"));

            rebate = cursor.getInt(
                    cursor.getColumnIndexOrThrow("rebate"));

            double totalCharges = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("total_charges"));

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("final_cost"));

            // Select saved month
            for (int i = 0; i < months.length; i++) {

                if (months[i].equals(month)) {
                    spinnerEditMonth.setSelection(i);
                    break;
                }
            }

            editUnit.setText(String.valueOf(units));

            seekBarEditRebate.setProgress(rebate);

            textEditRebate.setText(
                    "Rebate Percentage: " + rebate + "%");

            textDetailTotal.setText(
                    String.format(Locale.US,
                            "RM %.2f", totalCharges));

            textDetailFinal.setText(
                    String.format(Locale.US,
                            "RM %.2f", finalCost));

        } else {

            Toast.makeText(this,
                    "Bill record not found.",
                    Toast.LENGTH_SHORT).show();

            finish();
        }

        cursor.close();
    }

    // UPDATE - Save edited bill
    private void updateBill() {

        String month = spinnerEditMonth
                .getSelectedItem().toString();

        String input = editUnit.getText().toString().trim();

        if (input.isEmpty()) {

            editUnit.setError("Please enter electricity usage");
            editUnit.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(input);

        } catch (NumberFormatException e) {

            editUnit.setError("Please enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {

            editUnit.setError(
                    "Electricity usage must be between 1 and 1000 kWh");

            editUnit.requestFocus();
            return;
        }

        // Recalculate electricity charges
        double totalCharges;

        if (units <= 200) {

            totalCharges = units * 0.218;

        } else if (units <= 300) {

            totalCharges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        double finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        boolean isUpdated = dbHelper.updateBill(
                billId,
                month,
                units,
                rebate,
                totalCharges,
                finalCost);

        if (isUpdated) {

            Toast.makeText(this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();

            // Display updated result
            loadBillDetails();

            // Disable editing
            spinnerEditMonth.setEnabled(false);
            editUnit.setEnabled(false);
            seekBarEditRebate.setEnabled(false);

            buttonEdit.setVisibility(View.VISIBLE);
            buttonUpdate.setVisibility(View.GONE);

        } else {

            Toast.makeText(this,
                    "Failed to update bill.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // DELETE - Remove selected bill
    private void deleteBill() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage(
                        "Are you sure you want to delete this bill?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean isDeleted = dbHelper.deleteBill(billId);

                    if (isDeleted) {

                        Toast.makeText(this,
                                "Bill deleted successfully!",
                                Toast.LENGTH_SHORT).show();

                        finish();

                    } else {

                        Toast.makeText(this,
                                "Failed to delete bill.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
