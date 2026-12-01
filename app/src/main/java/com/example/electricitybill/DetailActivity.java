package com.example.electricitybill;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private TextView tvDetailMonth, tvDetailUnits, tvDetailTotal, tvDetailRebate, tvDetailFinal;
    private Spinner spinnerEditMonth;
    private EditText etEditUnits;
    private RadioGroup rgEditRebate;

    private DatabaseHelper dbHelper;
    private Bill bill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);
        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnits = findViewById(R.id.etEditUnits);
        rgEditRebate = findViewById(R.id.rgEditRebate);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditMonth.setAdapter(monthAdapter);

        int billId = getIntent().getIntExtra("bill_id", -1);
        bill = dbHelper.getBill(billId);
        if (bill == null) {
            Toast.makeText(this, "Record not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        showDetails();
        fillEditForm();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void showDetails() {
        tvDetailMonth.setText("Month: " + bill.getMonth());
        tvDetailUnits.setText("Units used: " + bill.getUnits() + " kWh");
        tvDetailTotal.setText(String.format(Locale.US, "Total charges: RM %.2f", bill.getTotalCharges()));
        tvDetailRebate.setText("Rebate: " + bill.getRebate() + "%");
        tvDetailFinal.setText(String.format(Locale.US, "Final cost: RM %.2f", bill.getFinalCost()));
    }

    private void fillEditForm() {
        // Month
        String[] months = getResources().getStringArray(R.array.months);
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(bill.getMonth())) {
                spinnerEditMonth.setSelection(i);
                break;
            }
        }

        // Units
        etEditUnits.setText(String.valueOf(bill.getUnits()));

        // Rebate radio button
        String rebateTag = String.valueOf(bill.getRebate());
        for (int i = 0; i < rgEditRebate.getChildCount(); i++) {
            View child = rgEditRebate.getChildAt(i);
            if (child instanceof RadioButton && rebateTag.equals(child.getTag().toString())) {
                rgEditRebate.check(child.getId());
                break;
            }
        }
    }

    private int getSelectedRebate() {
        RadioButton selected = findViewById(rgEditRebate.getCheckedRadioButtonId());
        return Integer.parseInt(selected.getTag().toString());
    }

    private void updateRecord() {
        String unitsText = etEditUnits.getText().toString().trim();

        if (unitsText.isEmpty()) {
            etEditUnits.setError("Please enter the electricity units used");
            etEditUnits.requestFocus();
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            etEditUnits.setError("Please enter a whole number");
            etEditUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etEditUnits.setError("Units must be between 1 and 1000 kWh");
            etEditUnits.requestFocus();
            return;
        }

        int rebate = getSelectedRebate();
        double total = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(total, rebate);

        bill.setMonth(spinnerEditMonth.getSelectedItem().toString());
        bill.setUnits(units);
        bill.setRebate(rebate);
        bill.setTotalCharges(total);
        bill.setFinalCost(finalCost);

        int rows = dbHelper.updateBill(bill);
        if (rows > 0) {
            showDetails();
            Toast.makeText(this, "Record updated.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Update failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete record")
                .setMessage("Delete the bill for " + bill.getMonth() + "? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBill(bill.getId());
                    Toast.makeText(this, "Record deleted.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}