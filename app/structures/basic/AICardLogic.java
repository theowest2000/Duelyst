package structures.basic;

import akka.actor.ActorRef;
import commands.BasicCommands;
import structures.CardHand;
import structures.GameState;
import utils.AdjacentTiles;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;
import gameData.GameManager;

public class AICardLogic {
    public static void playCard(ActorRef out, GameState gameState) throws InterruptedException {

        Player aiPlayer = gameState.getPlayer2();
        Unit avatar = aiPlayer.getAvatar();
        CardHand hand = aiPlayer.getHand();
        Tile AvatarTile = avatar.getTile(gameState.getBoard());


        // if AI has mana and has cards in hand it will play a card.
        if (aiPlayer.getMana() > 0 && hand.size() > 0 && !avatar.isStunned()) {

            int sundropIndex = -1;
            int trueStrikeIndex = -1;
            int beamShockIndex = -1;
            int bestCreatureIndex = -1;
            int bestCost = -1;

            for (int i = 0; i < hand.size(); i++) {

                Card card = hand.getCard(i);
                String name = card.getCardname();

                if (name.equals("Sundrop Elixir")) {
                    sundropIndex = i;
                }

                if (name.equals("Truestrike")) {
                    trueStrikeIndex = i;
                }

                if (name.equals("Beamshock")) {
                    beamShockIndex = i;
                }

                if (card.isCreature() && card.getManacost() <= aiPlayer.getMana()) {

                    if (card.getManacost() > bestCost) {
                        bestCost = card.getManacost();
                        bestCreatureIndex = i;
                    }
                }
            }
            // attempt to play Sundrop Elixir if present and a unit is injured
            if (sundropIndex != -1) {
                Card card = hand.getCard(sundropIndex);

                if (card.getManacost() <= aiPlayer.getMana()) {
                    Tile tile = null;
                    if (avatar.getCurrentHealth() < avatar.getMaxHealth()) {
                        tile = AvatarTile;
                    } else {
                        for (Unit unit : gameState.getPlayer2Units()) {
                            if (unit.getCurrentHealth() < unit.getMaxHealth()) {
                                tile = unit.getTile(gameState.getBoard());
                                break;
                            }
                        }
                    }
                    if (tile != null) {
                        SpellLogic.castSpell(out, card, tile, gameState);

                        aiPlayer.setMana(aiPlayer.getMana() - card.getManacost());
                        BasicCommands.setPlayer2Mana(out, aiPlayer);
                        hand.removeCard(sundropIndex);
                        BasicCommands.addPlayer1Notification(out, "AI casts Sundrop Elixir!", 2);
                        Thread.sleep(500);
                    }
                }
            }
            else if (trueStrikeIndex != -1) {

                Card card = hand.getCard(trueStrikeIndex);

                if (card.getManacost() <= aiPlayer.getMana()) {

                    Random rand = new Random();
                    int randomIndex = rand.nextInt(gameState.getPlayer1Units().size());
                    Unit target = gameState.getPlayer1Units().get(randomIndex);

                    Tile tile = target.getTile(gameState.getBoard());

                    SpellLogic.castSpell(out, card, tile, gameState);

                    aiPlayer.setMana(aiPlayer.getMana() - card.getManacost());
                    BasicCommands.setPlayer2Mana(out, aiPlayer);

                    hand.removeCard(trueStrikeIndex);

                    BasicCommands.addPlayer1Notification(out,
                            "AI casts True Strike!", 2);
                    Thread.sleep(500);
                }
            }
            else if (beamShockIndex != -1) {
                Card card = hand.getCard(beamShockIndex);
                if (card.getManacost() <= aiPlayer.getMana()) {

                    List<Unit> validTargets = new ArrayList<>();
                    for (Unit enemy : gameState.getPlayer1Units()) {
                        if (!enemy.isAvatar()) {
                            validTargets.add(enemy);
                        }
                    }
                    if (!validTargets.isEmpty()) {
                        Random rand = new Random();
                        Unit target = validTargets.get(rand.nextInt(validTargets.size()));

                        Tile tile = target.getTile(gameState.getBoard());
                        SpellLogic.castSpell(out, card, tile, gameState);

                        // update AI mana
                        aiPlayer.setMana(aiPlayer.getMana() - card.getManacost());
                        BasicCommands.setPlayer2Mana(out, aiPlayer);

                        // remove the card from hand
                        hand.removeCard(beamShockIndex);

                        // notify player
                        BasicCommands.addPlayer1Notification(out,
                                "AI casts Beam Shock!", 2);

                        Thread.sleep(500);
                    }
                }
            }
            else if (bestCreatureIndex != -1) {
                Card card = hand.getCard(bestCreatureIndex);
                if (card == null) return;
                Tile unitTile = avatar.getTile(gameState.getBoard());

                List<Tile> adjacentTiles = AdjacentTiles.getUnoccupiedAdjacentTiles(unitTile, gameState.getBoard());
                Random rand = new Random();
                if (!adjacentTiles.isEmpty()) {
                    Tile target = adjacentTiles.get(rand.nextInt(adjacentTiles.size()));
                    SummonLogic.summonUnit(out, target, gameState, card, avatar);
                    BasicCommands.addPlayer1Notification(out, String.format("AI summons %s!", card.getCardname()), 2);
                    GameManager.sleep(500);
                }
                hand.removeCard(bestCreatureIndex);
            }
        }
    }
}
