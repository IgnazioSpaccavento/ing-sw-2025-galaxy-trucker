package org.example.States;

import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class ShipBuildingStateTest {
    private Game game;
    private Game game2;
    private ShipBuildingState state;
    private ShipBuildingState state2;
    private Player player;
    private Player player2;
    private Player player3;
    private Player player4;

    @BeforeEach
    void setUp() throws IOException, ParseException {
        game = new Game();
        game.setNumPlayers(2);
        game.setLevel(1);
        player = new Player("Giacomo", Color.RED, 1);
        player2 = new Player("Paolo", Color.BLUE, 1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        state = new ShipBuildingState(game);
        game.setNewGameState(state);

        game2 = new Game();
        game2.setLevel(2);
        game2.setNumPlayers(2);
        player3 = new Player("Michele", Color.RED, 2);
        player4 = new Player("Piero", Color.BLUE, 2);
        List<MutablePair<Player, Integer>> ranking2 = new ArrayList<>();
        ranking2.add(new MutablePair<>(player3, 0));
        ranking2.add(new MutablePair<>(player4, 1));
        game2.setRanking(ranking2);
        state2 = new ShipBuildingState(game2);
        game2.setNewGameState(state2);
    }

    @Test
    void testStateToString() {
        assertEquals("Ship Building", state.stateToString());
    }

    @Test
    void testShiftClockWise90Throws() {
        assertThrows(NullPointerException.class, () -> state.shiftClockWise90(player));
    }

    @Test
    void testShiftClockWise90Success() {
        state.takeComponent(player);
        if (!player.getShip().getTookComponent().getClass().equals("SingleEngine") && !player.getShip().getTookComponent().getClass().equals("DoubleEngine")) {
            assertDoesNotThrow(() -> state.shiftClockWise90(player));
        }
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
    void testBookComponentSuccess() {
        state.takeComponent(player);
        assertDoesNotThrow(() -> state.bookComponent(player));
    }

    @Test
    void testBookComponentWithoutTakenComponent() {
        assertThrows(NullPointerException.class, () -> state.bookComponent(player));
    }

    @Test
    void testTakeComponentTwiceThrows() {
        state.takeComponent(player);
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
    }

    @Test
    void testTakeComponentSuccess() {
        assertDoesNotThrow(() -> state.takeComponent(player));
    }

    @Test
    void testTakeComponentEmptyStack() {
        Stack<Component> components = state.getAllComponents();
        components.clear();
        assertThrows(NullPointerException.class, () -> state.takeComponent(player));
    }

    @Test
    void testPutComponentFailsWithoutComponent() {
        assertThrows(NullPointerException.class, () -> state.putComponent(player, 5, 5));
    }

    @Test
    void testPutComponentSuccess() {
        state.takeComponent(player);
        assertDoesNotThrow(() -> state.putComponent(player, 6, 7));
    }

    @Test
    void testPutComponentInvalidPosition() {
        state.takeComponent(player);
        assertThrows(NullPointerException.class, () -> state.putComponent(player, 3, 5)); // x <= 4
        assertThrows(NullPointerException.class, () -> state.putComponent(player, 11, 5)); // x >= 10
        assertThrows(NullPointerException.class, () -> state.putComponent(player, 5, 2)); // y <= 3
        assertThrows(NullPointerException.class, () -> state.putComponent(player, 5, 12)); // y >= 11
    }

    @Test
    void testLeaveComponentSuccess() {
        state.takeComponent(player);
        assertDoesNotThrow(() -> state.leaveComponent(player));
        assertFalse(state.getUncoveredComponents().isEmpty());
    }

    @Test
    void testLeaveComponentWithoutTakenComponent() {
        assertThrows(NullPointerException.class, () -> state.leaveComponent(player));
    }

    @Test
    void testLeaveBookedComponent() {
        state.takeComponent(player);
        state.bookComponent(player);
        state.takeBookedComponent(player, 0);
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player));
    }

    @Test
    void testTakeBookedComponentInvalidCases() {
        assertThrows(NullPointerException.class, () -> state.takeBookedComponent(player, 0));
    }

    @Test
    void testTakeBookedComponentSuccess() {
        state.takeComponent(player);
        state.bookComponent(player);
        assertDoesNotThrow(() -> state.takeBookedComponent(player, 0));
    }

    @Test
    void testTakeBookedComponentInvalidIndex() {
        state.takeComponent(player);
        state.bookComponent(player);
        assertThrows(IndexOutOfBoundsException.class, () -> state.takeBookedComponent(player, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> state.takeBookedComponent(player, -1));
    }

    @Test
    void testTakeBookedComponentWrongIndex() {
        state.takeComponent(player);
        state.bookComponent(player);
        assertThrows(NullPointerException.class, () -> state.takeBookedComponent(player, 1));
    }

    @Test
    void testPickDeckIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalArgumentException.class, () -> state.pickDeck(player, 5));
        assertThrows(IllegalArgumentException.class, () -> state.pickDeck(player, -1));
    }

    @Test
    void testPickDeckSuccess() {
        assertDoesNotThrow(() -> state.pickDeck(player, 1));
        assertDoesNotThrow(() -> state.pickDeck(player, 2));
        assertDoesNotThrow(() -> state.pickDeck(player, 3));
    }

    @Test
    void testReadyLevel1Success() {
        assertDoesNotThrow(() -> state.ready(player));
    }

    @Test
    void testReadyLevel1AlreadyReady() {
        state.ready(player);
        assertThrows(IllegalArgumentException.class, () -> state.ready(player));
    }

    @Test
    void testReadyLevel1AllPlayersReady() {
        state.ready(player);
        assertDoesNotThrow(() -> state.ready(player2));
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testReadyLevel1WithShipError() {
        state2.finishShip(player3, 1);

        Component incompatibleComponent = new SingleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 999);
        player4.getShip().putComponent(7, 8, incompatibleComponent);

        state2.finishShip(player4, 2);
        assertEquals(-2, player4.getShip().getComponent(7, 8).getId());
    }

    @Test
    void testFinishShipLevel2Success() {
        assertDoesNotThrow(() -> state2.finishShip(player3, 1));
    }

    @Test
    void testFinishShipLevel2InvalidLevel() {
        assertThrows(IllegalStateException.class, () -> state.finishShip(player, 1));
    }

    @Test
    void testFinishShipLevel2AlreadyReady() {
        state2.finishShip(player3, 1);
        assertThrows(IllegalArgumentException.class, () -> state2.finishShip(player3, 2));
    }

    @Test
    void testFinishShipLevel2InvalidPosition() {
        assertThrows(IllegalArgumentException.class, () -> state2.finishShip(player3, 0));
        assertThrows(IllegalArgumentException.class, () -> state2.finishShip(player3, 3));
    }

    @Test
    void testFinishShipLevel2PositionTaken() {
        state2.finishShip(player3, 1);
        assertThrows(IllegalArgumentException.class, () -> state2.finishShip(player4, 1));
    }

    @Test
    void testFinishShipAddsToInitialRankingAndChangesState() {
        state2.finishShip(player3, 1);
        state2.finishShip(player4, 2);
        assertEquals("PopulateShipState", game2.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testFinishShipPositionThreeAndFour() throws IOException, ParseException {
        Game testGame = new Game();
        testGame.setLevel(2);
        testGame.setNumPlayers(4);
        ShipBuildingState testState = new ShipBuildingState(testGame);
        Player p1 = new Player("P1", Color.RED, 2);
        Player p2 = new Player("P2", Color.BLUE, 2);
        Player p3 = new Player("P3", Color.GREEN, 2);
        Player p4 = new Player("P4", Color.YELLOW, 2);

        testState.finishShip(p1, 1);
        testState.finishShip(p2, 2);
        testState.finishShip(p3, 3);
        testState.finishShip(p4, 4);

        List<MutablePair<Player, Integer>> ranking = testState.getInitialRanking();
        assertEquals(7, ranking.get(0).getValue());
        assertEquals(4, ranking.get(1).getValue());
        assertEquals(2, ranking.get(2).getValue());
        assertEquals(1, ranking.get(3).getValue());
    }

    @Test
    void testReadyLevel2ThrowsException() {
        assertThrows(IllegalStateException.class, () -> state2.ready(player3));
    }

    @Test
    void testFinishShipTriggersThirdTimerWhenConditionsMet() throws InterruptedException {
        state2.setSecondTimerFinished(true);
        state2.finishShip(player3, 1);

        Thread.sleep(100);
        assertTrue(state2.getThirdTimerFinished());
    }

    @Test
    void testTryStartThirdTimerConditions() {
        state2.setSecondTimerFinished(true);
        state2.tryStartThirdTimer();
        assertFalse(state2.getThirdTimerFinished());

        state2.setSecondTimerFinished(false);
        state2.tryStartThirdTimer();
        assertFalse(state2.getThirdTimerFinished());
    }

    @Test
    void testTimeoutPreventsActions() throws IOException, ParseException, IllegalAccessException, NoSuchFieldException {
        Game timeoutGame = new Game();
        timeoutGame.setLevel(2);
        timeoutGame.setNumPlayers(2);
        ShipBuildingState timeoutState = new ShipBuildingState(timeoutGame);
        Player timeoutPlayer = new Player("Timeout", Color.RED, 2);

        timeoutState.setSecondTimerFinished(true);
        timeoutState.finishShip(timeoutPlayer, 1);

        java.lang.reflect.Field timeOutField = ShipBuildingState.class.getDeclaredField("timeOut");
        timeOutField.setAccessible(true);
        timeOutField.set(timeoutState, true);

        assertThrows(IllegalStateException.class, () -> timeoutState.takeComponent(timeoutPlayer));
        assertThrows(IllegalStateException.class, () -> timeoutState.putComponent(timeoutPlayer, 5, 5));
        assertThrows(IllegalStateException.class, () -> timeoutState.bookComponent(timeoutPlayer));
        assertThrows(IllegalStateException.class, () -> timeoutState.leaveComponent(timeoutPlayer));
        assertThrows(IllegalStateException.class, () -> timeoutState.shiftClockWise90(timeoutPlayer));
        assertThrows(IllegalStateException.class, () -> timeoutState.pickDeck(timeoutPlayer, 1));
        assertThrows(IllegalStateException.class, () -> timeoutState.takeBookedComponent(timeoutPlayer, 0));
        assertThrows(IllegalStateException.class, () -> timeoutState.takeUncoveredComponent(timeoutPlayer, 0));
    }

    @Test
    void testTakeUncoveredComponentSuccess() {
        state.takeComponent(player);
        state.leaveComponent(player);

        assertDoesNotThrow(() -> state.takeUncoveredComponent(player2, 0));
    }

    @Test
    void testTakeUncoveredComponentEmptyList() {
        assertThrows(IllegalArgumentException.class, () -> state.takeUncoveredComponent(player, 0));
    }

    @Test
    void testTakeUncoveredComponentInvalidIndex() {
        state.takeComponent(player);
        state.leaveComponent(player);

        assertThrows(IndexOutOfBoundsException.class, () -> state.takeUncoveredComponent(player2, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> state.takeUncoveredComponent(player2, -1));
    }

    @Test
    void testTakeUncoveredComponentAlreadyHasComponent() {
        state.takeComponent(player);
        state.leaveComponent(player);
        state.takeComponent(player2);

        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player2, 0));
    }

    @Test
    void testCheckPutableTrue() {
        assertTrue(state.checkPutable(player, 6, 7));
    }

    @Test
    void testCheckPutableFalse() {
        assertFalse(state.checkPutable(player, 5, 5));
    }

    @Test
    void testCheckCompatibilityWithNullComponent() {
        assertFalse(state.checkCompatibility(player, 6, 6));
    }

    @Test
    void testInFrontOfCannonEngine() {
        Component functionComponent = new SingleEngine(UNIVERSAL, SMOOTH, SMOOTH, FUNCTION, 999);
        player.getShip().putComponent(7, 8, functionComponent);

        assertTrue(state.inFrontOfCannonEngine(player, 8, 8));
    }

//    @Test
//    void testCorrectRankingRecursion() throws IOException, ParseException, NoSuchFieldException, InvocationTargetException, IllegalAccessException, NoSuchMethodException {
//        Game testGame = new Game();
//        testGame.setLevel(1);
//        testGame.setNumPlayers(3);
//        ShipBuildingState testState = new ShipBuildingState(testGame);
//
//        Player p1 = new Player("P1", Color.RED, 1);
//        Player p2 = new Player("P2", Color.BLUE, 1);
//        Player p3 = new Player("P3", Color.GREEN, 1);
//
//        testState.ready(p1);
//        testState.ready(p2);
//
//        java.lang.reflect.Field rankingField = ShipBuildingState.class.getDeclaredField("initialRanking");
//        rankingField.setAccessible(true);
//        List<MutablePair<Player, Integer>> ranking = (List<MutablePair<Player, Integer>>) rankingField.get(testState);
//
//        ranking.set(0, null);
//        ranking.set(1, new MutablePair<>(p2, 3));
//        ranking.set(2, new MutablePair<>(p3, 2));
//
//        java.lang.reflect.Method correctRankingMethod = ShipBuildingState.class.getDeclaredMethod("correctRanking", int.class);
//        correctRankingMethod.setAccessible(true);
//        correctRankingMethod.invoke(testState, 0);
//
//        assertEquals(p2, ranking.get(0).getKey());
//        assertEquals(5, ranking.get(0).getValue());
//    }

    @Test
    void testManageShipErrorLevel2LosesComponents() {
        Component incompatibleComponent = new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 999);
        player3.getShip().putComponent(6, 6, incompatibleComponent);

        assertDoesNotThrow(() -> state2.manageShipError(player3));
    }

    @Test
    void testCleanup() {
        assertDoesNotThrow(() -> state2.cleanup());
    }

    @Test
    void testGetters() {
        assertNotNull(state.getAllComponents());
        assertNotNull(state.getUncoveredComponents());
        assertNotNull(state.getInitialRanking());
        assertFalse(state.isTimeOut());
    }

    @Test
    void testActionsWhenPlayerAlreadyReady() {
        state.ready(player);

        assertThrows(IllegalArgumentException.class, () -> state.takeComponent(player));
        assertThrows(IllegalArgumentException.class, () -> state.putComponent(player, 5, 5));
        assertThrows(IllegalArgumentException.class, () -> state.bookComponent(player));
        assertThrows(IllegalArgumentException.class, () -> state.leaveComponent(player));
        assertThrows(IllegalArgumentException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalArgumentException.class, () -> state.pickDeck(player, 1));
        assertThrows(IllegalArgumentException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalArgumentException.class, () -> state.takeUncoveredComponent(player, 0));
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
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player));
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player, 0));
    }
}