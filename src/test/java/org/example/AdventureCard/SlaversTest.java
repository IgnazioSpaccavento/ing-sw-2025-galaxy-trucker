package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

class SlaversTest {
    private Slavers slavers;
    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game();
        slavers = new Slavers(3, 2, 10, 5, 1, 2);
    }

    @Test
    void testShowCard() {
        assertEquals("Slavers!", slavers.showCard());
    }

    @Test
    void testShowInfo() {
        assertEquals("POI LO SISTEMO", slavers.showInfo());
    }

    @Test
    void testPlayCardInitializesPhasesCorrectly() {
        slavers.playCard(game);
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName(), "La fase iniziale dovrebbe essere DefeatSlaversState.");
    }

    @Test
    void testNextStateWhenDefeated() {
        slavers.playCard(game);
        slavers.setDefeat(1);
        slavers.nextState();
        assertEquals("ChooseToAttackState", game.getCurrState().getClass().getSimpleName(), "Quando defeat è 1, la fase dovrebbe essere DefeatSlaversState.");
    }

    @Test
    void testNextStateWhenNotDefeated() {
        slavers.playCard(game);
        slavers.setDefeat(0);
        slavers.nextState();
        assertEquals("DefeatSlaversState", game.getCurrState().getClass().getSimpleName(), "Quando defeat è 0, la fase dovrebbe essere ChooseToAttackState.");
    }

    @Test
    void testNextPlayerAdvancesCorrectly() {
        slavers.playCard(game);
        slavers.nextPlayer();
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    void testNextPlayerEnd() {
        Player player1 = new Player("Giovanni", Color.RED, 1);
        Player player2 = new Player("Allegra", Color.GREEN, 1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        slavers.playCard(game);
        slavers.nextPlayer();
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
        slavers.nextPlayer();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

}