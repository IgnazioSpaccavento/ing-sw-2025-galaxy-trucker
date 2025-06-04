package org.example.States.AbandonedShip;

import org.example.AdventureCard.AbandonedShip;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.*;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class LandShipTest {

    private Game game;
    private Player player1;
    private Player player2;
    private LandShip state;
    private AbandonedShip card;
    private List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    public void setup() {
        game = new Game();
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.BLUE, 1);

        player1.getShip().putComponent(6, 6, new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 1, false));
        player2.getShip().putComponent(6, 7, new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 1, false));

        ((Cabine) player1.getShip().getComponent(6, 6)).setNumAstronauts(2);
        ((Cabine) player2.getShip().getComponent(6, 7)).setNumAstronauts(2);

        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 10));
        ranking.add(new MutablePair<>(player2, 5));
        game.setRanking(ranking);

        card = new AbandonedShip(1, 2, 3, 4, 5);
        card.setPhases(new ArrayDeque<>());

        state = new LandShip(game, card);
    }



    @Test
    public void testStateToString() {
        assertEquals("Land Ship", state.stateToString());
    }

    @Test
    void testGetAvailableCommands() {
        assertEquals("  quit                   - Exit the game\n" +
                "  state                  - Shows the current game status\n" +
                "  chat                   - Send a message to the chat\n" +
                "  print ship             - Display a visualization of your ship\n" +
                "  print ship legend      - Show components legend\n" +
                "  ready\n" +
                "  pass\n",state.getAvailableCommands());
    }

    @Test
    public void testReadyWithCorrectPlayer() {
        state.ready(player1);
    }

    @Test
    public void testReadyWithWrongPlayer() {
        assertThrows(IllegalArgumentException.class, () -> state.ready(player2));
    }

    @Test
    public void testReadyAfterPassThrows() {
        state.pass(player1);
        assertThrows(IllegalArgumentException.class, () -> state.ready(player1));
    }

    @Test
    public void testPassWithCorrectPlayer() {
        state.pass(player1);
        assertTrue(true, "Player 1 passed without exception");
    }


    @Test
    public void testPassAlreadyPassedThrows() {
        state.pass(player2);
        assertThrows(IllegalArgumentException.class, () -> state.pass(player2));
    }

    @Test
    public void testPassAfterChoosingThrows() {
        state.ready(player1);
        assertThrows(IllegalArgumentException.class, () -> state.pass(player1));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player1, null));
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
