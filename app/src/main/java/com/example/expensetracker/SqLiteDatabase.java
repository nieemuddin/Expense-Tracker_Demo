package com.example.expensetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseErrorHandler;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.icu.util.Calendar;

import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SqLiteDatabase extends SQLiteOpenHelper {
    public SqLiteDatabase(@Nullable Context context) {

        super(context, "TransactionDatabase", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("create table income_table(id INTEGER primary key autoincrement," +
                "amount TEXT,date TEXT,note TEXT,type TEXT,category TEXT,category_icon TEXT)");



    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("drop table if exists income_table");


    }

    //========================================================================
    public void addTransactions(String amount,String date,String note,String type,String category,String category_icon){

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues conval = new ContentValues();
        conval.put("amount",amount);
        conval.put("date",date);
        conval.put("note",note);
        conval.put("type",type);
        conval.put("category",category);
        conval.put("category_icon",category_icon);
        db.insert("income_table",null,conval);


    }//===========================================


    public Cursor getTransactions(){

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("select * from income_table",null);

        return cursor;

    }

    public String totalBalance(){
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("select * from income_table where type = 'Income'",null);

        double income = 0;
        while (cursor.moveToNext()){
            income += Double.parseDouble(cursor.getString(1));
        }

        cursor = db.rawQuery("select * from income_table where type = 'Expense'",null);

        double expense = 0;
        while (cursor.moveToNext()){
            expense += Double.parseDouble(cursor.getString(1));
        }

        return String.valueOf(income - expense);

    }

    public String totalIncome(){

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("select * from income_table where type = 'Income'",null);

        double income = 0;
        while (cursor.moveToNext()){
            income += Double.parseDouble(cursor.getString(1));
        }

        return String.valueOf(income);
    }


    public String totalExpenses(){

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("select * from income_table where type = 'Expense'",null);

        double income = 0;
        while (cursor.moveToNext()){
            income += Double.parseDouble(cursor.getString(1));
        }

        return String.valueOf(income);
    }
















}
