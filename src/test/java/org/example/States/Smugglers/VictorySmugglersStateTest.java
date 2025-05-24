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
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import static org.junit.jupiter.api.Assertions.*;

class VictorySmugglersStateTest {

    Game game;
    Player player;
    Player player1;
    Player player2;
    Smugglers smugglers;
    CargoHold specialCargoHold;
    CargoHold normalCargoHold;
    VictorySmugglersState state;
    List<MutablePair<Player, Integer>> ranking;


    @BeforeEach
    void setUp() {
        game = new Game();
        player = new Player("TestPlayer", Color.RED, 1);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        smugglers = new Smugglers(2, 3, Arrays.asList(Color.RED, Color.BLUE), 2, 1, 2);
        specialCargoHold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 2, true, 2);
        normalCargoHold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 2, false, 2);
        state = new VictorySmugglersState(game, smugglers, 0, new ArrayList<>(List.of(Color.RED, Color.BLUE)), 2);
        smugglers.playCard(game);
        smugglers.setDefeat(1);
        smugglers.setFinishChoose(0);
        smugglers.nextState();
        smugglers.setFinishChoose(1);
        smugglers.nextState();
    }

    @Test
    void testStateToString() {
        assertEquals("Victory Smugglers",  state.stateToString());
    }

    @Test
    void testGetAvailableCommands() {
        assertEquals("  quit                   - Exit the game\n" +
                "  state                  - Shows the current game status\n" +
                "  chat                   - Send a message to the chat\n" +
                "  print ship             - Display a visualization of your ship\n" +
                "  print ship legend      - Show components legend\n" +
                "  add cargo\n" +
                "  remove cargo\n" +
                "  ready\n", state.getAvailableCommands());
    }

    @Test
    void testAddCargoWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.addCargo(player2, Color.RED, normalCargoHold));
    }

    @Test
    void testAddCargoWithRedAndSpecialCargoHold() {
        state.addCargo(player1, Color.RED, specialCargoHold);
        assertTrue(specialCargoHold.getCargo().contains(Color.RED));
    }

    @Test
    void testAddCargoWithRedAndNonSpecialCargoHold() {
        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.RED, normalCargoHold));
    }

    @Test
    void testAddCargoWithCargoToAddNotContainsCargo() {
        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.YELLOW, normalCargoHold));
    }

    @Test
    void testAddCargoWhenFull() {
        normalCargoHold.addCargo(Color.GREEN);
        normalCargoHold.addCargo(Color.YELLOW);
        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.BLUE, normalCargoHold));
    }

    @Test
    void testRemoveCargoWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player2, Color.RED, normalCargoHold));
    }

    @Test
    void testRemoveCargoValid() {
        specialCargoHold.addCargo(Color.RED);
        state.removeCargo(player1, Color.RED, specialCargoHold);
        assertFalse(specialCargoHold.getCargo().contains(Color.RED));
    }

    @Test
    void testRemoveCargoNonValid() {
        assertThrows(IllegalArgumentException.class, () -> state.removeCargo(player1, Color.GREEN, normalCargoHold));
    }

    @Test
    void testReadyValid() {
        state.ready(player1);
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    void testReadyWrongPlayerShouldThrow() {
        assertThrows(IllegalStateException.class, () -> state.ready(player2));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player, null));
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
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, 0, null, 1, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
    }
}
