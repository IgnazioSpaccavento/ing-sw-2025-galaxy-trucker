package org.example.States.AbandonedStation;

import org.example.*;
import org.example.AdventureCard.AbandonedStation;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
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


public class CargoStationTest {
    private Game game;
    private AbandonedStation card;
    private List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    void setUp(){
        game = new Game();
        List<Color> cargos = new ArrayList<>();
        cargos.add(red);
        cargos.add(yellow);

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
        ship1.putComponent(7, 8, new CargoHold(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false, 3));
        ship1.putComponent(7, 9, new CargoHold(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, true, 1));

        MutablePair<Player, Integer> player2 = new MutablePair<>(new Player("Barbero", yellow, 1), 3);
        ranking.add(player2);
        Ship ship2 = new ShipOne();
        player2.getKey().setShip(ship2);
        ship2.putComponent(7, 6, new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false));
        ((Cabine)ship2.getComponent(7,6)).setNumAstronauts(2);

        MutablePair<Player, Integer> player3 = new MutablePair<>(new Player("Fedez", blue, 1), 2);
        ranking.add(player3);
        Ship ship3 = new ShipOne();
        player3.getKey().setShip(ship3);
        ship3.putComponent(7, 6, new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false));
        ship3.putComponent(7, 8, new CargoHold(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false, 3));
        ((Cabine)ship3.getComponent(7,6)).setNumAstronauts(2);

    }

    @Test
    void checkReady(){
        card.playCard(game);
        assertInstanceOf(LandStation.class, game.getCurrState());
        LandStation state = (LandStation) game.getCurrState();

        Player p1 = game.getRanking().getFirst().getKey();
        Player p2 = game.getRanking().get(1).getKey();
        //state.land(p1);
        assertInstanceOf(CargoStation.class, game.getCurrState());
        CargoStation state1 = (CargoStation) game.getCurrState();

        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->{state1.ready(p2);});
        assertEquals("Not your turn!", e1.getMessage());

        state1.ready(p1);
        assertEquals(-1, state1.getLandingPlayer());
        // Player 1 lost days ==> last position, position = 1;
        assertEquals(p1, game.getRanking().get(2).getKey());
        assertEquals(1, game.getRanking().get(2).getValue());
        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }


    @Test
    void checkAddCargo(){
        card.playCard(game);
        assertInstanceOf(LandStation.class, game.getCurrState());
        LandStation state = (LandStation) game.getCurrState();
        Player p1 = game.getRanking().getFirst().getKey();
        Player p2 = game.getRanking().get(1).getKey();
        Player p3 = game.getRanking().get(2).getKey();
        //state.land(p1);
        assertInstanceOf(CargoStation.class, game.getCurrState());
        CargoStation state1 = (CargoStation) game.getCurrState();

        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->{state1.addCargo(p3, red, (CargoHold) p3.getShip().getComponent(7, 8));});
        assertEquals("Not your turn!", e1.getMessage());
        IllegalArgumentException e2 = assertThrows(IllegalArgumentException.class, ()->{state1.addCargo(p1, red, (CargoHold) p1.getShip().getComponent(7, 8));});
        assertEquals("Michele, you didn't select a correct cargoHold", e2.getMessage());
        CargoHold hold = (CargoHold) p1.getShip().getComponent(7, 8);
        CargoHold specialHold = (CargoHold) p1.getShip().getComponent(7, 9);
        hold.addCargo(yellow);
        hold.addCargo(green);
        hold.addCargo(blue);
        IllegalArgumentException e3 = assertThrows(IllegalArgumentException.class, ()->{state1.addCargo(p1, yellow, hold);});
        assertEquals("Michele, you didn't select an available cargoHold", e3.getMessage());
        hold.removeCargo(0);
        hold.removeCargo(0);
        hold.removeCargo(0);
        IllegalArgumentException e4 = assertThrows(IllegalArgumentException.class, ()->{state1.addCargo(p1, blue, hold);});
        assertEquals("Michele, you didn't select a correct color", e4.getMessage());

        assertTrue(card.getCargoList().contains(yellow));
        state1.addCargo(p1, yellow, hold);
        assertEquals(yellow, hold.getCargo().getFirst());
        assertFalse(card.getCargoList().contains(yellow));

        assertTrue(card.getCargoList().contains(red));
        state1.addCargo(p1, red, specialHold);
        assertEquals(red, specialHold.getCargo().getFirst());
        assertFalse(card.getCargoList().contains(red));
    }

    @Test
    void checkRemoveCargo(){
        card.playCard(game);
        assertInstanceOf(LandStation.class, game.getCurrState());
        LandStation state = (LandStation) game.getCurrState();
        Player p1 = game.getRanking().getFirst().getKey();
        Player p2 = game.getRanking().get(1).getKey();
        Player p3 = game.getRanking().get(2).getKey();
        //state.land(p1);
        assertInstanceOf(CargoStation.class, game.getCurrState());
        CargoStation state1 = (CargoStation) game.getCurrState();

        CargoHold hold = (CargoHold) p1.getShip().getComponent(7, 8);


        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->{state1.addCargo(p3, yellow, (CargoHold) p3.getShip().getComponent(7, 8));});
        assertEquals("Not your turn!", e1.getMessage());
        IllegalArgumentException e2 = assertThrows(IllegalArgumentException.class, ()->{state1.removeCargo(p1, yellow, hold);});
        assertEquals("MicheleThe CargoHold that you selected don't contains that cargo", e2.getMessage());

        state1.addCargo(p1, yellow, hold);
        assertTrue(hold.getCargo().contains(yellow));
        assertFalse(card.getCargoList().contains(yellow));
        state1.removeCargo(p1, yellow, hold);
        assertFalse(hold.getCargo().contains(yellow));
        assertTrue(card.getCargoList().contains(yellow));


    }




}
