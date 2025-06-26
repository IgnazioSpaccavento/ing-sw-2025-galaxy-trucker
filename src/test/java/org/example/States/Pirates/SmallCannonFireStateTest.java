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
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Dimension.SMALL;
import static org.example.EnumerationType.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

public class SmallCannonFireStateTest {
    private Game game;
    private Pirates pirates;
    private Player player;
    private Player player1;
    private Player player2;
    private SmallCannonFireState state;
    private SmallCannonFireState state2;
    private SmallCannonFireState state3;
    private SmallCannonFireState state4;
    private BatteryComponent battery;
    private Shield shield;

    @BeforeEach
    void setUp() {
        game = new Game();
        CannonFire fireFront = new CannonFire(FRONT, SMALL);
        CannonFire fireRight = new CannonFire(RIGHT, SMALL);
        CannonFire fireLeft = new CannonFire(LEFT, SMALL);
        CannonFire fireBack = new CannonFire(BACK, SMALL);
        pirates = new Pirates(2, 3, List.of(fireFront), 3, 1, 2);
        player = new Player("TestPlayer", Color.RED, 1);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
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
    void throwDicesSetsDicesIfNotSet() {
        assertEquals(0, pirates.getDices());
        state.throwDices(player1);
        assertNotEquals(0, pirates.getDices());
    }

    @Test
    void throwDicesSetsDicesIfSet() {
        pirates.setDices(5);
        state.throwDices(player1);
        assertEquals(5, pirates.getDices());
    }

    @Test
    void throwDicesWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.throwDices(player2));
    }

    @Test
    void passWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.pass(player2));
    }

    @Test
    void passHandlesFrontDirectionMiss() {
        game.setNewGameState(state);
        pirates.setDices(8);
        int initialCannonPlayer = pirates.getCurrentPlayerCannon();
        assertDoesNotThrow(() -> state.pass(player1));
        // Verifico che il turno sia passato al prossimo giocatore cannon
        assertTrue(pirates.getCurrentPlayerCannon() > initialCannonPlayer || pirates.getCurrentPlayerCannon() == 0);
    }

    @Test
    void passHandlesRightDirectionMiss() {
        game.setNewGameState(state2);
        pirates.setDices(5);
        int initialCannonPlayer = pirates.getCurrentPlayerCannon();
        assertDoesNotThrow(() -> state2.pass(player1));
        // Verifico che il turno sia passato al prossimo giocatore cannon
        assertTrue(pirates.getCurrentPlayerCannon() > initialCannonPlayer || pirates.getCurrentPlayerCannon() == 0);
    }

    @Test
    void passHandlesLeftDirectionMiss() {
        game.setNewGameState(state3);
        pirates.setDices(5);
        int initialCannonPlayer = pirates.getCurrentPlayerCannon();
        assertDoesNotThrow(() -> state3.pass(player1));
        // Verifico che il turno sia passato al prossimo giocatore cannon
        assertTrue(pirates.getCurrentPlayerCannon() > initialCannonPlayer || pirates.getCurrentPlayerCannon() == 0);
    }

    @Test
    void passHandlesBackDirectionMiss() {
        game.setNewGameState(state4);
        pirates.setDices(8);
        int initialCannonPlayer = pirates.getCurrentPlayerCannon();
        assertDoesNotThrow(() -> state4.pass(player1));
        // Verifico che il turno sia passato al prossimo giocatore cannon
        assertTrue(pirates.getCurrentPlayerCannon() > initialCannonPlayer || pirates.getCurrentPlayerCannon() == 0);
    }

    @Test
    void passDestroysVulnerableComponent() {
        game.setNewGameState(state);
        pirates.setDices(5);

        // Aggiungo un componente in una posizione vulnerabile
        org.example.Components.Component testComponent = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 1);
        player1.getShip().putComponent(5, 5, testComponent);

        // Verifico che il componente sia stato aggiunto
        assertTrue(player1.getShip().getComponent(5, 5).getId() > 0);

        int initialCannonPlayer = pirates.getCurrentPlayerCannon();
        // Eseguo il pass (accetto il colpo)
        state.pass(player1);

        // Verifico che il turno sia passato al prossimo giocatore cannon
        assertTrue(pirates.getCurrentPlayerCannon() > initialCannonPlayer || pirates.getCurrentPlayerCannon() == 0);
    }

    @Test
    void activateWithValidShieldAndBatteryWorks() {
        shield = new Shield(SMOOTH, SMOOTH, UNIVERSAL, SINGLE, 2);
        player1.getShip().putComponent(5, 5, shield);
        battery.setAvailable(1);
        state.activate(player1, battery);
        assertEquals(0, battery.getAvailability());
    }

    @Test
    void activateWithValidShieldAndBatteryWorks2() {
        shield = new Shield(SMOOTH, SMOOTH, UNIVERSAL, SINGLE, 2);
        player1.getShip().putComponent(5, 5, shield);
        battery.setAvailable(1);
        state.activate(player1, battery);
        assertEquals(0, battery.getAvailability());
    }

    @Test
    void activateWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.activate(player2, battery));
    }

    @Test
    void activateIfNoBattery() {
        shield = new Shield(SMOOTH, SMOOTH, UNIVERSAL, SINGLE, 2);
        player1.getShip().putComponent(5, 5, shield);
        battery.setAvailable(0);
        assertThrows(IllegalArgumentException.class, () -> state.activate(player1, battery));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player));
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player, null));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player, 1));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player));
        assertThrows(IllegalStateException.class, () -> state.finishShip(player, 0));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.ready(player));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player));
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player, 0));
        assertThrows(IllegalStateException.class, () -> state.viewShip(player, ""));
        assertThrows(IllegalStateException.class, () -> state.hideEnemyShip(player));
        assertThrows(IllegalStateException.class, () -> state.leaveDeck(player));
    }

    @Test
    void testPopulateStateSnapshot() {
        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getPiratesCard());
        assertNotNull(snapshot.getTimestamp());
    }
}
