package events;

import com.fasterxml.jackson.databind.JsonNode;

import akka.actor.ActorRef;
import gameData.TurnController;
import structures.GameState;
import commands.BasicCommands;

/**
 * Indicates that the user has clicked an object on the game canvas, in this case
 * somewhere that is not on a card tile or the end-turn button.
 * 
 * { 
 *   messageType = “otherClicked”
 * }
 * 
 * @author Dr. Richard McCreadie
 *
 */
public class OtherClicked implements EventProcessor{

	@Override
	public void processEvent(ActorRef out, GameState gameState, JsonNode message) {
        //If the game is over, all click events will be disabled
        if(TurnController.INSTANCE.gameOver)
            return;

        if (gameState.isCardSelected()) {
			// if a card has been selected, deselect the card and reset all card logic.
			BasicCommands.deleteCard(out, gameState.getSelectedCardLogic().getHandPosition());

			gameState.getSelectedCardLogic().reset(out);
			gameState.setSelectedCardLogic(null);
			gameState.setCardSelected(false);
		}
		
	}

}


