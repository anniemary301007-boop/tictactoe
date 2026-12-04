
package com.example.tictactoe;

import android.content.Intent;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.Button;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;
import android.view.animation.ScaleAnimation;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashSet;
import java.util.Set;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Button[] buttons = new Button[9];

    TextView tvStatus, tvScore, tvDraw;
    Button btnResetScores;
    String playerXName = "Player X";
    String playerOName = "Player O";

    String currentPlayer = "X";

    int scoreX = 0;
    int scoreO = 0;
    int drawCount = 0;

    SharedPreferences preferences;
    String PREF_NAME = "TicTacToeData";

    boolean gameOver = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences(
                PREF_NAME, MODE_PRIVATE
        );

        // Load saved scores
        scoreX = preferences.getInt("scoreX", 0);
        scoreO = preferences.getInt("scoreO", 0);
        drawCount = preferences.getInt("drawCount", 0);

        // Get player names
        playerXName = getIntent().getStringExtra("PLAYER_X");
        playerOName = getIntent().getStringExtra("PLAYER_O");

        if (playerXName == null) {
            playerXName = "Player X";
        }

        if (playerOName == null) {
            playerOName = "Player O";
        }

        // Connect TextViews
        tvStatus = findViewById(R.id.tvStatus);
        tvScore = findViewById(R.id.tvScore);
        tvDraw = findViewById(R.id.tvDraw);

        tvStatus.setText(playerXName + "'s Turn");

        updateScore();

        tvDraw.setText("Draws: " + drawCount);

        // Connect game buttons
        for (int i = 0; i < 9; i++) {

            int id = getResources().getIdentifier(
                    "btn" + i,
                    "id",
                    getPackageName()
            );

            buttons[i] = findViewById(id);
            btnResetScores = findViewById(R.id.btnResetScores);

            btnResetScores.setOnClickListener(v -> {

                new android.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle("Reset Scores")
                        .setMessage("Are you sure you want to reset all scores?")
                        .setPositiveButton("Yes", (dialog, which) -> {

                            scoreX = 0;
                            scoreO = 0;
                            drawCount = 0;

                            saveScores();
                            updateScore();
                            tvDraw.setText("Draws: 0");

                        })
                        .setNegativeButton("No", null)
                        .show();
            });
            buttons[i].setBackgroundTintList(null);

            buttons[i].setBackground(
                    createCellBackground(Color.rgb(38, 54, 74))
            );

            buttons[i].setTextColor(Color.WHITE);
            buttons[i].setTextSize(30);
            buttons[i].setAllCaps(false);
            buttons[i].setElevation(8);

            final int position = i;

            buttons[i].setOnClickListener(
                    v -> playGame(position)
            );
        }

        Button restart = findViewById(R.id.btnRestart);

        restart.setOnClickListener(v -> resetGame());
    }

    // Winner sound
    private void playWinnerSound() {

        android.media.ToneGenerator tone =
                new android.media.ToneGenerator(
                        android.media.AudioManager.STREAM_MUSIC,
                        80
                );

        tone.startTone(
                android.media.ToneGenerator.TONE_PROP_ACK,
                400
        );

        new android.os.Handler().postDelayed(
                tone::release, 500
        );
    }

    // Create cell background
    private GradientDrawable createCellBackground(int color) {

        GradientDrawable shape = new GradientDrawable();

        shape.setColor(color);
        shape.setCornerRadius(18);

        return shape;
    }

    // Save scores
    private void saveScores() {

        SharedPreferences.Editor editor = preferences.edit();

        editor.putInt("scoreX", scoreX);
        editor.putInt("scoreO", scoreO);
        editor.putInt("drawCount", drawCount);

        editor.apply();
    }

    // Save match history
    private void saveMatchHistory(String result) {

        Set<String> history = new HashSet<>(
                preferences.getStringSet(
                        "matchHistory",
                        new HashSet<>()
                )
        );

        String date = new SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
        ).format(new Date());

        String entry = System.currentTimeMillis()
                + "|" + date + " - " + result;

        history.add(entry);

        preferences.edit()
                .putStringSet("matchHistory", history)
                .apply();
    }

    // Main game logic
    private void playGame(int position) {

        if (gameOver ||
                !buttons[position].getText().toString().isEmpty()) {
            return;
        }

        buttons[position].setText(currentPlayer);

        if (currentPlayer.equals("X")) {

            buttons[position].setTextColor(
                    Color.rgb(0, 229, 255)
            );

        } else {

            buttons[position].setTextColor(
                    Color.rgb(255, 64, 129)
            );
        }

        // Check winner
        if (checkWinner()) {

            playWinnerSound();

            String winnerName;

            if (currentPlayer.equals("X")) {

                scoreX++;
                winnerName = playerXName;

            } else {

                scoreO++;
                winnerName = playerOName;
            }

            updateScore();
            saveScores();
            saveMatchHistory(winnerName);

            gameOver = true;

            Intent intent = new Intent(
                    MainActivity.this,
                    ResultActivity.class
            );

            intent.putExtra("WINNER", winnerName);
            intent.putExtra("IS_DRAW", false);
            intent.putExtra("PLAYER_X", playerXName);
            intent.putExtra("PLAYER_O", playerOName);

            startActivity(intent);
            finish();

        }

        // Check draw
        else if (checkDraw()) {

            drawCount++;

            saveScores();
            saveMatchHistory("Game Draw");

            tvDraw.setText("Draws: " + drawCount);

            gameOver = true;

            Intent intent = new Intent(
                    MainActivity.this,
                    ResultActivity.class
            );

            intent.putExtra("IS_DRAW", true);
            intent.putExtra("PLAYER_X", playerXName);
            intent.putExtra("PLAYER_O", playerOName);

            startActivity(intent);
            finish();
        }

        // Change player
        else {

            currentPlayer =
                    currentPlayer.equals("X") ? "O" : "X";

            tvStatus.setText(
                    currentPlayer.equals("X")
                            ? playerXName + "'s Turn"
                            : playerOName + "'s Turn"
            );
        }
    }

    // Check winner
    private boolean checkWinner() {

        int[][] winPatterns = {
                {0, 1, 2},
                {3, 4, 5},
                {6, 7, 8},
                {0, 3, 6},
                {1, 4, 7},
                {2, 5, 8},
                {0, 4, 8},
                {2, 4, 6}
        };

        for (int[] pattern : winPatterns) {

            String a = buttons[pattern[0]].getText().toString();
            String b = buttons[pattern[1]].getText().toString();
            String c = buttons[pattern[2]].getText().toString();

            if (!a.isEmpty() && a.equals(b) && b.equals(c)) {

                highlightWinner(pattern);

                return true;
            }
        }

        return false;
    }

    // Highlight winning cells
    private void highlightWinner(int[] pattern) {

        for (int index : pattern) {

            GradientDrawable highlight = new GradientDrawable();

            highlight.setColor(Color.rgb(0, 229, 255));
            highlight.setCornerRadius(18f);

            buttons[index].setBackgroundTintList(null);
            buttons[index].setBackground(highlight);

            buttons[index].setTextColor(Color.BLACK);

            ScaleAnimation animation = new ScaleAnimation(
                    0.7f, 1.0f,
                    0.7f, 1.0f,
                    ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                    ScaleAnimation.RELATIVE_TO_SELF, 0.5f
            );

            animation.setDuration(350);

            buttons[index].startAnimation(animation);
        }
    }

    // Check draw
    private boolean checkDraw() {

        for (Button button : buttons) {

            if (button.getText().toString().isEmpty()) {
                return false;
            }
        }

        return true;
    }

    // Update score
    private void updateScore() {

        tvScore.setText(
                playerXName + ": " + scoreX +
                        "     " +
                        playerOName + ": " + scoreO
        );
    }

    // Restart game
    private void resetGame() {

        for (Button button : buttons) {

            button.setText("");

            button.setBackgroundTintList(null);

            button.setBackground(
                    createCellBackground(Color.rgb(38, 54, 74))
            );

            button.setTextColor(Color.WHITE);
        }

        currentPlayer = "X";
        gameOver = false;

        tvStatus.setText(playerXName + "'s Turn");
    }
}
