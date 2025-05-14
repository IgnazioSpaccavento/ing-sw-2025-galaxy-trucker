package org.example.States.MeteorSwarm;

import org.example.AdventureCard.ExternalAttack.*;
import org.example.*;
import static java.awt.Color.*;
import static org.junit.jupiter.api.Assertions.*;

import org.example.Components.Component;
import org.example.States.DrawCardState;
import org.junit.jupiter.api.*;

import java.awt.*;
import java.util.*;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Direction.*;
import static org.example.EnumerationType.Dimension.*;

import org.example.AdventureCard.*;
import org.example.Components.*;
import org.example.DataStructures.*;
import org.example.Ship.*;


public class DefendSmallMeteorTest {
    Game game;
    Player player1, player2, player3, player4;
    List<MutablePair<Player, Integer>> ranking;
    MeteorSwarm card1;
    Deque<Meteor> smallMeteors;
    private DefendSmallMeteor state;

    @BeforeEach
    void setup() {
        game = new Game();
        game.setLevel(1);
        state = new DefendSmallMeteor(game, FRONT, card1);
    }

    @Test
    void frontCaseTest() {
        // Player 1 can defend thanks to Smooth side ==> defended(0) = 1
        Ship ship1 = new ShipOne();
        ship1.putComponent(6, 7, new BatteryComponent(SMOOTH, UNIVERSAL, UNIVERSAL, UNIVERSAL, 11, 3));
        player1 = new Player("Michele", red, 1);
        player1.setShip(ship1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 4);

        // Player 2 could defend himself thanks to Shield + Battery Component ==> defended(1) = 2
        Ship ship2 = new ShipOne();
        ship2.putComponent(6, 7, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 12));
        ship2.putComponent(6, 6, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 13, 3));
        ship2.putComponent(6, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 116, 3));
        player2 = new Player("Ignazio", yellow, 1);
        player2.setShip(ship2);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);

        // Player 3 can't defend (but numBatteries > 0) ==> defended(2) = 0
        Ship ship3 = new ShipOne();
        ship3.putComponent(6, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
        ship3.putComponent(6, 6, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 15, 3));
        player3 = new Player("Greta", green, 1);
        player3.setShip(ship3);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);

        // Player 4 can't defend (0 batteries) ==> defended(3) = 0
        Ship ship4 = new ShipOne();
        ship4.putComponent(6, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
        player4 = new Player("Selva", blue, 1);
        player4.setShip(ship4);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);

        // Ranking:
        ranking = new ArrayList<>();
        ranking.addFirst(p1);
        ranking.add(p2);
        ranking.add(p3);
        ranking.add(p4);
        game.setRanking(ranking);

        // Meteor lists:
        smallMeteors = new ArrayDeque<>();
        smallMeteors.add(new Meteor(FRONT, SMALL));

        // Card:
        card1 = new MeteorSwarm(smallMeteors, 1, 1);
        card1.playCard(game);

        // Assertions:

        assertInstanceOf(DefendSmallMeteor.class, game.getCurrState());
        DefendSmallMeteor state = (DefendSmallMeteor) game.getCurrState();

        assertEquals(4, state.getReadySize());
        assertEquals(4, state.getDefended().size());
        assertEquals(7, state.getDiceResult().x + state.getDiceResult().y);
        assertFalse(state.allReady());

        assertEquals(1, state.getDefended(0));
        assertEquals(2, state.getDefended(1));
        assertEquals(0, state.getDefended(2));
        assertEquals(0, state.getDefended(3));

        assertEquals(1, state.getReady().getFirst());
        assertEquals(-1, state.getReady().get(1));
        assertEquals(1, state.getReady().get(2));
        assertEquals(1, state.getReady().get(3));


        // Player 1 can't invoke 'ready':
        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> {
            state.ready(player1);
        });
        assertEquals("Already ready!", e1.getMessage());

        // Player 2 can invoke 'ready':
        state.ready(player2);
        assertEquals(1, state.getReady().get(1));
        assertTrue(state.allReady());
        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void rightCaseTest() {
        // Player 1 can defend thanks to Smooth side ==> defended(0) = 1
        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, SMOOTH, UNIVERSAL, 11));
        player1 = new Player("Michele", red, 1);
        player1.setShip(ship1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 4);

        // Player 2 could defend himself thanks to Shield + Battery Component ==> defended(1) = 2
        Ship ship2 = new ShipOne();
        ship2.putComponent(8, 6, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 12));
        ship2.putComponent(8, 7, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 13, 3));
        ship2.putComponent(8, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 116, 3));
        player2 = new Player("Ignazio", yellow, 1);
        player2.setShip(ship2);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);

        // Player 3 can't defend (but numBatteries > 0) ==> defended(2) = 0
        Ship ship3 = new ShipOne();
        ship3.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
        ship3.putComponent(8, 6, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 15, 3));
        player3 = new Player("Greta", green, 1);
        player3.setShip(ship3);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);

        // Player 4 can't defend (0 batteries) ==> defended(3) = 0
        Ship ship4 = new ShipOne();
        ship4.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
        player4 = new Player("Selva", blue, 1);
        player4.setShip(ship4);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);

        // Ranking:
        ranking = new ArrayList<>();
        ranking.addFirst(p1);
        ranking.add(p2);
        ranking.add(p3);
        ranking.add(p4);
        game.setRanking(ranking);

        // Meteor lists:
        smallMeteors = new ArrayDeque<>();
        smallMeteors.add(new Meteor(RIGHT, SMALL));

        // Card:
        card1 = new MeteorSwarm(smallMeteors, 1, 1);
        card1.playCard(game);

        DefendSmallMeteor state = (DefendSmallMeteor) game.getCurrState();
        assertFalse(state.allReady());

        assertEquals(1, state.getDefended(0));
        assertEquals(2, state.getDefended(1));
        assertEquals(0, state.getDefended(2));
        assertEquals(0, state.getDefended(3));

        assertEquals(1, state.getReady().getFirst());
        assertEquals(-1, state.getReady().get(1));
        assertEquals(1, state.getReady().get(2));
        assertEquals(1, state.getReady().get(3));

        // Player 3 can't invoke 'activate' because his 'defended' status is 0:
        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> {
            try {
                // Tenta di eseguire il cast direttamente
                state.activate(player3, (BatteryComponent) ship3.getComponent(8, 6));
            } catch (ClassCastException ex) {
                // Lancia un'eccezione IllegalStateException con il messaggio desiderato
                throw new IllegalStateException("Not your time to choose!");
            }
        });
        assertEquals("Not your time to choose!", e1.getMessage());

        // Player 2 is the only one who can invoke 'activate'
        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 8)).getAvailability());
        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 7)).getAvailability());
        assertEquals(2, state.getDefended(1));
        state.activate(player2, (BatteryComponent) ship2.getComponent(8, 8));
        assertEquals(state.getUsedComponent(player2), ship2.getComponent(8, 8));
        MutablePair<Player, BatteryComponent> pair = new MutablePair(player2, ship2.getComponent(8, 8));
        assertTrue(state.getListUsedComponent().contains(pair));
        assertEquals(2, ((BatteryComponent) ship2.getComponent(8, 8)).getAvailability());
        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 7)).getAvailability());
        assertEquals(1, state.getDefended(1));

        // Player 1 can't invoke 'pass'
        IllegalStateException e2 = assertThrows(IllegalStateException.class, () -> {
            state.pass(player1);
        });
        assertEquals("Not your time to choose!", e2.getMessage());

        // Player 2 can invoke 'pass':
        assertEquals(2, ((BatteryComponent) ship2.getComponent(8, 8)).getAvailability());
        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 7)).getAvailability());
        assertEquals(1, state.getDefended(1));
        state.pass(player2);
        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 8)).getAvailability());
        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 7)).getAvailability());
        MutablePair<Player, BatteryComponent> pair1 = new MutablePair(player2, ship2.getComponent(8, 8));
        assertFalse(state.getListUsedComponent().contains(pair1));
        assertEquals(2, state.getDefended(1));
    }

    @Test
    void backCaseTest() {
        // Player 1 can defend thanks to Smooth side ==> defended(0) = 1
        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, SMOOTH, 11));
        player1 = new Player("Michele", red, 1);
        player1.setShip(ship1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 4);

        // Player 2 could defend himself thanks to Shield + Battery Component ==> defended(1) = 2
        Ship ship2 = new ShipOne();
        Shield shield = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 12);
        shield.shiftClockWise90();
        ship2.putComponent(8, 6, shield);
        ship2.putComponent(8, 7, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 13, 3));
        ship2.putComponent(8, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 116, 3));
        player2 = new Player("Ignazio", yellow, 1);
        player2.setShip(ship2);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);

        // Player 3 can't defend (but numBatteries > 0) ==> defended(2) = 0
        Ship ship3 = new ShipOne();
        ship3.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
        ship3.putComponent(8, 6, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 15, 3));
        player3 = new Player("Greta", green, 1);
        player3.setShip(ship3);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);

        // Player 4 can't defend (0 batteries) ==> defended(3) = 0
        Ship ship4 = new ShipOne();
        ship4.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
        player4 = new Player("Selva", blue, 1);
        player4.setShip(ship4);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);

        // Ranking:
        ranking = new ArrayList<>();
        ranking.addFirst(p1);
        ranking.add(p2);
        ranking.add(p3);
        ranking.add(p4);
        game.setRanking(ranking);

        // Meteor lists:
        smallMeteors = new ArrayDeque<>();
        smallMeteors.add(new Meteor(BACK, SMALL));

        // Card:
        card1 = new MeteorSwarm(smallMeteors, 1, 1);
        card1.playCard(game);


        DefendSmallMeteor state = (DefendSmallMeteor) game.getCurrState();

        assertFalse(state.allReady());

        assertEquals(1, state.getDefended(0));
        assertEquals(2, state.getDefended(1));
        assertEquals(0, state.getDefended(2));
        assertEquals(0, state.getDefended(3));

        assertEquals(1, state.getReady().getFirst());
        assertEquals(-1, state.getReady().get(1));
        assertEquals(1, state.getReady().get(2));
        assertEquals(1, state.getReady().get(3));
    }

    @Test
    void leftCaseTest() {
        // Player 1 can defend thanks to Smooth side ==> defended(0) = 1
        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleEngine(UNIVERSAL, SMOOTH, UNIVERSAL, UNIVERSAL, 11));
        player1 = new Player("Michele", red, 1);
        player1.setShip(ship1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 4);

        // Player 2 could defend himself thanks to Shield + Battery Component ==> defended(1) = 2
        Ship ship2 = new ShipOne();
        Shield shield = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 12);
        shield.shiftClockWise90();
        shield.shiftClockWise90();
        ship2.putComponent(8, 6, shield);
        ship2.putComponent(8, 7, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 13, 3));
        ship2.putComponent(8, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 116, 3));
        player2 = new Player("Ignazio", yellow, 1);
        player2.setShip(ship2);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);

        // Player 3 can't defend (but numBatteries > 0) ==> defended(2) = 0
        Ship ship3 = new ShipOne();
        ship3.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
        ship3.putComponent(8, 6, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 15, 3));
        player3 = new Player("Greta", green, 1);
        player3.setShip(ship3);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);

        // Player 4 can't defend (0 batteries) ==> defended(3) = 0
        Ship ship4 = new ShipOne();
        ship4.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
        player4 = new Player("Selva", blue, 1);
        player4.setShip(ship4);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);

        // Ranking:
        ranking = new ArrayList<>();
        ranking.addFirst(p1);
        ranking.add(p2);
        ranking.add(p3);
        ranking.add(p4);
        game.setRanking(ranking);

        // Meteor lists:
        smallMeteors = new ArrayDeque<>();
        smallMeteors.add(new Meteor(LEFT, SMALL));

        // Card:
        card1 = new MeteorSwarm(smallMeteors, 1, 1);
        card1.playCard(game);

        DefendSmallMeteor state = (DefendSmallMeteor) game.getCurrState();
        assertFalse(state.allReady());

        assertEquals(1, state.getDefended(0));
        assertEquals(2, state.getDefended(1));
        assertEquals(0, state.getDefended(2));
        assertEquals(0, state.getDefended(3));

        assertEquals(1, state.getReady().getFirst());
        assertEquals(-1, state.getReady().get(1));
        assertEquals(1, state.getReady().get(2));
        assertEquals(1, state.getReady().get(3));
    }

    @Test
    void caseEveryOneCanDefend() {
        // Player 1 can defend:
        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, SMOOTH, 11));
        player1 = new Player("Michele", red, 1);
        player1.setShip(ship1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 4);

        // Player 2 can defend:
        Ship ship2 = new ShipOne();
        ship2.putComponent(7, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, SMOOTH, 12));
        player2 = new Player("Ignazio", yellow, 1);
        player2.setShip(ship2);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);

        // Player 3 can defend:
        Ship ship3 = new ShipOne();
        ship3.putComponent(7, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, SMOOTH, 13));
        player3 = new Player("Greta", green, 1);
        player3.setShip(ship3);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);

        // Player 4 can defend:
        Ship ship4 = new ShipOne();
        ship4.putComponent(7, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, SMOOTH, 12));
        player4 = new Player("Selva", blue, 1);
        player4.setShip(ship4);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);

        // Ranking:
        ranking = new ArrayList<>();
        ranking.addFirst(p1);
        ranking.add(p2);
        ranking.add(p3);
        ranking.add(p4);
        game.setRanking(ranking);

        // Meteor lists:
        smallMeteors = new ArrayDeque<>();
        smallMeteors.add(new Meteor(BACK, SMALL));

        // Card:
        card1 = new MeteorSwarm(smallMeteors, 1, 1);
        card1.playCard(game);


        // Assertions:
        assertInstanceOf(DrawCardState.class, game.getCurrState());
        assertTrue(smallMeteors.isEmpty());
    }

    @Test
    public void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.BLACK, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3)));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.BLACK));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoHoldComponent(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoToAdd(player1, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.chooseEngineComponent(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> state.declareCabines(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.declareCannonPower(player1));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 1)));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.declareEnginePower(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleCannon(player1, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1)));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, Color.BLACK, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3)));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, 0, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3), 1, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3)));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player1));
    }
}
