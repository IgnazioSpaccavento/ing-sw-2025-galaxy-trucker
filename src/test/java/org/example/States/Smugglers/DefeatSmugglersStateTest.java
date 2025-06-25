package org.example.States.Smugglers;

import org.example.AdventureCard.Smugglers;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

class DefeatSmugglersStateTest {
    private Player player;
    private Player player1;
    private Player player2;
    private DefeatSmugglersState state;
    private CargoHold cargoHold;
    private CargoHold cargoHold2;
    private BatteryComponent battery;

    @BeforeEach
    void setup() {
        Game game = new Game();
        player = new Player("TestPlayer", Color.RED, 1);
        player1 = new Player("Giovanni", Color.YELLOW, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);

        Smugglers smugglers = new Smugglers(2, 3, Arrays.asList(Color.RED, Color.BLUE), 2, 1, 2);

        cargoHold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 2, true, 2);
        cargoHold2 = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 2, true, 2);
        battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2);
        cargoHold.addCargo(Color.RED);
        player1.getShip().putComponent(1, 1, cargoHold);
        player1.getShip().putComponent(1, 2, battery);

        state = new DefeatSmugglersState(game, smugglers, 0, 2);

        smugglers.playCard(game);
        smugglers.setDefeat(0);
        smugglers.nextState();
    }

    @Test
    void testStateToString() {
        assertEquals("Defeat Smugglers",  state.stateToString());
    }

    @Test
    void testRemoveCargo_removesCorrectly() {
        assertEquals(1, cargoHold.getNumOfCargoByColor(Color.RED));
        state.removeCargo(player1, Color.RED, cargoHold);
        assertEquals(0, cargoHold.getNumOfCargoByColor(Color.RED));
    }

    @Test
    void testRemoveCargoThrowsIfColorNotPresent() {
        state.removeCargo(player1, Color.RED, cargoHold);
        assertThrows(IllegalArgumentException.class, () -> state.removeCargo(player1, Color.RED, cargoHold));
    }

    @Test
    void testRemoveCargoThrowsIfColorNotPresentInCargoHold() {
        assertThrows(IllegalArgumentException.class, () -> state.removeCargo(player1, Color.RED, cargoHold2));
    }

    @Test
    void testRemoveCargoWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player2, Color.RED, cargoHold));
    }

    @Test
    void testAddCargoAddsCorrectly() {
        state.removeCargo(player1, Color.RED, cargoHold);
        state.addCargo(player1, Color.RED, cargoHold);
        assertEquals(1, cargoHold.getNumOfCargoByColor(Color.RED));
    }

    @Test
    void testAddCargoFailsIfNotPreviouslyRemoved() {
        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.RED, cargoHold));
    }

    @Test
    void testAddCargoIfCargoHoldFull() {
        state.removeCargo(player1, Color.RED, cargoHold);
        cargoHold.addCargo(Color.RED);
        cargoHold.addCargo(Color.RED);
        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.RED, cargoHold));
    }

    @Test
    void testAddCargoWrongPlayer() {
        state.removeCargo(player1, Color.RED, cargoHold);
        assertThrows(IllegalStateException.class, () -> state.addCargo(player2, Color.RED, cargoHold));
    }

    @Test
    void testRemoveBatteryRemovesCorrectly() {
        assertEquals(2, battery.getAvailability());
        state.removeBattery(player1, battery);
        assertEquals(1, battery.getAvailability());
    }

    @Test
    void testRemoveBatteryToRemoveZero() {
        state.removeBattery(player1, battery);
        assertThrows(IllegalArgumentException.class, () -> state.removeBattery(player1, battery));
    }

    @Test
    void testRemoveBatteryComponentEmpty() {
        battery.removeBattery();
        battery.removeBattery();
        assertThrows(IllegalArgumentException.class, () -> state.removeBattery(player1, battery));
    }

    @Test
    void testRemoveBatteryWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player2, battery));
    }

    @Test
    void testchooseBatteryAddsCorrectly() {
        state.removeBattery(player1, battery);
        state.chooseBattery(player1, battery);
        assertEquals(2, battery.getAvailability());
    }

    @Test
    void testchooseBatteryFailsIfBatteryComponentFull() {
        assertThrows(IllegalArgumentException.class, () -> state.chooseBattery(player1, battery));
    }

    @Test
    void testchooseBatteryFailsIfNoneRemoved() {
        battery.removeBattery();
        assertThrows(IllegalArgumentException.class, () -> state.chooseBattery(player1, battery));
    }

    @Test
    void chooseBatteryWrongPlayer() {
        state.removeBattery(player1, battery);
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player2, battery));
    }

    @Test
    void testReadyFailsIfNotAllBatteriesRemoved() {
        state.removeCargo(player1, Color.RED, cargoHold);
        assertThrows(IllegalStateException.class, () -> state.ready(player1));
    }

    @Test
    void testReadyFailsIfNotAllCargosRemoved() {
        state.removeBattery(player1, battery);
        assertThrows(IllegalStateException.class, () -> state.ready(player1));
    }

    @Test
    void testReadySucceedsIfAllRemoved() {
        state.removeCargo(player1, Color.RED, cargoHold);
        state.removeBattery(player1, battery);
        assertDoesNotThrow(() -> state.ready(player1));
    }

    @Test
    void testReadyWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.ready(player2));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player));
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player, null));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player, true));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player));
        assertThrows(IllegalStateException.class, () -> state.finishShip(player, 0));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player));
        assertThrows(IllegalStateException.class, () -> state.pass(player));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player));
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player, 0));
        assertThrows(IllegalStateException.class, () -> state.viewShip(player, ""));
        assertThrows(IllegalStateException.class, () -> state.hideEnemyShip(player));
        assertThrows(IllegalStateException.class, () -> state.leaveDeck(player));
    }

    @Test
    void testPopulateStateSnapshot() {
        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getSmugglersCard());
        assertNotNull(snapshot.getTimestamp());
    }
}
