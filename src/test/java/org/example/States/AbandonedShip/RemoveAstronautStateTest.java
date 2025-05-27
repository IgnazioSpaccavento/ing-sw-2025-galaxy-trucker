package org.example.States.AbandonedShip;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

import org.example.AdventureCard.AbandonedShip;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.DrawCardState;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RemoveAstronautStateTest {
    private Game game;
    private RemoveAstronautState removeAstronautState;
    private Player player1;
    private Player player2;
    private RemoveAstronautState state;

    @BeforeEach
    void setUp() {
        game = new Game();
        player1 = new Player("Player1", Color.RED, 1);
        player2 = new Player("Player2", Color.BLUE, 1);
        Player player3 = new Player("Player3", Color.GREEN, 1);
        
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        ranking.add(new MutablePair<>(player3, 2));
        game.setRanking(ranking);

        Ship ship1 = player1.getShip();
        Ship ship2 = player2.getShip();
        Ship ship3 = player3.getShip();

        Cabine cabine1 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 1, false);
        Cabine cabine2 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 2, false);
        cabine1.addAlien(Color.PINK);
        cabine2.addAlien(Color.BLACK);
        ship1.putComponent(2, 2, cabine1);
        ship1.putComponent(1, 2, cabine2);
        ship1.setNumAstronaut(2);

        Cabine cabine3 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 3, false);
        cabine3.setNumAstronauts(1);
        ship2.putComponent(2, 2, cabine3);
        ship2.setNumAstronaut(1);

        Cabine cabine4 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 4, false);
        Cabine cabine5 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 5, false);
        Cabine cabine6 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 6, false);
        cabine4.setNumAstronauts(2);
        cabine5.setNumAstronauts(1);
        ship3.putComponent(2, 2, cabine4);
        ship3.putComponent(1, 2, cabine5);
        ship3.putComponent(3, 2, cabine6);
        ship3.setNumAstronaut(3);

        AbandonedShip card = new AbandonedShip(2, 100, 1, 1, 1);
        Deque<GameState> phases = new LinkedList<>();
        card.setPhases(phases);

        state = new RemoveAstronautState(game, card);

        card.playCard(game);
        
        removeAstronautState = new RemoveAstronautState(game, card);
        removeAstronautState.setPlayerWhoChoose(0);
    }

    @Test
    public void testStateToString() {
        assertEquals("Remove Astronaut",  state.stateToString());
    }

    @Test
    void testChooseCabineAndReadySuccessfully() {
        Cabine cab1 = (Cabine) player1.getShip().getComponent(2, 2);
        Cabine cab2 = (Cabine) player1.getShip().getComponent(1, 2);

        removeAstronautState.chooseCabine(player1, cab1);
        removeAstronautState.chooseCabine(player1, cab2);

        assertDoesNotThrow(() -> removeAstronautState.ready(player1));

        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    void testChooseCabinAndToggleAstronaut() {
        Cabine cab1 = (Cabine) player1.getShip().getComponent(2, 2);
        removeAstronautState.chooseCabine(player1, cab1);

        assertThrows(IllegalStateException.class, () -> removeAstronautState.ready(player1));

        Cabine cab2 = (Cabine) player1.getShip().getComponent(1, 2);
        removeAstronautState.chooseCabine(player1, cab2);

        assertDoesNotThrow(() -> removeAstronautState.ready(player1));
    }

    @Test
    void testChooseCabinWrongPlayer() {
        Cabine cab1 = (Cabine) player1.getShip().getComponent(2, 2);

        assertThrows(IllegalArgumentException.class, () -> removeAstronautState.chooseCabine(player2, cab1));
    }

    @Test
    void testReadyWrongPlayer() {
        assertThrows(IllegalArgumentException.class, () -> removeAstronautState.ready(player2));
    }

    @Test
    public void testToStringIsNotNull() {
        assertNotNull(state.toString());
    }

    @Test
    public void testGetAvailableCommands() {
        String commands = state.getAvailableCommands();

        assertTrue(commands.contains("ready\n"));
        assertTrue(commands.contains("choose cabin\n"));
    }

    @Test
    public void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.BLACK, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3)));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.BLACK));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoHoldComponent(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoToAdd(player1, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.chooseEngineComponent(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> state.declareCabines(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.declareCannonPower(player1));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 1)));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.declareEnginePower(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleCannon(player1, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1)));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, Color.BLACK, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3)));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, 0, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3), 1, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3)));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player1));
    }
}