package com.example.tictactoe;
import android.content.Intent;
import android.widget.Button;
import android.os.Bundle;

import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {
    Button btnHistory;

    EditText etPlayerX, etPlayerO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_welcome);

        etPlayerX = findViewById(R.id.etPlayerX);
        etPlayerO = findViewById(R.id.etPlayerO);

        Button play = findViewById(R.id.btnPlay);
        btnHistory = findViewById(R.id.btnHistory);

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        play.setOnClickListener(v -> {

            String playerX = etPlayerX.getText().toString().trim();
            String playerO = etPlayerO.getText().toString().trim();

            if (playerX.isEmpty() || playerO.isEmpty()) {

                Toast.makeText(this,
                        "Enter both player names",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            Intent intent = new Intent(
                    WelcomeActivity.this,
                    MainActivity.class
            );

            intent.putExtra("PLAYER_X", playerX);
            intent.putExtra("PLAYER_O", playerO);

            startActivity(intent);
        });
    }
}
