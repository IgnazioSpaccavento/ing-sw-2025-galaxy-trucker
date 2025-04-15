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
    public void throwDicesIfSet() {
        pirates.setDices(7);
        stateFront.throwDices(player1);
        assertEquals(7, pirates.getDices());
    }

    @Test
    public void throwDicesIfNotSet() {
        pirates.setDices(0);
        stateFront.throwDices(player1);
        assertNotEquals(0, pirates.getDices());
    }

    @Test
    public void throwDicesFrontHit() {
        pirates.setDices(5);
        player1.getShip().putComponent(3, 5, battery);
        stateFront.throwDices(player1);
        assertTrue(player1.getShip().getComponent(3, 5).getId() < 0);
    }

    @Test
    public void throwDicesRightHit() {
        pirates.setDices(5);
        player1.getShip().putComponent(5, 7, battery);
        stateRight.throwDices(player1);
        assertTrue(player1.getShip().getComponent(5, 7).getId() < 0);
    }

    @Test
    public void throwDicesLeftHit() {
        pirates.setDices(5);
        player1.getShip().putComponent(5, 2, battery);
        stateLeft.throwDices(player1);
        assertTrue(player1.getShip().getComponent(5, 2).getId() < 0);
    }

    @Test
    public void throwDicesBackHit() {
        game.setNewGameState(stateBack);
        pirates.setDices(1);
        player1.getShip().putComponent(1, 1, battery);
        stateBack.throwDices(player1);
        assertTrue(player1.getShip().getComponent(1, 1).getId() < 0);
    }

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
    public void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> stateFront.activate(player, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> stateFront.addAstronaut(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> stateFront.addCargo(player, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> stateFront.addCargos(player, List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.addBattery(player, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> stateFront.bookComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseBatteryComponent(player, List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseBrownAlien(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCabine(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCabineComponent(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCabineComponent(player, List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCargoHoldComponent(player, List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseCargoToAdd(player, Color.BLUE));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseDoubleEngine(player, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseEngineComponent(player, List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.choosePlanet(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.chooseToAttack(player, true));
        assertThrows(IllegalStateException.class, () -> stateFront.declareCabines(player, List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.declareCannonPower(player));
        assertThrows(IllegalStateException.class, () -> stateFront.declareDoubleCannon(player, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH,SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> stateFront.declareEnginePower(player, List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.declarePurpleAlien(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> stateFront.declareSingleCannon(player, new SingleCannon(FUNCTION, SMOOTH, SMOOTH,SMOOTH, 1)));
        assertThrows(IllegalStateException.class, () -> stateFront.deselectDoubleCannon(player, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH,SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> stateFront.deselectDoubleEngine(player, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> stateFront.drawCard(player));
        assertThrows(IllegalStateException.class, () -> stateFront.endState(player));
        assertThrows(IllegalStateException.class, () -> stateFront.finishAction(player));
        assertThrows(IllegalStateException.class, () -> stateFront.goBack(player));
        assertThrows(IllegalStateException.class, () -> stateFront.land(player));
        assertThrows(IllegalStateException.class, () -> stateFront.landOnStation(player, true));
        assertThrows(IllegalStateException.class, () -> stateFront.landToShip(player, true));
        assertThrows(IllegalStateException.class, () -> stateFront.pass(player));
        assertThrows(IllegalStateException.class, () -> stateFront.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.putComponent(player, 0, 0, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.ready(player));
        assertThrows(IllegalStateException.class, () -> stateFront.removeAstronaut(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> stateFront.removeAstronaut(player, List.of()));
        assertThrows(IllegalStateException.class, () -> stateFront.removeBattery(player, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> stateFront.removeCargo(player, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> stateFront.removeCargo(player, 0, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2), 1, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> stateFront.shiftClockWise90(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.takeComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> stateFront.throwDices(player));
        assertThrows(IllegalStateException.class, () -> stateFront.uncoverComponent(player, 0));
    }
}
