package structures;
import structures.basic.Board;
import structures.basic.Unit;
import java.util.List;
import java.util.ArrayList;
import structures.basic.CardLogic;
import structures.basic.Player;

/**
 * This class can be used to hold information about the on-going game.
 * Its created with the GameActor.
 * 
 * @author Dr. Richard McCreadie
 *
 */
public class GameState {
    private boolean gameInitialized = false;

    private final Board board = new Board();
    private final Player player1 = new Player();
    private final Player player2 = new Player();

    private Unit selectedUnit = null;
    private boolean cardSelected = false;
    private CardLogic selectedCardLogic = null;
    private int nextUnitId = 2;

    private final List<Unit> player1Units = new ArrayList<>();
    private final List<Unit> player2Units = new ArrayList<>();

    // used by move and attack logic
    private boolean waitingForAttack = false;
    private boolean waitingForMove = false;
    private Unit targetEnemy = null;

    public boolean isGameInitialized() {
        return gameInitialized;
    }

    public void InitializeGame() {
        this.gameInitialized = true;
    }

    public Board getBoard() {
        return board;
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public Unit getSelectedUnit() {
        return selectedUnit;
    }

    public void selectUnit(Unit unit) {
        this.selectedUnit = unit;
    }

    public boolean isCardSelected() {
        return cardSelected;
    }

    public void setCardSelected(boolean cardSelected) {
        this.cardSelected = cardSelected;
    }

    public CardLogic getSelectedCardLogic() {
        return selectedCardLogic;
    }

    public void setSelectedCardLogic(CardLogic selectedCardLogic) {
        this.selectedCardLogic = selectedCardLogic;
    }

    public List<Unit> getPlayer1Units() {
        return player1Units;
    }

    public List<Unit> getPlayer2Units() {
        return player2Units;
    }

    public boolean isWaitingForAttack() {
        return waitingForAttack;
    }

    public void setWaitingForAttack(boolean waitingForAttack) {
        this.waitingForAttack = waitingForAttack;
    }

    public Unit getTargetEnemy() {
        return targetEnemy;
    }

    public void setTargetEnemy(Unit targetEnemy) {
        this.targetEnemy = targetEnemy;
    }

    public int getNextUnitId() {
        return nextUnitId++;
    }

    public void addUnitToPlayer1(Unit unit) {
        player1Units.add(unit);
    }

    public void addUnitToPlayer2(Unit unit) {
        player2Units.add(unit);
    }

    public boolean getIsWaitingForMove() {
        return waitingForMove;
    }

    public void setWaitingForMove(boolean waitingForMove) {
        this.waitingForMove = waitingForMove;
    }
}
