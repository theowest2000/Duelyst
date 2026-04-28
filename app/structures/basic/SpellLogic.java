package structures.basic;
import akka.actor.ActorRef;
import commands.BasicCommands;
import structures.GameState;
import java.util.List;
import java.util.ArrayList;
import utils.AdjacentTiles;
import gameData.GameManager;
import utils.BasicObjectBuilders;
import utils.StaticConfFiles;

public class SpellLogic {
    public static void castSpell(ActorRef out, Card card, Tile tile, GameState gameState) {
        if (tile == null || card == null) return;
        switch(card.getCardname()) {
            case "Horn of the Forsaken":
                Artifact Horn = new Artifact();
                tile.getUnit().equipArtifact(Horn);
                break;

            case "Wraithling Swarm":
                // Summon 3 Wraithlings in sequence.
                List<Tile> tilesToSummon = new ArrayList<>();
                tilesToSummon.add(tile); // first Wraithling on the selected tile

                List<Tile> adjacentTiles = AdjacentTiles.getUnoccupiedAdjacentTiles(tile, gameState.getBoard());

                // Add adjacent tiles until we have 3 total
                for (Tile t : adjacentTiles) {
                    if (tilesToSummon.size() >= 3) break;
                    tilesToSummon.add(t);
                }

                // Summon Wraithlings on all selected tiles
                for (Tile t : tilesToSummon) {
                    SummonLogic.summonWraithling(out, t, gameState, gameState.getPlayer1().getAvatar());
                }
                break;

            case "Dark Terminus":
                // Destroy an enemy creature. Summon a Wraithling on the tile of the destroyed creature.
                Effects.destroyUnit(out, tile, gameState);
                GameManager.sleep(100);
                SummonLogic.summonWraithling(out, tile, gameState, gameState.getPlayer1().getAvatar());
                break;

            case "Sundrop Elixir":
                if (tile.getUnit() != null) {
                    Effects.heal(out, 5, tile.getUnit(), tile); // Heal allied unit for 5 health
                }
                break;

            case "Truestrike":
                if (tile.getUnit() != null) {
                    EffectAnimation projectile = BasicObjectBuilders.loadEffect(StaticConfFiles.f1_projectiles);
                    int delay = BasicCommands.playEffectAnimation(out, projectile, tile);
                    GameManager.sleep(delay);
                    Effects.applyDamage(out, gameState, tile.getUnit(), 2);
                }
                break;

            case "Beamshock":
                // Stun (the target unit cannot move or attack next turn) target enemy non-avatar unit.
                if (tile.getUnit() != null) {
                    tile.getUnit().setStunned(true);
                }
                break;
        }
    }
}
