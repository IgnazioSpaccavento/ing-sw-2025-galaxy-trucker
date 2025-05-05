package org.example.States.AbandonedStation;
import org.example.*;
import org.example.AdventureCard.AbandonedStation;
import org.example.Components.Cabine;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.Ship.ShipTwo;
import org.example.States.AbandonedStation.CargoStation;
import org.example.States.AbandonedStation.LandStation;
import org.example.States.DrawCardState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static java.awt.Color.*;
import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;


public class LandStationTest {
    private Game game;
    private AbandonedStation card;
    private List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    void setup(){
        game = new Game();
        List<Color> cargos = new ArrayList<>();
        cargos.add(red);
        cargos.add(Color.yellow);

        card = new AbandonedStation(1, 1, cargos, 32, 1);
        ranking = new ArrayList<>();
        game.setRanking(ranking);

        // Player 1:
        MutablePair<Player, Integer> player1 = new MutablePair<>(new Player("Michele", red, 1), 4);
        ranking.add(player1);
        Ship ship1 = new ShipOne();
        player1.getKey().setShip(ship1);
        Cabine cabine = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        ship1.putComponent(7, 6, cabine);
        ((Cabine)ship1.getComponent(7,6)).setNumAstronauts(2);

        // Player 2:
        MutablePair<Player, Integer> player2 = new MutablePair<>(new Player("Barbero", green, 1), 2);
        ranking.add(player2);
        Ship ship2 = new ShipOne();
        player2.getKey().setShip(ship2);
    }

    @Test
    void check0(){
        card.playCard(game);
        assertInstanceOf(LandStation.class, game.getCurrState());
        LandStation state = (LandStation) game.getCurrState();

        //state.land(ranking.getFirst().getKey());
        assertEquals(0, state.getLandingPlayer());
        assertInstanceOf(CargoStation.class, game.getCurrState());
    }

    @Test
    void check1(){
        card.playCard(game);
        assertInstanceOf(LandStation.class, game.getCurrState());
        LandStation state = (LandStation) game.getCurrState();

        //IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->{state.land(ranking.get(1).getKey());});
        //assertEquals("Barbero isn't your turn now", e1.getMessage());
    }

    @Test
    void check2(){
        card.playCard(game);
        assertInstanceOf(LandStation.class, game.getCurrState());
        LandStation state = (LandStation) game.getCurrState();

        state.pass(ranking.getFirst().getKey());

        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void check3(){
        card.playCard(game);
        assertInstanceOf(LandStation.class, game.getCurrState());
        LandStation state = (LandStation) game.getCurrState();

        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->{state.pass(ranking.get(1).getKey());});
        assertEquals("Barbero isn't your turn now", e1.getMessage());
    }






}
