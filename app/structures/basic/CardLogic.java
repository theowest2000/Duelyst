package structures.basic;
import java.util.List;
import commands.BasicCommands;
import akka.actor.ActorRef;
import structures.GameState;
import utils.TileHighlighter;

/** This class is responsible for coordinating the playing of a card, it should be called when a player
 * clicks on a card at which point it should get a list of validTiles.
 * When a valid tile is clicked then its manacost should be checked against
 * the avatars mana and dedudcted from it. The card should also be removed from
 * the players hand.
 *
 *
 */

public class CardLogic {
    private Card selectedCard;
    private List<Tile> validTiles;
    private int handPosition;

    public void CardClicked(Card card, Unit avatar, Board board, int handPosition, GameState gamestate){
        this.selectedCard = card;
        this.validTiles = ValidCardTiles.getValidCardTiles(card, avatar, board, gamestate);
        this.handPosition = handPosition;
    }

    public void TileClicked(ActorRef out, Tile tile, Player player, GameState gameState){
        if (selectedCard.getManacost() <= player.getMana()) {

            player.setMana(player.getMana() - selectedCard.getManacost());
            if (player == gameState.getPlayer1()) {
                BasicCommands.setPlayer1Mana(out, player);
            } else {
                BasicCommands.setPlayer2Mana(out, player);
            }

            player.getHand().removeCard(handPosition); // removes card from hand

            if (selectedCard.isCreature()) {
                SummonLogic.summonUnit(out, tile, gameState, selectedCard, player.getAvatar());
                BasicCommands.addPlayer1Notification(out, String.format("Player 1 summons %s", selectedCard.getCardname()), 4);
            } else {
                SpellLogic.castSpell(out, selectedCard, tile, gameState);
                BasicCommands.addPlayer1Notification(out, String.format("Player 1 casts %s", selectedCard.getCardname()), 4);
            }
        }
    }

    public int getHandPosition() {
        return handPosition;
    }

    public List<Tile> getValidTiles() {
        return validTiles;
    }

    public void reset(ActorRef out) {
        //unhighlight card
        BasicCommands.drawCard(out, selectedCard, handPosition, 0);
        // unhighlight all validTiles
        TileHighlighter.highlightTiles(out, validTiles, 0);
        this.selectedCard = null;
        this.validTiles = null;
    }
}