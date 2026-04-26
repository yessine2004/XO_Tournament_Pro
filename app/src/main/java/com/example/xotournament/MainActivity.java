package com.example.xotournament;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private RadioGroup modeGroup, symbolGroup, difficultyGroup, sizeGroup;
    private LinearLayout difficultyContainer, symbolContainer, player2Container, player1Container;
    private SeekBar gamesSeekBar, timerSeekBar;
    private TextView gamesValueTV, timerValueTV;
    private EditText player1NameET, player2NameET, player1NameAIET;
    private SharedPreferences prefs;

    // Valeurs timer : 0=Off, 10s, 15s, 20s, 30s
    private static final int[] TIMER_VALUES = {0, 10, 15, 20, 30};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("xo_prefs", MODE_PRIVATE);

        // Références UI (null-safe : peut être null si layout en cache)
        modeGroup           = findViewById(R.id.modeGroup);
        symbolGroup         = findViewById(R.id.symbolGroup);
        difficultyGroup     = findViewById(R.id.difficultyGroup);
        sizeGroup           = findViewById(R.id.sizeGroup);
        difficultyContainer = findViewById(R.id.difficultyContainer);
        symbolContainer     = findViewById(R.id.symbolContainer);
        player2Container    = findViewById(R.id.player2Container);
        player1Container    = findViewById(R.id.player1Container);
        gamesSeekBar        = findViewById(R.id.gamesSeekBar);
        gamesValueTV        = findViewById(R.id.gamesValue);
        timerSeekBar        = findViewById(R.id.timerSeekBar);
        timerValueTV        = findViewById(R.id.timerValue);
        player1NameET       = findViewById(R.id.player1Name);
        player2NameET       = findViewById(R.id.player2Name);
        player1NameAIET     = findViewById(R.id.player1NameAI);

        Button startBtn   = findViewById(R.id.startBtn);
        Button historyBtn = findViewById(R.id.historyBtn);
        Button rulesBtn   = findViewById(R.id.rulesBtn);
        Button statsBtn   = findViewById(R.id.statsBtn);

        // Charger préférences
        loadPreferences();

        // SeekBar Parties
        if (gamesSeekBar != null) {
            gamesSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    if (gamesValueTV != null)
                        gamesValueTV.setText(String.valueOf(progress * 2 + 1));
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {}
            });
        }

        // SeekBar Timer
        if (timerSeekBar != null) {
            timerSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    if (timerValueTV != null) {
                        int val = TIMER_VALUES[progress];
                        timerValueTV.setText(val == 0 ? "OFF" : val + "s");
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {}
            });
        }

        // Mode selection: afficher/cacher options IA
        if (modeGroup != null) {
            modeGroup.setOnCheckedChangeListener((group, checkedId) -> {
                boolean isAI = checkedId == R.id.aiMode;
                if (difficultyContainer != null)
                    difficultyContainer.setVisibility(isAI ? View.VISIBLE : View.GONE);
                if (symbolContainer != null)
                    symbolContainer.setVisibility(isAI ? View.VISIBLE : View.GONE);
                if (player1Container != null)
                    player1Container.setVisibility(isAI ? View.VISIBLE : View.GONE);
                if (player2Container != null)
                    player2Container.setVisibility(isAI ? View.GONE : View.VISIBLE);
            });
        }

        // Boutons
        if (startBtn   != null) startBtn.setOnClickListener(v -> startGame());
        if (historyBtn != null) historyBtn.setOnClickListener(v ->
            startActivity(new Intent(this, HistoryActivity.class)));
        if (rulesBtn   != null) rulesBtn.setOnClickListener(v ->
            startActivity(new Intent(this, RulesActivity.class)));
        if (statsBtn   != null) statsBtn.setOnClickListener(v ->
            startActivity(new Intent(this, StatsActivity.class)));
    }

    private void loadPreferences() {
        int mode       = prefs.getInt("mode", 0);
        int symbol     = prefs.getInt("symbol", 0);
        int difficulty = prefs.getInt("difficulty", 2);
        int size       = prefs.getInt("size", 0);
        int games      = prefs.getInt("games", 2);
        int timerIdx   = prefs.getInt("timer", 0);
        String p1      = prefs.getString("p1name", "");
        String p2      = prefs.getString("p2name", "");

        if (modeGroup != null) {
            if (mode == 0) modeGroup.check(R.id.twoPlayerMode);
            else           modeGroup.check(R.id.aiMode);
        }
        if (symbolGroup != null) {
            if (symbol == 0) symbolGroup.check(R.id.symbolX);
            else             symbolGroup.check(R.id.symbolO);
        }
        if (difficultyGroup != null) {
            switch (difficulty) {
                case 0:  difficultyGroup.check(R.id.easyBtn);   break;
                case 1:  difficultyGroup.check(R.id.mediumBtn); break;
                default: difficultyGroup.check(R.id.hardBtn);   break;
            }
        }
        if (sizeGroup != null) {
            switch (size) {
                case 0:  sizeGroup.check(R.id.size3x3); break;
                case 1:  sizeGroup.check(R.id.size4x4); break;
                default: sizeGroup.check(R.id.size5x5); break;
            }
        }
        if (gamesSeekBar != null)  gamesSeekBar.setProgress(games);
        if (gamesValueTV != null)  gamesValueTV.setText(String.valueOf(games * 2 + 1));
        if (timerSeekBar != null)  timerSeekBar.setProgress(Math.max(0, Math.min(timerIdx, TIMER_VALUES.length - 1)));
        if (timerValueTV != null) {
            int safeIdx = Math.max(0, Math.min(timerIdx, TIMER_VALUES.length - 1));
            int val = TIMER_VALUES[safeIdx];
            timerValueTV.setText(val == 0 ? "OFF" : val + "s");
        }
        if (player1NameET    != null) player1NameET.setText(p1);
        if (player2NameET    != null) player2NameET.setText(p2);
        if (player1NameAIET  != null) player1NameAIET.setText(p1);

        // Visibilité selon mode chargé
        boolean isAI = (mode == 1);
        if (difficultyContainer != null)
            difficultyContainer.setVisibility(isAI ? View.VISIBLE : View.GONE);
        if (symbolContainer != null)
            symbolContainer.setVisibility(isAI ? View.VISIBLE : View.GONE);
        if (player1Container != null)
            player1Container.setVisibility(isAI ? View.VISIBLE : View.GONE);
        if (player2Container != null)
            player2Container.setVisibility(isAI ? View.GONE : View.VISIBLE);
    }

    private void startGame() {
        // ── Mode ──────────────────────────────────────────────────────────
        boolean isAI = false;
        if (modeGroup != null)
            isAI = modeGroup.getCheckedRadioButtonId() == R.id.aiMode;
        String mode = isAI ? "AI" : "2P";

        // ── Symbole ───────────────────────────────────────────────────────
        String symbol = "X";
        if (symbolGroup != null && symbolGroup.getCheckedRadioButtonId() == R.id.symbolO)
            symbol = "O";

        // ── Difficulté ────────────────────────────────────────────────────
        String difficulty = "hard";
        if (difficultyGroup != null) {
            int diffId = difficultyGroup.getCheckedRadioButtonId();
            if (diffId == R.id.easyBtn)        difficulty = "easy";
            else if (diffId == R.id.mediumBtn) difficulty = "medium";
        }

        // ── Taille grille ─────────────────────────────────────────────────
        int size = 3;
        if (sizeGroup != null) {
            int sizeId = sizeGroup.getCheckedRadioButtonId();
            if (sizeId == R.id.size4x4)       size = 4;
            else if (sizeId == R.id.size5x5)  size = 5;
        }

        // ── Nombre de parties ─────────────────────────────────────────────
        int numGames = 5;
        if (gamesValueTV != null) {
            try { numGames = Integer.parseInt(gamesValueTV.getText().toString()); }
            catch (NumberFormatException ignored) {}
        }

        // ── Timer ─────────────────────────────────────────────────────────
        int timerIdx  = 0;
        int timerSecs = 0;
        if (timerSeekBar != null) {
            timerIdx = Math.max(0, Math.min(timerSeekBar.getProgress(), TIMER_VALUES.length - 1));
            timerSecs = TIMER_VALUES[timerIdx];
        }

        // ── Noms joueurs ──────────────────────────────────────────────────
        String p1Name, p2Name;
        if (isAI) {
            p1Name = (player1NameAIET != null)
                ? player1NameAIET.getText().toString().trim() : "";
            p2Name = "IA";
        } else {
            p1Name = (player1NameET != null)
                ? player1NameET.getText().toString().trim() : "";
            p2Name = (player2NameET != null)
                ? player2NameET.getText().toString().trim() : "";
        }
        if (p1Name.isEmpty()) p1Name = "Joueur X";
        if (p2Name.isEmpty()) p2Name = isAI ? "IA" : "Joueur O";

        // ── Sauvegarder préférences ───────────────────────────────────────
        SharedPreferences.Editor ed = prefs.edit();
        ed.putInt("mode",       isAI ? 1 : 0);
        ed.putInt("symbol",     symbol.equals("O") ? 1 : 0);
        ed.putInt("difficulty", difficulty.equals("easy") ? 0 : difficulty.equals("medium") ? 1 : 2);
        ed.putInt("size",       size == 3 ? 0 : size == 4 ? 1 : 2);
        ed.putInt("games",      (numGames - 1) / 2);
        ed.putInt("timer",      timerIdx);
        ed.putString("p1name",  p1Name);
        ed.putString("p2name",  p2Name);
        ed.apply();

        // ── Lancer le jeu ─────────────────────────────────────────────────
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra("mode",         mode);
        intent.putExtra("playerSymbol", symbol);
        intent.putExtra("difficulty",   difficulty);
        intent.putExtra("gridSize",     size);
        intent.putExtra("numGames",     numGames);
        intent.putExtra("timerSeconds", timerSecs);
        intent.putExtra("p1name",       p1Name);
        intent.putExtra("p2name",       p2Name);
        startActivity(intent);
    }
}
