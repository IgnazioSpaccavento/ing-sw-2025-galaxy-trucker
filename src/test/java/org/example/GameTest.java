package org.example;

import org.example.Components.Cabine;
import org.example.DataStructures.MutablePair;
import org.example.Ship.ShipOne;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import static org.junit.jupiter.api.Assertions.*;

public class GameTest {
    private Game game;
    private Player player1;
    private Player player2;
    List<MutablePair<Player, Integer>> ranking;


    @BeforeEach
    public void setUp() {
        game = new Game();
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        player1.setShip(new ShipOne());
        player2.setShip(new ShipOne());
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 1));
        ranking.add(new MutablePair<>(player2, 2));
        game.setRanking(ranking);
    }

    @Test
    public void testAddPlayersAndSetRanking() {
        assertEquals(2, game.getRanking().size());
        assertEquals(player1, game.getRanking().getFirst().getKey());
        assertEquals(1, game.getRanking().getFirst().getValue());
    }

    @Test
    public void testStepForward() {
        game.stepForward(player1, 1);
        assertEquals(3, game.getRanking().getFirst().getValue());
    }

    @Test
    public void testStepBack() {
        game.stepBack(player1, 1);
        assertEquals(2, game.getRanking().getFirst().getValue());
    }

    @Test
    public void testStepForwardGroup() {
        game.stepForwardGroup(List.of(1, 2));
        assertEquals(5, game.getRanking().get(0).getValue());
        assertEquals(3, game.getRanking().get(1).getValue());
    }

    @Test
    public void testGetMinAstronautPlayer() {
        Cabine cabin1 = new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, true);
        Cabine cabin2 = new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 2, true);
        cabin1.setNumAstronauts(0);
        cabin2.setNumAstronauts(2);
        player1.getShip().putComponent(0, 0, cabin1);
        player2.getShip().putComponent(0, 0, cabin2);
        assertEquals(player2, game.getMinAstronautPlayer());
    }


    @Test
    public void testGetPlayerIndex() {
        assertEquals(0, game.getPlayerIndex(player1));
        assertEquals(1, game.getPlayerIndex(player2));
    }

    @Test
    public void testSetAndGetDeck() {
        Stack<org.example.AdventureCard.AdventureCard> deck = new Stack<>();
        game.setDeck(deck);
        assertEquals(deck, game.getDeck());
    }

    @Test
    public void testColorAssignment() {
        Color c1 = game.getFirstAvailableColor();
        Color c2 = game.getFirstAvailableColor();
        assertNotEquals(c1, c2);
    }

    @Test
    public void testGetPlayerFromNickname() {
        assertEquals(player2, game.getPlayerFromNickname("Allegra"));
    }

    @Test
    public void testGetPlayerFromNicknameError() {
        assertThrows(IllegalStateException.class, () -> game.getPlayerFromNickname("Gigi"));
    }

    @Test
    public void testSetNumPlayersValid() {
        game.setNumPlayers(3);
        assertEquals(3, game.getNumPlayers());
    }

    @Test
    public void testSetNumPlayersInvalid() {
        assertThrows(IllegalArgumentException.class, () -> game.setNumPlayers(1));
        assertThrows(IllegalArgumentException.class, () -> game.setNumPlayers(5));
    }
}
