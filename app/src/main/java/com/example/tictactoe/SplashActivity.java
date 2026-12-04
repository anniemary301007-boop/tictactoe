
package com.example.tictactoe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    Button btnEnter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        btnEnter = findViewById(R.id.btnEnter);

        btnEnter.setOnClickListener(v -> {
            Intent intent = new Intent(
                    SplashActivity.this,
                    WelcomeActivity.class
            );
            startActivity(intent);
        });
    }
}
