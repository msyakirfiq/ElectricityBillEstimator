package com.example.electricitybillestimator;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private Spinner spinnerDetailMonth;
    private EditText etDetailUnits;
    private SeekBar seekBarDetailRebate;
    private TextView tvDetailRebateVal, tvDetailTotal, tvDetailFinal;
    private Button btnUpdate, btnDelete;
    private DatabaseHelper dbHelper;
    private int billId;

    private final String[] months = {
            "Select Month","January","February","March","April",
            "May","June","July","August","September",
            "October","November","December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Toolbar back button
        Toolbar toolbar = findViewById(R.id.toolbarDetail);
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper            = new DatabaseHelper(this);
        billId              = getIntent().getIntExtra("BILL_ID", -1);

        spinnerDetailMonth  = findViewById(R.id.spinnerDetailMonth);
        etDetailUnits       = findViewById(R.id.etDetailUnits);
        seekBarDetailRebate = findViewById(R.id.seekBarDetailRebate);
        tvDetailRebateVal   = findViewById(R.id.tvDetailRebateVal);
        tvDetailTotal       = findViewById(R.id.tvDetailTotal);
        tvDetailFinal       = findViewById(R.id.tvDetailFinal);
        btnUpdate           = findViewById(R.id.btnUpdate);
        btnDelete           = findViewById(R.id.btnDelete);

        // Setup spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDetailMonth.setAdapter(adapter);

        // SeekBar listener — live recalculate
        seekBarDetailRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvDetailRebateVal.setText(progress + "%");
                recalculate();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        if (billId != -1) loadRecord();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadRecord() {
        BillRecord r = dbHelper.getBillById(billId);
        if (r == null) return;

        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(r.getMonth())) {
                spinnerDetailMonth.setSelection(i);
                break;
            }
        }
        etDetailUnits.setText(String.valueOf((int) r.getUnits()));
        seekBarDetailRebate.setProgress((int) r.getRebate());
        tvDetailRebateVal.setText((int) r.getRebate() + "%");
        tvDetailTotal.setText(String.format(Locale.getDefault(), "RM %.2f", r.getTotalCharges()));
        tvDetailFinal.setText(String.format(Locale.getDefault(), "RM %.2f", r.getFinalCost()));
    }

    private void recalculate() {
        String unitsStr = etDetailUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) return;
        try {
            double units     = Double.parseDouble(unitsStr);
            double total     = calculateCharges(units);
            double rebatePct = seekBarDetailRebate.getProgress() / 100.0;
            double finalCost = total - (total * rebatePct);
            tvDetailTotal.setText(String.format(Locale.getDefault(), "RM %.2f", total));
            tvDetailFinal.setText(String.format(Locale.getDefault(), "RM %.2f", finalCost));
        } catch (NumberFormatException ignored) {}
    }

    private double calculateCharges(double units) {
        double total = 0;
        if (units <= 200)       total = units * 0.218;
        else if (units <= 300)  total = (200 * 0.218) + ((units - 200) * 0.334);
        else if (units <= 600)  total = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        else                    total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        return total;
    }

    private void updateRecord() {
        if (spinnerDetailMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "⚠ Please select a month.", Toast.LENGTH_SHORT).show();
            return;
        }
        String unitsStr = etDetailUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            Toast.makeText(this, "⚠ Please enter units.", Toast.LENGTH_SHORT).show();
            return;
        }
        double units;
        try {
            units = Double.parseDouble(unitsStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "⚠ Invalid units value.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (units < 1 || units > 1000) {
            Toast.makeText(this, "⚠ Units must be between 1 and 1000.", Toast.LENGTH_SHORT).show();
            return;
        }

        String month     = spinnerDetailMonth.getSelectedItem().toString();
        double rebate    = seekBarDetailRebate.getProgress();
        double total     = calculateCharges(units);
        double finalCost = total - (total * (rebate / 100.0));

        dbHelper.updateBill(billId, month, units, rebate, total, finalCost);
        tvDetailTotal.setText(String.format(Locale.getDefault(), "RM %.2f", total));
        tvDetailFinal.setText(String.format(Locale.getDefault(), "RM %.2f", finalCost));
        Toast.makeText(this, "✅ Record updated successfully!", Toast.LENGTH_SHORT).show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this record? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBill(billId);
                    Toast.makeText(this, "✅ Record deleted.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}