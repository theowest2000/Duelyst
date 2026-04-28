package structures.basic;
import structures.CardHand;
import java.util.List;

import java.util.List;

/**
 * A basic representation of the Player. A player
 * has health and mana.
 * 
 * @author Dr. Richard McCreadie
 *
 */
public class Player {

	int health;
	int mana;
	CardHand hand;
	Unit avatar;
	List<Card> deck;
	
	public Player() {
		super();
		this.health = 20;
		this.mana = 0;
		this.hand = new CardHand();
	}
	public Player(int health, int mana) {
		super();
		this.health = health;
		this.mana = mana;
	}
	public int getHealth() {
		return health;
	}
	public void setHealth(int health) {
		this.health = health;
	}
	public int getMana() {
		return mana;
	}
	public void setMana(int mana) {
		this.mana = mana;
	}
	public CardHand getHand() {
		return this.hand;
	}
	public Unit getAvatar() { return this.avatar; }
	public void setAvatar(Unit avatar) { this.avatar = avatar; }
	public void setDeck(List<Card> deck) { this.deck = deck; }
	public List<Card> getDeck() { return deck; }

}