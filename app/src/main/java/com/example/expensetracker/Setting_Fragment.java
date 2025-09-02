package com.example.expensetracker;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class Setting_Fragment extends Fragment {

    LinearLayout selectCurrency,developerInfo;
    TextView tvCurrency;
    SharedPreferences sharedPreferences;

     String[] currencies = {
             "🇺🇸 US Dollar ($)",
             "🇪🇺 Euro (€)",
             "🇮🇳 Indian Rupee (₹)",
             "🇧🇩 Bangladeshi Taka (৳)",
             "🇬🇧 British Pound (£)" };

    String[] symbols = {"$", "€", "₹", "৳", "£"};

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view  = inflater.inflate(R.layout.fragment_setting_, container, false);

        selectCurrency = view.findViewById(R.id.select_currency);
        tvCurrency = view.findViewById(R.id.tvCurrency);
        developerInfo = view.findViewById(R.id.developerInfo);

        // SharedPreferences init
        sharedPreferences = requireActivity().getSharedPreferences("AppSettings", Context.MODE_PRIVATE);

        // Load saved symbol from SharedPreferences
        String savedSymbol = sharedPreferences.getString("currency_symbol", "$");
        int index = getSymbolIndex(savedSymbol);
        tvCurrency.setText(currencies[index] );

        // Click listener
        selectCurrency.setOnClickListener(v -> showCurrencyDialog());

        developerInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                startActivity(new Intent(getActivity(),Developer_Info.class));

            }
        });

        return view;
    }

    private void showCurrencyDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Select Your Currency");

        builder.setItems(currencies, (dialog, which) -> {
            String selectedCurrency = currencies[which];
            String selectedSymbol = symbols[which];

            // Save only symbol in SharedPreferences
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("currency_symbol", selectedSymbol);
            editor.apply();

            // Update TextView with country + symbol
            tvCurrency.setText(selectedCurrency );

            Toast.makeText(getContext(), "Selected: " + selectedCurrency, Toast.LENGTH_SHORT).show();
        });

        builder.create().show();
    }

    // Get index of symbol to match with country name
    private int getSymbolIndex(String symbol) {
        for (int i = 0; i < symbols.length; i++) {
            if (symbols[i].equals(symbol)) return i;
        }
        return 0; // default USD
    }
}
