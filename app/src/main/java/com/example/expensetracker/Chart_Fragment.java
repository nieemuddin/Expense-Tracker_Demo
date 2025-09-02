package com.example.expensetracker;

import static java.lang.Float.parseFloat;

import android.database.Cursor;
import android.graphics.Color;
import android.icu.util.Calendar;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class Chart_Fragment extends Fragment {

    BarChart barChart;
    SqLiteDatabase dbHelper;
    PieChart incomePieChart, expensePieChart;

    public Chart_Fragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view  = inflater.inflate(R.layout.fragment_chart_, container, false);

        barChart = view.findViewById(R.id.barChart);
        incomePieChart = view.findViewById(R.id.incomePieChart);
        expensePieChart = view.findViewById(R.id.expensePieChart);
        dbHelper = new SqLiteDatabase(getContext());

        loadChartData();
        loadPieCharts();


        TextView monthTextView = view.findViewById(R.id.monthView); // তোমার TextView ID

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
        monthTextView.setText(monthName + firstDay + "-" + monthName + lastDay);




        return view;
    }

    private void loadChartData() {

        // Database থেকে current month total income & expense
        String totalIncome = dbHelper.totalIncome();
        String totalExpense = dbHelper.totalExpenses();

        // Bar entries
        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0f, parseFloat(totalExpense)));
        entries.add(new BarEntry(1f, parseFloat(totalIncome)));

        // DataSet তৈরি
        BarDataSet dataSet = new BarDataSet(entries, "Transactions");
        dataSet.setColors(Color.parseColor("#F44336"), Color.parseColor("#00C000")); // Expense=Red, Income=Green
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        // BarData
        BarData data = new BarData(dataSet);
        data.setBarWidth(0.5f);
        barChart.setData(data);

        // X-axis settings
        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value == 0f) return "Expense";
                else if (value == 1f) return "Income";
                else return "";
            }
        });
        xAxis.setDrawGridLines(false);

        barChart.getDescription().setEnabled(false);

        // Animate Bar Chart
        barChart.animateY(1500); // উপরের দিকে উঠবে 1.5 সেকেন্ডে

        // Refresh chart
        barChart.invalidate();
    }//===================================




    private void loadPieCharts() {
        Cursor cursor = dbHelper.getTransactions();

        HashMap<String, Double> incomeMap = new HashMap<>();
        HashMap<String, Double> expenseMap = new HashMap<>();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String type = cursor.getString(4);         // Income/Expense
                String category = cursor.getString(5);     // category
                double amount = Double.parseDouble(cursor.getString(1));  // amount

                if ("Income".equalsIgnoreCase(type)) {
                    incomeMap.put(category,
                            incomeMap.getOrDefault(category, 0.0) + amount);
                } else if ("Expense".equalsIgnoreCase(type)) {
                    expenseMap.put(category,
                            expenseMap.getOrDefault(category, 0.0) + amount);
                }

            } while (cursor.moveToNext());

            cursor.close();
        }

        // ---------------- Income Pie Chart ----------------
        ArrayList<PieEntry> incomeEntries = new ArrayList<>();
        for (String key : incomeMap.keySet()) {
            incomeEntries.add(new PieEntry(incomeMap.get(key).floatValue(), key));
        }

        PieDataSet incomeDataSet = new PieDataSet(incomeEntries, "Income Sources");
        incomeDataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        incomeDataSet.setValueTextColor(Color.BLACK);
        incomeDataSet.setValueTextSize(12f);

        PieData incomeData = new PieData(incomeDataSet);
        incomePieChart.setData(incomeData);
        incomePieChart.setUsePercentValues(true);
        incomePieChart.getDescription().setEnabled(false);
        incomePieChart.setDrawHoleEnabled(true);
        incomePieChart.setCenterText("Income");
        incomePieChart.setEntryLabelColor(Color.BLACK);
        incomePieChart.setEntryLabelTextSize(10f);
        incomePieChart.animateY(1200);
        incomePieChart.invalidate();

        // ---------------- Expense Pie Chart ----------------
        ArrayList<PieEntry> expenseEntries = new ArrayList<>();
        for (String key : expenseMap.keySet()) {
            expenseEntries.add(new PieEntry(expenseMap.get(key).floatValue(), key));
        }

        PieDataSet expenseDataSet = new PieDataSet(expenseEntries, "Expense Categories");
        expenseDataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        expenseDataSet.setValueTextColor(Color.BLACK);
        expenseDataSet.setValueTextSize(12f);

        PieData expenseData = new PieData(expenseDataSet);
        expensePieChart.setData(expenseData);
        expensePieChart.setUsePercentValues(true);
        expensePieChart.getDescription().setEnabled(false);
        expensePieChart.setDrawHoleEnabled(true);
        expensePieChart.setCenterText("Expenses");
        expensePieChart.setEntryLabelColor(Color.BLACK);
        expensePieChart.setEntryLabelTextSize(10f);
        expensePieChart.animateY(1200);
        expensePieChart.invalidate();
    }



}
