package com.example.expensetracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;


public class Home_Fragment extends Fragment {

    RadioButton raAll,raIncome,raExpense;
    ListView listView;
    TextView totalBalance,totalIncome,totalExpense;


    ArrayList<HashMap<String,String>> arrayList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view  = inflater.inflate(R.layout.fragment_home_, container, false);

        // SharedPreferences init
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("AppSettings", Context.MODE_PRIVATE);

// Symbol read করা
        String symbol = sharedPreferences.getString("currency_symbol", "$"); // default $






        listView = view.findViewById(R.id.listView);
        raAll = view.findViewById(R.id.rbAll);
        raIncome = view.findViewById(R.id.rbIncome);
        raExpense = view.findViewById(R.id.rbExpense);
        totalBalance = view.findViewById(R.id.tvTotalBalance);
        totalIncome = view.findViewById(R.id.tvTotalIncome);
        totalExpense = view.findViewById(R.id.tvTotalExpenses);

        SqLiteDatabase database = new SqLiteDatabase(getActivity());


        loadData();


       ListAdapter adapter = new ListAdapter();
       listView.setAdapter(adapter);



        totalBalance.setText(symbol+" "+database.totalBalance());
        totalIncome.setText(symbol+" "+database.totalIncome());
        totalExpense.setText(symbol+" "+database.totalExpenses());



//=====================================================
        RadioGroup toggleGroup = view.findViewById(R.id.toggleGroup);

        toggleGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {

                arrayList.clear();

                if (checkedId == R.id.rbAll) {
                    // সব ডাটা লোড করো
                    loadData();
                    listView.setAdapter(new ListAdapter());

                } else if (checkedId == R.id.rbIncome) {
                    // শুধু Income
                    Cursor cursor = database.getTransactions();
                    while (cursor.moveToNext()) {
                        String type = cursor.getString(4);

                        if ("Income".equalsIgnoreCase(type)) {
                            HashMap<String, String> hashMap = new HashMap<>();
                            hashMap.put("amount", cursor.getString(1));
                            hashMap.put("date", cursor.getString(2));
                            hashMap.put("note", cursor.getString(3));
                            hashMap.put("type", type);
                            hashMap.put("category", cursor.getString(5));
                            hashMap.put("category_icon", cursor.getString(6));
                            arrayList.add(hashMap);
                        }
                    }
                    listView.setAdapter(new ListAdapter());

                } else if (checkedId == R.id.rbExpense) {
                    // শুধু Expense
                    Cursor cursor = database.getTransactions();
                    while (cursor.moveToNext()) {
                        String type = cursor.getString(4);

                        if ("Expense".equalsIgnoreCase(type) || "Expenses".equalsIgnoreCase(type)) {
                            HashMap<String, String> hashMap = new HashMap<>();
                            hashMap.put("amount", cursor.getString(1));
                            hashMap.put("date", cursor.getString(2));
                            hashMap.put("note", cursor.getString(3));
                            hashMap.put("type", type);
                            hashMap.put("category", cursor.getString(5));
                            hashMap.put("category_icon", cursor.getString(6));
                            arrayList.add(hashMap);
                        }
                    }
                    listView.setAdapter(new ListAdapter());
                }
            }
        });



        onResume();




        return view;
    }


    //===================---------Adapter----------=================================================
    public class ListAdapter extends BaseAdapter{
        @Override
        public int getCount() {

            return arrayList.size();
        }

        @Override
        public Object getItem(int position) {

            return null;
        }

        @Override
        public long getItemId(int position) {

            return 0;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            LayoutInflater inflater = getLayoutInflater();

            View view = inflater.inflate(R.layout.item_transaction,null);

            TextView tvAmount = view.findViewById(R.id.tvAmount);
            TextView tvDate = view.findViewById(R.id.tvDate);
            TextView tvSubtitle = view.findViewById(R.id.tvSubtitle);
            TextView category = view.findViewById(R.id.category);
            ImageView imgCategory = view.findViewById(R.id.imgCategory);

            // SharedPreferences init
            SharedPreferences sharedPreferences = getActivity().getSharedPreferences("AppSettings", Context.MODE_PRIVATE);

// Symbol read করা
            String symbol = sharedPreferences.getString("currency_symbol", "$"); // default $

            HashMap<String,String> hashMap = arrayList.get(position);


            // -------- Icon Reverse Convert --------
            byte[] imageBytes = Base64.decode(hashMap.get("category_icon"), Base64.DEFAULT);
            Bitmap decodedBitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);

// এখন ImageView-এ সেট করুন
            imgCategory.setImageBitmap(decodedBitmap);


            tvDate.setText(hashMap.get("date"));
            tvSubtitle.setText(hashMap.get("note"));
            category.setText(hashMap.get("category"));


            String type = hashMap.get("type");
            String amount = hashMap.get("amount");

            if (type != null) {
                if (type.equalsIgnoreCase("Income")) {
                    tvAmount.setText("+"+symbol+ amount);  // ✅ plus চিহ্ন
                    tvAmount.setTextColor(Color.parseColor("#00C000")); // Green
                } else if (type.equalsIgnoreCase("Expense") || type.equalsIgnoreCase("Expenses")) {
                    tvAmount.setText("-"+symbol + amount);  // ✅ minus চিহ্ন
                    tvAmount.setTextColor(Color.parseColor("#F44336")); // Red
                } else {
                    tvAmount.setText(symbol + amount); // default
                    tvAmount.setTextColor(Color.parseColor("#000000")); // Black
                }
            }





            return view;
        }
    }
    //================Adapter End Here-------=========================================

    @Override
    public void onResume() {
        super.onResume();
       arrayList.clear();


        loadData();


        // SharedPreferences init
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("AppSettings", Context.MODE_PRIVATE);

// Symbol read করা
        String symbol = sharedPreferences.getString("currency_symbol", "$"); // default $

        SqLiteDatabase database = new SqLiteDatabase(getActivity());
        totalBalance.setText(symbol+" "+database.totalBalance());
        totalIncome.setText(symbol+" "+database.totalIncome());
        totalExpense.setText(symbol+" "+database.totalExpenses());

        raAll.setChecked(true);

        listView.setAdapter(new ListAdapter());

    }

    public void loadData(){

        SqLiteDatabase database = new SqLiteDatabase(getActivity());

        Cursor cursor = database.getTransactions();
        while (cursor.moveToNext()){


            HashMap<String,String> hashMap = new HashMap<>();

            hashMap.put("amount",cursor.getString(1));
            hashMap.put("date",cursor.getString(2));
            hashMap.put("note",cursor.getString(3));
            hashMap.put("type",cursor.getString(4));
            hashMap.put("category",cursor.getString(5));
            hashMap.put("category_icon",cursor.getString(6));
            arrayList.add(hashMap);
        }




    }






}