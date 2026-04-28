package events;


import com.fasterxml.jackson.databind.JsonNode;
import akka.actor.ActorRef;
import gameData.TurnController;
import structures.GameState;
import gameData.TurnState;
import gameData.GameManager;

/**
 * Indicates that the user has clicked an object on the game canvas, in this case a tile.
 * The event returns the x (horizontal) and y (vertical) indices of the tile that was
 * clicked. Tile indices start at 1.
 * { 
 *   messageType = “tileClicked”
 *   tilex = <x index of the tile>
 *   tiley = <y index of the tile>
 * }
 * 
 * @author Dr. Richard McCreadie
 *
 */
public class TileClicked implements EventProcessor {

    @Override
    public void processEvent(ActorRef out, GameState gameState, JsonNode message) {

        //If the game is over, all click events will be disabled
        if (TurnController.INSTANCE.gameOver || TurnState.INSTANCE.currentPlayer == TurnState.INSTANCE.AIPlayer) {
            return;
        }

        // If a unit is currently moving, ignore all other clicks!
        //if (gameState.getIsWaitingForMove()) {
        //    return; 
        //}

        int tilex = message.get("tilex").asInt();
        int tiley = message.get("tiley").asInt();

        GameManager.handleTileClicked(out, gameState, tilex, tiley);
    }
}