package org.example.States.Pirates;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.Components.*;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Dimension.BIG;
import static org.example.EnumerationType.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

public class BigCannonFireStateTest {

    private Game game;
    private Pirates pirates;
    private CannonFire fireFront;
    private CannonFire fireRight;
    private CannonFire fireLeft;
    private CannonFire fireBack;
    private Player player;
    private Player player1;
    private Player player2;
    private BigCannonFireState stateFront;
    private BigCannonFireState stateRight;
    private BigCannonFireState stateLeft;
    private BigCannonFireState stateBack;
    private BatteryComponent battery;

    @BeforeEach
    public void setUp() {
        game = new Game();
        fireFront = new CannonFire(FRONT, BIG);
        fireRight = new CannonFire(RIGHT, BIG);
        fireLeft = new CannonFire(LEFT, BIG);
        fireBack = new CannonFire(BACK, BIG);
        pirates = new Pirates(2, 3, Arrays.asList(fireFront), 3, 1, 2);
         new Player("TestPlayer", Color.BLUE, 1);
        player1 = new Player("Marco", Color.BLUE, 1);
        player2 = new Player("Giulia", Color.YELLOW, 1);
        pirates.playCard(game);
        pirates.addDefeatPlayer(player1);
        pirates.addDefeatPlayer(player2);
        pirates.nextState();
        pirates.nextState();
        stateFront = new BigCannonFireState(game, pirates, 0, fireFront);
        stateRight = new BigCannonFireState(game, pirates, 0, fireRight);
        stateLeft = new BigCannonFireState(game, pirates, 0, fireLeft);
        stateBack = new BigCannonFireState(game, pirates, 0, fireBack);
        battery = new BatteryComponent(SMOOTH, SMOOTH, UNIVERSAL, SINGLE, 2, 2);
    }

    @Test
    void testStateToString() {
        assertEquals("Big Cannon Fire", stateFront.stateToString());
    }

    @Test
    void testGetAvailableCommands() {
        assertEquals("  quit                   - Exit the game\n" +
                "  state                  - Shows the current game status\n" +
                "  chat                   - Send a message to the chat\n" +
                "  print ship             - Display a visualization of your ship\n" +
                "  print ship legend      - Show components legend\n" +
                "  throw dices\n",stateFront.getAvailableCommands());
    }

//    @Test
//    public void throwDicesIfSet() {
//        pirates.setDices(7);
//        stateFront.throwDices(player1);
//        assertEquals(7, pirates.getDices());
//    }

    @Test
    public void throwDicesIfNotSet() {
        pirates.setDices(0);
        stateFront.throwDices(player1);
        assertNotEquals(0, pirates.getDices());
    }

//    @Test
//    public void throwDicesFrontHit() {
//        pirates.setDices(5);
//        player1.getShip().putComponent(3, 5, battery);
//        stateFront.throwDices(player1);
//        assertTrue(player1.getShip().getComponent(3, 5).getId() < 0);
//    }

//    @Test
//    public void throwDicesRightHit() {
//        pirates.setDices(5);
//        player1.getShip().putComponent(5, 7, battery);
//        stateRight.throwDices(player1);
//        assertTrue(player1.getShip().getComponent(5, 7).getId() < 0);
//    }

//    @Test
//    public void throwDicesLeftHit() {
//        pirates.setDices(5);
//        player1.getShip().putComponent(5, 2, battery);
//        stateLeft.throwDices(player1);
//        assertTrue(player1.getShip().getComponent(5, 2).getId() < 0);
//    }

//    @Test
//    public void throwDicesBackHit() {
//        game.setNewGameState(stateBack);
//        pirates.setDices(1);
//        player1.getShip().putComponent(1, 1, battery);
//        stateBack.throwDices(player1);
//        assertTrue(player1.getShip().getComponent(1, 1).getId() < 0);
//    }

    @Test
    public void throwDicesFrontMissNoComponentHit() {
        pirates.setDices(3);
        stateFront.throwDices(player1);
        for (int i = 0; i < 11; i++) {
            assertTrue(player1.getShip().getComponent(i, 3).getId() < 0);
        }
    }

    @Test
    public void throwDicesRightMissNoComponentHit() {
        pirates.setDices(5);
        stateRight.throwDices(player1);
        for (int j = 10; j > -1; j--) {
            assertTrue(player1.getShip().getComponent(5, j).getId() < 0);
        }
    }

    @Test
    public void throwDicesLeftMissNoComponentHit() {
        pirates.setDices(5);
        stateLeft.throwDices(player1);
        for (int j = 0; j < 11; j++) {
            assertTrue(player1.getShip().getComponent(5, j).getId() < 0);
        }
    }

    @Test
    public void throwDicesBackMissNoComponentHit() {
        pirates.setDices(8);
        stateBack.throwDices(player1);
        for (int i = 10; i > -1; i--) {
            assertTrue(player1.getShip().getComponent(i, 8).getId() < 0);
        }
    }


    @Test
    public void throwDicesWrongPlayerThrows() {
        assertThrows(IllegalStateException.class, () -> stateFront.throwDices(player2));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> stateFront.activate(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.addCargo(player, Color.RED));
        assertThrows(IllegalStateException.class, () -> stateFront.addCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> stateFront.addCargos(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.addBattery(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.bookComponent(player));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCabine(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCabine(player, null, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCabineComponent(player, null, 1));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCabineComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCargoHoldComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCargoToAdd(player, Color.YELLOW));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseDoubleEngine(player, null, null));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseEngineComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.choosePlanet(player, 1));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseToAttack(player, true));
        assertThrows(IllegalStateException.class, () -> stateFront.declareCabines(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.declareCannonPower(player));
        assertThrows(IllegalStateException.class, () -> stateFront.declareDoubleCannon(player, null, null));
        assertThrows(IllegalStateException.class, () -> stateFront.declareDoubleCannon(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.declareEnginePower(player, List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.deselectDoubleCannon(player, null, null));
        assertThrows(IllegalStateException.class, () -> stateFront.deselectDoubleEngine(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.deselectDoubleEngine(player, null, null));
        assertThrows(IllegalStateException.class, () -> stateFront.drawCard(player));
        assertThrows(IllegalStateException.class, () -> stateFront.leaveComponent(player));
        assertThrows(IllegalStateException.class, () -> stateFront.pass(player));
        assertThrows(IllegalStateException.class, () -> stateFront.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.printBookedComponent(player));
        assertThrows(IllegalStateException.class, () -> stateFront.printTookComponent(player));
        assertThrows(IllegalStateException.class, () -> stateFront.printUncoveredComponent(player));
        assertThrows(IllegalStateException.class, () -> stateFront.putComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.ready(player));
        assertThrows(IllegalStateException.class, () -> stateFront.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.removeCargo(player, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> stateFront.removeCargo(player, 0, null, 1, null));
        assertThrows(IllegalStateException.class, () -> stateFront.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> stateFront.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> stateFront.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.takeUncoveredComponent(player, 0));
    }
}
