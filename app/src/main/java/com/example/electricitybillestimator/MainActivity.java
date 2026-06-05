package com.example.electricitybillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebateValue, tvTotalCharges, tvFinalCost, tvUnitsError;
    private Button btnCalculate, btnViewRecords, btnAbout;
    private CardView cardResult;
    private DatabaseHelper dbHelper;

    private final String[] months = {
            "Select Month", "January", "February", "March", "April",
            "May", "June", "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper        = new DatabaseHelper(this);
        spinnerMonth    = findViewById(R.id.spinnerMonth);
        etUnits         = findViewById(R.id.etUnits);
        seekBarRebate   = findViewById(R.id.seekBarRebate);
        tvRebateValue   = findViewById(R.id.tvRebateValue);
        tvTotalCharges  = findViewById(R.id.tvTotalCharges);
        tvFinalCost     = findViewById(R.id.tvFinalCost);
        tvUnitsError    = findViewById(R.id.tvUnitsError);
        btnCalculate    = findViewById(R.id.btnCalculate);
        btnViewRecords  = findViewById(R.id.btnViewRecords);
        btnAbout        = findViewById(R.id.btnAbout);
        cardResult      = findViewById(R.id.cardResult);

        // Setup Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        // Rebate SeekBar
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateValue.setText(progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCalculate.setOnClickListener(v -> calculateAndSave());
        btnViewRecords.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ListViewActivity.class)));
        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    private void calculateAndSave() {
        // Validate month
        if (spinnerMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "⚠ Please select a billing month!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate units
        String unitsStr = etUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            tvUnitsError.setText("⚠ Please enter the units used.");
            etUnits.requestFocus();
            return;
        }

        double units;
        try {
            units = Double.parseDouble(unitsStr);
        } catch (NumberFormatException e) {
            tvUnitsError.setText("⚠ Invalid number. Please enter a valid value.");
            return;
        }

        if (units < 1 || units > 1000) {
            tvUnitsError.setText("⚠ Units must be between 1 and 1000 kWh.");
            return;
        }

        tvUnitsError.setText("");

        // Calculate
        double totalCharges = calculateCharges(units);
        double rebatePct    = seekBarRebate.getProgress() / 100.0;
        double finalCost    = totalCharges - (totalCharges * rebatePct);

        // Display results
        tvTotalCharges.setText(String.format(Locale.getDefault(), "RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", finalCost));
        cardResult.setVisibility(View.VISIBLE);

        // Auto-save to database
        String month  = spinnerMonth.getSelectedItem().toString();
        double rebate = seekBarRebate.getProgress();
        long id = dbHelper.insertBill(month, units, rebate, totalCharges, finalCost);

        if (id > 0) {
            Toast.makeText(this, "✅ Bill calculated and saved!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "⚠ Calculated but failed to save.", Toast.LENGTH_SHORT).show();
        }

        // Reset inputs after save
        spinnerMonth.setSelection(0);
        etUnits.setText("");
        seekBarRebate.setProgress(0);
        tvRebateValue.setText("0%");
    }

    private double calculateCharges(double units) {
        double total = 0;
        if (units <= 200)       total = units * 0.218;
        else if (units <= 300)  total = (200 * 0.218) + ((units - 200) * 0.334);
        else if (units <= 600)  total = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        else                    total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        return total;
    }
}