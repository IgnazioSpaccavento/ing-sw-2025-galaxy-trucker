package org.example;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AbandonedStation;
import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.OpenSpace;
import org.example.DataStructures.MutablePair;
import org.example.States.AbandonedStation.AbandonedStationState;
import org.example.States.AbandonedStation.CargoStation;
import org.example.States.AbandonedStation.LandStation;
import org.example.States.DrawCardState;
import org.example.States.OpenSpace.ActivateEngineState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameTest {
    private Game game;
    private Player p1, p2, p3, p4;
    private List<Color> cargos;

    @BeforeEach
    void setUp(){
        game = new Game(1);
        p1 = new Player("Michele", Color.RED, 1);
        p2 = new Player("Ignazio", Color.GREEN, 1);
        p3 = new Player("Greta", Color.BLUE, 1);
        p4 = new Player("Selva", Color.YELLOW, 1);
        MutablePair<Player, Integer> player1 = new MutablePair<>(p1, 1);
        MutablePair<Player, Integer> player2 = new MutablePair<>(p2, 2);
        MutablePair<Player, Integer> player3 = new MutablePair<>(p3, 3);
        MutablePair<Player, Integer> player4 = new MutablePair<>(p4, 4);
        game.getRanking().add(0, player1);
        game.getRanking().add(1, player2);
        game.getRanking().add(2, player3);
        game.getRanking().add(3, player4);


        this.cargos = new ArrayList<>();
        cargos.add(Color.RED);
        game.getDeck().push(new OpenSpace(2, 1));
        game.getDeck().push(new AbandonedStation(5, 1, cargos, 3, 1));

        game.setNewGameState(new DrawCardState(game));
    }

    @Test
    void checkConstructor() {
        // Check ranking initialization:
        assertNotNull(game.getRanking());
        assertEquals(game.getRanking().get(0).getKey(), p1);
        assertEquals(game.getRanking().get(1).getKey(), p2);
        assertNotEquals(game.getRanking().get(3).getKey(), p3);

        // Check deck initialization:
        assertTrue(game.getCurrState() instanceof DrawCardState);
        assertTrue(game.getDeck().peek() instanceof AbandonedStation);
        game.getDeck().pop();
        assertTrue(game.getDeck().peek() instanceof OpenSpace);
        game.getDeck().pop();
        assertTrue(game.getDeck().isEmpty());

        // Check level initialization:
        assertEquals(game.getLevel(), 1);
    }

    @Test
    void checkSetGameState(){
        game.setNewGameState(new CargoStation(game, new AbandonedStation(5, 2, this.cargos, 3, 1), cargos));
        assertInstanceOf(CargoStation.class, game.getCurrState());

        game.setNewGameState(new ActivateEngineState(game, new OpenSpace(2, 1)));
        assertInstanceOf(ActivateEngineState.class, game.getCurrState());
    }

    @Test
    void checkGetPlayerIndex(){
        assertEquals(0, game.getPlayerIndex(p1));
        assertEquals(1, game.getPlayerIndex(p2));
    }

    @Test
    void checkStepBack(){



    }


}