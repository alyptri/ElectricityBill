package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private RadioGroup rgRebate;
    private TextView tvTotal, tvFinal;

    private DatabaseHelper dbHelper;
    private boolean alreadySaved = false; // prevents saving the same result twice

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        rgRebate = findViewById(R.id.rgRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnClear = findViewById(R.id.btnClear);
        Button btnHistory = findViewById(R.id.btnHistory);

        // Month dropdown
        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        // When any input changes, the old result is no longer valid
        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                clearResult();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        etUnits.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                clearResult();
            }
        });

        rgRebate.setOnCheckedChangeListener((group, checkedId) -> clearResult());

        btnCalculate.setOnClickListener(v -> calculateAndSave());
        btnClear.setOnClickListener(v -> clearForm());
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
    }

    private int getSelectedRebate() {
        RadioButton selected = findViewById(rgRebate.getCheckedRadioButtonId());
        return Integer.parseInt(selected.getTag().toString());
    }

    private void calculateAndSave() {
        String unitsText = etUnits.getText().toString().trim();

        if (unitsText.isEmpty()) {
            etUnits.setError("Please enter the electricity units used");
            etUnits.requestFocus();
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a whole number");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        if (alreadySaved) {
            Toast.makeText(this, "This result is already saved. Change the inputs to calculate a new bill.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int rebate = getSelectedRebate();

        double total = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(total, rebate);

        tvTotal.setText(String.format(Locale.US, "Total charges: RM %.2f", total));
        tvFinal.setText(String.format(Locale.US, "Final cost after %d%% rebate: RM %.2f", rebate, finalCost));

        // Auto save to database
        long id = dbHelper.insertBill(new Bill(month, units, total, rebate, finalCost));
        if (id != -1) {
            alreadySaved = true;
            Toast.makeText(this, "Calculated and saved to History for " + month + ".",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Calculated, but failed to save. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void clearResult() {
        alreadySaved = false;
        tvTotal.setText("Total charges: -");
        tvFinal.setText("Final cost after rebate: -");
    }

    private void clearForm() {
        spinnerMonth.setSelection(0);
        etUnits.setText("");
        etUnits.setError(null);
        rgRebate.check(R.id.rbRebate0);
        clearResult();
        Toast.makeText(this, "Form cleared.", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}