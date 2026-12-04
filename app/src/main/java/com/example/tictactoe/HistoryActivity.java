
package com.example.tictactoe;

import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;

public class HistoryActivity extends AppCompatActivity {

    TextView tvTotalMatches;
    Button btnClearHistory;
    LinearLayout historyContainer;
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        tvTotalMatches = findViewById(R.id.tvTotalMatches);
        historyContainer = findViewById(R.id.historyContainer);
        btnBack = findViewById(R.id.btnBack);
        btnClearHistory = findViewById(R.id.btnClearHistory);

        btnClearHistory.setOnClickListener(v -> {
            SharedPreferences preferences =
                    getSharedPreferences("TicTacToeData", MODE_PRIVATE);

            preferences.edit().remove("matchHistory").apply();

            loadHistory();
        });


        loadHistory();

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HistoryActivity.this,
                    WelcomeActivity.class
            );

            startActivity(intent);
            finish();
        });
    }

    private void loadHistory() {

        SharedPreferences preferences =
                getSharedPreferences("TicTacToeData", MODE_PRIVATE);

        Set<String> savedHistory =
                preferences.getStringSet("matchHistory", new java.util.HashSet<>());

        ArrayList<String> historyList =
                new ArrayList<>(savedHistory);

        Collections.sort(historyList, Collections.reverseOrder());

        tvTotalMatches.setText(
                "Total Matches: " + historyList.size()
        );

        historyContainer.removeAllViews();

        if (historyList.isEmpty()) {

            addHistoryItem("No matches played yet!");

        } else {

            for (String match : historyList) {
                addHistoryItem(match);
            }
        }
    }

    private void addHistoryItem(String match) {

        TextView item = new TextView(this);

        item.setText(match);
        item.setTextSize(17);
        item.setTextColor(Color.WHITE);
        item.setPadding(15, 18, 15, 18);
        item.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 8, 0, 8);

        item.setLayoutParams(params);
        item.setBackgroundColor(Color.rgb(38, 54, 74));

        historyContainer.addView(item);
    }
}
