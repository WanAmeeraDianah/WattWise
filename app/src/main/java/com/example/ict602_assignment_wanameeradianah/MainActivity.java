package com.example.ict602_assignment_wanameeradianah;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editTextUnit;
    SeekBar seekBarRebate;
    TextView textRebate, textTotalCharges, textFinalCost;
    Button buttonCalculate, buttonSave, buttonHistory, buttonAbout;

    int rebate = 0;
    int units;
    double totalCharges, finalCost;
    String selectedMonth;
    DataHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setTitle("WattWise");

        dbHelper = new DataHelper(this);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        // Assign UI components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnit = findViewById(R.id.editTextUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textRebate = findViewById(R.id.textRebate);
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);

        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonHistory = findViewById(R.id.buttonHistory);
        buttonAbout = findViewById(R.id.buttonAbout);

        // Month dropdown
        String[] months = {
                "Select Month",
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerMonth.setAdapter(adapter);

        // Rebate slider
        seekBarRebate.setMax(5);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        rebate = progress;
                        textRebate.setText(
                                "Rebate Percentage: " + rebate + "%");
                        buttonSave.setEnabled(false);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Calculate button
        buttonCalculate.setOnClickListener(v -> calculateBill());

        // Save button - database will be added later

// Save bill into database
        buttonSave.setOnClickListener(v -> {

            // Make sure inputs have not changed
            if (!selectedMonth.equals(
                    spinnerMonth.getSelectedItem().toString())
                    || !editTextUnit.getText().toString().trim()
                    .equals(String.valueOf(units))
                    || seekBarRebate.getProgress() != rebate) {

                buttonSave.setEnabled(false);

                Toast.makeText(this,
                        "Input changed. Please calculate again.",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            boolean isSaved = dbHelper.insertBill(
                    selectedMonth,
                    units,
                    rebate,
                    totalCharges,
                    finalCost
            );

            if (isSaved) {

                Toast.makeText(this,
                        "Bill saved successfully!",
                        Toast.LENGTH_SHORT).show();

                buttonSave.setEnabled(false);

            } else {

                Toast.makeText(this,
                        "Failed to save bill.",
                        Toast.LENGTH_SHORT).show();
            }
        });


        // Open Bill History page
        buttonHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    BillHistoryActivity.class);

            startActivity(intent);
        });

        // Open About page
        buttonAbout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class);

            startActivity(intent);
        });
    }

    private void calculateBill() {

        buttonSave.setEnabled(false);

        // Reset previous results
        textTotalCharges.setText("RM 0.00");
        textFinalCost.setText("RM 0.00");

        // Validate month
        if (spinnerMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(this,
                    "Please select a month.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        selectedMonth = spinnerMonth.getSelectedItem().toString();

        String input = editTextUnit.getText().toString().trim();

        // Validate empty input
        if (input.isEmpty()) {
            editTextUnit.setError("Please enter electricity usage");
            editTextUnit.requestFocus();
            return;
        }

        // Validate numeric input
        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            editTextUnit.setError("Please enter a valid number");
            return;
        }

        // Validate range
        if (units < 1 || units > 1000) {
            editTextUnit.setError(
                    "Electricity usage must be between 1 and 1000 kWh");
            editTextUnit.requestFocus();
            return;
        }

        // Calculate total charges based on electricity blocks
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

        // Calculate final cost after rebate
        finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        // Display results
        textTotalCharges.setText(
                String.format(Locale.US, "RM %.2f", totalCharges));

        textFinalCost.setText(
                String.format(Locale.US, "RM %.2f", finalCost));

        buttonSave.setEnabled(true);

        Toast.makeText(this,
                "Bill calculated successfully!",
                Toast.LENGTH_SHORT).show();
    }
}
