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

    @BeforeEach
    void setUp() {
        game = new Game(1);
        epidemic = new Epidemic(10, 2);

        Player player = new Player("Test", Color.BLUE, 1);
        Ship ship = player.getShip();

        Cabine cab1 = new Cabine(ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, 1, false);
        Cabine cab2 = new Cabine(ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SINGLE, 2, false);

        cab1.addAstronaut();
        cab2.addAstronaut();

        ship.putComponent(5, 5, cab1);
        ship.putComponent(5, 6, cab2);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 0));
        game.setRanking(ranking);
    }

    @Test
    void testEpidemicInfectsAdjacentCabins() {
        epidemic.playCard(game);

        Player player = game.getRanking().get(0).getKey();
        Cabine cab1 = (Cabine) player.getShip().getComponent(5, 5);
        Cabine cab2 = (Cabine) player.getShip().getComponent(5, 6);

        assertEquals(0, cab1.getNumAstronauts(), "Cabina (5,5) dovrebbe essere stata infettata");
        assertEquals(0, cab2.getNumAstronauts(), "Cabina (5,6) dovrebbe essere stata infettata");
    }

    @Test
    void testEpidemicDoesNotInfectUnconnectedCabins() {
        Player player = game.getRanking().get(0).getKey();
        Ship ship = player.getShip();

        Cabine cab1 = new Cabine(ConnectionType.SINGLE, ConnectionType.SINGLE, ConnectionType.SMOOTH, ConnectionType.SINGLE, 1, false);
        cab1.addAstronaut();
        ship.putComponent(5, 5, cab1);

        Cabine cab2 = new Cabine(ConnectionType.SINGLE, ConnectionType.SMOOTH, ConnectionType.SINGLE, ConnectionType.SINGLE, 2, false);
        cab2.addAstronaut();
        ship.putComponent(5, 6, cab2);

        epidemic.playCard(game);

        Cabine cab1After = (Cabine) ship.getComponent(5, 5);
        Cabine cab2After = (Cabine) ship.getComponent(5, 6);

        assertEquals(1, cab1After.getNumAstronauts(), "Cabina (5,5) NON dovrebbe essere stata infettata");
        assertEquals(1, cab2After.getNumAstronauts(), "Cabina (5,6) NON dovrebbe essere stata infettata");
    }
}
