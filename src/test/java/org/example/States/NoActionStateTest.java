package org.example.States;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NoActionStateTest {
    private NoActionState state;
    private Player player;

    @BeforeEach
    void setUp() {
        Game game = new Game();
        state = new NoActionState(game);
        player = new Player("TestPlayer", Color.BLUE, 1);
    }

    @Test
    void testStateToString() {
        assertEquals("No Action", state.stateToString());
    }

    @Test
    void testPopulateStateSnapshot() {
        Game game = new Game();
        game.setNumPlayers(2);
        Player player1 = new Player("Alice", Color.RED, 1);
        Player player2 = new Player("Bob", Color.BLUE, 1);
        game.setNewPlayer(player1);
        game.setNewPlayer(player2);
        NoActionState state = new NoActionState(game);
        GameStateSnapshot snapshot = new GameStateSnapshot();

        state.populateStateSnapshot(snapshot);

        assertEquals(2, snapshot.getNumPlayers());
        assertTrue(snapshot.isForceUpdate());
        assertEquals("No Action", snapshot.getStateName());
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player, null));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player, true));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player));
        assertThrows(IllegalStateException.class, () -> state.finishShip(player, 0));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player));
        assertThrows(IllegalStateException.class, () -> state.pass(player));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.ready(player));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player));
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player, 0));
        assertThrows(IllegalStateException.class, () -> state.viewShip(player, ""));
        assertThrows(IllegalStateException.class, () -> state.hideEnemyShip(player));
        assertThrows(IllegalStateException.class, () -> state.leaveDeck(player));
        assertThrows(IllegalStateException.class, () -> state.removeComponent(player, 0, 0));
    }
}
