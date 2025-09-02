package com.example.expensetracker;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.icu.util.Calendar;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;

public class AddTransations extends AppCompatActivity {



    LinearLayout categoryLayout;
    ImageView categoryIcon;
    TextView categoryText;
    ArrayList<Category> categories;
    TextView resetButton,saveButton,amount ,paymentIcon,note,addTime;
    RadioButton radioIncome,radioExpense;

    int defaultIconResId;
    String defaultText;
    SqLiteDatabase database = new SqLiteDatabase(AddTransations.this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transations);

        // SharedPreferences init
        SharedPreferences sharedPreferences = getSharedPreferences("AppSettings", Context.MODE_PRIVATE);

// Symbol read করা
        String symbol = sharedPreferences.getString("currency_symbol", "$"); // default $



        categoryLayout = findViewById(R.id.categoryLayout);
        categoryIcon = findViewById(R.id.categoryIcon);
        categoryText = findViewById(R.id.categoryText);
        resetButton = findViewById(R.id.resetButton);
        addTime = findViewById(R.id.addTime);
        saveButton = findViewById(R.id.saveButton);
        amount = findViewById(R.id.setAmount);
        paymentIcon = findViewById(R.id.payment_icon);
        note = findViewById(R.id.setNote);
        radioIncome = findViewById(R.id.radioIncome);
        radioExpense = findViewById(R.id.radioExpense);

        // Default value save করলাম
        defaultIconResId = R.drawable.down_arrow; // তোমার default icon
        defaultText = "Category";

        loadCategories();


        paymentIcon.setText(symbol);

        categoryLayout.setOnClickListener(v -> showCategoryDialog());

        // Reset Button এর click event
        resetButton.setOnClickListener(v -> {
            categoryIcon.setImageResource(defaultIconResId);
            categoryText.setText(defaultText);
            amount.setText("");
            amount.setHint("  Enter Amount");
            note.setText("");
            note.setHint("Add Description......");
            addTime.setText("Add Date");
            radioIncome.setChecked(false);
            radioExpense.setChecked(false);
        });



        // OnClickListener set
        addTime.setOnClickListener(v -> {
            // বর্তমান তারিখ নাও
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            // DatePickerDialog ওপেন করো
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    v.getContext(),
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        // এখানে তারিখ TextView তে সেট করে দিচ্ছি
                        String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        addTime.setText(selectedDate);
                    },
                    year, month, day
            );

            datePickerDialog.show();
        });



        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String amountText = amount.getText().toString().trim();
                String payment_icon = paymentIcon.getText().toString().trim();
                String dateText = addTime.getText().toString().trim();
                String noteText = note.getText().toString().trim();
                String category = categoryText.getText().toString().trim();
                String typeText = "";

                // -------- Validation Check --------
                if (amountText.isEmpty()) {
                    Toast.makeText(AddTransations.this, "Please enter amount", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (dateText.isEmpty()) {
                    Toast.makeText(AddTransations.this, "Please select date", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (noteText.isEmpty()) {
                    Toast.makeText(AddTransations.this, "Please enter note", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (category.isEmpty()) {
                    Toast.makeText(AddTransations.this, "Please select category", Toast.LENGTH_SHORT).show();
                    return;
                }


                // -------- Icon Convert --------
                Bitmap bitmap = ((BitmapDrawable) categoryIcon.getDrawable()).getBitmap();
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
                byte[] imageBytes = baos.toByteArray();
                String iconString = Base64.encodeToString(imageBytes, Base64.DEFAULT);

                // -------- Income / Expense --------
                if (radioIncome.isChecked()) {
                    typeText = "Income";
                    database.addTransactions( amountText, dateText, noteText, typeText, category, iconString);
                    Toast.makeText(AddTransations.this, "Income Added", Toast.LENGTH_SHORT).show();

                    onBackPressed();

                } else if (radioExpense.isChecked()) {
                    typeText = "Expense";
                    database.addTransactions(payment_icon+" "+amountText, dateText, noteText, typeText, category, iconString);
                    Toast.makeText(AddTransations.this, "Expense Added", Toast.LENGTH_SHORT).show();

                    onBackPressed();

                } else {
                    Toast.makeText(AddTransations.this, "Please select Income or Expense", Toast.LENGTH_SHORT).show();
                }
            }
        });




    }//============================================================================

    private void loadCategories() {
        categories = new ArrayList<>();
        categories.add(new Category(R.drawable.transport, "Transport"));
        categories.add(new Category(R.drawable.gift, "Gift"));
        categories.add(new Category(R.drawable.grocary, "Grocery"));
        categories.add(new Category(R.drawable.income_icon, "Income"));
        categories.add(new Category(R.drawable.grocary, "Grocery"));
        categories.add(new Category(R.drawable.others, "Others"));
        categories.add(new Category(R.drawable.transport, "Transport"));
        categories.add(new Category(R.drawable.shopping, "Shopping"));
        categories.add(new Category(R.drawable.income_icon, "Income"));
        categories.add(new Category(R.drawable.shopping, "Shopping"));
        categories.add(new Category(R.drawable.grocary, "Grocery"));
        categories.add(new Category(R.drawable.gift, "Gift"));


    }

    private void showCategoryDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);

        View view = getLayoutInflater().inflate(R.layout.category_bottom_sheet, null);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewCategories);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 4));
        CategoryAdapter adapter = new CategoryAdapter(this, categories, category -> {
            categoryIcon.setImageResource(category.getIconResId());
            categoryText.setText(category.getName());
            dialog.dismiss();
        });
        recyclerView.setAdapter(adapter);

        dialog.setContentView(view);


        dialog.show();
    }

    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}