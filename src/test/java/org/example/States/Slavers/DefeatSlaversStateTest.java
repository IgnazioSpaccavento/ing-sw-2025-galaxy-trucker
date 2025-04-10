package org.example.States.Slavers;

import org.example.Components.Cabine;
import org.example.Game;
import org.example.Player;
import org.example.AdventureCard.Slavers;
import org.example.States.Slavers.DefeatSlaversState;
import org.example.DataStructures.MutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class DefeatSlaversStateTest {

    private Game game;
    private Slavers slavers;
    private DefeatSlaversState state;
    private Player player1;
    private Player player2;
    private Cabine cabine;
    private List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    public void setup() {
        game = new Game(1);
        slavers = new Slavers(2, 2, 2, 2, 2, 1);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        cabine = new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL,1, false);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        player1.getShip().putComponent(1, 1, cabine);
        state = new DefeatSlaversState(game, slavers, 0, 1);
        slavers.playCard(game);
        slavers.setDefeat(0);
        slavers.nextState();
    }

    @Test
    public void testRemoveAstronautWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player2, cabine));
    }

    @Test
    public void testRemoveAstronautRemovesOne() {
        cabine.addAstronaut();
        assertEquals(1, cabine.getNumAstronauts());
        state.removeAstronaut(player1, cabine);
        assertEquals(0, cabine.getNumAstronauts());
    }

    @Test
    public void testRemoveAstronautThrowsIfEmpty() {
        assertThrows(IllegalArgumentException.class, () -> state.removeAstronaut(player1, cabine));
    }

    @Test
    public void testAddAstronautWrongPlayer() {
        cabine.addAstronaut();
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player2, cabine));
    }

    @Test
    public void testAddAstronautAddsBack() {
        cabine.addAstronaut();
        state.removeAstronaut(player1, cabine);
        state.addAstronaut(player1, cabine);
        assertEquals(1, cabine.getNumAstronauts());
    }

    @Test
    public void testAddAstronautThrowsIfNoneRemoved() {
        cabine.addAstronaut();
        assertThrows(IllegalArgumentException.class, () -> state.addAstronaut(player1, cabine));
    }

    @Test
    public void testAddAstronautThrowsIfCabinIsFull() {
        cabine.addAstronaut();
        cabine.addAstronaut();
        state.removeAstronaut(player1, cabine);
        cabine.addAstronaut();
        assertThrows(IllegalArgumentException.class, () -> state.addAstronaut(player1, cabine));
    }

    @Test
    public void testReadyProceedsIfCorrectlyRemoved() {
        cabine.addAstronaut();
        state.removeAstronaut(player1, cabine);
        assertDoesNotThrow(() -> state.ready(player1));
    }

    @Test
    public void testReadyThrowsIfNotEnoughRemoved() {
        cabine.addAstronaut();
        assertThrows(IllegalStateException.class, () -> state.ready(player1));
    }

    @Test
    public void testReadyThrowsIfWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.ready(player2));
    }
}
