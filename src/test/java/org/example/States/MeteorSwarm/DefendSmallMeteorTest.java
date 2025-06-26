package org.example.States.MeteorSwarm;

import org.example.AdventureCard.ExternalAttack.*;
import org.example.*;
import static java.awt.Color.*;
import static org.junit.jupiter.api.Assertions.*;

import org.example.Network.DTO.GameStateSnapshot;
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
    private Player player1, player2, player3, player4;
    private Ship ship1, ship2, ship3, ship4;
    private DefendSmallMeteor state;
    private Game game;
    private MeteorSwarm card;

    @BeforeEach
    void setup() {
        game = new Game();
        game.setLevel(1);
        player1 = new Player("Giovanni", RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
    }

    @Test
    void testStateToString() {
        state = new DefendSmallMeteor(game, FRONT, card);
        assertEquals("Defend Small Meteor", state.stateToString());
    }

    @Test
    void testIllegalState() {
        state = new DefendSmallMeteor(game, BACK, card);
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
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.viewShip(player1, ""));
        assertThrows(IllegalStateException.class, () -> state.hideEnemyShip(player1));
        assertThrows(IllegalStateException.class, () -> state.leaveDeck(player1));
    }

    @Test
    void testPopulateStateSnapshot() {
        state = new DefendSmallMeteor(game, FRONT, card);
        GameStateSnapshot snapshot = new GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        assertNull(snapshot.getMeteorSwarmCard());
    }

    @Test
    void readyDicesNotThrown(){
        state = new DefendSmallMeteor(game, FRONT, card);
        Player player = new Player("Test", BLUE, 1);

        assertThrows(IllegalStateException.class, () -> {
            state.ready(player);
        }, "Throw the dices first!");
    }

    @Test
    void readyAlreadyReady(){
        state = new DefendSmallMeteor(game, FRONT, card);
        Player player = new Player("Test", BLUE, 1);
        game.setRanking(List.of(new MutablePair<>(player, 1)));

        state.setDicesThrowsTrue();
        state.initReady();
        state.setReady(0);

        assertThrows(IllegalStateException.class, () -> {
            state.ready(player);
        }, "Already ready!");
    }

    @Test
    void readyChooseShipPart(){
        state = new DefendSmallMeteor(game, FRONT, card);
        Player player = new Player("Test", BLUE, 1);
        game.setRanking(List.of(new MutablePair<>(player, 1)));

        state.setDicesThrowsTrue();
        state.initReady();
        state.initChooseShipPart();
        state.setChosenShipPartTrue(0);
        assertThrows(IllegalStateException.class, () -> {
            state.ready(player);
        }, "You have to choose a part of the ship now!");
    }

    @Test
    void throwDices_firstPlayer_success(){
        Player firstPlayer = new Player("First", BLUE, 1);
        Player secondPlayer = new Player("Second", RED, 1);

        game.setRanking(List.of(
                new MutablePair<>(firstPlayer, 1),
                new MutablePair<>(secondPlayer, 2)
        ));

        state = new DefendSmallMeteor(game, FRONT, card);
        state.initDefended();

        state.throwDices(firstPlayer);

        assertTrue(state.dicesThrown);
        assertNotNull(state.getDiceResult());
    }

    @Test
    void throwDices_wrongPlayer_throwsException(){
        Player firstPlayer = new Player("First", BLUE, 1);
        Player secondPlayer = new Player("Second", RED, 1);

        game.setRanking(List.of(
                new MutablePair<>(firstPlayer, 1),
                new MutablePair<>(secondPlayer, 2)
        ));

        state = new DefendSmallMeteor(game, FRONT, card);

        assertThrows(IllegalStateException.class, () -> {
            state.throwDices(secondPlayer);
        });
    }

    @Test
    void throwDices_alreadyThrown_throwsException(){
        Player firstPlayer = new Player("First", BLUE, 1);
        game.setRanking(List.of(new MutablePair<>(firstPlayer, 1)));

        state = new DefendSmallMeteor(game, FRONT, card);
        state.initDefended();
        state.dicesThrown = true;

        assertThrows(IllegalStateException.class, () -> {
            state.throwDices(firstPlayer);
        });
    }

    @Test
    void start_front(){
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, SMALL));
        Player player1 = new Player("Alessandro", BLUE, 1);
        Player player2 = new Player("Ignazio", RED, 1);
        Player player3 = new Player("Greta", YELLOW, 1);
        Player player4 = new Player("Michele", GREEN, 1);

        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 5);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);

        // Player 1 has Smooth:
        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleCannon(SMOOTH, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));
        player1.setShip(ship1);
        // Player 2 can't defend:
        Ship ship2 = new ShipOne();
        ship2.putComponent(7, 7, new StructuralModules(UNIVERSAL, UNIVERSAL, UNIVERSAL ,UNIVERSAL, 1));

        Ship ship3 = new ShipOne();
        ship3.putComponent(9, 6, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));
        ship3.putComponent(8, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 11, 2));

        Ship ship4 = new ShipOne();
        ship4.putComponent(9, 6, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));

        player2.setShip(ship2);
        player3.setShip(ship3);
        player4.setShip(ship4);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(p1);
        ranking.add(p2);
        ranking.add(p3);
        ranking.add(p4);

        game.setRanking(ranking);
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendSmallMeteor(game, FRONT, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));


        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
        assertEquals(0, state.getDefended().get(3));
    }

    @Test
    void start_right(){
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(RIGHT, SMALL));
        Player player1 = new Player("Alessandro", BLUE, 1);
        Player player2 = new Player("Ignazio", RED, 1);
        Player player3 = new Player("Greta", YELLOW, 1);
        Player player4 = new Player("Michele", GREEN, 1);

        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 5);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);

        // Player 1 has Smooth:
        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleCannon(UNIVERSAL, UNIVERSAL, SMOOTH, UNIVERSAL, 1));
        player1.setShip(ship1);
        // Player 2 can't defend:
        Ship ship2 = new ShipOne();
        ship2.putComponent(7, 7, new StructuralModules(UNIVERSAL, UNIVERSAL, UNIVERSAL ,UNIVERSAL, 1));

        Ship ship3 = new ShipOne();
        ship3.putComponent(9, 6, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));
        ship3.putComponent(8, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 11, 2));

        Ship ship4 = new ShipOne();
        ship4.putComponent(9, 6, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));

        player2.setShip(ship2);
        player3.setShip(ship3);
        player4.setShip(ship4);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(p1);
        ranking.add(p2);
        ranking.add(p3);
        ranking.add(p4);

        game.setRanking(ranking);
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendSmallMeteor(game, RIGHT, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));


        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
        assertEquals(0, state.getDefended().get(3));
    }

    @Test
    void start_back(){
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(BACK, SMALL));
        Player player1 = new Player("Alessandro", BLUE, 1);
        Player player2 = new Player("Ignazio", RED, 1);
        Player player3 = new Player("Greta", YELLOW, 1);
        Player player4 = new Player("Michele", GREEN, 1);
        Player player5 = new Player("Gaia", RED, 1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 5);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);
        MutablePair<Player, Integer> p5 = new MutablePair<>(player5, 0);

        // Player 1 has Smooth:
        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleCannon(UNIVERSAL, UNIVERSAL, UNIVERSAL, SMOOTH, 1));
        player1.setShip(ship1);
        // Player 2 can't defend:
        Ship ship2 = new ShipOne();
        ship2.putComponent(7, 7, new StructuralModules(UNIVERSAL, UNIVERSAL, UNIVERSAL ,UNIVERSAL, 1));

        Ship ship3 = new ShipOne();
        Shield shield = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1);
        shield.shiftClockWise90();
        shield.shiftClockWise90();
        ship3.putComponent(8, 9, shield);
        ship3.putComponent(8, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 11, 2));

        Ship ship4 = new ShipOne();
        ship4.putComponent(9, 6, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));

        Ship ship5 = new ShipOne();
        ship5.putComponent(7, 7, new Empty(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));

        player2.setShip(ship2);
        player3.setShip(ship3);
        player4.setShip(ship4);
        player5.setShip(ship5);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(p1);
        ranking.add(p2);
        ranking.add(p3);
        ranking.add(p4);
        ranking.add(p5);

        game.setRanking(ranking);
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendSmallMeteor(game, BACK, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));

        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
        assertEquals(0, state.getDefended().get(3));
        assertEquals(1, state.getDefended().get(4));
    }

    @Test
    void start_left(){
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(LEFT, SMALL));
        Player player1 = new Player("Alessandro", BLUE, 1);
        Player player2 = new Player("Ignazio", RED, 1);
        Player player3 = new Player("Greta", YELLOW, 1);
        Player player4 = new Player("Michele", GREEN, 1);
        Player player5 = new Player("Gaia", RED, 1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 5);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 3);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 2);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 1);
        MutablePair<Player, Integer> p5 = new MutablePair<>(player5, 0);

        // Player 1 has Smooth:
        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleCannon(UNIVERSAL, SMOOTH, UNIVERSAL, UNIVERSAL, 1));
        player1.setShip(ship1);
        // Player 2 can't defend:
        Ship ship2 = new ShipOne();
        ship2.putComponent(7, 7, new StructuralModules(UNIVERSAL, UNIVERSAL, UNIVERSAL ,UNIVERSAL, 1));

        Ship ship3 = new ShipOne();
        Shield shield = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1);
        shield.shiftClockWise90();
        shield.shiftClockWise90();
        ship3.putComponent(8, 9, shield);
        ship3.putComponent(8, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 11, 2));

        Ship ship4 = new ShipOne();
        ship4.putComponent(9, 6, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1));

        Ship ship5 = new ShipOne();
        ship5.putComponent(7, 7, new Empty(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));

        player2.setShip(ship2);
        player3.setShip(ship3);
        player4.setShip(ship4);
        player5.setShip(ship5);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(p1);
        ranking.add(p2);
        ranking.add(p3);
        ranking.add(p4);
        ranking.add(p5);

        game.setRanking(ranking);
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendSmallMeteor(game, LEFT, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));

        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
        assertEquals(0, state.getDefended().get(3));
        assertEquals(1, state.getDefended().get(4));
    }
}