package events;

import com.fasterxml.jackson.databind.JsonNode;

import akka.actor.ActorRef;
import structures.GameState;
import gameData.TurnState;
import gameData.TurnController;
import gameData.GameManager;

/**
 * Indicates that the user has clicked an object on the game canvas, in this case
 * the end-turn button.
 * 
 * { 
 *   messageType = “endTurnClicked”
 * }
 * 
 * @author Dr. Richard McCreadie
 *
 */
public class EndTurnClicked implements EventProcessor{

	@Override
	public void processEvent(ActorRef out, GameState gameState, JsonNode message) {
        //If the game is over, all click events will be disabled
		if(TurnController.INSTANCE.gameOver || TurnState.INSTANCE.currentPlayer == TurnState.INSTANCE.AIPlayer) {
			return;
		}

		GameManager.handleEndTurn(out, gameState);

	}

}
