package structures.basic;
import commands.BasicCommands;
import akka.actor.ActorRef;
import java.util.ArrayList;
import java.util.List;
import structures.GameState;
import utils.AdjacentTiles;
import gameData.GameManager;

// MovementLogic is a method that executes movement of Units.
// It contains a function moveUnitToTile() that takes classes Unit and Tile, and no return.
// 1. Check if the Unit has statuses "hasAttacked" and "hasMoved" == false.
// 2. (Animation) Run movement animation.
// 3. Original Tile status change to "None".
// 4. New Tile status change to "Occupied".
// 5. Set the Unit's status to "hasMoved".

public class MovementLogic {
    public void moveUnitToTileLogic(ActorRef out, Unit unit, Tile validTile, Board board) {
        if (!unit.getHasAttacked() && !unit.getHasMoved() && !unit.isStunned() && !unit.isJustSummoned()) {
            // get original Tile
            Position oldPos = unit.getPosition();
            // change old Tile hasOccupied status
            Tile oldTile = board.getTile(oldPos.getTilex(), oldPos.getTiley());
            oldTile.setOccupied(null);
            // change new Tile hasOccupied status
            validTile.setOccupied(unit);
            // set moved status
            unit.setHasMoved(true);
            // update the new Tile info to the Unit
            unit.setPosition(validTile.getPosition());
            BasicCommands.moveUnitToTile(out, unit, validTile);
            GameManager.sleep(100);
        }
    }
    // method for locating a valid adjacent tile to move to, for move-and-attack
    public Tile adjacentTileOfTarget(Unit enemyUnit, Board board, Unit myUnit, GameState gameState) {
        List<Tile> adjacentTiles = AdjacentTiles.getUnoccupiedAdjacentTiles(board.getTile(
                enemyUnit.getPosition().getTilex(),
                enemyUnit.getPosition().getTiley()
        ), board);

        for (Tile t : adjacentTiles) {
            if (myUnit.getAbility() == AbilityLogic.FLYING) {
                return t;
            } else {
                // check if tile is in valid movement range
                ValidMoveTiles valid = new ValidMoveTiles();
                ArrayList<Tile> validTileList = valid.getValidTiles(board, myUnit, gameState);
                if (validTileList.contains(t)) {
                    return t;
                }
            }
        }
        // No valid tiles
        return null; 
    }

    // logic for move-and-attack
    public void moveAndAttack(ActorRef out, GameState gameState, Unit myunit, Unit enemyunit, Board board) {

        Tile newTile = adjacentTileOfTarget(enemyunit, board, myunit, gameState);
        // If newTile is found, move
        if (newTile != null) {
            gameState.setWaitingForAttack(true);
            gameState.setTargetEnemy(enemyunit);
            moveUnitToTileLogic(out, myunit, newTile, board);
            // Attack is triggered by UnitStopped event after movement animation completes
        } else {
            System.out.println("Unable to perform move-and-attack. No space next to enemy!");
        }
    }
}


