package com.example.xotournament;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class StatsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        Button backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());

        loadStats();
    }

    private void loadStats() {
        GameDatabase db = new GameDatabase(this);

        int[] stats = db.getGlobalStats();
        int total  = stats[0];
        int xWins  = stats[1];
        int oWins  = stats[2];
        int draws  = stats[3];

        String favoriteMode = db.getFavoriteMode();
        String favoriteGrid = db.getFavoriteGridSize();

        // Afficher dans les TextViews
        ((TextView) findViewById(R.id.totalTV)).setText(String.valueOf(total));
        ((TextView) findViewById(R.id.xWinsTV)).setText(String.valueOf(xWins));
        ((TextView) findViewById(R.id.oWinsTV)).setText(String.valueOf(oWins));
        ((TextView) findViewById(R.id.drawsTV)).setText(String.valueOf(draws));

        // Pourcentages
        String xPct  = total > 0 ? Math.round(xWins  * 100.0 / total) + "%" : "—";
        String oPct  = total > 0 ? Math.round(oWins  * 100.0 / total) + "%" : "—";
        String dPct  = total > 0 ? Math.round(draws  * 100.0 / total) + "%" : "—";

        ((TextView) findViewById(R.id.xWinsPercentTV)).setText(xPct + " des tournois");
        ((TextView) findViewById(R.id.oWinsPercentTV)).setText(oPct + " des tournois");
        ((TextView) findViewById(R.id.drawsPercentTV)).setText(dPct + " des tournois");

        // Mode et grille préférés
        String modeStr = "2P".equals(favoriteMode) ? "👥 2 Joueurs"
                       : "AI".equals(favoriteMode)  ? "🤖 VS IA" : "—";
        ((TextView) findViewById(R.id.favModeTV)).setText(modeStr);
        ((TextView) findViewById(R.id.favGridTV)).setText(
            "—".equals(favoriteGrid) ? "—" : favoriteGrid);

        db.close();
    }
}
