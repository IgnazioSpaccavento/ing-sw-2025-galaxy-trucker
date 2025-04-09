package org.example.AdventureCard;

import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.Empty;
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

import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.junit.jupiter.api.Assertions.*;

class StarDustTest {

    private Game game;
    private StarDust starDust;
    private Player player;

    @BeforeEach
    void setUp() {
        game = new Game(1);
        starDust = new StarDust(3, 1);

        player = new Player("TestPlayer", Color.RED, 1);
        Ship ship = player.getShip();
        Component[][] matrix = ship.getShipMatrix();

        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                matrix[i][j] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1);
            }
        }

        Component exposedComponent = new DoubleCannon(ConnectionType.SINGLE, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 100);
        matrix[5][5] = exposedComponent;
        matrix[5][6] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 0));
        game.setRanking(ranking);
    }

    @Test
    void testPlayerStepsBackBasedOnExposedConnectors() {
        starDust.playCard(game);

        int stepsBack = game.getRanking().get(0).getValue();
        assertEquals(-1, stepsBack, "Il giocatore dovrebbe essere arretrato di 1 passo.");
    }

    @Test
    void testPlayerDoesNotStepBackWhenNoExposedConnectors() {
        Ship ship = player.getShip();
        ship.getShipMatrix()[5][5] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1);;

        starDust.playCard(game);

        int stepsBack = game.getRanking().get(0).getValue();
        assertEquals(0, stepsBack, "Il giocatore NON dovrebbe essere arretrato.");
    }
}
