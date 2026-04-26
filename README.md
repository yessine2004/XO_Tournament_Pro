# XO TOURNAMENT PRO - Jeu Android

## 📦 Contenu du projet

Un jeu de morpion (Tic Tac Toe) professionnel et complet pour Android avec :

### Fonctionnalités Principales
- **2 Modes de jeu** : 2 Joueurs (local) ou VS IA
- **3 Niveaux de difficulté IA** : Facile, Moyen, Expert (Minimax)
- **Grilles multiples** : 3×3, 4×4, 5×5
- **Tournois complets** : 1 à 11 parties par tournoi
- **Historique persistant** : Sauvegarde des 20 derniers tournois
- **Base de données SQLite** : Stockage des résultats

### Technologies
- Langage : Java
- Framework : Android SDK
- UI : Material Design
- Base de données : SQLite
- Algorithme IA : Minimax avec Alpha-Beta Pruning

## 🚀 Installation avec Android Studio

### Prérequis
- Android Studio 2022.1 ou plus récent
- JDK 11+
- SDK Android 21+ (API 21)

### Étapes d'installation

1. **Ouvrir Android Studio**
   - Cliquez sur "Open" → sélectionnez le dossier XOTournamentPro

2. **Laisser Gradle synchroniser**
   - Android Studio téléchargera automatiquement les dépendances
   - Attendez la fin de "Gradle sync"

3. **Connecter un appareil ou émulateur**
   - Appareil physique : Activez le débogage USB
   - Émulateur : Lancez l'AVD Manager

4. **Compiler et lancer**
   - Cliquez sur le bouton "Run" (triangle vert)
   - Sélectionnez votre appareil/émulateur
   - L'app se lancera automatiquement

## 📁 Structure du projet

```
XOTournamentPro/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/xotournament/
│   │       │   ├── MainActivity.java          (Écran d'accueil)
│   │       │   ├── GameActivity.java          (Écran de jeu)
│   │       │   ├── HistoryActivity.java       (Historique)
│   │       │   ├── RulesActivity.java         (Règles)
│   │       │   ├── GameDatabase.java          (Base de données)
│   │       │   └── GameRecord.java            (Modèle de données)
│   │       ├── AndroidManifest.xml
│   │       └── res/
│   │           ├── layout/                    (Interfaces)
│   │           ├── values/                    (Couleurs, strings)
│   │           └── drawable/                  (Ressources graphiques)
│   ├── build.gradle
│   └── src/main/
├── build.gradle
├── settings.gradle
└── README.md

```

## 🎮 Mode de jeu

### Règles
1. **Objectif** : Aligner N symboles (3, 4, ou 5 selon la grille)
2. **Alternance** : Les joueurs placent leurs symboles tour à tour
3. **Victoire** : Alignement sur une ligne, colonne, ou diagonale
4. **Match nul** : Si la grille est pleine sans gagnant
5. **Tournoi** : Le joueur avec le plus de victoires remporte le tournoi

### IA - Algorithme Minimax
- **Facile** : Mouvements aléatoires
- **Moyen** : Minimax simple (profondeur 2)
- **Expert** : Minimax complet avec Alpha-Beta Pruning

## 🔧 Personnalisation

### Changer les couleurs
Modifiez `app/src/main/res/values/colors.xml`

```xml
<color name="x_color">#00dcff</color>  <!-- Couleur de X -->
<color name="o_color">#ff3e9d</color>  <!-- Couleur de O -->
```

### Ajouter des niveaux
1. Modifiez les ressources (strings, drawable)
2. Ajoutez les logiques dans GameActivity.java

## 📊 Architecture

### Flux de l'application

```
MainActivity (Accueil)
    ├── GameActivity (Jeu)
    │   ├── Jouer une partie
    │   ├── IA calcule les mouvements
    │   └── Sauvegarder dans GameDatabase
    │
    ├── HistoryActivity (Historique)
    │   └── Afficher les 20 derniers tournois
    │
    └── RulesActivity (Règles)
        └── Afficher les instructions
```

### Base de données
La table `games` stocke :
- Date du tournoi
- Gagnant (X, O, ou Nul)
- Scores finaux (X, O, Nuls)
- Mode de jeu
- Taille de la grille

## 📝 Améliorations possibles

- Jouer en ligne contre d'autres joueurs
- Thèmes personnalisés
- Animations avancées
- Leaderboard global
- Intégration avec Google Play Games
- Sons et musique
- Mode tactile amélioré

## ⚙️ Dépannage

### Erreur "Gradle sync failed"
→ Assurez-vous que vous avez une connexion Internet et un JDK 11+

### L'app ne se lance pas
→ Vérifiez que vous avez un emulateur/appareil Android correctement configuré

### Erreur de base de données
→ Désinstallez l'app et réinstallez-la

## 📄 Licence

Ce projet est fourni à titre d'exemple éducatif.

## 👨‍💻 Auteur

Développé avec Java et Android Studio

---

**Bon jeu ! 🎮⚔️**
