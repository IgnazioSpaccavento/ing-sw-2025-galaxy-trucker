package org.example.States.MeteorSwarm;

import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.AdventureCard.MeteorSwarm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Dimension.BIG;
import static org.example.EnumerationType.Direction.FRONT;
import static org.junit.jupiter.api.Assertions.*;

public class DefendBigMeteorTest {
    private Player player1, player2;
    List<MutablePair<Player, Integer>> ranking;
    private Ship ship;
    private DefendBigMeteor state;

    @BeforeEach
    public void setup() {
        Game game = new Game();
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        ship = player1.getShip();
        SingleCannon cannon = new SingleCannon(FUNCTION, SMOOTH, SMOOTH, UNIVERSAL, 1);
        ship.putComponent(5, 6, cannon);
        Deque<Meteor> meteors  = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        MeteorSwarm card = new MeteorSwarm(meteors, 1, 1);
        card.playCard(game);
        state = new DefendBigMeteor(game, FRONT, card);
        state.start();
    }

    @Test
    void testStateToString() {
        assertEquals("Defend Big Meteor", state.stateToString());
    }

    @Test
    void testGetAvailableCommands() {
        assertEquals("  quit                   - Exit the game\n" +
                "  state                  - Shows the current game status\n" +
                "  chat                   - Send a message to the chat\n" +
                "  print ship             - Display a visualization of your ship\n" +
                "  print ship legend      - Show components legend\n" +
                "  ready\n" +
                "  pass\n" +
                "  activate\n",state.getAvailableCommands());
    }

    @Test
    void testStartDefendsAutomaticallyWithSingleCannon() {
        assertEquals(0, state.getDefended(0));
        assertEquals(2, state.getReadySize());
    }

    @Test
    void testActivateThenPass() {
        state.setDefended(0, 2);
        BatteryComponent battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1, 2);
        battery.setAvailable(1);
        ship.putComponent(4, 4, battery);
        state.activate(player1, battery);
        assertEquals(1, state.getDefended(0));
        assertEquals(0, battery.getAvailability());
        state.pass(player1);
        assertEquals(2, state.getDefended(0));
        assertEquals(1, battery.getAvailability());
    }

    @Test
    void testReadyWhenAlreadyReadyThrows() {
        state.setDefended(0, 1);
        state.ready(player1);
        assertThrows(IllegalStateException.class, () -> state.ready(player1));
    }

    @Test
    void testPassWhenInvalidStateThrows() {
        state.setDefended(0, 0);
        assertThrows(IllegalStateException.class, () -> state.pass(player1));
    }

    @Test
    void testActivateWithUnavailableBatteryThrows() {
        state.setDefended(0, 2);
        BatteryComponent battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1, 2);
        battery.setAvailable(0);
        assertThrows(IllegalStateException.class, () -> state.activate(player1, battery));
    }
    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player1, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, null, 0));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player1, null, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player1, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoHoldComponent(player1, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoToAdd(player1, Color.YELLOW));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, null, null));
        assertThrows(IllegalStateException.class, () -> state.chooseEngineComponent(player1, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> state.declareCabines(player1, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.declareCannonPower(player1));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, null, null));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> state.declareEnginePower(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleCannon(player1, null, null));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player1, null, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.printBookedComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.printTookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.printUncoveredComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, 0, null, 1, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player1));
    }
}
