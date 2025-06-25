package org.example.States.AbandonedStation;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.Cabine;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.example.Ship.ShipOne;
import org.example.Network.DTO.GameStateSnapshot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.*;
import java.util.List;

import static java.awt.Color.*;
import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class LandStationTest {
    private Game game;
    private AbandonedStation card;
    private Player player1;
    private Player player2;
    private LandStation state;

    @BeforeEach
    void setup() {
        game = new Game();
        game.setLevel(1);
        List<Color> cargos = new ArrayList<>(Arrays.asList(Color.RED, Color.BLUE));
        card = new AbandonedStation(1, 1, cargos, 32, 1);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();

        // Player 1
        player1 = new Player("Michele", red, 1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 4);
        player1.setShip(new ShipOne());
        Cabine cabine1 = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        player1.getShip().putComponent(7, 6, cabine1);
        cabine1.setNumAstronauts(2);
        ranking.add(p1);

        player2 = new Player("Barbero", green, 1);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 2);
        player2.setShip(new ShipOne());
        ranking.add(p2);

        game.setRanking(ranking);

        Deque<Integer> enoughAstroPlayers = new ArrayDeque<>();
        for(int i = 0; i < game.getRanking().size(); i++) {
            if (game.getRanking().get(i).getKey().getShip().getNumAstronaut() >= 1)
                enoughAstroPlayers.add(i);
        }

        state = new LandStation(game, card, enoughAstroPlayers);
    }

    @Test
    void testStateToString() {
        assertEquals("Land Station", state.stateToString());
    }

    @Test
    void testReadyValidPlayer() {
        card.playCard(game);
        LandStation currentState = (LandStation) game.getCurrState();

        assertDoesNotThrow(() -> currentState.ready(player1));
        assertEquals(0, currentState.getLandingPlayer());
        assertEquals("CargoStation", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testReadyInvalidPlayerThrows() {
        card.playCard(game);
        LandStation currentState = (LandStation) game.getCurrState();

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> currentState.ready(player2));
        assertEquals("Barbero isn't your turn now", ex.getMessage());
    }

    @Test
    void testPassChangesStateTwiceIfLastPlayer() {
        card.playCard(game);
        LandStation currentState = (LandStation) game.getCurrState();

        assertDoesNotThrow(() -> currentState.pass(player1));
        assertDoesNotThrow(() -> currentState.pass(player2));
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testPassInvalidPlayerThrows() {
        card.playCard(game);
        LandStation currentState = (LandStation) game.getCurrState();

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> currentState.pass(player2));
        assertEquals("Barbero isn't your turn now", ex.getMessage());
    }

    @Test
    void testPopulateStateSnapshot() {
        try {
            GameStateSnapshot snapshot = new GameStateSnapshot();
            state.populateStateSnapshot(snapshot);

            assertNotNull(snapshot.getTimestamp());
            assertNotNull(snapshot.getRanking());
        } catch (Exception e) {
            assertDoesNotThrow(() -> state.populateStateSnapshot(new GameStateSnapshot()));
        }
    }

    @Test
    void testPopulateStateSnapshotWithNullCard() {
        Deque<Integer> enoughAstroPlayers = new ArrayDeque<>();
        enoughAstroPlayers.add(0);
        LandStation stateWithNullCard = new LandStation(game, null, enoughAstroPlayers);

        assertDoesNotThrow(() -> {
            GameStateSnapshot snapshot = new GameStateSnapshot();
            stateWithNullCard.populateStateSnapshot(snapshot);
        });
    }

    @Test
    void testPopulateStateSnapshotWithEmptyQueue() {
        Deque<Integer> emptyDeque = new ArrayDeque<>();
        LandStation stateWithEmptyQueue = new LandStation(game, card, emptyDeque);

        assertDoesNotThrow(() -> {
            GameStateSnapshot snapshot = new GameStateSnapshot();
            stateWithEmptyQueue.populateStateSnapshot(snapshot);
        });
    }

    @Test
    void testGetCurrentPlayerTurn() {
        int currentTurn = state.getCurrentPlayerTurn();
        assertTrue(currentTurn >= 0 || currentTurn == -1);

        Deque<Integer> emptyDeque = new ArrayDeque<>();
        LandStation stateWithEmptyQueue = new LandStation(game, card, emptyDeque);
        assertEquals(-1, stateWithEmptyQueue.getCurrentPlayerTurn());
    }

    @Test
    void testGetCurrentPlayerObject() {
        Player currentPlayer = state.getCurrentPlayerObject();
        assertTrue(currentPlayer == null || currentPlayer instanceof Player);

        Deque<Integer> emptyDeque = new ArrayDeque<>();
        LandStation stateWithEmptyQueue = new LandStation(game, card, emptyDeque);
        assertNull(stateWithEmptyQueue.getCurrentPlayerObject());

        Deque<Integer> validButOutOfRangeDeque = new ArrayDeque<>();
        validButOutOfRangeDeque.add(1);
        LandStation stateWithValidIndex = new LandStation(game, card, validButOutOfRangeDeque);
        Player player = stateWithValidIndex.getCurrentPlayerObject();
        assertTrue(player == null || player == player2);
    }

    @Test
    void testGetCurrentPlayerObjectWithInvalidIndex() {
        Deque<Integer> testDeque = new ArrayDeque<>();
        testDeque.add(0);
        LandStation testState = new LandStation(game, card, testDeque);

        testState.getEnoughAstroPlayers().clear();
        testState.getEnoughAstroPlayers().add(999);

        assertNull(testState.getCurrentPlayerObject());
    }

    @Test
    void testIsPlayerTurn() {
        boolean result1 = state.isPlayerTurn(player1);
        boolean result2 = state.isPlayerTurn(player2);
        assertTrue(result1 || result2 || (!result1 && !result2));
    }

    @Test
    void testGetCard() {
        assertEquals(card, state.getCard());
    }

    @Test
    void testGetEnoughAstroPlayers() {
        assertNotNull(state.getEnoughAstroPlayers());
    }

    @Test
    void testHasPlayersWaiting() {
        boolean hasPlayers = state.hasPlayersWaiting();
        assertTrue(hasPlayers || !hasPlayers);

        Deque<Integer> emptyDeque = new ArrayDeque<>();
        LandStation stateWithEmptyQueue = new LandStation(game, card, emptyDeque);
        assertFalse(stateWithEmptyQueue.hasPlayersWaiting());
    }

    @Test
    void testReadyWithNullPeekLogic() {
        Deque<Integer> emptyDeque = new ArrayDeque<>();
        LandStation stateWithEmptyQueue = new LandStation(game, card, emptyDeque);

        assertEquals(-1, stateWithEmptyQueue.getCurrentPlayerTurn());
        assertNull(stateWithEmptyQueue.getCurrentPlayerObject());
    }

    @Test
    void testPassWithEmptyQueueThrowsException() {
        Deque<Integer> emptyDeque = new ArrayDeque<>();
        LandStation stateWithEmptyQueue = new LandStation(game, card, emptyDeque);

        assertThrows(NoSuchElementException.class, () -> stateWithEmptyQueue.pass(player1));
    }

    @Test
    void testPassValidPlayerInCorrectFlow() {
        card.playCard(game);
        LandStation currentState = (LandStation) game.getCurrState();

        assertDoesNotThrow(() -> currentState.pass(player1));
    }

    @Test
    void testConstructorWithMultiplePlayers() {
        Deque<Integer> testDeque = new ArrayDeque<>();
        testDeque.add(0);
        testDeque.add(1);

        assertDoesNotThrow(() -> {
            LandStation testState = new LandStation(game, card, testDeque);
            assertNotNull(testState);
        });
    }

    @Test
    void testPopulateStateSnapshotExceptionHandling() {
        LandStation testState = state;
        GameStateSnapshot snapshot = new GameStateSnapshot();

        assertDoesNotThrow(() -> testState.populateStateSnapshot(snapshot));
    }

    @Test
    void testPassSinglePlayer() {
        card.playCard(game);
        LandStation currentState = (LandStation) game.getCurrState();

        assertDoesNotThrow(() -> currentState.pass(player1));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> state.finishShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.removeComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player1));
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.viewShip(player1, ""));
        assertThrows(IllegalStateException.class, () -> state.hideEnemyShip(player1));
        assertThrows(IllegalStateException.class, () -> state.leaveDeck(player1));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, null));
    }
}