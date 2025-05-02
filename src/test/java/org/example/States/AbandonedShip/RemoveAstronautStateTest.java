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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RemoveAstronautStateTest {
    private Game game;
    private RemoveAstronautState removeAstronautState;
    private Player player1;
    private Player player2;
    private Player player3;
    private AbandonedShip abandonedShip;

    @BeforeEach
    void setUp() {
        game = new Game();
        player1 = new Player("Player1", Color.RED, 1);
        player2 = new Player("Player2", Color.BLUE, 1);
        player3 = new Player("Player3", Color.GREEN, 1);
        
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        ranking.add(new MutablePair<>(player3, 2));
        game.setRanking(ranking);

        // Configurazione delle navi con cabine e astronauti
        Ship ship1 = player1.getShip();
        Ship ship2 = player2.getShip();
        Ship ship3 = player3.getShip();

        // Player1 ha 2 astronauti (1 viola e 1 marrone)
        Cabine cabine1 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 1, false);
        Cabine cabine2 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 2, false);
        cabine1.addAlien(Color.PINK); // Astronauta viola
        cabine2.addAlien(Color.BLACK); // Astronauta marrone
        ship1.putComponent(2, 2, cabine1);
        ship1.putComponent(1, 2, cabine2);
        ship1.setNumAstronaut(2);

        // Player2 ha 1 astronauta
        Cabine cabine3 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 3, false);
        cabine3.setNumAstronauts(1);
        ship2.putComponent(2, 2, cabine3);
        ship2.setNumAstronaut(1);

        // Player3 ha 3 astronauti
        Cabine cabine4 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 4, false);
        Cabine cabine5 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 5, false);
        Cabine cabine6 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 6, false);
        cabine4.setNumAstronauts(2);
        cabine5.setNumAstronauts(1);
        ship3.putComponent(2, 2, cabine4);
        ship3.putComponent(1, 2, cabine5);
        ship3.putComponent(3, 2, cabine6);
        ship3.setNumAstronaut(3);
        
        abandonedShip = new AbandonedShip(2, 100, 1, 1, 1);
        Deque<GameState> phases = new LinkedList<>();
        abandonedShip.setPhases(phases);

        abandonedShip.playCard(game);
        
        removeAstronautState = new RemoveAstronautState(game, abandonedShip);
        removeAstronautState.setPlayerWhoChoose(0); // Player1 è quello che ha scelto di atterrare
    }

    @Test
    void testRemoveAstronaut() {
        // Test rimozione astronauta quando non è il turno del giocatore
        assertThrows(IllegalArgumentException.class, () -> 
            removeAstronautState.removeAstronaut(player2, (Cabine) player1.getShip().getComponent(2, 2)));

        setUp();
        // Test rimozione astronauta quando è il turno del giocatore
        assertDoesNotThrow(() -> removeAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(2, 2)));
        removeAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(1, 2));
        removeAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(1, 2));
    }

    @Test
    void testReady() {
        // Test ready quando non è il turno del giocatore
        assertThrows(IllegalArgumentException.class, () -> removeAstronautState.ready(player2));

        // Test ready quando il giocatore non ha rimosso abbastanza astronauti
        removeAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(2, 2));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.ready(player1));

        setUp();
        // Test ready quando il giocatore ha rimosso abbastanza astronauti
        removeAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(2, 2));
        removeAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(1, 2));
        assertDoesNotThrow(() -> removeAstronautState.ready(player1));
        assertTrue(game.getCurrState().getClass().equals(DrawCardState.class));
    }

    @Test
    public void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> removeAstronautState.activate(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.addAstronaut(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.addCargo(player1, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.addCargos(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.addBattery(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.chooseCabine(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.chooseCabine(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.chooseCabineComponent(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.chooseCabineComponent(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.chooseCargoHoldComponent(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.chooseCargoToAdd(player1, Color.BLUE));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.chooseDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.chooseEngineComponent(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.choosePlanet(player1, 0));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.declareCabines(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.declareCannonPower(player1));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.declareDoubleCannon(player1, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH,SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.declareEnginePower(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.deselectDoubleCannon(player1, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH,SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.deselectDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.pass(player1));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.ready(player1));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.removeAstronaut(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.removeBattery(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.removeCargo(player1, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.removeCargo(player1, 0, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2), 1, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> removeAstronautState.throwDices(player1));
    }
}