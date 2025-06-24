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
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.ShipBuildingStateSnapshot;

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

        // Aggiungi i giocatori alla lista dei giocatori connessi PRIMA di creare il ranking
        game.setNewPlayer(player);
        game.setNewPlayer(player2);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);

        game.start();
        state = new ShipBuildingState(game);
        game.setNewGameState(state);

        game2 = new Game();
        game2.setLevel(2);
        game2.setNumPlayers(2);
        player3 = new Player("Michele", Color.RED, 2);
        player4 = new Player("Piero", Color.BLUE, 2);

        // Aggiungi i giocatori alla lista dei giocatori connessi PRIMA di creare il ranking
        game2.setNewPlayer(player3);
        game2.setNewPlayer(player4);

        List<MutablePair<Player, Integer>> ranking2 = new ArrayList<>();
        ranking2.add(new MutablePair<>(player3, 0));
        ranking2.add(new MutablePair<>(player4, 1));
        game2.setRanking(ranking2);
        state2 = new ShipBuildingState(game2);
        game2.setNewGameState(state2);
    }

    // ========== TEST BASE ==========

    @Test
    void testStateToString() {
        assertEquals("Ship Building", state.stateToString());
    }

    @Test
    void testGetters() {
        assertNotNull(state.getAllComponents());
        assertNotNull(state.getUncoveredComponents());
        assertNotNull(state.getInitialRanking());
        assertFalse(state.isTimeOut());
    }

    @Test
    void testCleanup() {
        assertDoesNotThrow(() -> state2.cleanup());
    }

    // ========== TEST TIMER ==========

    @Test
    void testTimerMethods() {
        assertEquals(0, state2.getFirstTimerRemainingSeconds());
        assertEquals(0, state2.getSecondTimerRemainingSeconds());
        assertEquals(0, state2.getThirdTimerRemainingSeconds());
        assertEquals(0, state2.getCurrentActiveTimer());

        assertEquals(0, state.getFirstTimerRemainingSeconds());
        assertEquals(0, state.getSecondTimerRemainingSeconds());
        assertEquals(0, state.getThirdTimerRemainingSeconds());
        assertEquals(0, state.getCurrentActiveTimer());
    }

    @Test
    void testTryStartThirdTimerConditions() {
        state2.tryStartThirdTimer();
        assertFalse(state2.getThirdTimerFinished());

        state2.setSecondTimerFinished(false);
        state2.tryStartThirdTimer();
        assertFalse(state2.getThirdTimerFinished());
    }

    // ========== TEST COMPONENTI ==========

    @Test
    void testTakeComponentSuccess() {
        assertDoesNotThrow(() -> state.takeComponent(player));
    }

    @Test
    void testTakeComponentTwiceThrows() {
        state.takeComponent(player);
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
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
    void testThrowComponent() {
        state.takeComponent(player);
        assertDoesNotThrow(() -> state.throwComponent(player));
    }

    @Test
    void testShiftClockWise90Throws() {
        assertThrows(NullPointerException.class, () -> state.shiftClockWise90(player));
    }

    @Test
    void testShiftClockWise90WithEngine() {
        state.takeComponent(player);
        Component tookComponent = player.getShip().getTookComponent();

        if (tookComponent instanceof SingleEngine || tookComponent instanceof DoubleEngine) {
            assertDoesNotThrow(() -> state.shiftClockWise90(player));
        }
    }

    // ========== TEST BOOKING ==========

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
    void testBookComponentLimits() {
        state.takeComponent(player);
        state.bookComponent(player);
        state.takeComponent(player);
        state.bookComponent(player);
        state.takeComponent(player);
        assertThrows(IllegalCallerException.class, () -> state.bookComponent(player));
    }

    @Test
    void testTakeBookedComponentSuccess() {
        state.takeComponent(player);
        state.bookComponent(player);
        assertDoesNotThrow(() -> state.takeBookedComponent(player, 0));
    }

    @Test
    void testTakeBookedComponentInvalidCases() {
        assertThrows(NullPointerException.class, () -> state.takeBookedComponent(player, 0));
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
    void testLeaveBookedComponent() {
        state.takeComponent(player);
        state.bookComponent(player);
        state.takeBookedComponent(player, 0);
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player));
    }

    // ========== TEST DECK ==========

    @Test
    void testPickDeckIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalArgumentException.class, () -> state.pickDeck(player, 5));
        assertThrows(IllegalArgumentException.class, () -> state.pickDeck(player, -1));
    }

    @Test
    void testPickDeckSuccess() {
        assertDoesNotThrow(() -> state.pickDeck(player, 1));
        state.leaveDeck(player);
        assertDoesNotThrow(() -> state.pickDeck(player, 2));
        state.leaveDeck(player);
        assertDoesNotThrow(() -> state.pickDeck(player, 3));
    }

    @Test
    void testLeaveDeck() {
        state.pickDeck(player, 1);
        assertDoesNotThrow(() -> state.leaveDeck(player));
    }

    // ========== TEST READY/FINISH SHIP ==========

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
    void testReadyLevel2ThrowsException() {
        assertThrows(IllegalStateException.class, () -> state2.ready(player3));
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

        Player p1 = new Player("P1", Color.RED, 2);
        Player p2 = new Player("P2", Color.BLUE, 2);
        Player p3 = new Player("P3", Color.GREEN, 2);
        Player p4 = new Player("P4", Color.YELLOW, 2);

        testGame.setNewPlayer(p1);
        testGame.setNewPlayer(p2);
        testGame.setNewPlayer(p3);
        testGame.setNewPlayer(p4);

        ShipBuildingState testState = new ShipBuildingState(testGame);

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

    // ========== TEST UNCOVERED COMPONENTS ==========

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

    // ========== TEST CHECK METHODS ==========

    @Test
    void testCheckPutableFalse() {
        assertFalse(state.checkPutable(player, 5, 5));
    }

    @Test
    void testCheckPutableWithValidComponent() {
        state.takeComponent(player);
        Component adjacentComponent = new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 100);
        player.getShip().putComponent(5, 4, adjacentComponent);
        assertTrue(state.checkPutable(player, 5, 5));
    }

    @Test
    void testIsTookComponentConnectedToAdjacent() {
        state.takeComponent(player);
        Component adjacentComponent = new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 100);
        player.getShip().putComponent(5, 4, adjacentComponent);
        assertTrue(state.isTookComponentConnectedToAdjacent(player, 5, 5));
    }

    @Test
    void testInFrontOfCannonEngineWithFunctionConnection() {
        Component functionComponent = new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 999);
        player.getShip().putComponent(4, 5, functionComponent);
        assertTrue(state.inFrontOfCannonEngine(player, 5, 5));
    }

    // ========== TEST SHIP ERROR MANAGEMENT ==========

    @Test
    void testManageShipErrorLevel1ThrowsException() {
        Component incompatibleComponent = new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 999);
        player.getShip().putComponent(5, 5, incompatibleComponent);
        assertThrows(IllegalArgumentException.class, () -> state.manageShipError(player));
    }

    @Test
    void testManageShipErrorLevel2WithShipDivision() {
        Component incompatibleComponent = new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 999);
        player3.getShip().putComponent(5, 5, incompatibleComponent);
        assertDoesNotThrow(() -> state2.manageShipError(player3));
        assertTrue(state2.getPlayerChooseShipPart().getOrDefault(player3.getNickname(), false));
    }

    @Test
    void testManageShipErrorLevel2LosesComponents() {
        Component incompatibleComponent = new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 999);
        player3.getShip().putComponent(6, 6, incompatibleComponent);
        assertDoesNotThrow(() -> state2.manageShipError(player3));
    }

    // ========== TEST SEMPLICI SENZA REFLECTION ==========

    @Test
    void testViewShipAndHideEnemyShip() {
        assertDoesNotThrow(() -> state.viewShip(player, player2.getNickname()));
        assertDoesNotThrow(() -> state.hideEnemyShip(player));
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
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player, null));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player, true));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player));
        assertThrows(IllegalStateException.class, () -> state.pass(player));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
    }

    @Test
    void testPopulateStateSnapshot() {
        GameStateSnapshot snapshot = new GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        ShipBuildingStateSnapshot shipSnap = snapshot.getShipBuildingStateSnapshot();
        assertNotNull(shipSnap);
        assertEquals(state.getAllComponents().size(), shipSnap.getComponentsCount());
    }

    @Test
    void testFinishShipTriggersThirdTimerWhenConditionsMet() throws InterruptedException {
        state2.setSecondTimerFinished(true);
        state2.finishShip(player3, 1);

        Thread.sleep(100);
        assertTrue(state2.getThirdTimerFinished());
    }

    // ========== TEST AGGIUNTIVI SEMPLICI ==========

    @Test
    void testChoosePartShipWithPlayerNotChoosing() {
        // Il giocatore non è in modalità scelta
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player, 0));
    }

    @Test
    void testRemoveComponentLevel2ThrowsException() {
        // Nel livello 2, removeComponent non è disponibile
        assertThrows(IllegalStateException.class, () -> state2.removeComponent(player3, 5, 5));
    }

    @Test
    void testRemoveComponentWithPlayerNotInRemoveMoment() {
        // Il giocatore non è in modalità rimozione
        assertThrows(IllegalStateException.class, () -> state.removeComponent(player, 5, 5));
    }

    @Test
    void testRemoveComponentWithAlreadyReadyPlayer() {
        // Imposta il giocatore come ready
        state.ready(player);

        // Non può rimuovere componenti se è ready
        assertThrows(IllegalArgumentException.class, () -> state.removeComponent(player, 5, 5));
    }

    @Test
    void testRemoveComponentWithInvalidPosition() {
        // Posizione invalida
        assertThrows(NullPointerException.class, () -> state.removeComponent(player, 3, 5));
    }

    @Test
    void testRemoveComponentWithEmptyPosition() {
        // Posizione vuota
        assertThrows(IllegalArgumentException.class, () -> state.removeComponent(player, 5, 5));
    }

    @Test
    void testChoosePartShipWithInvalidChoice() {
        // Scelta invalida
        assertThrows(IllegalArgumentException.class, () -> state.choosePartShip(player, 1));
    }

    // ========== TEST PER MIGLIORARE LA COVERAGE ==========

    @Test
    void testChoosePartShipWithPlayerChoosing() {
        // Testa choosePartShip quando il giocatore è in modalità scelta
        Component incompatibleComponent = new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 999);
        player3.getShip().putComponent(5, 5, incompatibleComponent);
        state2.manageShipError(player3);

        // Ora il giocatore dovrebbe essere in modalità scelta
        assertTrue(state2.getPlayerChooseShipPart().getOrDefault(player3.getNickname(), false));

        // Testa choosePartShip con scelta valida
        assertDoesNotThrow(() -> state2.choosePartShip(player3, 0));
    }

    @Test
    void testReadyWithShipError() {
        // Testa ready quando la nave ha errori
        Component incompatibleComponent = new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 999);
        player.getShip().putComponent(5, 5, incompatibleComponent);

        state.ready(player);
        state.ready(player2);

        // Dovrebbe passare al prossimo stato anche con errori
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testCheckCompatibilityWithValidComponent() {
        // Testa checkCompatibility con un componente valido
        Component component = new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 100);
        player.getShip().putComponent(5, 5, component);

        assertTrue(state.checkCompatibility(player, 5, 5));
    }

    @Test
    void testCheckCompatibilityWithNullComponent() {
        // Testa checkCompatibility con componente null
        assertFalse(state.checkCompatibility(player, 5, 5));
    }

    @Test
    void testIsTookComponentConnectedToAdjacentWithNoComponent() {
        // Testa isTookComponentConnectedToAdjacent senza componente in mano
        assertFalse(state.isTookComponentConnectedToAdjacent(player, 5, 5));
    }

    @Test
    void testIsTookComponentConnectedToAdjacentWithInvalidPosition() {
        // Testa isTookComponentConnectedToAdjacent con posizione non vuota
        Component component = new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 100);
        player.getShip().putComponent(5, 5, component);
        state.takeComponent(player);

        assertFalse(state.isTookComponentConnectedToAdjacent(player, 5, 5));
    }

    @Test
    void testInFrontOfCannonEngineWithNoFunctionConnections() {
        // Testa inFrontOfCannonEngine senza connessioni FUNCTION
        Component smoothComponent = new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 100);
        player.getShip().putComponent(5, 4, smoothComponent);

        assertFalse(state.inFrontOfCannonEngine(player, 5, 5));
    }

    @Test
    void testTakeUncoveredComponentWithValidIndex() {
        // Testa takeUncoveredComponent con indice valido
        state.takeComponent(player);
        state.leaveComponent(player);

        String result = state.takeUncoveredComponent(player2, 0);
        assertEquals("Component taken successfully!", result);
    }

    @Test
    void testRemoveComponentWithValidComponent() {
        // Testa removeComponent con componente valido
        Component component = new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 100);
        player.getShip().putComponent(5, 5, component);

        // Non possiamo testare direttamente perché richiede modalità rimozione
        assertThrows(IllegalStateException.class, () -> state.removeComponent(player, 5, 5));
    }

    @Test
    void testPopulateStateSnapshotComplete() {
        // Testa populateStateSnapshot completo
        GameStateSnapshot snapshot = new GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        ShipBuildingStateSnapshot shipSnap = snapshot.getShipBuildingStateSnapshot();
        assertNotNull(shipSnap);
        assertNotNull(shipSnap.getComponentsCount());
        assertNotNull(shipSnap.getInitialRanking());
        assertNotNull(shipSnap.getPlayerChooseShipPart());
        assertNotNull(shipSnap.getPlayerShipParts());
    }

    @Test
    void testGetPlayerChooseShipPart() {
        // Testa il getter per playerChooseShipPart
        assertNotNull(state2.getPlayerChooseShipPart());
        assertTrue(state2.getPlayerChooseShipPart().isEmpty());
    }

    @Test
    void testCleanupWithShutdown() {
        // Testa cleanup quando lo scheduler è già shutdown
        state2.cleanup();
        assertDoesNotThrow(() -> state2.cleanup());
    }

    @Test
    void testTryStartThirdTimerWithSecondTimerFinished() {
        // Testa tryStartThirdTimer con secondo timer finito
        state2.setSecondTimerFinished(true);
        state2.tryStartThirdTimer();

        // Dovrebbe avviare il terzo timer
        assertTrue(state2.getThirdTimerFinished());
    }
}
