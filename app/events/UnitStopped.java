package events;


import com.fasterxml.jackson.databind.JsonNode;

import akka.actor.ActorRef;
import structures.GameState;
import structures.basic.ManageCombat;
import utils.TileHighlighter;

/**
 * Indicates that a unit instance has stopped moving. 
 * The event reports the unique id of the unit.
 * 
 * { 
 *   messageType = “unitStopped”
 *   id = <unit id>
 * }
 * 
 * @author Dr. Richard McCreadie
 *
 */
public class UnitStopped implements EventProcessor{

	@Override
	public void processEvent(ActorRef out, GameState gameState, JsonNode message) {
		
		int unitid = message.get("id").asInt();

		// After move animation ends, execute the pending attack and clean up
		if (gameState.isWaitingForAttack() && gameState.getTargetEnemy() != null) {
			ManageCombat.executeAttack(out, gameState, gameState.getSelectedUnit(), gameState.getTargetEnemy());
			gameState.setWaitingForAttack(false);
			gameState.setTargetEnemy(null);
			gameState.selectUnit(null);
			TileHighlighter.clearAllHighlights(out, gameState.getBoard());
		}
	}

}
