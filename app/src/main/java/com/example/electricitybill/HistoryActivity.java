package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HistoryActivity extends AppCompatActivity {

    private ListView listBills;
    private DatabaseHelper dbHelper;
    private ArrayList<Bill> bills = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        listBills = findViewById(R.id.listBills);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        listBills.setEmptyView(tvEmpty);

        listBills.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("bill_id", bills.get(position).getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills(); // refresh after edit/delete
    }

    private void loadBills() {
        bills = dbHelper.getAllBills();

        List<Map<String, String>> data = new ArrayList<>();
        for (Bill b : bills) {
            Map<String, String> row = new HashMap<>();
            row.put("month", b.getMonth());
            row.put("final", String.format(Locale.US, "Final cost: RM %.2f", b.getFinalCost()));
            data.add(row);
        }

        SimpleAdapter adapter = new SimpleAdapter(
                this, data, android.R.layout.simple_list_item_2,
                new String[]{"month", "final"},
                new int[]{android.R.id.text1, android.R.id.text2});
        listBills.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}