package com.example.xotournament;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView historyList;
    private GameDatabase db;
    private ArrayList<GameRecord> records;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        historyList = findViewById(R.id.historyList);
        Button clearBtn = findViewById(R.id.clearHistoryBtn);
        Button backBtn  = findViewById(R.id.backBtn);

        db = new GameDatabase(this);
        loadHistory();

        clearBtn.setOnClickListener(v -> confirmClear());
        backBtn.setOnClickListener(v -> finish());
    }

    private void loadHistory() {
        records = db.getAllRecords();

        if (records.isEmpty()) {
            // Afficher message vide
            ArrayList<GameRecord> empty = new ArrayList<>();
            historyList.setAdapter(new HistoryAdapter(this, empty));
            // Montrer un TextView vide
            TextView emptyTV = new TextView(this);
            emptyTV.setText("Aucun tournoi enregistré");
            emptyTV.setTextColor(0xFF6a7aaa);
            emptyTV.setTextSize(16);
            emptyTV.setGravity(android.view.Gravity.CENTER);
            emptyTV.setPadding(0, 80, 0, 0);
            historyList.setEmptyView(emptyTV);
        }

        historyList.setAdapter(new HistoryAdapter(this, records));
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
            .setTitle("Supprimer l'historique")
            .setMessage("Êtes-vous sûr de vouloir supprimer tout l'historique ?")
            .setPositiveButton("Oui", (d, w) -> {
                db.deleteAllRecords();
                loadHistory();
            })
            .setNegativeButton("Non", null)
            .show();
    }

    // ─── Adaptateur personnalisé ───────────────────────────────────────────────
    static class HistoryAdapter extends ArrayAdapter<GameRecord> {

        private final SimpleDateFormat sdf =
            new SimpleDateFormat("dd/MM/yy  HH:mm", Locale.FRANCE);

        HistoryAdapter(Context ctx, ArrayList<GameRecord> records) {
            super(ctx, 0, records);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_history, parent, false);
            }

            GameRecord r = getItem(position);
            if (r == null) return convertView;

            TextView header     = convertView.findViewById(R.id.itemHeader);
            TextView scoreX     = convertView.findViewById(R.id.itemScoreX);
            TextView scoreNull  = convertView.findViewById(R.id.itemScoreNull);
            TextView scoreO     = convertView.findViewById(R.id.itemScoreO);
            TextView champion   = convertView.findViewById(R.id.itemChampion);

            // Mode display
            String modeStr = "AI".equals(r.mode) ? "🤖 VS IA" : "👥 2 Joueurs";

            // Header: date + mode + grille
            header.setText(
                "📅 " + sdf.format(r.date) +
                "   •   " + modeStr +
                "   •   " + r.gridSize + "×" + r.gridSize
            );

            // Scores avec noms joueurs
            scoreX.setText(r.p1Name + "\n" + r.scoreX);
            scoreNull.setText("Nuls\n" + r.scoreNull);
            scoreO.setText(r.p2Name + "\n" + r.scoreO);

            // Champion
            String championName;
            if ("X".equals(r.winner))       championName = "🏆 " + r.p1Name + " remporte le tournoi !";
            else if ("O".equals(r.winner))  championName = "🏆 " + r.p2Name + " remporte le tournoi !";
            else                             championName = "🤝 Tournoi à égalité";

            champion.setText(championName);

            return convertView;
        }
    }
}
