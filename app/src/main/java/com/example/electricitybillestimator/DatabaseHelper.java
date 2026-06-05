package com.example.electricitybillestimator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "electricity_bills.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BILLS = "bills";
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL_CHARGES = "total_charges";
    public static final String COL_FINAL_COST = "final_cost";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_BILLS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_MONTH + " TEXT, " +
                    COL_UNITS + " REAL, " +
                    COL_REBATE + " REAL, " +
                    COL_TOTAL_CHARGES + " REAL, " +
                    COL_FINAL_COST + " REAL)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // INSERT
    public long insertBill(String month, double units, double rebate,
                           double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_FINAL_COST, finalCost);
        long id = db.insert(TABLE_BILLS, null, values);
        db.close();
        return id;
    }

    // GET ALL
    public List<BillRecord> getAllBills() {
        List<BillRecord> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILLS + " ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                BillRecord r = new BillRecord();
                r.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                r.setMonth(cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)));
                r.setUnits(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_UNITS)));
                r.setRebate(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_REBATE)));
                r.setTotalCharges(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_CHARGES)));
                r.setFinalCost(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL_COST)));
                list.add(r);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // GET ONE BY ID
    public BillRecord getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILLS + " WHERE id=?",
                new String[]{String.valueOf(id)});
        BillRecord r = null;
        if (cursor.moveToFirst()) {
            r = new BillRecord();
            r.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
            r.setMonth(cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)));
            r.setUnits(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_UNITS)));
            r.setRebate(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_REBATE)));
            r.setTotalCharges(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_CHARGES)));
            r.setFinalCost(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL_COST)));
        }
        cursor.close();
        db.close();
        return r;
    }

    // UPDATE
    public int updateBill(int id, String month, double units, double rebate,
                          double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_FINAL_COST, finalCost);
        int rows = db.update(TABLE_BILLS, values, "id=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // DELETE
    public void deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BILLS, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }
}