package gameData;
import akka.actor.ActorRef;
import commands.BasicCommands;
import structures.GameState;
import structures.basic.*;
import utils.*;
import java.util.ArrayList;
import java.util.List;

public class GameManager {

    public static void initializeGame(ActorRef out, GameState gameState) {
        gameState.InitializeGame();

        drawBoard(out, gameState);
        setupPlayerAvatar(out, gameState);
        sleep(10);
        setupAIAvatar(out, gameState);
        dealOpeningHands(out, gameState);
        initTurnState(gameState);
        //Reduce coupling here
        TurnState.INSTANCE.initialize(gameState);
        ManaManager.INSTANCE.setMana(out, gameState.getPlayer1(), TurnState.INSTANCE.roundCounter, true);
        renderAllStats(out, gameState);
    }

    public static void drawBoard(ActorRef out, GameState gameState) {
        for (int x = 0; x < 9; x++) {
            for (int y = 0; y < 5; y++) {
                BasicCommands.drawTile(out, gameState.getBoard().getTile(x, y), 0);
                sleep(10);
            }
        }
    }

    public static void setupPlayerAvatar(ActorRef out, GameState gameState) {
        Unit avatar = BasicObjectBuilders.loadUnit(StaticConfFiles.humanAvatar, 0, Unit.class);
        avatar.setCurrentHealth(20);
        avatar.setCurrentAttack(2);
        avatar.setAvatar(true);

        Tile startTile = gameState.getBoard().getTile(1, 2);
        placeUnit(avatar, startTile);
        gameState.addUnitToPlayer1(avatar);
        gameState.getPlayer1().setAvatar(avatar);

        BasicCommands.drawUnit(out, avatar, startTile);
        sleep(100);
        BasicCommands.setUnitHealth(out, avatar, avatar.getCurrentHealth());
        BasicCommands.setUnitAttack(out, avatar, avatar.getCurrentAttack());
    }

    public static void setupAIAvatar(ActorRef out, GameState gameState) {
        Unit avatar = BasicObjectBuilders.loadUnit(StaticConfFiles.aiAvatar, 1, Unit.class);
        avatar.setCurrentHealth(20);
        avatar.setCurrentAttack(2);
        avatar.setAvatar(true);

        Tile startTile = gameState.getBoard().getTile(7, 2);
        placeUnit(avatar, startTile);
        gameState.addUnitToPlayer2(avatar);
        gameState.getPlayer2().setAvatar(avatar);

        BasicCommands.drawUnit(out, avatar, startTile);
        sleep(100);
        BasicCommands.setUnitHealth(out, avatar, avatar.getCurrentHealth());
        BasicCommands.setUnitAttack(out, avatar, avatar.getCurrentAttack());
    }

    public static void dealOpeningHands(ActorRef out, GameState gameState) {
        gameState.getPlayer1().setDeck(OrderedCardLoader.getPlayer1Cards(1));
        gameState.getPlayer2().setDeck(OrderedCardLoader.getPlayer2Cards(1));

        for (int i = 0; i < 3; i++) {
            Card p1Card = gameState.getPlayer1().getDeck().remove(0);
            gameState.getPlayer1().getHand().addCard(p1Card);
            BasicCommands.drawCard(out, p1Card, i, 0);

            Card p2Card = gameState.getPlayer2().getDeck().remove(0);
            gameState.getPlayer2().getHand().addCard(p2Card);
        }
    }

    public static void initTurnState(GameState gameState) {
        TurnState.INSTANCE.turn = 1;
        TurnState.INSTANCE.roundCounter = 1;
        TurnState.INSTANCE.gamePlayer = gameState.getPlayer1();
        TurnState.INSTANCE.AIPlayer = gameState.getPlayer2();
        TurnState.INSTANCE.currentPlayer = gameState.getPlayer1();

        TurnController.INSTANCE.gameOver = false;
    }

    public static void handleTileClicked(ActorRef out, GameState gameState, int tilex, int tiley) {
        Tile clickedTile = gameState.getBoard().getTile(tilex, tiley);
        if (clickedTile == null) return;

        if (gameState.isCardSelected()) {
            handleCardPlay(out, gameState, clickedTile);
        } else if (gameState.getSelectedUnit() != null) {
            handleUnitAction(out, gameState, clickedTile, tilex, tiley);
        } else {
            handleUnitSelection(out, gameState, clickedTile);
        }
    }

    public static void handleCardPlay(ActorRef out, GameState gameState, Tile clickedTile) {
        CardLogic cardLogic = gameState.getSelectedCardLogic();
        int handPos = cardLogic.getHandPosition();

        if (cardLogic.getValidTiles().contains(clickedTile)) {
            cardLogic.TileClicked(out, clickedTile, TurnState.INSTANCE.currentPlayer, gameState);
            TileHighlighter.highlightTiles(out, cardLogic.getValidTiles(), 0);
            redrawHandAfterPlay(out, handPos);
        } else {
            // Clicked outside valid area — just deselect
            cardLogic.reset(out);
        }

        gameState.setSelectedCardLogic(null);
        gameState.setCardSelected(false);
    }

    public static void redrawHandAfterPlay(ActorRef out, int playedHandPos) {
        BasicCommands.deleteCard(out, playedHandPos);
        Player currentPlayer = TurnState.INSTANCE.currentPlayer;
        int newSize = currentPlayer.getHand().size();
        for (int i = playedHandPos; i < newSize; i++) {
            BasicCommands.drawCard(out, currentPlayer.getHand().getCard(i), i, 0);
        }
        if (playedHandPos < newSize) {
            BasicCommands.deleteCard(out, newSize);
        }
    }

    public static void handleUnitAction(ActorRef out, GameState gameState, Tile clickedTile, int tilex, int tiley) {
        Unit selectedUnit = gameState.getSelectedUnit();
        Unit targetUnit = clickedTile.getUnit();

        if (targetUnit == null) {
            attemptMove(out, gameState, selectedUnit, clickedTile);
        } else if (gameState.getPlayer2Units().contains(targetUnit)) {
            attemptAttack(out, gameState, selectedUnit, targetUnit, tilex, tiley);
        }

        // If move-and-attack is pending, UnitStopped event will handle cleanup
        if (!gameState.isWaitingForAttack()) {
            gameState.selectUnit(null);
            TileHighlighter.clearAllHighlights(out, gameState.getBoard());
        }
    }

    public static void attemptAttack(ActorRef out, GameState gameState,
                               Unit attacker, Unit target, int tilex, int tiley) {
        boolean isEnemy = gameState.getPlayer2Units().contains(target);
        boolean hasAttacked = attacker.getHasAttacked();
        boolean hasMoved = attacker.getHasMoved();

        int sx = attacker.getPosition().getTilex();
        int sy = attacker.getPosition().getTiley();
        boolean isAdjacent = Math.abs(sx - tilex) <= 1 && Math.abs(sy - tiley) <= 1;

        List<Tile> provokers = AbilityLogic.getAdjacentProvoker(
                attacker, gameState.getPlayer2Units(), gameState.getBoard());
        Tile targetTile = gameState.getBoard().getTile(tilex, tiley);

        if (!provokers.isEmpty() && !provokers.contains(targetTile)) return;

        if (isEnemy && !hasAttacked) {
            if (isAdjacent) {
                ManageCombat.executeAttack(out, gameState, attacker, target);
            } else if (!hasMoved) {
                // Move-and-attack: unit moves to an adjacent tile, then attacks
                MovementLogic movement = new MovementLogic();
                movement.moveAndAttack(out, gameState, attacker, target, gameState.getBoard());
            }
        }
    }

    public static void attemptMove(ActorRef out, GameState gameState, Unit unit, Tile clickedTile) {
        ValidMoveTiles validMove = new ValidMoveTiles();
        ArrayList<Tile> validTiles = validMove.getValidTiles(gameState.getBoard(), unit, gameState);

        if (validTiles.contains(clickedTile)) {
            MovementLogic movement = new MovementLogic();
            movement.moveUnitToTileLogic(out, unit, clickedTile, gameState.getBoard());
        }
    }

    public static void handleUnitSelection(ActorRef out, GameState gameState, Tile clickedTile) {
        Unit unitToSelect = clickedTile.getUnit();
        if (unitToSelect == null || !gameState.getPlayer1Units().contains(unitToSelect)) return;

        gameState.selectUnit(unitToSelect);
        BasicCommands.drawTile(out, clickedTile, 1);

        highlightValidMoves(out, gameState, unitToSelect);
        highlightAttackTargets(out, gameState, unitToSelect, clickedTile);
    }

    public static void highlightValidMoves(ActorRef out, GameState gameState, Unit unit) {
        ValidMoveTiles validMove = new ValidMoveTiles();
        ArrayList<Tile> validMoveTiles = validMove.getValidTiles(gameState.getBoard(), unit, gameState);
        TileHighlighter.highlightTiles(out, validMoveTiles, 1);
    }

    public static void highlightAttackTargets(ActorRef out, GameState gameState, Unit unit, Tile unitTile) {
        if (unit.getHasAttacked() || unit.isStunned() || unit.isJustSummoned()) {
            return;
        }

        List<Unit> enemies = gameState.getPlayer2Units();
        List<Tile> provokers = AbilityLogic.getAdjacentProvoker(unit, enemies, gameState.getBoard());

        // 1. Highlight enemies directly adjacent to current position
        List<Tile> adjacentTiles = AdjacentTiles.getOccupiedAdjacentTiles(unitTile, gameState.getBoard());
        for (Tile t : adjacentTiles) {
            Unit adjacentUnit = t.getUnit();
            if (enemies.contains(adjacentUnit)) {
                if (provokers.isEmpty() || provokers.contains(t)) {
                    BasicCommands.drawTile(out, t, 2);
                }
            }
        }

        // 2. If unit hasn't moved, also highlight enemies reachable via move-and-attack
        if (!unit.getHasMoved() && provokers.isEmpty()) {
            ValidMoveTiles validMove = new ValidMoveTiles();
            ArrayList<Tile> moveTiles = validMove.getValidTiles(gameState.getBoard(), unit, gameState);
            for (Tile moveTile : moveTiles) {
                List<Tile> adjToMoveTile = AdjacentTiles.getOccupiedAdjacentTiles(moveTile, gameState.getBoard());
                for (Tile t : adjToMoveTile) {
                    if (enemies.contains(t.getUnit())) {
                        BasicCommands.drawTile(out, t, 2);
                    }
                }
            }
        }
    }

    public static void handleCardClicked(ActorRef out, GameState gameState, int handPosition) {
        // Deselect any selected unit first
        if (gameState.getSelectedUnit() != null) {
            gameState.selectUnit(null);
            TileHighlighter.clearAllHighlights(out, gameState.getBoard());
        }

        // Reset any previously selected card
        if (gameState.isCardSelected()) {
            gameState.getSelectedCardLogic().reset(out);
            sleep(20);
        }

        Player currentPlayer = TurnState.INSTANCE.currentPlayer;
        Card card = currentPlayer.getHand().getCard(handPosition);
        Unit avatar = currentPlayer.getAvatar();

        CardLogic cardLogic = new CardLogic();
        cardLogic.CardClicked(card, avatar, gameState.getBoard(), handPosition, gameState);

        gameState.setSelectedCardLogic(cardLogic);
        gameState.setCardSelected(true);

        BasicCommands.drawCard(out, card, handPosition, 1);
        TileHighlighter.highlightTiles(out, cardLogic.getValidTiles(), 1);
    }

    public static void handleEndTurn(ActorRef out, GameState gameState) {
        // Deselect card if active
        if (gameState.isCardSelected()) {
            // Use the actual hand position from logic
            int handPos = gameState.getSelectedCardLogic().getHandPosition();
            BasicCommands.deleteCard(out, gameState.getSelectedCardLogic().getHandPosition());
            gameState.getSelectedCardLogic().reset(out);
            gameState.setSelectedCardLogic(null);
            gameState.setCardSelected(false);
            // Redraw the card in default state to remove highlight
            BasicCommands.drawCard(out, TurnState.INSTANCE.gamePlayer.getHand().getCard(handPos), handPos, 0);
        }


        TileHighlighter.clearAllHighlights(out, gameState.getBoard());
        resetCurrentPlayerUnits(gameState);
        TurnController.INSTANCE.endTurn(out, gameState);
        AILogic.executeAITurn(out, gameState);
    }

    public static void resetCurrentPlayerUnits(GameState gameState) {
        // 极其精准的判断：当前到底是谁的回合，就重置谁的部队！
        List<Unit> currentUnits = (TurnState.INSTANCE.currentPlayer == gameState.getPlayer1())
                ? gameState.getPlayer1Units()
                : gameState.getPlayer2Units();

        for (Unit u : currentUnits) {
            u.setHasMoved(false);
            u.setHasAttacked(false);
            u.setJustSummoned(false);
            u.setStunned(false);
        }
    }

    public static void renderAllStats(ActorRef out, GameState gameState) {
        BasicCommands.setPlayer1Health(out, gameState.getPlayer1());
        BasicCommands.setPlayer1Mana(out, gameState.getPlayer1());
        BasicCommands.setPlayer2Health(out, gameState.getPlayer2());
        BasicCommands.setPlayer2Mana(out, gameState.getPlayer2());
    }

    public static void placeUnit(Unit unit, Tile tile) {
        unit.setPositionByTile(tile);
        tile.setUnit(unit);
    }

    public static void sleep(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { e.printStackTrace(); }
    }
}
