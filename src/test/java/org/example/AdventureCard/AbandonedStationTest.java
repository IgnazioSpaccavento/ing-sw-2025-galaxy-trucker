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
    private Player p1;
    private Player p2;
    private Player p3;
    private Player p4;
    private GameState state;
    private AdventureCard card;

    @BeforeEach
    void setUp(){
        // Game initialization
        MutablePair<Player, Integer> player1 = new MutablePair<>(new Player("Michele", Color.RED, 1), 0);
        MutablePair<Player, Integer> player2 = new MutablePair<>(new Player("Alessandro", Color.GREEN, 1), 2);
        MutablePair<Player, Integer> player3 = new MutablePair<>(new Player("Greta", Color.YELLOW, 1), 3);
        MutablePair<Player, Integer> player4 = new MutablePair<>(new Player("Ignazio", Color.BLUE, 1), 4);
        game = new Game(1);
        game.getRanking().add(0, player1);
        game.getRanking().add(1, player2);
        game.getRanking().add(2, player3);
        game.getRanking().add(3, player4);
        game.getDeck().push(card);
        game.setNewGameState(new DrawCardState(game));

        // Players initialization:
        p1 = player1.getKey();
        p2 = player1.getKey();
        p3 = player1.getKey();
        p4 = player1.getKey();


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