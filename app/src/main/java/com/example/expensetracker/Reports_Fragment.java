package com.example.expensetracker;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.os.Environment;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Locale;

import android.icu.util.Calendar;

public class Reports_Fragment extends Fragment {

    SqLiteDatabase database;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_reports_, container, false);

        database = new SqLiteDatabase(getContext());

        TableLayout tableIncome = view.findViewById(R.id.tableIncome);
        TableLayout tableExpense = view.findViewById(R.id.tableExpense);
        TextView tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        TextView tvTotalExpense = view.findViewById(R.id.tvTotalExpense);
        TextView tvFinalBalance = view.findViewById(R.id.tvFinalBalance);
        TextView tvPeriod = view.findViewById(R.id.tvPeriod);
        ImageView downloadButton = view.findViewById(R.id.downloadButton);
        LinearLayout reportLayout = view.findViewById(R.id.reportLayout);

        // SharedPreferences init
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("AppSettings", Context.MODE_PRIVATE);

// Symbol read করা
        String symbol = sharedPreferences.getString("currency_symbol", "$"); // default $

        double totalIncome = 0;
        double totalExpense = 0;
        int incomeSerial = 1;
        int expenseSerial = 1;

        // Calendar instance
        Calendar calendar = Calendar.getInstance();

        // বর্তমান মাস এবং বছর
        int month = calendar.get(Calendar.MONTH); // 0 = Jan, 1 = Feb ...
        int year = calendar.get(Calendar.YEAR);

        // মাসের নাম (Jan, Feb...)
        String monthName = new SimpleDateFormat("MMM", Locale.getDefault()).format(calendar.getTime());

        // মাসের প্রথম দিন
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        String firstDay = new SimpleDateFormat("dd", Locale.getDefault()).format(calendar.getTime());

        // মাসের শেষ দিন
        int lastDayInt = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        String lastDay = String.format("%02d", lastDayInt);

        // TextView এ set করা
        tvPeriod.setText("Period: " + monthName + firstDay + "-" + monthName + lastDay);

        Cursor cursor = database.getTransactions();
        while (cursor.moveToNext()) {
            String amount = cursor.getString(1);   // amount
            String note = cursor.getString(3);     // note (description)
            String type = cursor.getString(4);     // Income / Expense

            double amt = Double.parseDouble(amount);

            // নতুন row বানাচ্ছি
            TableRow row = new TableRow(getContext());

            // Serial Number
            TextView tvNo = new TextView(getContext());
            if ("Income".equalsIgnoreCase(type)) {
                tvNo.setText(String.valueOf(incomeSerial++));
            } else {
                tvNo.setText(String.valueOf(expenseSerial++));
            }
            tvNo.setBackgroundResource(R.drawable.table_cell_bg);
            tvNo.setGravity(Gravity.CENTER);
            tvNo.setPadding(16, 8, 16, 8);

            // Description
            TextView tvDesc = new TextView(getContext());
            tvDesc.setText(note);
            tvDesc.setBackgroundResource(R.drawable.table_cell_bg);
            tvDesc.setPadding(16, 8, 16, 8);

            // Amount
            TextView tvAmt = new TextView(getContext());
            tvAmt.setText(symbol + amount);
            tvAmt.setBackgroundResource(R.drawable.table_cell_bg);
            tvAmt.setGravity(Gravity.END);
            tvAmt.setPadding(16, 8, 16, 8);

            // Row তে সব যোগ করলাম
            row.addView(tvNo);
            row.addView(tvDesc);
            row.addView(tvAmt);

            if ("Income".equalsIgnoreCase(type)) {
                tableIncome.addView(row);
                totalIncome += amt;
            } else if ("Expense".equalsIgnoreCase(type)) {
                tableExpense.addView(row);
                totalExpense += amt;
            }
        }
        cursor.close();

        // TextView তে মোট যোগফল সেট করছি
        tvTotalIncome.setText("Total Income: "+symbol + totalIncome);
        tvTotalExpense.setText("Total Expense: "+symbol+ totalExpense);
        tvFinalBalance.setText("Net Balance: "+symbol+ (totalIncome - totalExpense));

        // 🔽 Download Button এ Click করলে Layout save হবে
        downloadButton.setOnClickListener(v -> {
            saveLayoutToGallery(reportLayout);
        });

        return view;
    }

    private Bitmap getBitmapFromView(View view) {
        // Layout এর আসল width/height ব্যবহার করা
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        view.draw(canvas);
        return bitmap;
    }


    // Bitmap কে Gallery তে Save করা
    private void saveLayoutToGallery(View layout) {
        Bitmap bitmap = getBitmapFromView(layout);

        OutputStream fos;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver resolver = getContext().getContentResolver();
                ContentValues contentValues = new ContentValues();
                contentValues.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,
                        "report_" + System.currentTimeMillis() + ".png");
                contentValues.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png");
                contentValues.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES + "/ExpenseReports");

                Uri imageUri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
                fos = resolver.openOutputStream(imageUri);
            } else {
                String imagesDir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_PICTURES).toString() + "/ExpenseReports";

                File file = new File(imagesDir);
                if (!file.exists()) file.mkdirs();

                File image = new File(file, "report_" + System.currentTimeMillis() + ".png");
                fos = new FileOutputStream(image);
            }

            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();

            Toast.makeText(getContext(), "Report Saved to Gallery!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
