package org.example.States.Pirates;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.example.EnumerationType.Dimension.BIG;
import static org.example.EnumerationType.Direction.FRONT;
import static org.junit.jupiter.api.Assertions.*;

public class ChooseToAttackStateTest {
    private Game game;
    private Pirates pirates;
    private ChooseToAttackState state;
    private Player player1;
    private Player player2;
    List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    public void setup() {
        game = new Game(1);
        CannonFire fire = new CannonFire(FRONT, BIG);
        pirates = new Pirates(2, 3, Arrays.asList(fire), 5, 1, 2);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        state = new ChooseToAttackState(game, pirates, 0, 3, 5);
        pirates.playCard(game);
    }

    @Test
    public void testPassWithWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> {
            state.pass(player2);
        });
    }

    @Test
    public void testPassWithCorrectPlayerCallsEndCard() {
        pirates.nextState();
        state.pass(player1);
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    public void testReadyWithWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> {
            state.ready(player2);
        });
    }

    @Test
    public void testReadyWithCorrectPlayerCallsNextState() {
        pirates.nextState();
        state.ready(player1);
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }
}
