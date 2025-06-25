package org.example.States.AbandonedShip;

import org.example.AdventureCard.AbandonedShip;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.io.IOException;
import java.util.*;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class LandShipTest {
    private Player player1;
    private Player player2;
    private LandShip state;

    @BeforeEach
    void setup() throws IOException, ParseException {
        Game game = new Game();
        game.setLevel(1);
        game.setNumPlayers(2);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.BLUE, 1);

        player1.getShip().putComponent(6, 6, new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 1, false));
        player2.getShip().putComponent(6, 7, new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 1, false));

        ((Cabine) player1.getShip().getComponent(6, 6)).setNumAstronauts(2);
        ((Cabine) player2.getShip().getComponent(6, 7)).setNumAstronauts(2);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 10));
        ranking.add(new MutablePair<>(player2, 5));
        game.setRanking(ranking);

        AbandonedShip card = new AbandonedShip(1, 2, 3, 4, 5);
        card.setPhases(new ArrayDeque<>());
        card.playCard(game);

        state = new LandShip(game, card);
    }

    @Test
    void testStateToString() {
        assertEquals("Land Ship", state.stateToString());
    }

    @Test
    void testReadyWithCorrectPlayer() {
        state.ready(player1);
    }

    @Test
    void testReadyWithWrongPlayer() {
        assertThrows(IllegalArgumentException.class, () -> state.ready(player2));
    }

    @Test
    void testReadyAfterPassThrows() {
        state.pass(player1);
        assertThrows(IllegalArgumentException.class, () -> state.ready(player1));
    }

    @Test
    void testPassWithCorrectPlayer() {
        state.pass(player1);
        assertTrue(true, "Player 1 passed without exception");
    }


    @Test
    void testPassAlreadyPassedThrows() {
        state.pass(player2);
        assertThrows(IllegalArgumentException.class, () -> state.pass(player2));
    }

    @Test
    void testPassAfterChoosingThrows() {
        state.ready(player1);
        assertThrows(IllegalArgumentException.class, () -> state.pass(player1));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player1, true));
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
        assertThrows(IllegalStateException.class, () -> state.throwDices(player1));
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.viewShip(player1, ""));
        assertThrows(IllegalStateException.class, () -> state.hideEnemyShip(player1));
        assertThrows(IllegalStateException.class, () -> state.leaveDeck(player1));
    }

    @Test
    void testPopulateStateSnapshot() {
        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getAbandonedShipCard());
        assertNotNull(snapshot.getTimestamp());
    }
}
