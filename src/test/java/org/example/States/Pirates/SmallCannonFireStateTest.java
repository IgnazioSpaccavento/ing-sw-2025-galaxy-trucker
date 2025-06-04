package org.example.States.Pirates;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Dimension.SMALL;
import static org.example.EnumerationType.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

public class SmallCannonFireStateTest {

    private Game game;
    private Pirates pirates;
    private CannonFire fireFront;
    private CannonFire fireRight;
    private CannonFire fireLeft;
    private CannonFire fireBack;
    private Player player;
    private Player player1;
    private Player player2;
    private SmallCannonFireState state;
    private SmallCannonFireState state2;
    private SmallCannonFireState state3;
    private SmallCannonFireState state4;
    BatteryComponent battery;
    Shield shield;
    List<MutablePair<Player, Integer>> ranking;


    @BeforeEach
    public void setUp() {
        game = new Game();
        fireFront = new CannonFire(FRONT, SMALL);
        fireRight = new CannonFire(RIGHT, SMALL);
        fireLeft = new CannonFire(LEFT, SMALL);
        fireBack = new CannonFire(BACK, SMALL);
        pirates = new Pirates(2, 3, Arrays.asList(fireFront), 3, 1, 2);
        player = new Player("TestPlayer", Color.RED, 1);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        state = new SmallCannonFireState(game, pirates, 0, fireFront);
        state2 = new SmallCannonFireState(game, pirates, 0, fireRight);
        state3 = new SmallCannonFireState(game, pirates, 0, fireLeft);
        state4 = new SmallCannonFireState(game, pirates, 0, fireBack);
        battery = new BatteryComponent(SMOOTH, SMOOTH, UNIVERSAL, SINGLE, 2, 2);
        pirates.playCard(game);
        pirates.addDefeatPlayer(player1);
        pirates.addDefeatPlayer(player2);
        pirates.nextState();
        pirates.nextState();
    }

    @Test
    void testStateToString() {
        assertEquals("Small Cannon Fire", state.stateToString());
    }

    @Test
    void testGetAvailableCommands() {
        assertEquals("  quit                   - Exit the game\n" +
                "  state                  - Shows the current game status\n" +
                "  chat                   - Send a message to the chat\n" +
                "  print ship             - Display a visualization of your ship\n" +
                "  print ship legend      - Show components legend\n" +
                "  throw dices\n" +
                "  pass\n" +
                "  activate\n",state.getAvailableCommands());
    }

    @Test
    public void throwDicesSetsDicesIfNotSet() {
        assertEquals(0, pirates.getDices());
        state.throwDices(player1);
        assertNotEquals(0, pirates.getDices());
    }

    @Test
    public void throwDicesSetsDicesIfSet() {
        pirates.setDices(5);
        state.throwDices(player1);
        assertEquals(5, pirates.getDices());
    }

    @Test
    public void throwDicesWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.throwDices(player2));
    }

    @Test
    public void passWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.pass(player2));
    }

//    @Test
//    public void passHandlesFrontDirectionHitCorrectly() {
//        pirates.setDices(5);
//        player1.getShip().putComponent(5, 5, battery);
//        state.pass(player1);
//        assertTrue(player1.getShip().getComponent(5, 5).getId() < 0);
//    }

//    @Test
//    public void passHandlesRightDirectionHitCorrectly() {
//        game.setNewGameState(state2);
//        pirates.setDices(5);
//        player1.getShip().putComponent(5, 5, battery);
//        state2.pass(player1);
//        assertTrue(player1.getShip().getComponent(5, 5).getId() < 0);
//    }

//    @Test
//    public void passHandlesLeftDirectionHitCorrectly() {
//        game.setNewGameState(state3);
//        pirates.setDices(5);
//        player1.getShip().putComponent(5, 5, battery);
//        state3.pass(player1);
//        assertTrue(player1.getShip().getComponent(5, 5).getId() < 0);
//    }

//    @Test
//    public void passHandlesBackDirectionHitCorrectly() {
//        game.setNewGameState(state4);
//        pirates.setDices(1);
//        player1.getShip().putComponent(1, 1, battery);
//        state4.pass(player1);
//        assertTrue(player1.getShip().getComponent(1, 1).getId() < 0);
//    }

    @Test
    public void passHandlesFrontDirectionMiss() {
        game.setNewGameState(state);
        pirates.setDices(8);
        state.pass(player1);
        for(int i = 0; i < 11; i++) {
            assertTrue(player1.getShip().getComponent(i, 8).getId() < 0);
        }
    }

    @Test
    public void passHandlesRightDirectionMiss() {
        game.setNewGameState(state2);
        pirates.setDices(5);
        state2.pass(player1);
        for(int i = 10; i > -1; i--) {
            assertTrue(player1.getShip().getComponent(5, i).getId() < 0);
        }
    }

    @Test
    public void passHandlesLeftDirectionMiss() {
        game.setNewGameState(state3);
        pirates.setDices(5);
        state3.pass(player1);
        for(int i = 0; i < 11; i++) {
            assertTrue(player1.getShip().getComponent(5, i).getId() < 0);
        }
    }

    @Test
    public void passHandlesBackDirectionMiss() {
        game.setNewGameState(state4);
        pirates.setDices(8);
        state4.pass(player1);
        for(int i = 10; i > -1; i--) {
            assertTrue(player1.getShip().getComponent(i, 8).getId() < 0);
        }
    }

    @Test
    public void activateWithValidShieldAndBatteryWorks() {
        shield = new Shield(SMOOTH, SMOOTH, UNIVERSAL, SINGLE, 2);
        player1.getShip().putComponent(5, 5, shield);
        battery.setAvailable(1);
        state.activate(player1, battery);
        assertEquals(0, battery.getAvailability());
    }

    @Test
    public void activateWithValidShieldAndBatteryWorks2() {
        shield = new Shield(SMOOTH, SMOOTH, UNIVERSAL, SINGLE, 2);
        player1.getShip().putComponent(5, 5, shield);
        battery.setAvailable(1);
        state.activate(player1, battery);
        assertEquals(0, battery.getAvailability());
    }

    @Test
    public void activateWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.activate(player2, battery));
    }

    @Test
    public void activateIfNoBattery() {
        shield = new Shield(SMOOTH, SMOOTH, UNIVERSAL, SINGLE, 2);
        player1.getShip().putComponent(5, 5, shield);
        battery.setAvailable(0);
        assertThrows(IllegalArgumentException.class, () -> state.activate(player1, battery));
    }

//    @Test
//    public void activateIfNoShieldInDirection() {
//        Shield shield2 = new Shield(SMOOTH, SMOOTH, UNIVERSAL, SINGLE, 2);
//        player1.getShip().putComponent(5, 5, shield2);
//        assertThrows(IllegalArgumentException.class, () -> state.activate(player1, battery));
//    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null, 0));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player, null, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoHoldComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoToAdd(player, Color.YELLOW));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.chooseEngineComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player, true));
        assertThrows(IllegalStateException.class, () -> state.declareCabines(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.declareCannonPower(player));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null));
        assertThrows(IllegalStateException.class, () -> state.declareEnginePower(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleCannon(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player, null));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> state.printBookedComponent(player));
        assertThrows(IllegalStateException.class, () -> state.printTookComponent(player));
        assertThrows(IllegalStateException.class, () -> state.printUncoveredComponent(player));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.ready(player));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, 0, null, 1, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player, 0));
    }
}
