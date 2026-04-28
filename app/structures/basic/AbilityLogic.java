package structures.basic;

import akka.actor.ActorRef;
import commands.BasicCommands;
import structures.GameState;
import utils.AdjacentTiles;
import utils.BasicObjectBuilders;
import utils.StaticConfFiles;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import gameData.GameManager;

/**
 * Handles the logic for all unit abilities in the game.
 * Abilities are identified by integer constants (0-11):
 *   - Deathwatch     (1-4)
 *   - Opening Gambit (5-6, 9)
 *   - Provoke        (7, 11)
 *   - Flying         (8)
 *   - Rush           (10)
 *   - Zeal + Provoke (11)
 */
public class AbilityLogic {

    // no ability
    public static final int NONE                        = 0;
    // Deathwatch：Bad Omen —— attack +1
    public static final int DEATHWATCH_BAD_OMEN         = 1;
    // Deathwatch：Shadow Watcher —— attack+1, health+1
    public static final int DEATHWATCH_SHADOW_WATCHER   = 2;
    // Deathwatch：Bloodmoon Priestess —— summon a Wraithling in a random adjacent free tile
    public static final int DEATHWATCH_BLOODMOON        = 3;
    // Deathwatch：Shadowdancer —— cause 1 damage to enemy avatar, heal self for 1
    public static final int DEATHWATCH_SHADOWDANCER     = 4;
    // Opening Gambit：Gloom Chaser —— summon a Wraithling on the tile to its left (behind it for human player)
    public static final int OPENING_GAMBIT_GLOOM        = 5;
    // Opening Gambit：Nightsorrow Assassin —— destroy one adjacent enemy unit with less than full health
    public static final int OPENING_GAMBIT_NIGHTSORROW  = 6;
    // Provoke：Rock Pulveriser / Swamp Entangler / Ironcliffe Guardian —— adjacent enemy units must attack this unit if able
    public static final int PROVOKE                     = 7;
    // Flying：Young Flamewing —— can move to any tile on the board
    public static final int FLYING                      = 8;
    // Opening Gambit：Silverguard Squire —— buff allied units directly in front/behind the avatar
    public static final int OPENING_GAMBIT_SQUIRE       = 9;
    // Rush：Saberspine Tiger —— can move and attack on the turn it is summoned
    public static final int RUSH                        = 10;
    // Zeal + Provoke：Silverguard Knight —— gains +2 attack when avatar takes damage; also has Provoke
    public static final int ZEAL_AND_PROVOKE            = 11;

    // ===== Opening Gambit =====

    /**
     * Triggers Opening Gambit abilities for any unit that was just summoned this turn.
     * Should be called from SummonLogic.summonUnit() after the unit is added to the unit list.
     *
     * @param out       ActorRef for sending commands to the frontend
     * @param gameState current game state
     */
    public static void triggerOpeningGambit(ActorRef out, GameState gameState) {
        List<Unit> allUnits = new ArrayList<>();
        allUnits.addAll(gameState.getPlayer1Units());
        allUnits.addAll(gameState.getPlayer2Units());

        // check player1 units
        for (Unit u : allUnits) {

            // Opening Gambit only fires when the unit is first summoned
            if (!u.isJustSummoned()) continue;

            int ability = u.getAbility();

            if (ability == OPENING_GAMBIT_GLOOM) {

                int behindX = u.getPosition().getTilex() - 1;
                int behindY = u.getPosition().getTiley();

                if (gameState.getBoard().isValidPosition(behindX, behindY)) {
                    Tile behindTile = gameState.getBoard().getTile(behindX, behindY);
                    if (!behindTile.isOccupied()) {
                        SummonLogic.summonWraithling(out, behindTile, gameState, u);
                    }
                }

            } else if (ability == OPENING_GAMBIT_NIGHTSORROW) {

                int x = u.getPosition().getTilex();
                int y = u.getPosition().getTiley();

                int[][] adjacent = {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}};

                for (int[] offset : adjacent) {
                    int nx = x + offset[0];
                    int ny = y + offset[1];

                    if (gameState.getBoard().isValidPosition(nx, ny)) {

                        Tile adjTile = gameState.getBoard().getTile(nx, ny);

                        if (adjTile.isOccupied()) {

                            Unit target = adjTile.getUnit();

                            if (gameState.getPlayer2Units().contains(target)
                                    && target.getCurrentHealth() < target.getMaxHealth()) {

                                Effects.applyDamage(out, gameState, target, target.getCurrentHealth());
                            }
                        }
                    }
                }
            } else if (u.getAbility() == OPENING_GAMBIT_SQUIRE) {

                boolean isP1 = gameState.getPlayer1Units().contains(u);
                Unit avatar = isP1 ? gameState.getPlayer1().getAvatar() : gameState.getPlayer2().getAvatar();
                List<Unit> allies = isP1 ? gameState.getPlayer1Units() : gameState.getPlayer2Units();

                int ax = avatar.getPosition().getTilex();
                int ay = avatar.getPosition().getTiley();

                for (int tx : new int[]{ax - 1, ax + 1}) {

                    if (gameState.getBoard().isValidPosition(tx, ay)) {

                        Tile t = gameState.getBoard().getTile(tx, ay);

                        if (t.isOccupied() && allies.contains(t.getUnit()) && t.getUnit() != avatar) {

                            Unit ally = t.getUnit();

                            ally.setCurrentAttack(ally.getCurrentAttack() + 1);
                            ally.setMaxHealth(ally.getMaxHealth() + 1);
                            ally.setCurrentHealth(ally.getCurrentHealth() + 1);

                            BasicCommands.setUnitAttack(out, ally, ally.getCurrentAttack());
                            BasicCommands.setUnitHealth(out, ally, ally.getCurrentHealth());
                        }
                    }
                }
            }
        }
    }

    // ===== Deathwatch =====

    /**
     * Triggers Deathwatch abilities for all surviving units.
     * Called in Effects.applyDamage() after the dead unit has been removed from lists.
     *
     * @param out       ActorRef for sending commands to frontend
     * @param gameState current game state (dead unit already removed)
     */
    public static void triggerDeathwatch(ActorRef out, GameState gameState) {
        // collect all surviving units (dead unit removed before this call)
        List<Unit> allUnits = new ArrayList<>();
        allUnits.addAll(gameState.getPlayer1Units());
        allUnits.addAll(gameState.getPlayer2Units());

        for (Unit u : allUnits) {
            int ability = u.getAbility();

            if (ability == DEATHWATCH_BAD_OMEN) {
                // Bad Omen: permanently +1 attack
                u.setCurrentAttack(u.getCurrentAttack() + 1);
                BasicCommands.setUnitAttack(out, u, u.getCurrentAttack());

            } else if (ability == DEATHWATCH_SHADOW_WATCHER) {
                // Shadow Watcher: +1 attack, +1 max health (current health increases too)
                u.setCurrentAttack(u.getCurrentAttack() + 1);
                u.setMaxHealth(u.getMaxHealth() + 1);
                u.setCurrentHealth(u.getCurrentHealth() + 1);
                BasicCommands.setUnitAttack(out, u, u.getCurrentAttack());
                BasicCommands.setUnitHealth(out, u, u.getCurrentHealth());

            } else if (ability == DEATHWATCH_BLOODMOON) {
                // Bloodmoon Priestess: summon Wraithling on a random free adjacent tile
                Tile tile = u.getTile(gameState.getBoard());
                List<Tile> freeTiles = AdjacentTiles.getUnoccupiedAdjacentTiles(tile, gameState.getBoard());
                if (!freeTiles.isEmpty()) {
                    // pick a random free tile
                    Tile target = freeTiles.get(new Random().nextInt(freeTiles.size()));
                    SummonLogic.summonWraithling(out, target, gameState, u);
                }
                // no effect if all adjacent tiles are occupied

            } else if (ability == DEATHWATCH_SHADOWDANCER) {
                // Shadowdancer: deal 1 damage to enemy avatar, heal self 1
                Unit enemyAvatar;
                if (gameState.getPlayer1Units().contains(u)) {
                    // unit belongs to player1, enemy is player2
                    enemyAvatar = gameState.getPlayer2().getAvatar();
                } else {
                    enemyAvatar = gameState.getPlayer1().getAvatar();
                }
                // only damage if enemy avatar is still alive
                if (enemyAvatar != null && enemyAvatar.getCurrentHealth() > 0) {
                    Effects.applyDamage(out, gameState, enemyAvatar, 1);
                }
                // heal self (Effects.heal clamps to max health internally)
                Effects.heal(out, 1, u, u.getTile(gameState.getBoard()));
            }
        }
    }

    // ===== Provoke (passive query) =====

    /**
     * Checks if the given unit is constrained by an adjacent enemy Provoker.
     * Returns the Provoker if found, or null if the unit can act freely.
     * Called by ValidMoveTiles and TileClicked attack-highlight logic.
     *
     * @param unit    unit to check
     * @param enemies enemy unit list for this unit
     * @param board   game board
     * @return a list of adjacent provokers
     */
    public static List<Tile> getAdjacentProvoker(Unit unit, List<Unit> enemies, Board board) {
        Tile tile = unit.getTile(board);
        List<Tile> provokerTiles = new ArrayList<>();

        List<Tile> occupiedAdj = AdjacentTiles.getOccupiedAdjacentTiles(tile, board);

        for (Tile t : occupiedAdj) {
            Unit occupant = t.getUnit();
            if (enemies.contains(occupant) &&
                    (occupant.getAbility() == PROVOKE || occupant.getAbility() == ZEAL_AND_PROVOKE)) {
                provokerTiles.add(t);
            }
        }
        return provokerTiles;
    }
}
