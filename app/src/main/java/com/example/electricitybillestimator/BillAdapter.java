package com.example.electricitybillestimator;

import android.content.Context;
import android.view.*;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.List;
import java.util.Locale;

public class BillAdapter extends BaseAdapter {

    private Context context;
    private List<BillRecord> billList;

    public BillAdapter(Context context, List<BillRecord> billList) {
        this.context = context;
        this.billList = billList;
    }

    @Override
    public int getCount() { return billList.size(); }

    @Override
    public Object getItem(int position) { return billList.get(position); }

    @Override
    public long getItemId(int position) { return billList.get(position).getId(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.list_item_bill, parent, false);
        }
        BillRecord record = billList.get(position);
        TextView tvMonth     = convertView.findViewById(R.id.tvItemMonth);
        TextView tvFinalCost = convertView.findViewById(R.id.tvItemFinalCost);

        tvMonth.setText(record.getMonth());
        tvFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", record.getFinalCost()));
        return convertView;
    }
}