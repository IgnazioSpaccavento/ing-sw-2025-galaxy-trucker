package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SmugglersTest {
    private Smugglers smugglers;
    private Game game;
    Player player1;
    Player player2;
    List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    void setUp() {
        game = new Game();
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        smugglers = new Smugglers(2, 3, Arrays.asList(Color.RED, Color.BLUE), 5, 1, 2);
    }

    @Test
    void testShowCard() {
        assertEquals("Smugglers!", smugglers.showCard());
    }

    @Test
    void testShowInfo() {
        assertEquals("POI LO SISTEMO", smugglers.showInfo());
    }

    @Test
    void testPlayCardInitializesPhasesCorrectly() {
        smugglers.playCard(game);
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    void testNextStateTransitionsCorrectlyWhenDefeated() {
        smugglers.setDefeat(1);
        smugglers.setFinishChoose(0);
        smugglers.playCard(game);
        smugglers.nextState();
        assertEquals("ChooseToAttackState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    void testNextStateTransitionsCorrectlyWhenDefeatedAndFinishChoose() {
        smugglers.playCard(game);
        smugglers.setDefeat(1);
        smugglers.nextState();
        smugglers.setFinishChoose(1);
        smugglers.nextState();
        assertEquals("VictorySmugglersState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    void testNextStateTransitionsCorrectlyWhenNotDefeated() {
        smugglers.setDefeat(0);
        smugglers.playCard(game);
        smugglers.nextState();
        assertEquals("DefeatSmugglersState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    void testNextPlayerAdvancesCorrectly() {
        smugglers.playCard(game);
        smugglers.nextPlayer();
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
        smugglers.playCard(game);
        smugglers.nextPlayer();
        smugglers.nextPlayer();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    void testEndCardCallsDrawCardState() {
        smugglers.playCard(game);
        smugglers.endCard();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

}