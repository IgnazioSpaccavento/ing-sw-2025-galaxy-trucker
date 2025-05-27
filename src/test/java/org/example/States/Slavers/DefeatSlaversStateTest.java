package org.example.States.Slavers;

import org.example.Components.*;
import org.example.Game;
import org.example.Player;
import org.example.AdventureCard.Slavers;
import org.example.DataStructures.MutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class DefeatSlaversStateTest {

    private DefeatSlaversState state;
    private Player player, player1, player2;
    private Cabine cabine;

    @BeforeEach
    void setup() {
        Game game = new Game();
        Slavers slavers = new Slavers(2, 2, 2, 2, 2, 1);
        player = new Player("TestPlayer", Color.RED, 1);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        cabine = new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL,1, false);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        player1.getShip().putComponent(1, 1, cabine);
        state = new DefeatSlaversState(game, slavers, 0, 1);
        slavers.playCard(game);
        slavers.setDefeat(0);
        slavers.nextState();
    }

    @Test
    void testStateToString() {
        assertEquals("Defeat Slavers",  state.stateToString());
    }

    @Test
    void testGetAvailableCommands() {
        assertEquals("  quit                   - Exit the game\n" +
                "  state                  - Shows the current game status\n" +
                "  chat                   - Send a message to the chat\n" +
                "  print ship             - Display a visualization of your ship\n" +
                "  print ship legend      - Show components legend\n" +
                "  add astronaut\n" +
                "  remove astronaut\n" +
                "  ready\n",state.getAvailableCommands());
    }

    @Test
    void testRemoveAstronautWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player2, cabine));
    }

    @Test
    void testRemoveAstronautRemovesOne() {
        assertEquals(2, cabine.getNumAstronauts());
        state.removeAstronaut(player1, cabine);
        assertEquals(1, cabine.getNumAstronauts());
    }

    @Test
    void testRemoveAstronautThrowsIfEmpty() {
        cabine.setNumAstronauts(0);
        assertThrows(IllegalArgumentException.class, () -> state.removeAstronaut(player1, cabine));
    }

    @Test
    void testAddAstronautWrongPlayer() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player2, cabine));
    }

    @Test
    void testAddAstronautAddsBack() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() - 1);
        state.removeAstronaut(player1, cabine);
        state.addAstronaut(player1, cabine);
        assertEquals(1, cabine.getNumAstronauts());
    }

    @Test
    void testAddAstronautThrowsIfNoneRemoved() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        assertThrows(IllegalArgumentException.class, () -> state.addAstronaut(player1, cabine));
    }

    @Test
    void testAddAstronautThrowsIfCabinIsFull() {
        state.removeAstronaut(player1, cabine);
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        assertThrows(IllegalArgumentException.class, () -> state.addAstronaut(player1, cabine));
    }

    @Test
    void testReadyProceedsIfCorrectlyRemoved() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        state.removeAstronaut(player1, cabine);
        assertDoesNotThrow(() -> state.ready(player1));
    }

    @Test
    void testReadyThrowsIfNotEnoughRemoved() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        assertThrows(IllegalStateException.class, () -> state.ready(player1));
    }

    @Test
    void testReadyThrowsIfWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.ready(player2));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED, null));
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
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, 0, null, 1, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
    }
}
