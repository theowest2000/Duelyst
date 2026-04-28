package structures.basic;
import akka.actor.ActorRef;
import commands.BasicCommands;
import java.util.List;

import gameData.TurnController;
import structures.GameState;
import utils.BasicObjectBuilders;
import utils.StaticConfFiles;
import gameData.GameManager;

public class Effects {

    /**
     * Applies damage to a unit and handles all side effects:
     * health UI update, avatar health sync to player, and death
     * (animation + board removal + unit list removal).
     */
    public static void applyDamage(ActorRef out, GameState gameState, Unit unit, int damage) {
        unit.takeDamage(damage);
        BasicCommands.setUnitHealth(out, unit, unit.getCurrentHealth());

        // Horn of the Forsaken: when avatar takes damage from any source, decrease robustness by 1
        if (unit.isAvatar() && unit.getArtifact() != null && !unit.getArtifact().isBroken()) {
            unit.getArtifact().decreaseRobustness(1, out);
        }

        // Zeal: when an avatar takes damage, allied Zeal units gain +2 attack
        if (unit.isAvatar()) {
            List<Unit> allies = gameState.getPlayer1Units().contains(unit)
                    ? gameState.getPlayer1Units() : gameState.getPlayer2Units();
            for (Unit u : allies) {
                if (u.getAbility() == AbilityLogic.ZEAL_AND_PROVOKE) {
                    u.setCurrentAttack(u.getCurrentAttack() + 2);
                    BasicCommands.setUnitAttack(out, u, u.getCurrentAttack());
                }
            }
        }

        // sync avatar health to the player object
        if (unit.isAvatar()) {
            if (gameState.getPlayer1Units().contains(unit)) {
                gameState.getPlayer1().setHealth(unit.getCurrentHealth());
            } else {
                gameState.getPlayer2().setHealth(unit.getCurrentHealth());
            }
            GameManager.renderAllStats(out, gameState);
        }

        // death check
        if (unit.getCurrentHealth() <= 0) {
            int deathTime = BasicCommands.playUnitAnimation(out, unit, UnitAnimationType.death);
            GameManager.sleep(deathTime);
            BasicCommands.deleteUnit(out, unit);

            if (unit.isAvatar()) {
                BasicCommands.addPlayer1Notification(out, "Game Over!", 10);
                TurnController.INSTANCE.gameOver = true;
            }

            // remove from board
            unit.getTile(gameState.getBoard()).removeUnit();

            // remove from unit list
            gameState.getPlayer1Units().remove(unit);
            gameState.getPlayer2Units().remove(unit);

            // when unit dies, trigger deathwatch if it has one
            AbilityLogic.triggerDeathwatch(out, gameState);
        }
    }

    public static void heal(ActorRef out, int amount, Unit unit, Tile tile) {
        if (unit.getCurrentHealth() + amount > unit.getMaxHealth()) {
            unit.setCurrentHealth(unit.getMaxHealth());
        } else {
            unit.setCurrentHealth(unit.getCurrentHealth() + amount);
        }
        EffectAnimation heal = BasicObjectBuilders.loadEffect(StaticConfFiles.f1_buff);
        int delay = BasicCommands.playEffectAnimation(out, heal, tile);
        GameManager.sleep(delay);
        BasicCommands.setUnitHealth(out, unit, unit.getCurrentHealth());
        GameManager.sleep(200);
    }

    public static void destroyUnit(ActorRef out, Tile tile, GameState gamestate) {
        tile.getUnit().setCurrentHealth(0);
        EffectAnimation inmolation = BasicObjectBuilders.loadEffect(StaticConfFiles.f1_inmolation);
        BasicCommands.playEffectAnimation(out, inmolation, tile);
        int delay = BasicCommands.playUnitAnimation(out, tile.getUnit(), UnitAnimationType.death);
        GameManager.sleep(delay);

        BasicCommands.deleteUnit(out, tile.getUnit());
        tile.setOccupied(null);
        gamestate.getPlayer2Units().remove(tile.getUnit());
        AbilityLogic.triggerDeathwatch(out, gamestate);
    }
}