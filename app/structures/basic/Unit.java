package structures.basic;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import gameData.GameManager;



/**
 * This is a representation of a Unit on the game board.
 * A unit has a unique id (this is used by the front-end.
 * Each unit has a current UnitAnimationType, e.g. move,
 * or attack. The position is the physical position on the
 * board. UnitAnimationSet contains the underlying information
 * about the animation frames, while ImageCorrection has
 * information for centering the unit on the tile. 
 * 
 * @author Dr. Richard McCreadie
 *
 */
public class Unit {

	@JsonIgnore
	protected static ObjectMapper mapper = new ObjectMapper(); // Jackson Java Object Serializer, is used to read java objects from a file
	
	int id;
	UnitAnimationType animation;
	Position position;
	UnitAnimationSet animations;
	ImageCorrection correction;
    int currentHealth;
    int currentAttack;
	int maxHealth;
    boolean hasAttacked;
	boolean hasMoved;
	boolean justSummoned;
    boolean isAvatar = false;
	boolean stunned = false;
	int ability;
	private Artifact equippedArtifact;
	
	public Unit() {}
	
	public Unit(int id, UnitAnimationSet animations, ImageCorrection correction) {
		super();
		this.id = id;
		this.animation = UnitAnimationType.idle;
        this.hasAttacked = false;
		this.hasMoved = false;
		
		position = new Position(0,0,0,0);
		this.correction = correction;
		this.animations = animations;
	}
	
	public Unit(int id, UnitAnimationSet animations, ImageCorrection correction, Tile currentTile) {
		super();
		this.id = id;
		this.animation = UnitAnimationType.idle;
        this.hasAttacked = false;
		this.hasMoved = false;
		this.justSummoned = true;
		
		position = new Position(currentTile.getXpos(),currentTile.getYpos(),currentTile.getTilex(),currentTile.getTiley());
		this.correction = correction;
		this.animations = animations;
	}

	
	public Unit(int id, UnitAnimationType animation, Position position, UnitAnimationSet animations,
			ImageCorrection correction) {
		super();
		this.id = id;
		this.animation = animation;
		this.position = position;
		this.animations = animations;
		this.correction = correction;
	}

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public UnitAnimationType getAnimation() {
		return animation;
	}
	public void setAnimation(UnitAnimationType animation) {
		this.animation = animation;
	}

	public ImageCorrection getCorrection() {
		return correction;
	}

	public void setCorrection(ImageCorrection correction) {
		this.correction = correction;
	}

	public Position getPosition() {
		return position;
	}

	public void setPosition(Position position) {
		this.position = position;
	}

	public UnitAnimationSet getAnimations() {
		return animations;
	}

	public void setAnimations(UnitAnimationSet animations) {
		this.animations = animations;
	}

    /**
     * caculate the damage taken by this unit, and update the current health accordingly.
     * @param damage current health - damage = new current health. If the new current health is less than 0, set it to 0.
     */
    public void takeDamage(int damage) {
        this.currentHealth -= damage;

        // make sure health doesn't drop below 0
        if (this.currentHealth < 0) {
            this.currentHealth = 0;
        }
    }

	/**
	 * This command sets the position of the Unit to a specified
	 * tile.
	 * @param tile
	 */
	@JsonIgnore
	public void setPositionByTile(Tile tile) {
		this.position = new Position(tile.getXpos(),tile.getYpos(),tile.getTilex(),tile.getTiley());
	}

    public int getCurrentHealth() {
        return currentHealth;
    }

    public void setCurrentHealth(int currentHealth) {
        this.currentHealth = currentHealth;
    }

    public int getCurrentAttack() {
        return currentAttack;
    }

    public void setCurrentAttack(int currentAttack) {
        this.currentAttack = currentAttack;
    }

    public boolean getHasAttacked() {
        return hasAttacked;
    }

    public void setHasAttacked(boolean hasAttacked) {
        this.hasAttacked = hasAttacked;
    }

	 public boolean getHasMoved() {
        return hasMoved;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }
	
    public boolean isAvatar() {
        return isAvatar;
    }

    public void setAvatar(boolean isAvatar) {
        this.isAvatar = isAvatar;
    }

	public int getMaxHealth() { return maxHealth; }

	public void setMaxHealth(int maxHealth) { this.maxHealth = maxHealth; }

	public boolean isJustSummoned() { return justSummoned; }

	public void setJustSummoned(boolean justSummoned) { this.justSummoned = justSummoned; }

	public void setStunned(boolean bool) {
		this.stunned = bool;
	}

	public boolean isStunned() { return stunned; }

	public int getAbility() { return ability; }

	public void setAbility(int num) {this.ability = num; }

	public void equipArtifact(Artifact artifact) {
		this.equippedArtifact = artifact;
	}

	public Artifact getArtifact() {
		return equippedArtifact;
	}

	public Tile getTile(Board board) {
		int x = this.getPosition().getTilex();
		int y = this.getPosition().getTiley();
		return board.getTile(x, y);
	}

}
