package events;

import com.fasterxml.jackson.databind.JsonNode;

import akka.actor.ActorRef;
import structures.GameState;

/**
 * Indicates that a unit instance has started a move. 
 * The event reports the unique id of the unit.
 * 
 * { 
 *   messageType = “unitMoving”
 *   id = <unit id>
 * }
 * 
 * @author Dr. Richard McCreadie
 *
 */
public class UnitMoving implements EventProcessor{

	@Override
	public void processEvent(ActorRef out, GameState gameState, JsonNode message) {
		//Extract ID
		int unitid = message.get("id").asInt();
		//Set a flag in GameState
		gameState.setWaitingForMove(true);

		//code of testing and debug
		// System.out.println("DEBUG: Unit " + unitid + " is now moving. UI Locked.");
	}

}
