package org.example.AdventureCard;
import org.example.*;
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

public class AbandonedStationTest {
    private Game game;
    private AbandonedStation card;
    private List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    void setUp(){
        // Game initialization
        MutablePair<Player, Integer> player1 = new MutablePair<>(new Player("Michele", red, 1), 1);
        ranking = new ArrayList<>();
        ranking.add(player1);
        game = new Game();
        game.setRanking(ranking);

        // Card initialization:
        List<Color> cargos = new ArrayList<>();
        cargos.add(Color.RED);
        cargos.add(Color.GREEN);
        cargos.add(Color.BLUE);
        card = new AbandonedStation(1, 1, cargos, 3, 1);
    }

    @Test
    void testShowCard() {
        assertEquals("Abandoned Station!", card.showCard());
    }

    @Test
    void testShowInfo() {
        assertEquals("You need (don't lose): " + 1 + " astronauts!\n" + "You lose: " + card.getLostDays() + " days of flight!\n" + "You can have: " + card.getCargoList() + "!\n", card.showInfo());
    }

    @Test
    void testPlayCard(){
        card.playCard(this.game);
        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void testPhases(){
        MutablePair<Player, Integer> player2 = new MutablePair<>(new Player("Lorna", green, 1), 2);
        ranking.add(player2);
        Ship ship2 = new ShipOne();
        player2.getKey().setShip(ship2);
        Cabine cabine = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        ship2.putComponent(7, 6, cabine);
        ((Cabine)ship2.getComponent(7, 6)).setNumAstronauts(2);


        card.playCard(game);
        assertInstanceOf(LandStation.class, game.getCurrState());
        card.nextState();
        assertInstanceOf(CargoStation.class, game.getCurrState());
        card.nextState();
        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void getLostDaysTest(){
        assertEquals(1, card.getLostDays());
    }


}