package org.example.AdventureCard;

import org.example.Components.Cabine;
import org.example.Game;
import org.example.GameController;
import org.example.Player;
import org.example.States.AbandonedShipState;
import org.example.DataStructures.MutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AbandonedShipTest {
    private AbandonedShip abandonedShip;
    private Game game;
    private Player player;

    @BeforeEach
    void setUp() {
        abandonedShip = new AbandonedShip(3, 100, 2);
        game = new Game();
        player = new Player("TestPlayer", Color.RED, 1, game.getCurrState());
    }

    @Test
    void testPlayCard() {
        abandonedShip.playCard(game);
        assertTrue(game.getCurrState() instanceof AbandonedShipState);
    }

    @Test
    void testGiveCredit() {
        int initialCredit = player.getCredit();
        abandonedShip.giveCredit(player);
        assertEquals(initialCredit + 100, player.getCredit());
    }

    @Test
    void testRemoveAstronaut() {
        List<MutablePair<Point, Integer>> astronauts = new ArrayList<>();
        astronauts.add(new MutablePair<>(new Point(6, 7), 1));
        astronauts.add(new MutablePair<>(new Point(6, 8), 2));

        abandonedShip.removeAstronaut(player, astronauts);

        for (MutablePair<Point, Integer> cabine : astronauts) {
            Cabine c = (Cabine) player.getShip().getComponent(cabine.getKey().x, cabine.getKey().y);
            assertFalse(c.getNumAstronauts() == cabine.getValue());
        }
    }
}
