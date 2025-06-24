package org.example.States;

import org.example.Game;
import org.example.Player;
import org.example.Network.DTO.GameStateSnapshot;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

class EndGameStateTest {
    @Test
    void testStateToString() {
        EndGameState state = new EndGameState(new Game());
        assertEquals("Epidemic", state.stateToString());
    }

    @Test
    void testPopulateStateSnapshotAndReady() {
        EndGameState state = new EndGameState(new Game());
        GameStateSnapshot snapshot = new GameStateSnapshot();
        state.populateStateSnapshot(snapshot);
        state.ready(new Player("Test", Color.BLUE, 1));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        EndGameState state = new EndGameState(new Game());
        Player player = new Player("Test", Color.BLUE, 1);
        assertThrows(IllegalStateException.class, () -> state.activate(player, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player, null));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player, 0));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player, true));
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player, 0));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player));
        assertThrows(IllegalStateException.class, () -> state.finishShip(player, 0));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player));
        assertThrows(IllegalStateException.class, () -> state.pass(player));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.removeComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player));
        assertThrows(IllegalStateException.class, () -> state.leaveDeck(player));
        assertThrows(IllegalStateException.class, () -> state.viewShip(player, ""));
        assertThrows(IllegalStateException.class, () -> state.hideEnemyShip(player));
    }
}
