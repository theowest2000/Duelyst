package structures.basic;

/**
 * This contains the positional information for a unit
 * that is sitting on a tile. tilex/y are the index position
 * of the tile the unit is sitting upon. x/ypos are the pixel
 * position of the unit.
 * * @author Dr. Richard McCreadie
 *
 */
public class Position {

    int xpos;
    int ypos;
    int tilex;
    int tiley; // Fixed typo from 'tilexy' to 'tiley'
    
    public Position() {}
    
    public Position(int xpos, int ypos, int tilex, int tiley) {
        super();
        this.xpos = xpos;
        this.ypos = ypos;
        this.tilex = tilex;
        this.tiley = tiley;
    }
    
    public int getXpos() { return xpos; }
    public void setXpos(int xpos) { this.xpos = xpos; }
    
    public int getYpos() { return ypos; }
    public void setYpos(int ypos) { this.ypos = ypos; }
    
    public int getTilex() { return tilex; }
    public void setTilex(int tilex) { this.tilex = tilex; }
    
    public int getTiley() { return tiley; }
    public void setTiley(int tiley) { this.tiley = tiley; }
    
    // ==========================================
    // Group J Custom Methods
    // ==========================================
    
    /**
     * Calculate the distance to another position.
     * Used for checking attack or movement ranges.
     */
    public int distanceTo(Position other) {
        int dx = Math.abs(this.tilex - other.getTilex());
        int dy = Math.abs(this.tiley - other.getTiley());
        // Return Manhattan distance (total steps)
        return dx + dy;
    }
}
