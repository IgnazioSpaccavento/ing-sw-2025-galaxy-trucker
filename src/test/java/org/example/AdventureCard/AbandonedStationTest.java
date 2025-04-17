package org.example.AdventureCard;
import org.example.*;
import org.example.DataStructures.MutablePair;
import org.example.States.DrawCardState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AbandonedStationTest {
    private Game game;
    private AbandonedStation card;
    private List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    void setUp(){
        // Game initialization
        MutablePair<Player, Integer> player1 = new MutablePair<>(new Player("Michele", Color.RED, 1), 0);
        ranking = new ArrayList<>();
        ranking.add(player1);
        game = new Game();
        game.setRanking(ranking);

        // Card initialization:
        List<Color> cargos = new ArrayList<>();
        cargos.add(Color.RED);
        cargos.add(Color.GREEN);
        cargos.add(Color.BLUE);
        card = new AbandonedStation(5, 1, cargos, 3, 1);
    }

    @Test
    void testPlayCard(){

    }


}