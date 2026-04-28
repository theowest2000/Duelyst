package structures.basic;
import utils.BasicObjectBuilders;

/**
 * The Board class creates the 9x5 game grid.
 * It provides methods to get tiles and check valid positions.
 */
public class Board {
    
    private Tile[][] gameBoard;
    private final int width = 9;
    private final int height = 5;

    /**
     * Constructor: Initialize the 9x5 grid with empty Tile objects.
     */
    public Board() {
        gameBoard = new Tile[width][height];
        
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                // Set grid index positions
                Tile tile = BasicObjectBuilders.loadTile(x, y);
                gameBoard[x][y] = tile;
            }
        }
    }

    /**
     * Check if the (x, y) coordinates are inside the 9x5 board.
     */
    public boolean isValidPosition(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false; // Out of bounds
        }
        return true;
    }

    /**
     * Get the tile at a specific (x, y) coordinate.
     * Returns null if the position is out of bounds.
     */
    public Tile getTile(int x, int y) {
        if (!isValidPosition(x, y)) {
            return null; 
        }
        return gameBoard[x][y];
    }
    
    /**
     * Get the entire board array.
     */
    public Tile[][] getGameBoard() {
        return gameBoard;
    }
}
