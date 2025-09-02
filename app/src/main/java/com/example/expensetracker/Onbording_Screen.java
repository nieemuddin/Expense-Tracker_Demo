package com.example.expensetracker;

import static android.view.View.INVISIBLE;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Onbording_Screen extends AppCompatActivity {


    TextView textView;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_onbording_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        textView = findViewById(R.id.text);

        // Onbording_Screen.java or Onbording_Screen.kt
        LinearLayout startButton = findViewById(R.id.startButton);
        ImageView arrow = startButton.findViewById(R.id.arrow_image); // Set ID in XML below

        startButton.setOnTouchListener(new View.OnTouchListener() {
            float downX;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = event.getX();
                        return true;

                    case MotionEvent.ACTION_UP:
                        float upX = event.getX();
                        float deltaX = upX - downX;

                        if (deltaX > 200) { // Minimum swipe distance
                            // ✅ Animate arrow

                           textView.setVisibility(INVISIBLE);

                            ObjectAnimator animator = ObjectAnimator.ofFloat(arrow, "translationX", 0f, 200f);
                            animator.setDuration(300);
                            animator.setInterpolator(new AccelerateDecelerateInterpolator());
                            animator.start();

                            // ✅ Move to next activity after short delay
                            new Handler().postDelayed(() -> {

                                SharedPreferences sharedPreferences = getSharedPreferences(""+(R.string.app_name), MODE_PRIVATE);
                                SharedPreferences.Editor editor = sharedPreferences.edit();

                                editor.putBoolean("onbordingScreen",true);
                                editor.apply();

                                startActivity(new Intent(Onbording_Screen.this , MainActivity.class));
                                finish();


                            }, 300);

                        }
                        return true;
                }
                return false;
            }
        });







    }
}



