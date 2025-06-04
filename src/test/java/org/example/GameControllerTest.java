package org.example;

import org.example.DataStructures.MutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GameControllerTest {
    private Game game;
    private Player player1;
    List<MutablePair<Player, Integer>> ranking;


    @BeforeEach
    void setUp() {
        game = new Game();
        game.setLevel(1);
        player1 = new Player("Giovanni", Color.RED, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 1));
        game.setRanking(ranking);
    }

    @Test
    void testDrawCard() {

    }

    @Test
    void testDeclareCannonPowerSmugglers() {

    }


}