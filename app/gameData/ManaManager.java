package gameData;
import akka.actor.ActorRef;
import commands.BasicCommands;
import structures.basic.Player;

public enum ManaManager {
    INSTANCE;

    public void setMana(ActorRef out, Player player, int turnCount, boolean isPlayer1){
        int newMana = Math.min(turnCount + 1, 10);  //up to 10
        player.setMana(newMana);

        if (isPlayer1) {
            BasicCommands.setPlayer1Mana(out, player);
        } else {
            BasicCommands.setPlayer2Mana(out, player);
        }
    }
    public void clearMana(ActorRef out, Player player, boolean isPlayer1){
        player.setMana(0);

        // Update the UI 
        if (isPlayer1) {
            BasicCommands.setPlayer1Mana(out, player);
        } else {
            BasicCommands.setPlayer2Mana(out, player);
        }  
    }
}
