package gameData;

import akka.actor.ActorRef;
import commands.BasicCommands;
import structures.GameState;
import structures.basic.Card;
import structures.basic.Player;
import structures.basic.Unit;

import java.util.List;

public enum TurnController {
    INSTANCE;
    public boolean gameOver = false;

    /**
     * Ends the current player's turn:
     * 1. Clears their mana
     * 2. Draws a card if hand isn't full
     * 3. Advances to the next turn
     */
    
    public void endTurn(ActorRef out, GameState gameState) {
        clearJustSummonedStatus(TurnState.INSTANCE.currentPlayer, gameState);
        clearCurrentPlayerMana(out, gameState);
        drawCardForCurrentPlayer(out);
        startNextTurn(out);
    }

    private void clearJustSummonedStatus(Player player, GameState gameState) {
        // Use the getters from GameState file to find the right units
        List<Unit> units = (player == gameState.getPlayer1()) ? 
                            gameState.getPlayer1Units() : 
                            gameState.getPlayer2Units();

        for (Unit u : units) {
            u.setJustSummoned(false);
        }
    }

    private void startNextTurn(ActorRef out) {
        if (TurnState.INSTANCE.turn == 1) {
            TurnState.INSTANCE.turn = 2;
            TurnState.INSTANCE.currentPlayer = TurnState.INSTANCE.AIPlayer;
        } else {
            TurnState.INSTANCE.turn = 1;
            TurnState.INSTANCE.currentPlayer = TurnState.INSTANCE.gamePlayer;
            TurnState.INSTANCE.roundCounter++;
        }

        boolean isPlayer1 = (TurnState.INSTANCE.turn == 1);
        ManaManager.INSTANCE.setMana(out, TurnState.INSTANCE.currentPlayer, TurnState.INSTANCE.roundCounter, isPlayer1);
        renderMana(out);
    }

    private void clearCurrentPlayerMana(ActorRef out, GameState gameState) {
        boolean isPlayer1 = (TurnState.INSTANCE.currentPlayer == TurnState.INSTANCE.gamePlayer);
        ManaManager.INSTANCE.clearMana(out, TurnState.INSTANCE.currentPlayer, isPlayer1);
        renderMana(out);
    }

    private void drawCardForCurrentPlayer(ActorRef out) {
        if (TurnState.INSTANCE.currentPlayer.getHand().size() >= 6) return;

        List<Card> deck = TurnState.INSTANCE.currentPlayer.getDeck();
        if (deck.isEmpty()) return;

        Card drawn = deck.remove(deck.size() - 1);
        TurnState.INSTANCE.currentPlayer.getHand().addCard(drawn);

        // only render the drawn card for player 1 (AI hand is hidden)
        if (TurnState.INSTANCE.turn == 1) {
            int newHandPos = TurnState.INSTANCE.currentPlayer.getHand().size() - 1;
            BasicCommands.drawCard(out, drawn, newHandPos, 0);
        }
    }

    private void renderMana(ActorRef out) {
        if (TurnState.INSTANCE.turn == 1) {
            BasicCommands.setPlayer1Mana(out, TurnState.INSTANCE.gamePlayer);
        } else {
            BasicCommands.setPlayer2Mana(out, TurnState.INSTANCE.AIPlayer);
        }
    }

}
