package org.example.States.AbandonedShip;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

import org.example.AdventureCard.AbandonedShip;
import org.example.Components.Cabine;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.DrawCardState;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LandShipTest {
    private Game game;
    private LandShip landShip;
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
        landShip = (LandShip) game.getCurrState();
    }

    @Test
    void testReady() {
        // Test ready quando non è il turno del giocatore
        assertThrows(IllegalArgumentException.class, () -> landShip.ready(player2));

        // Test ready quando il giocatore ha già passato
        landShip.pass(player1);
        assertThrows(IllegalArgumentException.class, () -> landShip.ready(player1));

        setUp();
        // Test ready quando il giocatore ha abbastanza astronauti
        assertDoesNotThrow(() -> landShip.ready(player1));

        setUp();
        landShip.pass(player1);
        assertThrows(IllegalArgumentException.class, () -> landShip.ready(player2));

        setUp();
        // Test ready quando è il turno del giocatore e ha abbastanza astronauti
        landShip.pass(player1);
        assertDoesNotThrow(() -> landShip.ready(player3));
    }

    @Test
    void testPass() {
        // Test pass durante il proprio turno
        assertDoesNotThrow(() -> landShip.pass(player1));

        // Test pass quando si è già passato
        assertThrows(IllegalArgumentException.class, () -> landShip.pass(player1));

        setUp();

        // Test pass di tutti i giocatori
        landShip.pass(player3);
        assertThrows(IllegalArgumentException.class, () -> landShip.pass(player3));
        landShip.pass(player1);
        assertTrue(game.getCurrState().getClass().equals(DrawCardState.class));
    }

//    @Test
//    void testSetRemoveAstronautState() {
//        // Test quando un giocatore è pronto
//        landShip.ready(player1);
//        assertTrue(game.getCurrState().getClass().equals(RemoveAstronautState.class));
//
//
//        setUp();
//        // Test quando nessun giocatore è pronto e tutti passano
//        landShip.pass(player1);
//        landShip.pass(player3);
//        assertTrue(game.getCurrState().getClass().equals(DrawCardState.class));
//    }

    @Test
    void testNotEnoughAstronauts() {
        // Test ready con numero insufficiente di astronauti
        assertThrows(IllegalArgumentException.class, () -> landShip.ready(player2));
    }
}