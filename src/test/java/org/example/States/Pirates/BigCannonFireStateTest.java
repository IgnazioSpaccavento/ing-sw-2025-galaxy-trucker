package org.example.States.Pirates;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.Components.BatteryComponent;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import static org.example.EnumerationType.Dimension.BIG;
import static org.example.EnumerationType.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

public class BigCannonFireStateTest {
    private Pirates pirates;
    private Player player;
    private Player player1;
    private Player player2;
    private BigCannonFireState stateFront;
    private BigCannonFireState stateRight;
    private BigCannonFireState stateLeft;
    private BigCannonFireState stateBack;

    @BeforeEach
    void setUp() {
        Game game = new Game();
        CannonFire fireFront = new CannonFire(FRONT, BIG);
        CannonFire fireRight = new CannonFire(RIGHT, BIG);
        CannonFire fireLeft = new CannonFire(LEFT, BIG);
        CannonFire fireBack = new CannonFire(BACK, BIG);
        pirates = new Pirates(2, 3, List.of(fireFront), 3, 1, 2);
        player = new Player("TestPlayer", Color.BLUE, 1);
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
    }

    @Test
    void testStateToString() {
        assertEquals("Big Cannon Fire", stateFront.stateToString());
    }

    @Test
    void throwDicesIfNotSet() {
        pirates.setDices(0);
        stateFront.throwDices(player1);
        assertNotEquals(0, pirates.getDices());
    }

    @Test
    void throwDicesFrontMissNoComponentHit() {
        pirates.setDices(3);
        stateFront.throwDices(player1);
        for (int i = 0; i < 11; i++) {
            assertTrue(player1.getShip().getComponent(i, 3).getId() < 0);
        }
    }

    @Test
    void throwDicesRightMissNoComponentHit() {
        pirates.setDices(5);
        stateRight.throwDices(player1);
        for (int j = 10; j > -1; j--) {
            assertTrue(player1.getShip().getComponent(5, j).getId() < 0);
        }
    }

    @Test
    void throwDicesLeftMissNoComponentHit() {
        pirates.setDices(5);
        stateLeft.throwDices(player1);
        for (int j = 0; j < 11; j++) {
            assertTrue(player1.getShip().getComponent(5, j).getId() < 0);
        }
    }

    @Test
    void throwDicesBackMissNoComponentHit() {
        pirates.setDices(8);
        stateBack.throwDices(player1);
        for (int i = 10; i > -1; i--) {
            assertTrue(player1.getShip().getComponent(i, 8).getId() < 0);
        }
    }

    @Test
    void testGetCard() {
        assertEquals(pirates, stateFront.getCard());
    }

    @Test
    void testGetCurrentDiceValue() {
        pirates.setDices(4);
        assertEquals(0, stateFront.getCurrentDiceValue());
    }

    @Test
    void testIsPlayerTurnTrue() {
        assertTrue(stateFront.isPlayerTurn(player1));
    }

    @Test
    void testIsPlayerTurnFalse() {
        assertFalse(stateFront.isPlayerTurn(player2));
    }

    @Test
    void testChoosePartShipThrowsIfNotInRightMoment() {
        assertThrows(IllegalStateException.class, () -> stateFront.choosePartShip(player1, 0));
    }

    @Test
    void testPerformCannonAttackHitFront() {
        pirates.setDices(4);
        player1.getShip().putComponent(0, 4, new BatteryComponent(UNIVERSAL, SMOOTH, SMOOTH, SMOOTH, 1, 2));
        stateFront.throwDices(player1);
        assertFalse(player1.getShip().getComponent(0, 4).getId() < 0);
    }

    @Test
    void testPerformCannonAttackHitRight() {

        player1.getShip().putComponent(4, 10, new BatteryComponent(UNIVERSAL, SMOOTH, SMOOTH, SMOOTH, 1, 2));
        stateRight.throwDices(player1);
        pirates.setDices(4);
        stateRight.ready(player1);
        assertFalse(player1.getShip().getComponent(4, 10).getId() < 0);
    }

    @Test
    void testPerformCannonAttackHitLeft() {
        pirates.setDices(4);
        player1.getShip().putComponent(4, 0, new BatteryComponent(UNIVERSAL, SMOOTH, SMOOTH, SMOOTH, 1, 2));
        stateLeft.throwDices(player1);
        assertFalse(player1.getShip().getComponent(4, 0).getId() < 0);
    }

    @Test
    void testPerformCannonAttackHitBack() {
        pirates.setDices(4);
        player1.getShip().putComponent(10, 4, new BatteryComponent(UNIVERSAL, SMOOTH, SMOOTH, SMOOTH, 1, 2));
        stateBack.throwDices(player1);
        assertFalse(player1.getShip().getComponent(10, 4).getId() < 0);
    }

    @Test
    void testHandleComponentDestructionWithNullShipPart() {
        pirates.setDices(4);
        player1.getShip().putComponent(0, 4, new BatteryComponent(UNIVERSAL, SMOOTH, SMOOTH, SMOOTH, 1, 2));
        stateFront.throwDices(player1);
    }

    @Test
    void throwDicesWrongPlayerThrows() {
        assertThrows(IllegalStateException.class, () -> stateFront.throwDices(player2));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> stateFront.activate(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.addCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> stateFront.bookComponent(player));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseBattery(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCabine(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseDoubleEngine(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.choosePlanet(player, 1));
        assertThrows(IllegalStateException.class, () -> stateFront.declareDoubleCannon(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.drawCard(player));
        assertThrows(IllegalStateException.class, () -> stateFront.finishShip(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.leaveComponent(player));
        assertThrows(IllegalStateException.class, () -> stateFront.pass(player));
        assertThrows(IllegalStateException.class, () -> stateFront.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.putComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.ready(player));
        assertThrows(IllegalStateException.class, () -> stateFront.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> stateFront.removeComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.removeCargo(player, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> stateFront.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> stateFront.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> stateFront.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.takeUncoveredComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.throwComponent(player));
        assertThrows(IllegalStateException.class, () -> stateFront.choosePartShip(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.viewShip(player, ""));
        assertThrows(IllegalStateException.class, () -> stateFront.hideEnemyShip(player));
        assertThrows(IllegalStateException.class, () -> stateFront.leaveDeck(player));
    }

    @Test
    void testPopulateStateSnapshot() {
        GameStateSnapshot snapshot = new GameStateSnapshot();
        stateFront.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getPiratesCard());
    }
}