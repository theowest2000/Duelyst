package utils;

import structures.GameState;
import structures.basic.Unit;
import java.util.List;

public class AIUtils {

    /**
     * Finds the nearest enemy unit to the given AI unit.
     *
     * @param aiUnit The AI-controlled unit.
     * @param gameState The current game state.
     * @return The nearest enemy unit, or null if none exists.
     */
    public static Unit getNearestEnemy(Unit aiUnit, GameState gameState) {
        if (aiUnit == null || gameState == null) return null;

        int ux = aiUnit.getPosition().getTilex();
        int uy = aiUnit.getPosition().getTiley();

        List<Unit> enemies = gameState.getPlayer1Units(); // player1 = enemy
        Unit nearest = null;
        int minDistance = Integer.MAX_VALUE;

        for (Unit enemy : enemies) {
            if (enemy.getCurrentHealth() <= 0) continue; // skip dead units

            int ex = enemy.getPosition().getTilex();
            int ey = enemy.getPosition().getTiley();

            int distance = Math.abs(ex - ux) + Math.abs(ey - uy); // Manhattan distance

            if (distance < minDistance) {
                minDistance = distance;
                nearest = enemy;
            }
        }

        return nearest;
    }
}