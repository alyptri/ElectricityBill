package com.example.electricitybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "electricity_bill.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_BILL = "bill";
    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_UNITS = "units";
    private static final String COL_TOTAL = "total_charges";
    private static final String COL_REBATE = "rebate";
    private static final String COL_FINAL = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_BILL + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT NOT NULL, "
                + COL_UNITS + " INTEGER NOT NULL, "
                + COL_TOTAL + " REAL NOT NULL, "
                + COL_REBATE + " INTEGER NOT NULL, "
                + COL_FINAL + " REAL NOT NULL)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILL);
        onCreate(db);
    }

    private ContentValues toValues(Bill bill) {
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, bill.getMonth());
        values.put(COL_UNITS, bill.getUnits());
        values.put(COL_TOTAL, bill.getTotalCharges());
        values.put(COL_REBATE, bill.getRebate());
        values.put(COL_FINAL, bill.getFinalCost());
        return values;
    }

    private Bill fromCursor(Cursor c) {
        return new Bill(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_MONTH)),
                c.getInt(c.getColumnIndexOrThrow(COL_UNITS)),
                c.getDouble(c.getColumnIndexOrThrow(COL_TOTAL)),
                c.getInt(c.getColumnIndexOrThrow(COL_REBATE)),
                c.getDouble(c.getColumnIndexOrThrow(COL_FINAL)));
    }

    // CREATE
    public long insertBill(Bill bill) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_BILL, null, toValues(bill));
    }

    // READ all
    public ArrayList<Bill> getAllBills() {
        ArrayList<Bill> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_BILL, null, null, null, null, null, COL_ID + " DESC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    // READ one
    public Bill getBill(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_BILL, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Bill bill = null;
        if (c.moveToFirst()) {
            bill = fromCursor(c);
        }
        c.close();
        return bill;
    }

    // UPDATE
    public int updateBill(Bill bill) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_BILL, toValues(bill), COL_ID + "=?",
                new String[]{String.valueOf(bill.getId())});
    }

    // DELETE
    public int deleteBill(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_BILL, COL_ID + "=?", new String[]{String.valueOf(id)});
    }
}
