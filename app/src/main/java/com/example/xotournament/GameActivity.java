package com.example.xotournament;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Date;

public class GameActivity extends AppCompatActivity {

    // ─── Paramètres du tournoi ─────────────────────────────────────────────
    private String mode       = "2P";
    private String playerSymbol = "X";
    private String difficulty = "hard";
    private int gridSize  = 3;
    private int numGames  = 5;
    private int timerSeconds = 0;
    private String p1Name = "Joueur X";
    private String p2Name = "Joueur O";

    // ─── État du jeu ───────────────────────────────────────────────────────
    private int currentGame = 1;
    private int scoreX = 0, scoreO = 0, scoreNull = 0;
    private char[] board;
    private char currentPlayer = 'X';
    private boolean gameOver   = false;

    // ─── Undo ──────────────────────────────────────────────────────────────
    private char[] savedBoard  = null;
    private char   savedPlayer = 'X';
    private boolean canUndo    = false;

    // ─── Ligne gagnante ────────────────────────────────────────────────────
    private int[] winningCells = null;

    // ─── Timer ─────────────────────────────────────────────────────────────
    private CountDownTimer turnTimer = null;

    // ─── UI ────────────────────────────────────────────────────────────────
    private GridLayout boardGrid;
    private TextView partieLabel, modeLabel, scoreXTV, scoreOTV, scoreNullTV;
    private TextView turnTV, timerTV, player1Label, player2Label;
    private Button   undoBtn;
    private ArrayList<Button> boardButtons = new ArrayList<>();
    private GameDatabase db;

    // Couleurs ARGB
    private static final int COLOR_X         = 0xFF00dcff;
    private static final int COLOR_O         = 0xFFff3e9d;
    private static final int COLOR_EMPTY     = 0xFF1a1f2e;
    private static final int COLOR_WIN_BG    = 0xFF1a4a1a;
    private static final int COLOR_WIN_TEXT  = 0xFF00ff88;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // ── Récupérer les paramètres de l'Intent ──────────────────────────
        if (getIntent().hasExtra("mode"))         mode         = getIntent().getStringExtra("mode");
        if (getIntent().hasExtra("playerSymbol")) playerSymbol = getIntent().getStringExtra("playerSymbol");
        if (getIntent().hasExtra("difficulty"))   difficulty   = getIntent().getStringExtra("difficulty");
        gridSize     = getIntent().getIntExtra("gridSize",     3);
        numGames     = getIntent().getIntExtra("numGames",     5);
        timerSeconds = getIntent().getIntExtra("timerSeconds", 0);
        // Sécuriser les valeurs
        if (gridSize < 3 || gridSize > 5) gridSize = 3;
        if (numGames < 1 || numGames > 11) numGames = 5;
        if (timerSeconds < 0 || timerSeconds > 60) timerSeconds = 0;

        String p1 = getIntent().getStringExtra("p1name");
        String p2 = getIntent().getStringExtra("p2name");
        if (p1 != null && !p1.isEmpty()) p1Name = p1;
        if (p2 != null && !p2.isEmpty()) p2Name = p2;
        if ("AI".equals(mode) && "IA".equals(p2Name)) p2Name = "IA";

        // Garantir valeurs non-null
        if (mode == null)         mode         = "2P";
        if (playerSymbol == null) playerSymbol = "X";
        if (difficulty == null)   difficulty   = "hard";

        db = new GameDatabase(this);

        // ── Références UI (null-safe) ─────────────────────────────────────
        boardGrid    = findViewById(R.id.boardGrid);
        partieLabel  = findViewById(R.id.partieLabel);
        modeLabel    = findViewById(R.id.modeLabel);
        scoreXTV     = findViewById(R.id.scoreX);
        scoreOTV     = findViewById(R.id.scoreO);
        scoreNullTV  = findViewById(R.id.scoreNull);
        turnTV       = findViewById(R.id.turnIndicator);
        timerTV      = findViewById(R.id.timerTV);
        player1Label = findViewById(R.id.player1Label);
        player2Label = findViewById(R.id.player2Label);
        undoBtn      = findViewById(R.id.undoBtn);
        Button quitBtn = findViewById(R.id.quitBtn);

        // ── Initialiser les labels ─────────────────────────────────────────
        if (player1Label != null) player1Label.setText(p1Name.toUpperCase());
        if (player2Label != null) player2Label.setText(p2Name.toUpperCase());

        if (modeLabel != null) {
            String modeStr = "AI".equals(mode)
                ? "VS IA (" + difficulty + ")"
                : "2 Joueurs";
            modeLabel.setText(modeStr + " • " + gridSize + "×" + gridSize);
        }

        if (undoBtn != null)  undoBtn.setOnClickListener(v -> undoMove());
        if (quitBtn != null)  quitBtn.setOnClickListener(v -> confirmQuit());

        // ── Démarrer le jeu ───────────────────────────────────────────────
        setupBoard();
    }

    // ======================================================================
    //  SETUP BOARD
    // ======================================================================
    private void setupBoard() {
        if (boardGrid == null) return;

        boardGrid.setColumnCount(gridSize);
        boardGrid.setRowCount(gridSize);   // FIX: nécessaire pour 4×4 et 5×5
        boardGrid.removeAllViews();
        board = new char[gridSize * gridSize];
        boardButtons.clear();
        winningCells = null;
        savedBoard   = null;
        canUndo      = false;
        updateUndoBtn();

        int textSize = gridSize == 3 ? 28 : gridSize == 4 ? 20 : 15;

        for (int i = 0; i < gridSize * gridSize; i++) {
            Button btn = new Button(this);
            btn.setText("");
            btn.setTextSize(textSize);
            btn.setTypeface(null, android.graphics.Typeface.BOLD);
            btn.setBackgroundColor(COLOR_EMPTY);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width      = 0;
            params.height     = 0;
            params.rowSpec    = GridLayout.spec(i / gridSize, 1f);
            params.columnSpec = GridLayout.spec(i % gridSize, 1f);
            params.setMargins(3, 3, 3, 3);

            final int index = i;
            btn.setOnClickListener(v -> makeMove(index));
            boardGrid.addView(btn, params);
            boardButtons.add(btn);
        }

        currentPlayer = 'X';
        gameOver      = false;
        renderBoard();
        updateUI();
        startTurnTimer();

        // Si l'IA joue en premier (joueur a choisi O)
        if ("AI".equals(mode) && playerSymbol.charAt(0) == 'O') {
            disableBoard();
            new Handler(Looper.getMainLooper()).postDelayed(this::aiMove, 700);
        }
    }

    // ======================================================================
    //  RENDER
    // ======================================================================
    private void renderBoard() {
        for (int i = 0; i < boardButtons.size(); i++) {
            Button btn = boardButtons.get(i);
            boolean isWin = winningCells != null && contains(winningCells, i);

            if (board[i] == 'X') {
                btn.setText("X");
                btn.setTextColor(isWin ? COLOR_WIN_TEXT : COLOR_X);
                btn.setBackgroundColor(isWin ? COLOR_WIN_BG : COLOR_EMPTY);
                btn.setEnabled(false);
            } else if (board[i] == 'O') {
                btn.setText("O");
                btn.setTextColor(isWin ? COLOR_WIN_TEXT : COLOR_O);
                btn.setBackgroundColor(isWin ? COLOR_WIN_BG : COLOR_EMPTY);
                btn.setEnabled(false);
            } else {
                btn.setText("");
                btn.setTextColor(0xFFc0d0ff);
                btn.setBackgroundColor(COLOR_EMPTY);
                btn.setEnabled(!gameOver);
            }
        }
    }

    private void disableBoard() {
        for (Button btn : boardButtons) btn.setEnabled(false);
    }

    private boolean contains(int[] arr, int val) {
        for (int v : arr) if (v == val) return true;
        return false;
    }

    // ======================================================================
    //  MAKE MOVE
    // ======================================================================
    private void makeMove(int index) {
        if (board == null || index < 0 || index >= board.length) return;
        if (board[index] != 0 || gameOver) return;

        // Sauvegarder l'état avant le coup humain (pour undo)
        if (!"AI".equals(mode) || currentPlayer == playerSymbol.charAt(0)) {
            savedBoard  = board.clone();
            savedPlayer = currentPlayer;
            canUndo     = true;
        }

        cancelTimer();
        board[index] = currentPlayer;
        winningCells = null;

        char winner = checkWinnerAndHighlight();
        renderBoard();

        if (winner != 0) {
            gameOver = true;
            renderBoard();
            vibrate(150);
            new Handler(Looper.getMainLooper()).postDelayed(() -> endGame(winner), 700);
            return;
        }

        if (isBoardFull()) {
            gameOver = true;
            vibrate(250);
            new Handler(Looper.getMainLooper()).postDelayed(() -> endGame((char) 0), 500);
            return;
        }

        currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
        updateUI();
        updateUndoBtn();

        // Tour IA
        if ("AI".equals(mode) && currentPlayer != playerSymbol.charAt(0) && !gameOver) {
            canUndo = false;
            updateUndoBtn();
            disableBoard();
            new Handler(Looper.getMainLooper()).postDelayed(this::aiMove, 600);
        } else {
            startTurnTimer();
        }
    }

    // ======================================================================
    //  AI
    // ======================================================================
    private void aiMove() {
        if (gameOver || board == null) return;

        char aiSym = playerSymbol.charAt(0) == 'X' ? 'O' : 'X';
        int move;

        switch (difficulty) {
            case "easy":   move = getRandomMove();          break;
            case "medium": move = findBestMove(aiSym, 3);  break;
            default:       move = findBestMove(aiSym, 9);  break;
        }

        if (move >= 0) makeMove(move);

        canUndo = true;
        updateUndoBtn();
    }

    private int getRandomMove() {
        ArrayList<Integer> free = new ArrayList<>();
        for (int i = 0; i < board.length; i++) if (board[i] == 0) free.add(i);
        return free.isEmpty() ? -1 : free.get((int)(Math.random() * free.size()));
    }

    private int findBestMove(char aiSym, int depth) {
        int best = Integer.MIN_VALUE, bestMove = -1;
        for (int i = 0; i < board.length; i++) {
            if (board[i] == 0) {
                board[i] = aiSym;
                int score = minimax(depth - 1, false, aiSym, Integer.MIN_VALUE, Integer.MAX_VALUE);
                board[i] = 0;
                if (score > best) { best = score; bestMove = i; }
            }
        }
        return bestMove;
    }

    private int minimax(int depth, boolean isMax, char aiSym, int alpha, int beta) {
        char opp    = aiSym == 'X' ? 'O' : 'X';
        char winner = checkWinnerSimple();
        if (winner == aiSym)             return 10 - (9 - depth);
        if (winner == opp)               return (9 - depth) - 10;
        if (isBoardFull() || depth == 0) return 0;

        if (isMax) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < board.length; i++) {
                if (board[i] == 0) {
                    board[i] = aiSym;
                    int s = minimax(depth - 1, false, aiSym, alpha, beta);
                    board[i] = 0;
                    best  = Math.max(best, s);
                    alpha = Math.max(alpha, best);
                    if (beta <= alpha) break;
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < board.length; i++) {
                if (board[i] == 0) {
                    board[i] = opp;
                    int s = minimax(depth - 1, true, aiSym, alpha, beta);
                    board[i] = 0;
                    best = Math.min(best, s);
                    beta = Math.min(beta, best);
                    if (beta <= alpha) break;
                }
            }
            return best;
        }
    }

    // ======================================================================
    //  WINNER CHECK
    // ======================================================================
    private char checkWinnerAndHighlight() {
        int n      = gridSize;
        int needed = (n == 5) ? 4 : n;

        // Lignes
        for (int r = 0; r < n; r++) {
            for (int c = 0; c <= n - needed; c++) {
                char f = board[r * n + c];
                if (f == 0) continue;
                boolean ok = true;
                for (int k = 1; k < needed; k++)
                    if (board[r * n + c + k] != f) { ok = false; break; }
                if (ok) { setWin(r, c, 0, 1, needed, n); return f; }
            }
        }
        // Colonnes
        for (int c = 0; c < n; c++) {
            for (int r = 0; r <= n - needed; r++) {
                char f = board[r * n + c];
                if (f == 0) continue;
                boolean ok = true;
                for (int k = 1; k < needed; k++)
                    if (board[(r + k) * n + c] != f) { ok = false; break; }
                if (ok) { setWin(r, c, 1, 0, needed, n); return f; }
            }
        }
        // Diagonale principale
        for (int r = 0; r <= n - needed; r++) {
            for (int c = 0; c <= n - needed; c++) {
                char f = board[r * n + c];
                if (f == 0) continue;
                boolean ok = true;
                for (int k = 1; k < needed; k++)
                    if (board[(r + k) * n + (c + k)] != f) { ok = false; break; }
                if (ok) { setWin(r, c, 1, 1, needed, n); return f; }
            }
        }
        // Diagonale anti
        for (int r = 0; r <= n - needed; r++) {
            for (int c = needed - 1; c < n; c++) {
                char f = board[r * n + c];
                if (f == 0) continue;
                boolean ok = true;
                for (int k = 1; k < needed; k++)
                    if (board[(r + k) * n + (c - k)] != f) { ok = false; break; }
                if (ok) { setWin(r, c, 1, -1, needed, n); return f; }
            }
        }
        return 0;
    }

    private void setWin(int r, int c, int dr, int dc, int needed, int n) {
        winningCells = new int[needed];
        for (int k = 0; k < needed; k++)
            winningCells[k] = (r + k * dr) * n + (c + k * dc);
    }

    private char checkWinnerSimple() {
        int n = gridSize, needed = (n == 5) ? 4 : n;
        for (int r = 0; r < n; r++)
            for (int c = 0; c <= n - needed; c++) {
                char f = board[r * n + c]; if (f == 0) continue;
                boolean ok = true;
                for (int k = 1; k < needed; k++) if (board[r * n + c + k] != f) { ok = false; break; }
                if (ok) return f;
            }
        for (int c = 0; c < n; c++)
            for (int r = 0; r <= n - needed; r++) {
                char f = board[r * n + c]; if (f == 0) continue;
                boolean ok = true;
                for (int k = 1; k < needed; k++) if (board[(r + k) * n + c] != f) { ok = false; break; }
                if (ok) return f;
            }
        for (int r = 0; r <= n - needed; r++)
            for (int c = 0; c <= n - needed; c++) {
                char f = board[r * n + c]; if (f == 0) continue;
                boolean ok = true;
                for (int k = 1; k < needed; k++) if (board[(r + k) * n + (c + k)] != f) { ok = false; break; }
                if (ok) return f;
            }
        for (int r = 0; r <= n - needed; r++)
            for (int c = needed - 1; c < n; c++) {
                char f = board[r * n + c]; if (f == 0) continue;
                boolean ok = true;
                for (int k = 1; k < needed; k++) if (board[(r + k) * n + (c - k)] != f) { ok = false; break; }
                if (ok) return f;
            }
        return 0;
    }

    private boolean isBoardFull() {
        if (board == null) return true;
        for (char c : board) if (c == 0) return false;
        return true;
    }

    // ======================================================================
    //  UNDO
    // ======================================================================
    private void undoMove() {
        if (!canUndo || savedBoard == null) return;
        cancelTimer();
        board         = savedBoard.clone();
        currentPlayer = savedPlayer;
        winningCells  = null;
        gameOver      = false;
        canUndo       = false;
        savedBoard    = null;
        updateUndoBtn();
        renderBoard();
        updateUI();
        startTurnTimer();
    }

    private void updateUndoBtn() {
        if (undoBtn == null) return;
        boolean enabled = canUndo && savedBoard != null && !gameOver;
        undoBtn.setEnabled(enabled);
        undoBtn.setAlpha(enabled ? 1.0f : 0.35f);
    }

    // ======================================================================
    //  TIMER
    // ======================================================================
    private void startTurnTimer() {
        cancelTimer();
        if (timerTV == null || timerSeconds <= 0) return;
        if ("AI".equals(mode) && currentPlayer != playerSymbol.charAt(0)) return;

        timerTV.setVisibility(View.VISIBLE);
        timerTV.setText(String.valueOf(timerSeconds));
        timerTV.setTextColor(0xFF00dcff);

        turnTimer = new CountDownTimer(timerSeconds * 1000L, 1000) {
            @Override
            public void onTick(long ms) {
                int s = (int)(ms / 1000) + 1;
                if (timerTV != null) {
                    timerTV.setText(String.valueOf(s));
                    timerTV.setTextColor(s <= 3 ? 0xFFff3e9d : s <= 6 ? 0xFFf5a623 : 0xFF00dcff);
                }
            }
            @Override
            public void onFinish() {
                if (timerTV != null) timerTV.setText("0");
                int move = getRandomMove();
                if (move >= 0) makeMove(move);
            }
        }.start();
    }

    private void cancelTimer() {
        if (turnTimer != null) { turnTimer.cancel(); turnTimer = null; }
        if (timerTV != null)   timerTV.setVisibility(View.GONE);
    }

    // ======================================================================
    //  END GAME / FINAL
    // ======================================================================
    private void endGame(char winner) {
        gameOver = true;
        canUndo  = false;
        updateUndoBtn();

        String winnerName;
        if (winner == 'X')      { scoreX++;    winnerName = p1Name; }
        else if (winner == 'O') { scoreO++;    winnerName = p2Name; }
        else                    { scoreNull++; winnerName = null;   }

        updateUI();

        String title   = (winner != 0) ? "🏆 Victoire !" : "🤝 Match nul";
        String message = (winner != 0)
            ? winnerName + " (" + winner + ") remporte cette partie !"
            : "Personne ne gagne cette partie.";
        String btnText = (currentGame >= numGames) ? "Résultats finaux" : "Partie suivante →";

        new AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(btnText, (d, w) -> {
                if (currentGame >= numGames) showFinalResult();
                else nextGame();
            })
            .setCancelable(false)
            .show();
    }

    private void nextGame() {
        currentGame++;
        setupBoard();
    }

    private void showFinalResult() {
        String champion, championName;
        if (scoreX > scoreO)      { champion = "X"; championName = p1Name; }
        else if (scoreO > scoreX) { champion = "O"; championName = p2Name; }
        else                      { champion = "Aucun"; championName = "Égalité !"; }

        GameRecord record = new GameRecord(
            new Date(), champion, scoreX, scoreO, scoreNull, mode, gridSize, p1Name, p2Name);
        db.addRecord(record);

        vibrate(300);

        String msg = "🥇 Champion : " + championName + "\n\n"
            + p1Name + " (X) : " + scoreX + "\n"
            + p2Name + " (O) : " + scoreO + "\n"
            + "Nuls : " + scoreNull;

        new AlertDialog.Builder(this)
            .setTitle("🏁 Tournoi terminé !")
            .setMessage(msg)
            .setPositiveButton("🔄 Nouveau tournoi", (d, w) -> {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            })
            .setNegativeButton("📋 Historique", (d, w) -> {
                startActivity(new Intent(this, HistoryActivity.class));
                finish();
            })
            .setCancelable(false)
            .show();
    }

    // ======================================================================
    //  UPDATE UI
    // ======================================================================
    private void updateUI() {
        if (partieLabel != null)
            partieLabel.setText("Partie " + currentGame + " / " + numGames);
        if (scoreXTV != null)   scoreXTV.setText(String.valueOf(scoreX));
        if (scoreOTV != null)   scoreOTV.setText(String.valueOf(scoreO));
        if (scoreNullTV != null) scoreNullTV.setText(String.valueOf(scoreNull));

        if (turnTV != null) {
            String name = (currentPlayer == 'X') ? p1Name : p2Name;
            turnTV.setText("Tour : " + name + "  (" + currentPlayer + ")");
            turnTV.setTextColor((currentPlayer == 'X') ? COLOR_X : COLOR_O);
        }
    }

    // ======================================================================
    //  VIBRATION
    // ======================================================================
    private void vibrate(int ms) {
        try {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) return;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                v.vibrate(ms);
            }
        } catch (Exception ignored) {}
    }

    // ======================================================================
    //  QUIT
    // ======================================================================
    private void confirmQuit() {
        cancelTimer();
        new AlertDialog.Builder(this)
            .setTitle("Quitter le tournoi ?")
            .setMessage("Votre progression sera perdue.")
            .setPositiveButton("Oui", (d, w) -> {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            })
            .setNegativeButton("Continuer", null)
            .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        cancelTimer();
    }
}
