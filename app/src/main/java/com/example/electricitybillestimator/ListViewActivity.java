package com.example.electricitybillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.List;

public class ListViewActivity extends AppCompatActivity {

    private ListView listViewBills;
    private TextView tvEmpty;
    private DatabaseHelper dbHelper;
    private BillAdapter adapter;
    private List<BillRecord> billList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_view);

        // Toolbar back button
        Toolbar toolbar = findViewById(R.id.toolbarList);
        toolbar.setNavigationOnClickListener(v -> finish());

        listViewBills = findViewById(R.id.listViewBills);
        tvEmpty       = findViewById(R.id.tvEmpty);
        dbHelper      = new DatabaseHelper(this);

        loadData();

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            BillRecord record = billList.get(position);
            Intent intent = new Intent(ListViewActivity.this, DetailActivity.class);
            intent.putExtra("BILL_ID", record.getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        billList = dbHelper.getAllBills();
        if (billList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);
            adapter = new BillAdapter(this, billList);
            listViewBills.setAdapter(adapter);
        }
    }
}