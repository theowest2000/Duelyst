package structures.basic;
import commands.BasicCommands;
import akka.actor.ActorRef;
import structures.GameState;
import java.util.List;
import utils.AdjacentTiles;
import gameData.GameManager;

public class ManageCombat {
    /**
     * damage calculation and application of an attack from one unit to another.
     * damage calculation and application of an attack from one unit to another.
     * @param out      used to send commands to the GUI.
     * @param attacker unit of the player who is attacking.
     * @param defender unit of the player who is attacked.
     */
    public static void executeAttack(ActorRef out, GameState gameState, Unit attacker, Unit defender) {
        if (attacker.isStunned() || attacker.isJustSummoned()) return;

        // 1. attacker plays attack animation
        int damage = attacker.getCurrentAttack();
        int delay = BasicCommands.playUnitAnimation(out, attacker, UnitAnimationType.attack);
        GameManager.sleep(delay);

        // 2. apply damage to defender (handles UI update, avatar sync, death)
        Effects.applyDamage(out, gameState, defender, damage);

        // Horn of the Forsaken: if avatar attacker deals damage, summon a wraithling (On Hit effect)
        if (attacker.isAvatar() && attacker.getArtifact() != null && !attacker.getArtifact().isBroken()) {
                // Get all adjacent unoccupied tiles
                List<Tile> freeTiles = AdjacentTiles.getUnoccupiedAdjacentTiles(
                        gameState.getBoard().getTile(attacker.getPosition().getTilex(),
                                attacker.getPosition().getTiley()),
                        gameState.getBoard()
                );

                if (!freeTiles.isEmpty()) {
                    // Pick a random tile to summon
                    Tile tile = freeTiles.get((int) (Math.random() * freeTiles.size()));
                    SummonLogic.summonWraithling(out, tile, gameState, attacker);
                }
            }

        // 3. tag the attacker as having attacked and moved this turn
        attacker.setHasAttacked(true);
        attacker.setHasMoved(true);

        // 4. counter-attack only if defender survived
        if (defender.getCurrentHealth() > 0) {

            delay = BasicCommands.playUnitAnimation(out, defender, UnitAnimationType.hit);
            GameManager.sleep(delay);

            int counterDamage = defender.getCurrentAttack();
            int counterAnimTime = BasicCommands.playUnitAnimation(out, defender, UnitAnimationType.attack);
            GameManager.sleep(counterAnimTime);

            // apply counter-damage to attacker (handles UI update, avatar sync, death)
            Effects.applyDamage(out, gameState, attacker, counterDamage);

            // Horn of the Forsaken: avatar counter-attack also triggers On Hit wraithling summon
            if (defender.isAvatar() && defender.getArtifact() != null && !defender.getArtifact().isBroken()) {
                List<Tile> freeTiles = AdjacentTiles.getUnoccupiedAdjacentTiles(
                        gameState.getBoard().getTile(defender.getPosition().getTilex(),
                                defender.getPosition().getTiley()),
                        gameState.getBoard()
                );
                if (!freeTiles.isEmpty()) {
                    Tile tile = freeTiles.get((int) (Math.random() * freeTiles.size()));
                    SummonLogic.summonWraithling(out, tile, gameState, defender);
                }
            }

            // if attacker survived the counter-attack, play hit animation
            if (attacker.getCurrentHealth() > 0) {
                delay = BasicCommands.playUnitAnimation(out, attacker, UnitAnimationType.hit);
                GameManager.sleep(delay);
            }
        }

        delay = BasicCommands.playUnitAnimation(out, attacker, UnitAnimationType.idle);
        GameManager.sleep(delay);
    }
}