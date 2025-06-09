package org.example.States;

import org.example.Components.Cabine;
import org.example.Components.VitalSupport;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class PopulateShipStateTest {
    Game game;
    PopulateShipState state;
    Player player, player2;
    Cabine cabin, cabin2, cabinNoAlien;
    List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    void setUp() {
        game = new Game();
        state = new PopulateShipState(game);
        game.setNewGameState(state);
        player = new Player("TestPlayer", Color.BLUE, 1);
        player2 = new Player("Giorgio", Color.YELLOW, 1);
        cabin = new Cabine(UNIVERSAL, SMOOTH, SMOOTH, UNIVERSAL, 1, false);
        cabin2 = new Cabine(UNIVERSAL, SMOOTH, SMOOTH, UNIVERSAL, 1, false);
        cabinNoAlien = new Cabine(UNIVERSAL, SMOOTH, SMOOTH, UNIVERSAL, 1, true);
        VitalSupport supportPurple = new VitalSupport(UNIVERSAL, SMOOTH, SMOOTH, UNIVERSAL, 2, Color.PINK);
        VitalSupport supportBrown = new VitalSupport(UNIVERSAL, SMOOTH, SMOOTH, UNIVERSAL, 3, Color.BLACK);
        player.getShip().putComponent(2, 1, cabin);
        player.getShip().putComponent(1, 1, supportPurple);
        player.getShip().putComponent(0, 1, cabin2);
        player.getShip().putComponent(3, 1, supportBrown);
        player.getShip().putComponent(5, 5, cabinNoAlien);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 1));
        ranking.add(new MutablePair<>(player2, 2));
        game.setRanking(ranking);
    }

    @Test
    void testStateToString() {
        assertEquals("Populate Ship State", state.stateToString());
    }

//    @Test
//    void testGetAvailableCommands() {
//        assertEquals("""
//                  quit                   - Exit the game
//                  state                  - Shows the current game status
//                  chat                   - Send a message to the chat
//                  print ship             - Display a visualization of your ship
//                  print ship legend      - Show components legend
//                  chooseCabine - Change from Astronaut to an alien
//                  ready
//                """,state.getAvailableCommands());
//    }

    @Test
    void testChooseCabin() {
        assertEquals(2, cabin.getNumAstronauts());
        assertFalse(cabin.hasPurpleAlien());
        assertFalse(cabin.hasBrownAlien());
        state.chooseCabine(player, cabin);
        assertEquals(1, cabin.getNumAstronauts());
        assertTrue(cabin.hasBrownAlien());
        assertFalse(cabin.hasPurpleAlien());
        state.chooseCabine(player, cabin);
        assertEquals(1, cabin.getNumAstronauts());
        assertTrue(cabin.hasPurpleAlien());
        assertFalse(cabin.hasBrownAlien());
        state.chooseCabine(player, cabin);
        assertEquals(2, cabin.getNumAstronauts());
        assertFalse(cabin.hasPurpleAlien());
        assertFalse(cabin.hasBrownAlien());
    }

    @Test
    void testChooseCabinOnlyPurple() {
        assertEquals(2, cabin2.getNumAstronauts());
        assertFalse(cabin2.hasPurpleAlien());
        assertFalse(cabin2.hasBrownAlien());
        state.chooseCabine(player, cabin2);
        assertEquals(1, cabin2.getNumAstronauts());
        assertFalse(cabin2.hasBrownAlien());
        assertTrue(cabin2.hasPurpleAlien());
        state.chooseCabine(player, cabin2);
        assertEquals(2, cabin2.getNumAstronauts());
        assertFalse(cabin2.hasPurpleAlien());
        assertFalse(cabin2.hasBrownAlien());

    }

    @Test
    void testChooseCabinThrows() {
        assertThrows(IllegalArgumentException.class, () -> state.chooseCabine(player, cabinNoAlien));
    }

    @Test
    void testReady() {
        game.setNumPlayers(2);
        state.ready(player);
        assertThrows(IllegalArgumentException.class, () -> state.ready(player));
        state.ready(player2);
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player));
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
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, 0, null, 1, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
    }
}
