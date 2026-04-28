package utils;
import structures.basic.Tile;
import java.util.ArrayList;
import java.util.List;
import structures.basic.Board;

public class AdjacentTiles {
    public static List<Tile> getUnoccupiedAdjacentTiles(Tile tile, Board board) {
        List<Tile> unoccupiedTiles = new ArrayList<>();
        if (tile == null || board == null) return unoccupiedTiles;

        int x = tile.getTilex();
        int y = tile.getTiley();

        // Directions: left, right, above, below, then diagonals
        int[][] directions = {
                {-1, 0}, {1, 0}, {0, -1}, {0, 1},  // cardinal
                {-1, -1}, {-1, 1}, {1, -1}, {1, 1} // diagonals
        };

        for (int[] dir : directions) {
            Tile t = board.getTile(x + dir[0], y + dir[1]);
            if (t != null && !t.isOccupied()) {
                unoccupiedTiles.add(t);
            }
        }
        return unoccupiedTiles;
    }

    public static List<Tile> getOccupiedAdjacentTiles(Tile tile, Board board) {
        List<Tile> occupiedTiles = new ArrayList<>();
        if (tile == null || board == null) return occupiedTiles;

        int x = tile.getTilex();
        int y = tile.getTiley();

        int[][] directions = {
                {-1, 0}, {1, 0}, {0, -1}, {0, 1},
                {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
        };

        for (int[] dir : directions) {
            Tile t = board.getTile(x + dir[0], y + dir[1]);
            if (t != null && t.isOccupied()) {
                occupiedTiles.add(t);
            }
        }
        return occupiedTiles;
    }
}
