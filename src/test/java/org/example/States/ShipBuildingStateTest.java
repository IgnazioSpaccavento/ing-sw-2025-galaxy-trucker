package org.example.States;

import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class ShipBuildingStateTest {
    Game game;
    private ShipBuildingState state;
    List<MutablePair<Player, Integer>> ranking;
    private Player player, player2;
    SingleCannon cannon = new SingleCannon(FUNCTION, SMOOTH, SMOOTH, UNIVERSAL, 0);

    @BeforeEach
    void setUp() throws IOException, ParseException {
        game = new Game();
        game.setLevel(1);
        player = new Player("Giacomo", Color.RED, 1);
        player2 = new Player("Paolo", Color.BLUE, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        state = new ShipBuildingState(game);
        game.setNewGameState(state);
    }

    @Test
    public void testStateToString() {
        assertEquals("Ship Building",  state.stateToString());
    }

//    @Test
//    void testGetAvailableCommands() {
//        assertEquals("""
//                  quit                   - Exit the game
//                  state                  - Shows the current game status
//                  chat                   - Send a message to the chat
//                  print ship             - Display a visualization of your ship
//                  print ship legend      - Show components legend
//                  take component            - Take a component from the deck
//                  book component            - Book a component
//                  take booked component     - Get a reserved component (requires index)
//                  put component             - Place a component on the ship (requires coordinates)
//                  shift component           - Rotate the current component
//                  leave component           - Discard the current component
//                  ready                     - Report that you have finished building the ship
//                  show booked components    - Print booked components
//                """,state.getAvailableCommands());
//    }

    @Test
    void testShiftClockWise90Throws() {
        assertThrows(NullPointerException.class, () ->state.shiftClockWise90(player));
    }

    @Test
    void testTakeComponentAndLeaveComponent() {
        state.takeComponent(player);
        state.leaveComponent(player);
        String output = state.printUncoveredComponent(player);
        assert output.contains("Componenti scoperti aggiornati:");
    }

    @Test
    void testBookComponentLimits() {
        state.takeComponent(player);
        state.bookComponent(player);
        state.takeComponent(player);
        state.bookComponent(player);
        state.takeComponent(player);
        assertThrows(IllegalCallerException.class, () -> state.bookComponent(player));
    }

    @Test
    void testTakeComponentTwiceThrows() {
        state.takeComponent(player);
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
    }

    @Test
    void testPutComponentFailsWithoutComponent() {
        assertThrows(NullPointerException.class, () -> state.putComponent(player, 5, 5));
    }

    @Test
    void testTakeBookedComponentInvalidCases() {
        assertThrows(NullPointerException.class, () -> state.takeBookedComponent(player, 0));
    }

    @Test
    void testPickDeckIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalArgumentException.class, () -> state.pickDeck(player, 5));
    }

    @Test
    void testReadyAddsToInitialRankingAndChangesState() {
        game.setNumPlayers(2);
        state.ready(player);
        state.ready(player2);
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

//    @Test
//    void testPrintTookComponent() {
//        state.takeComponent(player);
//        String out = state.printTookComponent(player);
//    }
//
//    @Test
//    void testPrintBookedComponent() {
//        state.takeComponent(player);
//        state.bookComponent(player);
//        String out = state.printBookedComponent(player);
//    }
//
//    @Test
//    void testTakeBookedComponentSuccessfully() {
//        state.takeComponent(player);
//        state.bookComponent(player);
//        state.takeBookedComponent(player, 0);
//    }

    @Test
    void testPutComponentSuccess() {
        state.takeComponent(player);
        player.getShip().putComponent(6, 7, new Empty(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1));
       assertThrows(IllegalArgumentException.class, () ->  state.putComponent(player, 6, 7));
    }

    @Test
    void testReadyTriggersThirdTimerWhenConditionsMet() throws IOException, ParseException, InterruptedException {
        game = new Game();
        game.setLevel(2);
        player = new Player("Giacomo", Color.RED, 2);
        player2 = new Player("Paolo", Color.BLUE, 2);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        state = new ShipBuildingState(game);
        game.setNewGameState(state);

        state.ready(player);
        state.ready(player2);

        Thread.sleep(100);

        state.setSecondTimerFinished(true);
        state.tryStartThirdTimer();

        assertTrue(state.getThirdTimerFinished());
    }


    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player, null));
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
        assertThrows(IllegalStateException.class, () -> state.pass(player));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, 0, null, 1, null));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
    }
}
