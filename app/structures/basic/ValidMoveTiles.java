package structures.basic;
import java.util.ArrayList;
import java.util.List;
import structures.GameState;

// ValidMoveTiles is a method that takes classes Board, Unit and GameState as input,
// and returns a list of Tile objects that are valid for the Unit to move to.
// It is triggered after the player clicks a Unit on Board.
// 1. Check if the Unit has statuses "hasAttacked" and "hasMoved" == false.
// 2. Check if the Unit is blocked by a Provoke unit (cannot move if adjacent to enemy Provoke unit).
// 3. Check the coordinates of the Tile that the Unit is at.
// 4. Identify which Tiles are "Valid" to move to, without "Occupied".
// 5. Store the "Valid" Tile objects into a list.
// 6. Return the list. -> The list will be used for highlighting.

public class ValidMoveTiles {

    /**
     * Returns all tiles the unit can legally move to this turn.
     * Includes a Provoke check: if an adjacent enemy Provoke unit exists, movement is blocked (returns empty list).
     *
     * @param board     the game board
     * @param unit      the unit to move
     * @param gameState current game state (used to determine friendly/enemy affiliation)
     */
    public ArrayList<Tile> getValidTiles(Board board, Unit unit, GameState gameState) {
        if (!unit.isJustSummoned() && !unit.isStunned()) {

            if (unit.getHasAttacked() == false && unit.getHasMoved() == false) {

                // Provoke check
                List<Unit> enemies = gameState.getPlayer1Units().contains(unit)
                        ? gameState.getPlayer2Units() : gameState.getPlayer1Units();
                List<Tile> provoker = AbilityLogic.getAdjacentProvoker(unit, enemies, board);
                if (!provoker.isEmpty()) {
                    return new ArrayList<>();
                }

                // Create empty list
                ArrayList<Tile> validTileList = new ArrayList<>();
                // get original Tile
                Position nowPos = unit.getPosition();
                int nowX = nowPos.getTilex();
                int nowY = nowPos.getTiley();

                // check if Unit has ability Flying (all Tiles)
                if (unit.getAbility() == 8) { // 8 = Flying
                    for (int x = 0; x < 9; x++) {
                        for (int y = 0; y < 5; y++) {
                            Tile okTile = board.getTile(x, y);
                            // Check if Tile is Occupied
                            if (okTile.isOccupied() == false) {
                                validTileList.add(okTile);
                            }
                        }
                    }
                }
                // adjacent Tiles valid unless Occupied
                else {
                    // store all movementlogic in coordinates form
                    int[][] movement = {
                            {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1},
                            {2, 0}, {-2, 0}, {0, 2}, {0, -2},
                    };

                    for (int[] i : movement) {
                        int okX = nowX + i[0];
                        int okY = nowY + i[1];
                        // Check if out of grid
                        if (okX >= 0 && okX < 9) {
                            if (okY >= 0 && okY < 5) {
                                // Check if Tile is Occupied
                                Tile inGridTile = board.getTile(okX, okY);
                                if (inGridTile.isOccupied() == false) {
                                    validTileList.add(inGridTile);
                                }
                            }
                        }
                    }
                }
                // Return the list of valid tiles
                return validTileList;
            }
        }
        return new ArrayList<>();
    }
}
