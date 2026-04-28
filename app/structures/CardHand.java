package structures;
import structures.basic.Card;
import java.util.ArrayList;
import java.util.List;

public class CardHand {
    private List<Card> cards;
    private int max_size = 6;

    // Constructor
    public CardHand() {
        cards = new ArrayList<>();
    }

    // Add a card to the hand if not full
    public boolean addCard(Card card) {
        if (!isFull()) {
            cards.add(card);
            return true;
        }
        return false;
    }

    // Removes a card from the hand at a given position
    public void removeCard (int position) {
        if (position >= 0 && position < cards.size()) {
            cards.remove(position);
        }
    }

    // Gets a card at a given position
    public Card getCard (int position) {
        if (position >= 0 && position < cards.size()) {
            return cards.get(position);
        }
        return null; // the position was invalid so return null
    }

    // checks if the card hand is full
    public boolean isFull() {
        return cards.size() >= max_size;
    }

    // gets the size of the card hand
    public int size() {
        return cards.size();
    }
}