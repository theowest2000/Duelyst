package structures.basic;

import akka.actor.ActorRef;
import gameData.GameManager;
import structures.GameState;
import commands.BasicCommands;
import java.util.ArrayList;
import java.util.List;
import utils.AdjacentTiles;
import utils.AIUtils;

public class AILogic {

    // Main method to execute the AI turn
    public static void executeAITurn(ActorRef out, GameState gameState) {
        for (Unit aiUnit : gameState.getPlayer2Units()) {
            aiUnit.setHasMoved(false);
            aiUnit.setHasAttacked(false);
            aiUnit.setJustSummoned(false);
        }

        new Thread(() -> {
            try {
                // wait 1 sec to make it look natural
                GameManager.sleep(1000);

                // step 1: AI plays cards
                AICardLogic.playCard(out, gameState);
                GameManager.sleep(1000);

                // Phase 2: Move units and attack enemies
                moveAndAttack(out, gameState);
                GameManager.sleep(1000);

                for (Unit aiUnit : gameState.getPlayer2Units()) {
                    aiUnit.setStunned(false);
                }

                // step 3: end AI turn and switch back to player 1=
                BasicCommands.addPlayer1Notification(out, "AI turn ended!", 4);

                // switch turn back to Player 1
                gameData.TurnController.INSTANCE.endTurn(out, gameState);

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // method for AI to move units and attack
    private static void moveAndAttack(ActorRef out, GameState gameState) throws InterruptedException {

        // get all AI units on the board
        List<Unit> aiUnits = new ArrayList<>(gameState.getPlayer2Units());

        for (Unit aiUnit : aiUnits) {
            // skip if unit is dead or already attacked
            if (aiUnit.getHasAttacked() || aiUnit.isJustSummoned() || aiUnit.isStunned()) continue;
            Tile unitTile = gameState.getBoard().getTile(
                    aiUnit.getPosition().getTilex(),
                    aiUnit.getPosition().getTiley()
            );

            // 1. Try to attack first if enemy is near
            List<Tile> adjacentTiles = AdjacentTiles.getOccupiedAdjacentTiles(unitTile, gameState.getBoard());
            List<Tile> provokers = AbilityLogic.getAdjacentProvoker(aiUnit, gameState.getPlayer1Units(), gameState.getBoard());
            boolean attacked = false;

            if (!provokers.isEmpty()) {
                Unit provokerUnit = provokers.get(0).getUnit();
                ManageCombat.executeAttack(out, gameState, aiUnit, provokerUnit);
                attacked = true;
            } else {
                for (Tile t : adjacentTiles) {
                    Unit potential = t.getUnit();
                    if (gameState.getPlayer1Units().contains(potential)) {
                        ManageCombat.executeAttack(out, gameState, aiUnit, potential);
                        attacked = true;
                        break; // attack only one enemy
                    }
                }
            }
            if (attacked) continue; // skip moving if already attacked

            // 2. Move towards nearest enemy if no adjacent enemies
            if (!aiUnit.getHasMoved()) {
                List<Tile> possibleMoves = new ValidMoveTiles().getValidTiles(gameState.getBoard(), aiUnit, gameState);

                if (possibleMoves != null && !possibleMoves.isEmpty()) {
                    Unit nearestEnemy = AIUtils.getNearestEnemy(aiUnit, gameState);

                    if (nearestEnemy != null) {
                        Tile bestMove = possibleMoves.get(0);
                        int minDistance = Integer.MAX_VALUE;

                        for (Tile t : possibleMoves) {
                            int distance = Math.abs(t.getTilex() - nearestEnemy.getPosition().getTilex())
                                    + Math.abs(t.getTiley() - nearestEnemy.getPosition().getTiley());
                            if (distance < minDistance) {
                                minDistance = distance;
                                bestMove = t;
                            }
                        }
                        new MovementLogic().moveUnitToTileLogic(out, aiUnit, bestMove, gameState.getBoard());
                        GameManager.sleep(1000); // wait for move animation

                        Tile newTile = gameState.getBoard().getTile(aiUnit.getPosition().getTilex(),
                                aiUnit.getPosition().getTiley());
                        List<Tile> newadjacent = AdjacentTiles.getOccupiedAdjacentTiles(newTile, gameState.getBoard());

                        // 3. Attack again if any enemy is now adjacent
                        for (Tile t : newadjacent) {
                            Unit potential = t.getUnit();
                            if (gameState.getPlayer1Units().contains(potential) && !aiUnit.getHasAttacked()) {
                                ManageCombat.executeAttack(out, gameState, aiUnit, potential);
                                GameManager.sleep(100);
                                break;
                            }
                        }
                    }
                }
            }
        }
        Thread.sleep(100);
    }
}