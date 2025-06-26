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
        assertThrows(NoSuchElementException.class, () -> state.throwDices(player1));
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
    void start_front_smooth(){
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        Player player3 = new Player("Ale", RED, 1);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 0);
        Player player4 = new Player("Igna", RED, 1);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player3, 8);

        List<MutablePair<Player, Integer>> newRanking = new ArrayList<>();
        newRanking.addAll(game.getRanking());
        newRanking.add(p3);
        newRanking.add(p4);

        game.setRanking(newRanking);

        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendSmallMeteor(game, FRONT, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));

        // Player 1 has Smooth:
        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new StructuralModules(SMOOTH, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));

        // Player 2 can't defend:
        Ship ship2 = new ShipOne();
        ship2.putComponent(7, 7, new StructuralModules(UNIVERSAL, UNIVERSAL, UNIVERSAL ,UNIVERSAL, -1));

        Ship ship3 = new ShipOne();
        ship3.putComponent(9, 6, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));
        ship3.putComponent(8, 8, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1, 2));
        Ship ship4 = new ShipOne();
        ship4.putComponent(9, 6, new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);
        player3.setShip(ship3);
        player4.setShip(ship4);
        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
        assertEquals(0, state.getDefended().get(3));
    }



}
