package structures.basic;

import akka.actor.ActorRef;
import commands.BasicCommands;
import structures.GameState;
import utils.BasicObjectBuilders;
import utils.StaticConfFiles;
import gameData.GameManager;

public class SummonLogic {
    public static void summonUnit(ActorRef out, Tile tile, GameState gamestate, Card selectedCard, Unit summoner) {
        // Safety Check: Prevent NPE if the card is null or a spell (no unit config)
        if (selectedCard == null || selectedCard.getUnitConfig() == null) return;
        // from gameState obtains the next available unit ID and increment the counter for the next unit
        int unitId = gamestate.getNextUnitId();

        // Load the unit from the card's unitConfig JSON
        Unit newUnit = BasicObjectBuilders.loadUnit(selectedCard.getUnitConfig(), unitId, Unit.class);
        if (newUnit == null) return;

        // Set attack and health from the card's BigCard data
        // Safety Check: Ensure BigCard exists before pulling stats
        if (selectedCard.getBigCard() != null) {
            newUnit.setCurrentAttack(selectedCard.getBigCard().getAttack());
            newUnit.setCurrentHealth(selectedCard.getBigCard().getHealth());
            newUnit.setMaxHealth(selectedCard.getBigCard().getHealth());
        }

        // Place the unit on the tile (backend state)
        newUnit.setPositionByTile(tile);
        tile.setUnit(newUnit);

        // Play the summon effect animation
        EffectAnimation summonEffect = BasicObjectBuilders.loadEffect(StaticConfFiles.f1_summon);
        BasicCommands.playEffectAnimation(out, summonEffect, tile);
        GameManager.sleep(100);

        // Draw the unit on the frontend
        BasicCommands.drawUnit(out, newUnit, tile);
        GameManager.sleep(100);

        // Update the unit's stat display
        BasicCommands.setUnitHealth(out, newUnit, newUnit.getCurrentHealth());
        BasicCommands.setUnitAttack(out, newUnit, newUnit.getCurrentAttack());

        // Add the unit to the correct player's unit list
        if (gamestate.getPlayer1Units().contains(summoner)) {
            gamestate.addUnitToPlayer1(newUnit);
        } else {
            gamestate.addUnitToPlayer2(newUnit);
        }

        newUnit.setJustSummoned(true);
        // Rush: unit can move and attack on the turn it is summoned
        if (newUnit.getAbility() == AbilityLogic.RUSH) {
            newUnit.setJustSummoned(false);
        }

        // trigger Opening Gambit / if not ignore
        AbilityLogic.triggerOpeningGambit(out, gamestate);
    }

    public static void summonWraithling (ActorRef out, Tile tile, GameState gamestate, Unit summoner){
        int unitId = gamestate.getNextUnitId();
        Unit wraithling = BasicObjectBuilders.loadUnit(StaticConfFiles.wraithling, unitId, Unit.class);

        wraithling.setCurrentAttack(1);
        wraithling.setCurrentHealth(1);
        wraithling.setMaxHealth(1);

        wraithling.setPositionByTile(tile);
        tile.setUnit(wraithling);

        // play summon animation
        EffectAnimation summonEffect = BasicObjectBuilders.loadEffect(StaticConfFiles.f1_wraithsummon);
        BasicCommands.playEffectAnimation(out, summonEffect, tile);
        GameManager.sleep(100);

        // draw unit
        BasicCommands.drawUnit(out, wraithling, tile);
        GameManager.sleep(100);

        // Update the unit's stat display
        BasicCommands.setUnitHealth(out, wraithling, 1);
        BasicCommands.setUnitAttack(out, wraithling, 1);

        // Add the unit to the correct player's unit list
        if (gamestate.getPlayer1Units().contains(summoner)) {
            gamestate.addUnitToPlayer1(wraithling);
        } else {
            gamestate.addUnitToPlayer2(wraithling);
        }

        wraithling.setJustSummoned(true);
    }
}
