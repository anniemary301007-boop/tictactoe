
package com.example.tictactoe;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {

    TextView tvWinnerName, tvResultTitle, tvResultMessage;

    Button btnPlayAgain, btnHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        tvWinnerName = findViewById(R.id.tvWinnerName);
        tvResultTitle = findViewById(R.id.tvResultTitle);
        tvResultMessage = findViewById(R.id.tvResultMessage);

        btnPlayAgain = findViewById(R.id.btnPlayAgain);
        btnHome = findViewById(R.id.btnHome);

        String winner = getIntent().getStringExtra("WINNER");
        boolean isDraw = getIntent().getBooleanExtra("IS_DRAW", false);

        if (isDraw) {

            tvResultTitle.setText("IT'S A DRAW!");
            tvWinnerName.setText("Well Played!");
            tvResultMessage.setText("Both players played well!");

        } else {

            tvResultTitle.setText("WINNER!");
            tvWinnerName.setText(winner);
            tvResultMessage.setText("Congratulations!");
        }

        btnPlayAgain.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, MainActivity.class);

            intent.putExtra("PLAYER_X",
                    getIntent().getStringExtra("PLAYER_X"));

            intent.putExtra("PLAYER_O",
                    getIntent().getStringExtra("PLAYER_O"));

            startActivity(intent);
            finish();
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, WelcomeActivity.class);

            startActivity(intent);
            finish();
        });
    }
}
