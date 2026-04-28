package structures.basic;
import gameData.TurnState;
import java.util.ArrayList;
import java.util.List;
import structures.GameState;
import utils.AdjacentTiles;


/**
 * // ValidCardTiles is a class that should get a list of valid tiles on the game board upon which
 * // a specific card can be played. It should determine if the card being played is a summon or spell
 * // card via the Card.isCreature attribute. If the attribute is true then all tiles adjacent to the
 * // avatar should be returned. If the attribute is false then it should check for all tiles with the
 * // unitonTile attribute set to !null determine if the unit present is a valid target and return
 * // those tiles. (EDIT LATER TO DETERMINE IF TILE IS OCCUPIED BY ENEMY OR FRIENDLY UNIT.
*/

public class ValidCardTiles {

    public static List<Tile> getValidCardTiles(Card card, Unit unit, Board board, GameState gamestate) {

        List<Tile> validTiles = new ArrayList<>();
        if (unit == null || unit.getPosition() == null) {
            return validTiles;
        }

        Tile unitTile = unit.getTile(board);

        // Is creature card
        if (card.isCreature() || card.getCardname().equals("Wraithling Swarm")) {
            // Valid summon tiles = unoccupied tiles adjacent to ANY friendly unit (not just avatar)
            List<Unit> friendlyUnits = TurnState.INSTANCE.currentPlayer == gamestate.getPlayer1()
                    ? gamestate.getPlayer1Units()
                    : gamestate.getPlayer2Units();
            for (Unit friendly : friendlyUnits) {
                Tile friendlyTile = friendly.getTile(board);
                for (Tile t : AdjacentTiles.getUnoccupiedAdjacentTiles(friendlyTile, board)) {
                    if (!validTiles.contains(t)) {
                        validTiles.add(t);
                    }
                }
            }
        }
        // Spell card
        else {
            if (card.getCardname().equals("Horn of the Forsaken")) {
                if (unitTile != null) {
                    validTiles.add(unitTile);
                }
                return validTiles;
            }
            // loop through each tile in the game board and if the tile is occupied, add it to validTiles.
            for (int i = 0; i < board.getGameBoard().length; i++) {
                for (int j = 0; j < board.getGameBoard()[0].length; j++) {
                    Tile tile = board.getTile(i, j);

                    if (tile != null && tile.isOccupied()) {
                        Unit targetUnit = tile.getUnit();

                        // Sundrop Elixir → friendly units only
                        if ("Sundrop Elixir".equals(card.getCardname())) {
                            if (isFriendlyUnit(targetUnit, gamestate)) {
                                validTiles.add(tile);
                            }
                        }
                        // Other spells → enemy units only
                        else {
                            if (!isFriendlyUnit(targetUnit, gamestate)) {
                                if ("Beamshock".equals(card.getCardname()) ||
                                        ("Dark Terminus".equals(card.getCardname()) && targetUnit != null && targetUnit.isAvatar())) {
                                    continue; // skip this tile
                                }
                                validTiles.add(tile);
                            }
                        }
                    }
                }
            }
        }
        return validTiles;
    }

    // Helper method to check if a unit belongs to the current player
    private static boolean isFriendlyUnit(Unit unit, GameState gameState) {
        if (unit == null) return false;
        if (TurnState.INSTANCE.currentPlayer == gameState.getPlayer1()) {
            return gameState.getPlayer1Units().contains(unit);
        } else {
            return gameState.getPlayer2Units().contains(unit);
        }
    }
}