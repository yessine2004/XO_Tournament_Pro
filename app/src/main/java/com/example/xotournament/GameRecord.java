package com.example.xotournament;

import java.util.Date;

public class GameRecord {
    public Date date;
    public String winner;
    public int scoreX;
    public int scoreO;
    public int scoreNull;
    public String mode;
    public int gridSize;
    public String p1Name;
    public String p2Name;

    public GameRecord(Date date, String winner, int scoreX, int scoreO,
                      int scoreNull, String mode, int gridSize,
                      String p1Name, String p2Name) {
        this.date = date;
        this.winner = winner;
        this.scoreX = scoreX;
        this.scoreO = scoreO;
        this.scoreNull = scoreNull;
        this.mode = mode;
        this.gridSize = gridSize;
        this.p1Name = p1Name != null ? p1Name : "Joueur X";
        this.p2Name = p2Name != null ? p2Name : "Joueur O";
    }
}
