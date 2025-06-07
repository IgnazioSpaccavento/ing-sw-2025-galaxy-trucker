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

    Game game;
    Player player;
    Player player1;
    Player player2;
    Smugglers smugglers;
    DefeatSmugglersState state;
    List<MutablePair<Player, Integer>> ranking;
    CargoHold cargoHold;
    CargoHold cargoHold2;
    BatteryComponent battery;

    @BeforeEach
    void setup() {
        game = new Game();
        player = new Player("TestPlayer", Color.RED, 1);
        player1 = new Player("Giovanni", Color.YELLOW, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);

        smugglers = new Smugglers(2, 3, Arrays.asList(Color.RED, Color.BLUE), 2, 1, 2);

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
    void testGetAvailableCommands() {
        assertEquals("  quit                   - Exit the game\n" +
                "  state                  - Shows the current game status\n" +
                "  chat                   - Send a message to the chat\n" +
                "  print ship             - Display a visualization of your ship\n" +
                "  print ship legend      - Show components legend\n" +
                "  remove cargo\n" +
                "  add cargo\n" +
                "  ready\n" +
                "  add battery\n" +
                "  remove battery\n",state.getAvailableCommands());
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
    public void testAddCargoIfCargoHoldFull() {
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
    void testAddBatteryAddsCorrectly() {
        state.removeBattery(player1, battery);
        state.addBattery(player1, battery);
        assertEquals(2, battery.getAvailability());
    }

    @Test
    void testAddBatteryFailsIfBatteryComponentFull() {
        assertThrows(IllegalArgumentException.class, () -> state.addBattery(player1, battery));
    }

    @Test
    void testAddBatteryFailsIfNoneRemoved() {
        battery.removeBattery();
        assertThrows(IllegalArgumentException.class, () -> state.addBattery(player1, battery));
    }

    @Test
    public void addBatteryWrongPlayer() {
        state.removeBattery(player1, battery);
        assertThrows(IllegalStateException.class, () -> state.addBattery(player2, battery));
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
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null, 0));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player, null, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoHoldComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoToAdd(player, Color.YELLOW));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.chooseEngineComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player, true));
        assertThrows(IllegalStateException.class, () -> state.declareCabines(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.declareCannonPower(player));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null));
        assertThrows(IllegalStateException.class, () -> state.declareEnginePower(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleCannon(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player, null));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player));
        assertThrows(IllegalStateException.class, () -> state.pass(player));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> state.printBookedComponent(player));
        assertThrows(IllegalStateException.class, () -> state.printTookComponent(player));
        assertThrows(IllegalStateException.class, () -> state.printUncoveredComponent(player));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, 0, null, 1, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
    }
}
