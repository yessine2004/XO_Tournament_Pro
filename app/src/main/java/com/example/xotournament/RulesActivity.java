package com.example.xotournament;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RulesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rules);

        TextView rulesText = findViewById(R.id.rulesText);
        Button backBtn = findViewById(R.id.backBtn);

        String rules =
            "⚔️  PRINCIPE DU JEU\n\n" +
            "🎯  Placez votre symbole sur la grille en alternant avec votre adversaire.\n\n" +
            "🏆  Alignez N symboles identiques (ligne, colonne, diagonale) pour gagner la partie.\n\n" +
            "🤝  Si toutes les cases sont remplies sans gagnant, c'est un match nul.\n\n" +
            "🏅  Le tournoi se compose de 1 à 11 parties (impair). Le joueur avec le plus de victoires gagne.\n\n" +

            "──────────────────────────────\n\n" +

            "🎮  MODES DE JEU\n\n" +
            "   • 👥  2 Joueurs : Jouer localement avec un ami\n" +
            "   • 🤖  VS IA : Affrontez une intelligence artificielle\n\n" +

            "🧠  DIFFICULTÉ IA\n\n" +
            "   • 😊  Facile   : Coups entièrement aléatoires\n" +
            "   • 🧠  Moyen   : Minimax avec profondeur limitée\n" +
            "   • 💀  Expert   : Minimax + élagage alpha-bêta — très difficile à battre !\n\n" +

            "📐  TAILLES DE GRILLE\n\n" +
            "   • 3×3 : Alignez 3 symboles\n" +
            "   • 4×4 : Alignez 4 symboles\n" +
            "   • 5×5 : Alignez 4 symboles\n\n" +

            "──────────────────────────────\n\n" +

            "✨  FONCTIONNALITÉS SPÉCIALES\n\n" +
            "   ⏱  Timer par tour : Choisissez un temps limite (10s, 15s, 20s, 30s)\n" +
            "        → Si le temps s'écoule, un coup aléatoire est joué automatiquement.\n\n" +
            "   ↩  Annuler un coup (UNDO) : Annulez votre dernier coup une fois par partie.\n" +
            "        → Non disponible pendant le tour de l'IA.\n\n" +
            "   🟢  Surlignage de la ligne gagnante : Les cellules gagnantes s'illuminent en vert.\n\n" +
            "   📳  Vibration : Retour haptique sur victoire et défaite.\n\n" +

            "──────────────────────────────\n\n" +

            "📊  SAUVEGARDE & STATISTIQUES\n\n" +
            "   Tous les tournois sont sauvegardés automatiquement en base de données locale.\n" +
            "   Consultez l'historique complet ou les statistiques globales depuis le menu principal.";

        rulesText.setText(rules);
        backBtn.setOnClickListener(v -> finish());
    }
}
