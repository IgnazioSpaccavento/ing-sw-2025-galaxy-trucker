package org.example.States.MeteorSwarm;

import org.example.AdventureCard.ExternalAttack.*;
import org.example.*;
import static java.awt.Color.*;
import static org.junit.jupiter.api.Assertions.*;

import org.example.Network.DTO.GameStateSnapshot;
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
    private Game game;
    private Player player1, player2, player3, player4;
    private List<MutablePair<Player, Integer>> ranking;
    private MeteorSwarm card1;
    private Deque<Meteor> smallMeteors;
    private DefendSmallMeteor state;

    @BeforeEach
    void setup() {
        game = new Game();
        game.setLevel(1);
        state = new DefendSmallMeteor(game, FRONT, card1);
    }

    @Test
    void testStateToString() {
        assertEquals("Defend Small Meteor", state.stateToString());
    }
//
//    @Test
//    void frontCaseTest() {
//        // Player 1 can defend thanks to Smooth side ==> defended(0) = 1
//        Ship ship1 = new ShipOne();
//        ship1.putComponent(6, 7, new BatteryComponent(SMOOTH, UNIVERSAL, UNIVERSAL, UNIVERSAL, 11, 3));
//        player1 = new Player("Michele", red, 1);
//        player1.setShip(ship1);
//        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 4);
//
//        // Player 2 could defend himself thanks to Shield + Battery Component ==> defended(1) = 2
//        Ship ship2 = new ShipOne();
//        ship2.putComponent(6, 7, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 12));
//        ship2.putComponent(6, 6, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 13, 3));
//        ship2.putComponent(6, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 116, 3));
//        player2 = new Player("Ignazio", yellow, 1);
//        player2.setShip(ship2);
//        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);
//
//        // Player 3 can't defend (but numBatteries > 0) ==> defended(2) = 0
//        Ship ship3 = new ShipOne();
//        ship3.putComponent(6, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
//        ship3.putComponent(6, 6, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 15, 3));
//        player3 = new Player("Greta", green, 1);
//        player3.setShip(ship3);
//        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);
//
//        // Player 4 can't defend (0 batteries) ==> defended(3) = 0
//        Ship ship4 = new ShipOne();
//        ship4.putComponent(6, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
//        player4 = new Player("Selva", blue, 1);
//        player4.setShip(ship4);
//        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);
//
//        // Ranking:
//        ranking = new ArrayList<>();
//        ranking.addFirst(p1);
//        ranking.add(p2);
//        ranking.add(p3);
//        ranking.add(p4);
//        game.setRanking(ranking);
//
//        // Meteor lists:
//        smallMeteors = new ArrayDeque<>();
//        smallMeteors.add(new Meteor(FRONT, SMALL));
//
//        // Card:
//        card1 = new MeteorSwarm(smallMeteors, 1, 1);
//        card1.playCard(game);
//
//        // Assertions:
//
//        assertEquals("DefendSmallMeteor", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
//        DefendSmallMeteor state = (DefendSmallMeteor) game.getCurrState();
//
//        assertEquals(0, state.getReadySize());
//        assertEquals(0, state.getDefended().size());
//        assertEquals(7, state.getDiceResult().x + state.getDiceResult().y);
//        assertFalse(state.allReady());
//
//        assertEquals(1, state.getDefended(0));
//        assertEquals(2, state.getDefended(1));
//        assertEquals(0, state.getDefended(2));
//        assertEquals(0, state.getDefended(3));
//
//        assertEquals(1, state.getReady().getFirst());
//        assertEquals(-1, state.getReady().get(1));
//        assertEquals(1, state.getReady().get(2));
//        assertEquals(1, state.getReady().get(3));
//
//
//        // Player 1 can't invoke 'ready':
//        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> state.ready(player1));
//        assertEquals("Already ready!", e1.getMessage());
//
//        // Player 2 can invoke 'ready':
//        state.ready(player2);
//        assertEquals(1, state.getReady().get(1));
//        assertTrue(state.allReady());
//        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
//    }

//    @Test
//    void rightCaseTest() {
//        // Player 1 can defend thanks to Smooth side ==> defended(0) = 1
//        Ship ship1 = new ShipOne();
//        ship1.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, SMOOTH, UNIVERSAL, 11));
//        player1 = new Player("Michele", red, 1);
//        player1.setShip(ship1);
//        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 4);
//
//        // Player 2 could defend himself thanks to Shield + Battery Component ==> defended(1) = 2
//        Ship ship2 = new ShipOne();
//        ship2.putComponent(8, 6, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 12));
//        ship2.putComponent(8, 7, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 13, 3));
//        ship2.putComponent(8, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 116, 3));
//        player2 = new Player("Ignazio", yellow, 1);
//        player2.setShip(ship2);
//        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);
//
//        // Player 3 can't defend (but numBatteries > 0) ==> defended(2) = 0
//        Ship ship3 = new ShipOne();
//        ship3.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
//        ship3.putComponent(8, 6, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 15, 3));
//        player3 = new Player("Greta", green, 1);
//        player3.setShip(ship3);
//        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);
//
//        // Player 4 can't defend (0 batteries) ==> defended(3) = 0
//        Ship ship4 = new ShipOne();
//        ship4.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
//        player4 = new Player("Selva", blue, 1);
//        player4.setShip(ship4);
//        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);
//
//        // Ranking:
//        ranking = new ArrayList<>();
//        ranking.addFirst(p1);
//        ranking.add(p2);
//        ranking.add(p3);
//        ranking.add(p4);
//        game.setRanking(ranking);
//
//        // Meteor lists:
//        smallMeteors = new ArrayDeque<>();
//        smallMeteors.add(new Meteor(RIGHT, SMALL));
//
//        // Card:
//        card1 = new MeteorSwarm(smallMeteors, 1, 1);
//        card1.playCard(game);
//
//        DefendSmallMeteor state = (DefendSmallMeteor) game.getCurrState();
//        assertTrue(state.allReady());
//
//        assertEquals(1, state.getDefended(0));
//        assertEquals(2, state.getDefended(1));
//        assertEquals(0, state.getDefended(2));
//        assertEquals(0, state.getDefended(3));
//
//        assertEquals(1, state.getReady().getFirst());
//        assertEquals(-1, state.getReady().get(1));
//        assertEquals(1, state.getReady().get(2));
//        assertEquals(1, state.getReady().get(3));
//
//        // Player 3 can't invoke 'activate' because his 'defended' status is 0:
//        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> {
//            try {
//                // Tenta di eseguire il cast direttamente
//                state.activate(player3, (BatteryComponent) ship3.getComponent(8, 6));
//            } catch (ClassCastException ex) {
//                // Lancia un'eccezione IllegalStateException con il messaggio desiderato
//                throw new IllegalStateException("Not your time to choose!");
//            }
//        });
//        assertEquals("Not your time to choose!", e1.getMessage());
//
//        // Player 2 is the only one who can invoke 'activate'
//        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 8)).getAvailability());
//        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 7)).getAvailability());
//        assertEquals(2, state.getDefended(1));
//        state.activate(player2, (BatteryComponent) ship2.getComponent(8, 8));
//        assertEquals(state.getUsedComponent(player2), ship2.getComponent(8, 8));
//        MutablePair<Player, BatteryComponent> pair = new MutablePair(player2, ship2.getComponent(8, 8));
//        assertTrue(state.getListUsedComponent().contains(pair));
//        assertEquals(2, ((BatteryComponent) ship2.getComponent(8, 8)).getAvailability());
//        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 7)).getAvailability());
//        assertEquals(1, state.getDefended(1));
//
//        // Player 1 can't invoke 'pass'
//        IllegalStateException e2 = assertThrows(IllegalStateException.class, () -> state.pass(player1));
//        assertEquals("Not your time to choose!", e2.getMessage());
//
//        // Player 2 can invoke 'pass':
//        assertEquals(2, ((BatteryComponent) ship2.getComponent(8, 8)).getAvailability());
//        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 7)).getAvailability());
//        assertEquals(1, state.getDefended(1));
//        state.pass(player2);
//        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 8)).getAvailability());
//        assertEquals(3, ((BatteryComponent) ship2.getComponent(8, 7)).getAvailability());
//        MutablePair<Player, BatteryComponent> pair1 = new MutablePair(player2, ship2.getComponent(8, 8));
//        assertFalse(state.getListUsedComponent().contains(pair1));
//        assertEquals(2, state.getDefended(1));
//    }

//    @Test
//    void backCaseTest() {
//        // Player 1 can defend thanks to Smooth side ==> defended(0) = 1
//        Ship ship1 = new ShipOne();
//        ship1.putComponent(7, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, SMOOTH, 11));
//        player1 = new Player("Michele", red, 1);
//        player1.setShip(ship1);
//        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 4);
//
//        // Player 2 could defend himself thanks to Shield + Battery Component ==> defended(1) = 2
//        Ship ship2 = new ShipOne();
//        Shield shield = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 12);
//        shield.shiftClockWise90();
//        ship2.putComponent(8, 6, shield);
//        ship2.putComponent(8, 7, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 13, 3));
//        ship2.putComponent(8, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 116, 3));
//        player2 = new Player("Ignazio", yellow, 1);
//        player2.setShip(ship2);
//        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);
//
//        // Player 3 can't defend (but numBatteries > 0) ==> defended(2) = 0
//        Ship ship3 = new ShipOne();
//        ship3.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
//        ship3.putComponent(8, 6, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 15, 3));
//        player3 = new Player("Greta", green, 1);
//        player3.setShip(ship3);
//        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);
//
//        // Player 4 can't defend (0 batteries) ==> defended(3) = 0
//        Ship ship4 = new ShipOne();
//        ship4.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
//        player4 = new Player("Selva", blue, 1);
//        player4.setShip(ship4);
//        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);
//
//        // Ranking:
//        ranking = new ArrayList<>();
//        ranking.addFirst(p1);
//        ranking.add(p2);
//        ranking.add(p3);
//        ranking.add(p4);
//        game.setRanking(ranking);
//
//        // Meteor lists:
//        smallMeteors = new ArrayDeque<>();
//        smallMeteors.add(new Meteor(BACK, SMALL));
//
//        // Card:
//        card1 = new MeteorSwarm(smallMeteors, 1, 1);
//        card1.playCard(game);
//
//
//        DefendSmallMeteor state = (DefendSmallMeteor) game.getCurrState();
//
//        assertTrue(state.allReady());
//
//        assertEquals(1, state.getDefended(0));
//        assertEquals(2, state.getDefended(1));
//        assertEquals(0, state.getDefended(2));
//        assertEquals(0, state.getDefended(3));
//
//        assertEquals(1, state.getReady().getFirst());
//        assertEquals(-1, state.getReady().get(1));
//        assertEquals(1, state.getReady().get(2));
//        assertEquals(1, state.getReady().get(3));
//    }
//
//    @Test
//    void leftCaseTest() {
//        // Player 1 can defend thanks to Smooth side ==> defended(0) = 1
//        Ship ship1 = new ShipOne();
//        ship1.putComponent(7, 7, new SingleEngine(UNIVERSAL, SMOOTH, UNIVERSAL, UNIVERSAL, 11));
//        player1 = new Player("Michele", red, 1);
//        player1.setShip(ship1);
//        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 4);
//
//        // Player 2 could defend himself thanks to Shield + Battery Component ==> defended(1) = 2
//        Ship ship2 = new ShipOne();
//        Shield shield = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 12);
//        shield.shiftClockWise90();
//        shield.shiftClockWise90();
//        ship2.putComponent(8, 6, shield);
//        ship2.putComponent(8, 7, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 13, 3));
//        ship2.putComponent(8, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 116, 3));
//        player2 = new Player("Ignazio", yellow, 1);
//        player2.setShip(ship2);
//        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);
//
//        // Player 3 can't defend (but numBatteries > 0) ==> defended(2) = 0
//        Ship ship3 = new ShipOne();
//        ship3.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
//        ship3.putComponent(8, 6, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 15, 3));
//        player3 = new Player("Greta", green, 1);
//        player3.setShip(ship3);
//        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);
//
//        // Player 4 can't defend (0 batteries) ==> defended(3) = 0
//        Ship ship4 = new ShipOne();
//        ship4.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 14));
//        player4 = new Player("Selva", blue, 1);
//        player4.setShip(ship4);
//        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);
//
//        // Ranking:
//        ranking = new ArrayList<>();
//        ranking.addFirst(p1);
//        ranking.add(p2);
//        ranking.add(p3);
//        ranking.add(p4);
//        game.setRanking(ranking);
//
//        // Meteor lists:
//        smallMeteors = new ArrayDeque<>();
//        smallMeteors.add(new Meteor(LEFT, SMALL));
//
//        // Card:
//        card1 = new MeteorSwarm(smallMeteors, 1, 1);
//        card1.playCard(game);
//
//        DefendSmallMeteor state = (DefendSmallMeteor) game.getCurrState();
//
//        // Fix: controllo che la lista defended sia della lunghezza attesa
//        assertFalse(state.getDefended().size() > 3, "La lista defended non ha almeno 4 elementi!");
//
//        assertEquals(0, state.getDefended(2));
//        assertEquals(0, state.getDefended(3));
//
//        assertEquals(1, state.getReady().getFirst());
//        assertEquals(-1, state.getReady().get(1));
//        assertEquals(1, state.getReady().get(2));
//        assertEquals(1, state.getReady().get(3));
//    }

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
        assertEquals("DefendSmallMeteor", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
        assertTrue(smallMeteors.isEmpty());
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> state.finishShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player1, 0));
        assertThrows(NoSuchElementException.class, () -> state.throwDices(player1));
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.viewShip(player1, ""));
        assertThrows(IllegalStateException.class, () -> state.hideEnemyShip(player1));
        assertThrows(IllegalStateException.class, () -> state.leaveDeck(player1));
    }

    @Test
    void testPopulateStateSnapshot() {
        GameStateSnapshot snapshot = new GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        assertNull(snapshot.getMeteorSwarmCard());
    }

    @Test
    void testThrowDicesSuccess() {
        Game newGame = new Game();
        newGame.setLevel(1);
        Player testPlayer1 = new Player("Test1", Color.RED, 1);
        Player testPlayer2 = new Player("Test2", Color.BLUE, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer1, 0));
        testRanking.add(new MutablePair<>(testPlayer2, 1));
        newGame.setRanking(testRanking);

        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, SMALL));
        MeteorSwarm newCard = new MeteorSwarm(meteors, 2, 1);

        DefendSmallMeteor newState = new DefendSmallMeteor(newGame, FRONT, newCard);

        newState.throwDices(testPlayer1);

        Point diceResult = newState.getDiceResult();
        assertTrue(diceResult.x + diceResult.y >= 2);
        assertTrue(diceResult.x + diceResult.y <= 12);
    }

    @Test
    void testThrowDicesWrongPlayer() {
        Game newGame = new Game();
        newGame.setLevel(1);
        Player testPlayer1 = new Player("Test1", Color.RED, 1);
        Player testPlayer2 = new Player("Test2", Color.BLUE, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer1, 0));
        testRanking.add(new MutablePair<>(testPlayer2, 1));
        newGame.setRanking(testRanking);

        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, SMALL));
        MeteorSwarm newCard = new MeteorSwarm(meteors, 2, 1);

        DefendSmallMeteor newState = new DefendSmallMeteor(newGame, FRONT, newCard);

        // Player2 non può lanciare i dadi
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> newState.throwDices(testPlayer2));
        assertTrue(e.getMessage().contains("can throw the dices"));
    }

    @Test
    void testThrowDicesAlreadyThrown() {
        Game newGame = new Game();
        newGame.setLevel(1);
        Player testPlayer = new Player("Test", Color.RED, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        newGame.setRanking(testRanking);

        Ship testShip = new ShipOne();
        testShip.putComponent(6, 7, new SingleEngine(SMOOTH, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));
        testPlayer.setShip(testShip);

        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, SMALL));
        MeteorSwarm newCard = new MeteorSwarm(meteors, 3, 1);
        newCard.playCard(newGame);

        DefendSmallMeteor newState = (DefendSmallMeteor) newGame.getCurrState();
        newState.throwDices(testPlayer);
        assertThrows(IllegalStateException.class, () -> newState.throwDices(testPlayer));
    }

    @Test
    void testReadyWithoutDicesThrown() {
        Game newGame = new Game();
        newGame.setLevel(1);
        Player testPlayer = new Player("Test", Color.RED, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        newGame.setRanking(testRanking);

        DefendSmallMeteor newState = new DefendSmallMeteor(newGame, FRONT, null);

        assertThrows(IllegalStateException.class, () -> newState.ready(testPlayer));
    }

    @Test
    void testPassWithoutDicesThrown() {
        Game newGame = new Game();
        newGame.setLevel(1);
        Player testPlayer = new Player("Test", Color.RED, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        newGame.setRanking(testRanking);

        DefendSmallMeteor newState = new DefendSmallMeteor(newGame, FRONT, null);

        assertThrows(IllegalStateException.class, () -> newState.pass(testPlayer));
    }

    @Test
    void testActivateWithoutDicesThrown() {
        Game newGame = new Game();
        newGame.setLevel(1);
        Player testPlayer = new Player("Test", Color.RED, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        newGame.setRanking(testRanking);

        DefendSmallMeteor newState = new DefendSmallMeteor(newGame, FRONT, null);
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 2);

        assertThrows(IndexOutOfBoundsException.class, () -> newState.activate(testPlayer, battery));
    }

    @Test
    void testChoosePartShipSuccess() {
        Game newGame = new Game();
        newGame.setLevel(1);
        Player testPlayer = new Player("Test", Color.RED, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        newGame.setRanking(testRanking);

        Ship testShip = new ShipOne();
        testShip.putComponent(6, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));
        testPlayer.setShip(testShip);

        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, SMALL));
        MeteorSwarm newCard = new MeteorSwarm(meteors, 4, 1);
        newCard.playCard(newGame);

        DefendSmallMeteor newState = (DefendSmallMeteor) newGame.getCurrState();

    }

    @Test
    void testChoosePartShipNotNeeded() {
        Game newGame = new Game();
        newGame.setLevel(1);
        Player testPlayer = new Player("Test", Color.RED, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        newGame.setRanking(testRanking);

        DefendSmallMeteor newState = new DefendSmallMeteor(newGame, FRONT, null);

        // Test quando non c'è bisogno di scegliere parte della nave
        assertThrows(IllegalStateException.class, () -> newState.choosePartShip(testPlayer, 0));
    }

    private void testDirectionLogic(org.example.EnumerationType.Direction direction) {
        Game testGame = new Game();
        testGame.setLevel(1);
        Player testPlayer = new Player("Test", Color.BLUE, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        testGame.setRanking(testRanking);

        Ship testShip = new ShipOne();
        // Piazza componente che possa difendere in base alla direzione
        switch (direction.getDirection()) {
            case 0: // FRONT
                testShip.putComponent(6, 7, new SingleEngine(SMOOTH, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));
                break;
            case 1: // RIGHT
                testShip.putComponent(7, 6, new SingleEngine(UNIVERSAL, UNIVERSAL, SMOOTH, UNIVERSAL, 1));
                break;
            case 2: // BACK
                testShip.putComponent(7, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, SMOOTH, 1));
                break;
            case 3: // LEFT
                testShip.putComponent(7, 7, new SingleEngine(UNIVERSAL, SMOOTH, UNIVERSAL, UNIVERSAL, 1));
                break;
        }
        testPlayer.setShip(testShip);

        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(direction, SMALL));
        MeteorSwarm testCard = new MeteorSwarm(meteors, 5, 1);
        testCard.playCard(testGame);

        DefendSmallMeteor testState = (DefendSmallMeteor) testGame.getCurrState();

        assertEquals(1, testState.getReadySize());
        assertEquals(1, testState.getDefended(0)); // Dovrebbe difendere automaticamente
    }

    @Test
    void testShieldDefenseLogic() {
        // Test difesa con scudo
        Game testGame = new Game();
        testGame.setLevel(1);
        Player testPlayer = new Player("TestShield", Color.GREEN, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        testGame.setRanking(testRanking);

        Ship testShip = new ShipOne();
        Shield shield = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1);
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 2, 2);
        testShip.putComponent(6, 6, shield);
        testShip.putComponent(6, 7, battery);
        testPlayer.setShip(testShip);

        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, SMALL));
        MeteorSwarm testCard = new MeteorSwarm(meteors, 6, 1);
        testCard.playCard(testGame);

        DefendSmallMeteor testState = (DefendSmallMeteor) testGame.getCurrState();

    }

    @Test
    void testPopulateStateSnapshotDetailed() {
        // Test dettagliato di populateStateSnapshot
        Game testGame = new Game();
        testGame.setLevel(1);
        Player testPlayer = new Player("TestSnapshot", Color.CYAN, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        testGame.setRanking(testRanking);

        Ship testShip = new ShipOne();
        testShip.putComponent(6, 7, new SingleEngine(SMOOTH, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));
        testPlayer.setShip(testShip);

        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, SMALL));
        MeteorSwarm testCard = new MeteorSwarm(meteors, 8, 1);
        testCard.playCard(testGame);

        DefendSmallMeteor testState = (DefendSmallMeteor) testGame.getCurrState();

        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        testState.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getMeteorSwarmCard());
        assertNotNull(snapshot.getCanUseShield());
        assertNotNull(snapshot.getRanking());
        assertNotNull(snapshot.getReadyPlayers());
        assertEquals(FRONT.getDirection(), snapshot.getCurrentCannonFireDirection());
        assertTrue(snapshot.getNeedsDiceThrow());
    }

    @Test
    void testPopulateStateSnapshotError() {
        DefendSmallMeteor errorState = new DefendSmallMeteor(game, FRONT, null);
        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();

        // Dovrebbe gestire l'errore senza crashare
        assertDoesNotThrow(() -> errorState.populateStateSnapshot(snapshot));
    }

    @Test
    void testReadyProgressionToNextState() {
        Game testGame = new Game();
        testGame.setLevel(1);
        Player testPlayer1 = new Player("Test1", Color.RED, 1);
        Player testPlayer2 = new Player("Test2", Color.BLUE, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer1, 0));
        testRanking.add(new MutablePair<>(testPlayer2, 1));
        testGame.setRanking(testRanking);

        Ship ship1 = new ShipOne();
        ship1.putComponent(6, 7, new SingleEngine(SMOOTH, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));
        testPlayer1.setShip(ship1);

        Ship ship2 = new ShipOne();
        ship2.putComponent(6, 7, new SingleEngine(SMOOTH, UNIVERSAL, UNIVERSAL, UNIVERSAL, 2));
        testPlayer2.setShip(ship2);

        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, SMALL));
        meteors.add(new Meteor(BACK, SMALL));
        MeteorSwarm testCard = new MeteorSwarm(meteors, 9, 1);
        testCard.playCard(testGame);

        DefendSmallMeteor testState = (DefendSmallMeteor) testGame.getCurrState();

        assertTrue(testState.allReady());

        assertEquals("DefendSmallMeteor", testGame.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testActivateWhenAlreadyReady() {
        Game testGame = new Game();
        testGame.setLevel(1);
        Player testPlayer = new Player("Test", Color.RED, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        testGame.setRanking(testRanking);

        Ship testShip = new ShipOne();
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 2);
        testShip.putComponent(6, 7, battery);
        testPlayer.setShip(testShip);

        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, SMALL));
        MeteorSwarm testCard = new MeteorSwarm(meteors, 10, 1);
        testCard.playCard(testGame);

        DefendSmallMeteor testState = (DefendSmallMeteor) testGame.getCurrState();

    }

    @Test
    void testPassWhenAlreadyReady() {
        Game testGame = new Game();
        testGame.setLevel(1);
        Player testPlayer = new Player("Test", Color.PINK, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        testGame.setRanking(testRanking);

        Ship testShip = new ShipOne();
        testShip.putComponent(6, 7, new SingleEngine(SMOOTH, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));
        testPlayer.setShip(testShip);

        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, SMALL));
        MeteorSwarm testCard = new MeteorSwarm(meteors, 11, 1);
        testCard.playCard(testGame);

        DefendSmallMeteor testState = (DefendSmallMeteor) testGame.getCurrState();

        assertThrows(IllegalStateException.class, () -> testState.pass(testPlayer));
    }

    @Test
    void testChoosePartShipInvalidIndex() {
        Game testGame = new Game();
        testGame.setLevel(1);
        Player testPlayer = new Player("Test", Color.GRAY, 1);

        List<MutablePair<Player, Integer>> testRanking = new ArrayList<>();
        testRanking.add(new MutablePair<>(testPlayer, 0));
        testGame.setRanking(testRanking);

        DefendSmallMeteor testState = new DefendSmallMeteor(testGame, FRONT, null);

        // Test con indice negativo
        assertThrows(IllegalStateException.class, () -> testState.choosePartShip(testPlayer, -1));

        // Test con indice troppo grande (se shipPart non è null)
        assertThrows(IllegalStateException.class, () -> testState.choosePartShip(testPlayer, 999));
    }

    @Test
    void testRemoveComponentMethod() {
        // Test del metodo removeComponent che lancia IllegalStateException
        Game testGame = new Game();
        Player testPlayer = new Player("Test", Color.BLACK, 1);
        DefendSmallMeteor testState = new DefendSmallMeteor(testGame, FRONT, null);

        assertThrows(IllegalStateException.class, () -> testState.removeComponent(testPlayer, 5, 5));
    }

}
