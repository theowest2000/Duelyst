package gameData;

import structures.GameState;
import structures.basic.Player;

public enum TurnState {
    INSTANCE;
    public Player currentPlayer;
    public int turn;
    public int roundCounter;
    public Player gamePlayer;
    public Player AIPlayer;

    public void initialize(GameState gameState) {
        this.gamePlayer = gameState.getPlayer1(); // Link to the same object
        this.AIPlayer = gameState.getPlayer2();   // Link to the same object
        this.currentPlayer = this.gamePlayer;
        this.turn = 1;
        this.roundCounter = 1;
    }
}