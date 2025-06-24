package org.example.States.AbandonedStation;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.*;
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

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class CargoStationTest {
    private Game game;
    private Player player1;
    private Player player2;
    private CargoStation state;
    private AbandonedStation card;
    private List<Color> cargos;

    @BeforeEach
    void setup() {
        game = new Game();
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.BLUE, 1);

        player1.setShip(new ShipOne());
        player2.setShip(new ShipOne());

        CargoHold hold1 = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3);
        CargoHold hold2 = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3);
        player1.getShip().putComponent(6, 6, hold1);
        player2.getShip().putComponent(6, 7, hold2);

        cargos = new ArrayList<>(Arrays.asList(Color.RED, Color.BLUE));

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 10));
        ranking.add(new MutablePair<>(player2, 5));
        game.setRanking(ranking);

        card = new AbandonedStation(2, 1, cargos, 1, 2);
        card.setCurrentLandingPlayer(0);

        state = new CargoStation(game, card, cargos);
    }

    @Test
    void testStateToString() {
        assertEquals("Cargo Station", state.stateToString());
    }

    @Test
    void testReadyValidPlayer() {
        card.playCard(game);
        assertDoesNotThrow(() -> state.ready(player1));
    }

    @Test
    void testReadyWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.ready(player2));
    }

    @Test
    void testAddCargoValid() {
        CargoHold hold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, true, 3);
        player1.getShip().putComponent(6, 6, hold);

        assertDoesNotThrow(() -> state.addCargo(player1, Color.RED, hold));
        assertTrue(hold.getCargo().contains(Color.RED));
        assertFalse(cargos.contains(Color.RED));
    }

    @Test
    void testAddCargoWrongPlayer() {
        CargoHold hold = (CargoHold) player2.getShip().getComponent(6, 7);
        assertThrows(IllegalStateException.class, () -> state.addCargo(player2, Color.RED, hold));
    }

    @Test
    void testAddCargoInvalidColor() {
        CargoHold hold = (CargoHold) player1.getShip().getComponent(6, 6);
        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.GREEN, hold));
    }

    @Test
    void testAddCargoRedWithoutSpecialHold() {
        CargoHold hold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3);
        player1.getShip().putComponent(6, 6, hold);

        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.RED, hold));
    }

    @Test
    void testAddCargoFullHold() {
        CargoHold hold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, true, 1);
        hold.addCargo(Color.BLUE);
        player1.getShip().putComponent(6, 6, hold);

        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.RED, hold));
    }

    @Test
    void testAddCargoUnavailableColor() {
        CargoHold hold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, true, 3);
        player1.getShip().putComponent(6, 6, hold);
        cargos.clear();

        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.RED, hold));
    }

    @Test
    void testRemoveCargoValid() {
        CargoHold hold = (CargoHold) player1.getShip().getComponent(6, 6);
        hold.addCargo(Color.RED);
        cargos.remove(Color.RED);

        assertDoesNotThrow(() -> state.removeCargo(player1, Color.RED, hold));
        assertFalse(hold.getCargo().contains(Color.RED));
        assertTrue(cargos.contains(Color.RED));
    }

    @Test
    void testRemoveCargoWrongPlayer() {
        CargoHold hold = (CargoHold) player1.getShip().getComponent(6, 6);
        hold.addCargo(Color.RED);
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player2, Color.RED, hold));
    }

    @Test
    void testRemoveCargoNotInHold() {
        CargoHold hold = (CargoHold) player1.getShip().getComponent(6, 6);
        assertThrows(IllegalArgumentException.class, () -> state.removeCargo(player1, Color.GREEN, hold));
    }

    @Test
    void testPopulateStateSnapshot() {
        GameStateSnapshot snapshot = new GameStateSnapshot();

        assertDoesNotThrow(() -> state.populateStateSnapshot(snapshot));
        assertNotNull(snapshot.getTimestamp());
        assertNotNull(snapshot.getRanking());
        assertEquals(card.getCurrentLandingPlayer(), snapshot.getLandingPlayer());
        assertNotNull(snapshot.getAvailableCargos());
    }

    @Test
    void testPopulateStateSnapshotWithNullCard() {
        CargoStation stateWithNullCard = new CargoStation(game, null, cargos);
        GameStateSnapshot snapshot = new GameStateSnapshot();

        assertDoesNotThrow(() -> stateWithNullCard.populateStateSnapshot(snapshot));
    }

    @Test
    void testPopulateStateSnapshotWithNullCargos() {
        CargoStation stateWithNullCargos = new CargoStation(game, card, null);
        GameStateSnapshot snapshot = new GameStateSnapshot();

        assertDoesNotThrow(() -> stateWithNullCargos.populateStateSnapshot(snapshot));
    }

    @Test
    void testGetCurrentPlayerObject() {
        Player currentPlayer = state.getCurrentPlayerObject();
        assertEquals(player1, currentPlayer);

        card.setCurrentLandingPlayer(-1);
        assertNull(state.getCurrentPlayerObject());

        card.setCurrentLandingPlayer(999);
        assertNull(state.getCurrentPlayerObject());
    }

    @Test
    void testIsPlayerTurn() {
        assertTrue(state.isPlayerTurn(player1));
        assertFalse(state.isPlayerTurn(player2));
    }

    @Test
    void testGetCard() {
        assertEquals(card, state.getCard());
    }

    @Test
    void testGetAvailableCargos() {
        assertEquals(cargos, state.getAvailableCargos());
    }

    @Test
    void testHasAvailableCargos() {
        assertTrue(state.hasAvailableCargos());

        CargoStation stateWithNullCargos = new CargoStation(game, card, null);
        assertFalse(stateWithNullCargos.hasAvailableCargos());

        CargoStation stateWithEmptyCargos = new CargoStation(game, card, new ArrayList<>());
        assertFalse(stateWithEmptyCargos.hasAvailableCargos());
    }

    @Test
    void testGetAvailableCargoCount() {
        assertEquals(2, state.getAvailableCargoCount());

        CargoStation stateWithNullCargos = new CargoStation(game, card, null);
        assertEquals(0, stateWithNullCargos.getAvailableCargoCount());
    }

    @Test
    void testGetColorName() {
        CargoHold hold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, true, 3);
        player1.getShip().putComponent(6, 6, hold);

        state.addCargo(player1, Color.RED, hold);
        state.addCargo(player1, Color.BLUE, hold);

        cargos.clear();
        cargos.addAll(Arrays.asList(Color.GREEN, Color.YELLOW, Color.MAGENTA, Color.CYAN, Color.ORANGE, Color.PINK, Color.BLACK));

        assertDoesNotThrow(() -> state.addCargo(player1, Color.GREEN, hold));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> state.finishShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.pass(player1));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeComponent(player1, 0, 0));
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
    }
}
