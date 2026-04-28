package utils;
import akka.actor.ActorRef;
import structures.basic.Board;
import structures.basic.Tile;
import commands.BasicCommands;
import java.util.List;

public class TileHighlighter {
    
    // clear all tile highlights on the board
    public static void clearAllHighlights(ActorRef out, Board board) {
        // loop through the 9x5 board
        for (int x = 0; x < 9; x++) {
            for (int y = 0; y < 5; y++) {
                Tile tile = board.getTile(x, y);
                if (tile != null) {
                    // reset tile to normal color
                    BasicCommands.drawTile(out, tile, 0);
                    
                    // add a tiny delay to prevent websocket buffer overflow (max 16)
                    try { 
                        Thread.sleep(5); 
                    } catch (InterruptedException e) { 
                        e.printStackTrace(); 
                    }
                }
            }
        }
    }

    // highlight a list of tiles with a specific mode (0=normal, 1=white, 2=red)
    public static void highlightTiles(ActorRef out, List<Tile> tiles, int mode) {
        for (Tile t : tiles) {
            BasicCommands.drawTile(out, t, mode);
            // add a tiny delay here too just to be safe
            try { 
                Thread.sleep(5); 
            } catch (InterruptedException e) { 
                e.printStackTrace(); 
            }
        }
    }
}