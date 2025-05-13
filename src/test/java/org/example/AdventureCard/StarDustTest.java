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
        game = new Game();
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
    void testShowCard() {
        assertEquals("Stardust!", starDust.showCard());
    }

    @Test
    void testShowInfo() {
        assertEquals("POI LO SISTEMO", starDust.showInfo());
    }

    @Test
    void testPlayerStepsBackBasedOnExposedConnectors() {
        Component[][] matrix = player.getShip().getShipMatrix();

        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                matrix[i][j] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1);
            }
        }

        matrix[5][5] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1);

        // RIGHT → LEFT = SINGLE → covers type == SINGLE
        matrix[5][6] = new DoubleCannon(SMOOTH, ConnectionType.SINGLE, SMOOTH, SMOOTH, 200);

        // LEFT → RIGHT = DOUBLE → covers type == DOUBLE
        matrix[5][4] = new DoubleCannon(ConnectionType.DOUBLE, SMOOTH, SMOOTH, SMOOTH, 201);

        // BOTTOM → BACK = UNIVERSAL → covers type == UNIVERSAL
        matrix[6][5] = new DoubleCannon(SMOOTH, SMOOTH, SMOOTH, ConnectionType.UNIVERSAL, 202);

        // TOP → FRONT = SMOOTH → covers a false case
        matrix[4][5] = new DoubleCannon(SMOOTH, SMOOTH, ConnectionType.SMOOTH, SMOOTH, 203);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 0));
        game.setRanking(ranking);

        starDust.playCard(game);

        int stepsBack = game.getRanking().get(0).getValue();
        assertEquals(-3, stepsBack, "Il giocatore dovrebbe essere arretrato di 3 passi (escluso SMOOTH).");
    }
    
    @Test
    void testPlayerDoesNotStepBackWhenNoExposedConnectors() {
        Ship ship = player.getShip();
        Component[][] matrix = ship.getShipMatrix();

        // Un componente non vuoto con connettori NON validi (tutti SMOOTH)
        matrix[4][4] = new DoubleCannon(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 101); // isEmpty == false, ma nessun connettore valido

        // Una cella vuota adiacente a un componente con connettori NON validi
        matrix[5][5] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1);
        matrix[5][6] = new DoubleCannon(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 102); // Nessun connettore valido

        // 👇 Aggiunto per forzare ramo false di isConnector()
        matrix[5][4] = new DoubleCannon(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 103);

        // Cella vuota con ID -2 per coprire entrambi i rami di isEmpty()
        matrix[6][6] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -2);

        // Tutte le altre celle vuote
        for (int r = 0; r < matrix.length; r++) {
            for (int c = 0; c < matrix[r].length; c++) {
                if ((r != 4 || c != 4) && (r != 5 || c != 5) && (r != 5 || c != 6)
                        && (r != 5 || c != 4) && (r != 6 || c != 6)) {
                    matrix[r][c] = new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1);
                }
            }
        }

        starDust.playCard(game);

        int stepsBack = game.getRanking().get(0).getValue();
        assertEquals(0, stepsBack, "Il giocatore NON dovrebbe essere arretrato.");
    }

}
