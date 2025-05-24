package org.example.AdventureCard;

import org.example.Components.Cabine;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.DataStructures.MutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EpidemicTest {

    private Game game;
    private Epidemic epidemic;
    private Player player;

    @BeforeEach
    void setUp() {
        game = new Game();
        game.setLevel(1);
        epidemic = new Epidemic(10, 1);

        player = new Player("Test", Color.BLUE, 1);
        Ship ship = player.getShip();

        Cabine cab1 = new Cabine(ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, 1, false);
        Cabine cab2 = new Cabine(ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, 2, false);
        Cabine cab3 = new Cabine(ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, 3, false);

        ship.putComponent(5, 5, cab1);
        ship.putComponent(5, 6, cab2);
        ship.putComponent(7, 7, cab3);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 0));
        game.setRanking(ranking);
    }

    @Test
    void testShowCard() {
        assertEquals("Epidemics!", epidemic.showCard());
    }

    @Test
    void testShowInfo() {
        assertEquals("The adjacent cabines will be infected!", epidemic.showInfo());
    }

    @Test
    void testEpidemicInfectsRightCabins() {
        epidemic.playCard(game);

        Cabine cab1 = (Cabine) player.getShip().getComponent(5, 5);
        Cabine cab2 = (Cabine) player.getShip().getComponent(5, 6);
        Cabine cab3 = (Cabine) player.getShip().getComponent(7, 7);

        assertEquals(1, cab1.getNumAstronauts(), "Cabina (5,5) dovrebbe essere stata infettata");
        assertEquals(1, cab2.getNumAstronauts(), "Cabina (5,6) dovrebbe essere stata infettata");
        assertEquals(2, cab3.getNumAstronauts(), "Cabina (7,7) dovrebbe essere stata infettata");
    }

//    @Test
//    void testEpidemicDoesNotInfectUnconnectedCabins() {
//        Ship ship = player.getShip();
//
//        Cabine cab1 = new Cabine(ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SMOOTH, ConnectionType.SINGLE, 1, false);
//        cab1.setNumAstronauts(cab1.getNumAstronauts() + 1);
//        ship.putComponent(5, 5, cab1);
//
//        Cabine cab2 = new Cabine(ConnectionType.SINGLE, ConnectionType.SMOOTH, ConnectionType.SINGLE, ConnectionType.SINGLE, 2, false);
//        cab2.setNumAstronauts(cab2.getNumAstronauts() + 1);
//        ship.putComponent(5, 6, cab2);
//
//        epidemic.playCard(game);
//
//        Cabine cab1After = (Cabine) ship.getComponent(5, 5);
//        Cabine cab2After = (Cabine) ship.getComponent(5, 6);
//
//        assertEquals(1, cab1After.getNumAstronauts(), "Cabina (5,5) NON dovrebbe essere stata infettata");
//        assertEquals(1, cab2After.getNumAstronauts(), "Cabina (5,6) NON dovrebbe essere stata infettata");
//    }

    @Test
    void testAreConnectedAllDirections() {
        Epidemic e = new Epidemic(0, 1);
        Cabine cab = new Cabine(ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, 1, false);

        assertTrue(e.areConnected(cab, cab, 5, 5, 5, 6)); // destra
        assertTrue(e.areConnected(cab, cab, 5, 5, 5, 4)); // sinistra
        assertTrue(e.areConnected(cab, cab, 5, 5, 4, 5)); // sopra
        assertTrue(e.areConnected(cab, cab, 5, 5, 6, 5)); // sotto
        assertFalse(e.areConnected(cab, cab, 5, 5, 4, 4)); // diagonale = false
    }

    @Test
    void testEpidemicOutOfBoundsDoesNotThrow() {
        Player player2 = new Player("EdgeCase", Color.RED, 1);
        Ship ship = player2.getShip();

        Cabine cab = new Cabine(ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, 1, false);

        ship.putComponent(10, 10, cab);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player2, 2));
        game.setRanking(ranking);

        assertDoesNotThrow(() -> epidemic.playCard(game), "L'infezione non deve lanciare eccezioni anche se fuori dai limiti");

        Cabine updated = (Cabine) ship.getComponent(10, 10);
        assertEquals(2, updated.getNumAstronauts(), "Cabina ai margini non dovrebbe essere infettata se non ha vicini validi");
    }

    @Test
    void testConnectionMatchAllBranches() {
        Epidemic e = new Epidemic(0, 1);

        assertTrue(e.connectionMatch(ConnectionType.UNIVERSAL, ConnectionType.SINGLE));
        assertTrue(e.connectionMatch(ConnectionType.UNIVERSAL, ConnectionType.DOUBLE));
        assertTrue(e.connectionMatch(ConnectionType.SINGLE, ConnectionType.SINGLE));
        assertTrue(e.connectionMatch(ConnectionType.DOUBLE, ConnectionType.DOUBLE));
        assertFalse(e.connectionMatch(ConnectionType.SINGLE, ConnectionType.DOUBLE));
        assertFalse(e.connectionMatch(ConnectionType.DOUBLE, ConnectionType.SINGLE));
        assertFalse(e.connectionMatch(ConnectionType.SMOOTH, ConnectionType.SINGLE));
    }

    @Test
    void testInfectionFailsWhenNoAstronautsInCabin() {
        Player player = new Player("NoAstro", Color.GREEN, 2);
        Ship ship = player.getShip();

        Cabine cab1 = new Cabine(ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, 0, false);
        Cabine cab2 = new Cabine(ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, 1, false);

        cab1.setNumAstronauts(0);

        ship.putComponent(5, 5, cab1);
        ship.putComponent(5, 6, cab2);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 0));
        game.setRanking(ranking);

        epidemic.playCard(game);

        assertEquals(0, cab1.getNumAstronauts(), "Cabina 1 non ha astronauti, non deve infettarsi");
        assertEquals(2, cab2.getNumAstronauts(), "Cabina 2 ha astronauti ma non può essere infettata se cab1 è vuota");
    }



}
