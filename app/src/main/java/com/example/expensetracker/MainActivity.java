package com.example.expensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;


public class MainActivity extends AppCompatActivity {


    SharedPreferences sharedPreferences;
    FloatingActionButton addButton;

    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        addButton = findViewById(R.id.addButton);


        sharedPreferences = getSharedPreferences(""+(R.string.app_name), MODE_PRIVATE);

        if (sharedPreferences.getBoolean("onbordingScreen",false )==false){

            startActivity(new Intent(MainActivity.this, Onbording_Screen.class));
            finish();

        }

        getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, new Home_Fragment()).commit();

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {

                if (menuItem.getItemId()==R.id.home){
                    getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, new Home_Fragment()).commit();
                    return true;
                }else if (menuItem.getItemId()==R.id.chart){
                    getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, new Chart_Fragment()).commit();
                    return true;
                }else if (menuItem.getItemId()==R.id.report){
                    getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, new Reports_Fragment()).commit();
                    return true;
                }else {

                    getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, new Setting_Fragment()).commit();
                    return true;
                }


            }
        });


        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                startActivity(new Intent(MainActivity.this, AddTransations.class));

            }
        });




}


}
