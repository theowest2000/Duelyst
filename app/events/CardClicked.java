package events;

import com.fasterxml.jackson.databind.JsonNode;

import akka.actor.ActorRef;
import gameData.TurnController;
import structures.GameState;
import gameData.TurnState;
import gameData.GameManager;

/**
 * Indicates that the user has clicked an object on the game canvas, in this case a card.
 * The event returns the position in the player's hand the card resides within.
 * 
 * { 
 *   messageType = “cardClicked”
 *   position = <hand index position [1-6]>
 * }
 * 
 * @author Dr. Richard McCreadie
 *
 */
public class CardClicked implements EventProcessor{

	@Override
	public void processEvent(ActorRef out, GameState gameState, JsonNode message) {
		//If the game is over, all click events will be disabled
		if (TurnController.INSTANCE.gameOver || TurnState.INSTANCE.currentPlayer == TurnState.INSTANCE.AIPlayer) {
			return;
		}

		int handPosition = message.get("position").asInt();
		GameManager.handleCardClicked(out, gameState, handPosition);

	}
}
