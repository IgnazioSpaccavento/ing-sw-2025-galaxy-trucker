package org.example.States.OpenSpace;

import org.example.*;
import org.example.AdventureCard.OpenSpace;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.Network.DTO.GameStateSnapshot;
import org.junit.jupiter.api.*;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ActivateEngineStateTest {
    private Game game;
    private Player player1, player2, player3, player4;
    private ActivateEngineState state;
    private OpenSpace card;

    @BeforeEach
    void setup(){
        game = new Game();

        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 6, new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 12));
        ship1.putComponent(8, 7, new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 13));
        ship1.putComponent(7, 8, new DoubleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 14));
        ship1.putComponent(6, 7, new BatteryComponent(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 15, 3));
        player1 = new Player("Michele", Color.RED, 1);
        player1.setShip(ship1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 1);

        Ship ship2 = new ShipOne();
        ship2.putComponent(7, 5, new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 16));
        ship2.putComponent(8, 6, new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 17));
        ship2.putComponent(8, 7, new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 18));
        ship2.putComponent(8, 9, new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 19));
        ship2.putComponent(6, 7, new DoubleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 20));
        ship2.putComponent(7, 8, new DoubleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 21));
        ship2.putComponent(9, 5, new BatteryComponent(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 22, 1));
        player2 = new Player("Kim", Color.GREEN, 1);
        player2.setShip(ship2);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 4);

        Ship ship3 = new ShipOne();
        ship3.putComponent(7, 5, new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 23));
        ship3.putComponent(8, 6, new SingleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 24));
        player3 = new Player("Luca", Color.red, 1);
        player3.setShip(ship3);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 5);

        Ship ship4 = new ShipOne();
        ship4.putComponent(7, 8, new DoubleEngine(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 30));
        ship4.putComponent(9, 5, new BatteryComponent(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 31, 2));
        ship4.putComponent(9, 6, new BatteryComponent(FUNCTION, SMOOTH, SMOOTH, SMOOTH, -1, 0));
        player4 = new Player("Anna", Color.yellow, 1);
        player4.setShip(ship4);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 6);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(0, p1);
        ranking.add(1, p2);
        ranking.add(2, p3);
        ranking.add(3, p4);

        game.setRanking(ranking);
        card = new OpenSpace(3, 1);
        state = new ActivateEngineState(game, card);
        card.playCard(game);
    }

    @Test
    void testStateToString() {
        assertEquals("Activate Engine", state.stateToString());
    }

    @Test
    void testConstructor(){
        assertEquals(game, state.getGame());

        assertFalse(state.getReady().contains(player1));
        assertFalse(state.getReady().contains(player2));
        assertEquals(1, state.getReady().size());

        assertEquals(2, state.getPower().get(player1));
        assertEquals(4, state.getPower().get(player2));
        assertEquals(2, state.getPower().get(player3));
    }

    @Test
    void testChooseDoubleEngine(){
        DoubleEngine engine2 = (DoubleEngine) player2.getShip().getComponent(6, 7);
        BatteryComponent battery2 = (BatteryComponent) player2.getShip().getComponent(9, 5);
        state.chooseDoubleEngine(player2, engine2);
        assertEquals(6, state.getPower().get(player2));
        assertEquals(1, battery2.getAvailability());
        assertTrue(state.getEngine().get(player2).contains(engine2));

        DoubleEngine engine4 = (DoubleEngine) player4.getShip().getComponent(7, 8);
        state.chooseDoubleEngine(player4, engine4);
        state.chooseDoubleEngine(player4, engine4);
        assertFalse(state.getEngine().get(player4).contains(engine4));
    }

    @Test
    void testChooseDoubleEngineWhenReady() {
        state.ready(player1);
        DoubleEngine engine1 = (DoubleEngine) player1.getShip().getComponent(7, 8);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, engine1));
        assertEquals("Michele, you can't add Double Engine when you are ready", e1.getMessage());
    }

    @Test
    void testDeselectDoubleEngine() {
        DoubleEngine engine3 = (DoubleEngine) player4.getShip().getComponent(7, 8);
        state.chooseDoubleEngine(player4, engine3);
        assertTrue(state.getEngine().get(player4).contains(engine3));
        state.chooseDoubleEngine(player4, engine3);
        assertFalse(state.getEngine().get(player4).contains(engine3));
    }

    @Test
    void testReadyAlreadyReady(){
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()-> state.ready(player3));
        assertEquals("Already ready!", e1.getMessage());
    }

    @Test
    void testReadyValidPlayer(){
        state.ready(player1);
        assertTrue(state.getReady().contains(player1));
        assertEquals("ActivateEngineState", game.getCurrState().getClass().getSimpleName());

        assertFalse(state.getReady().contains(player2));
        assertFalse(state.getReady().contains(player3));
        assertFalse(state.getReady().contains(player4));
    }

    @Test
    void testAllPlayersReady(){
        state.ready(player1);
        state.ready(player2);
        state.ready(player4);
        assertTrue(state.getReady().contains(player2));
        assertTrue(state.getReady().contains(player4));
        assertEquals(state.getReady().size(), game.getRanking().size() - 1);

        assertEquals(player2, game.getRanking().getFirst().getKey());
        assertEquals(player3, game.getRanking().get(1).getKey());
        assertEquals(player4, game.getRanking().get(2).getKey());
        assertEquals(player1, game.getRanking().get(3).getKey());
        assertEquals(10, game.getRanking().getFirst().getValue());
        assertEquals(8, game.getRanking().get(1).getValue());
        assertEquals(6, game.getRanking().get(2).getValue());
        assertEquals(3, game.getRanking().get(3).getValue());
    }

    @Test
    void testChooseBattery() {
        BatteryComponent battery = (BatteryComponent) player2.getShip().getComponent(9, 5);

        state.chooseBattery(player2, battery);
        assertEquals(1, state.getBattery().get(player2).getFirst().getValue());

        state.chooseBattery(player2, battery);
        assertEquals(2, state.getBattery().get(player2).getFirst().getValue());

        DoubleEngine engine1 = (DoubleEngine) player2.getShip().getComponent(6, 7);
        DoubleEngine engine2 = (DoubleEngine) player2.getShip().getComponent(7, 8);
        state.chooseDoubleEngine(player2, engine1);
        state.chooseDoubleEngine(player2, engine2);

        state.ready(player2);
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> state.chooseBattery(player2, battery));
        assertEquals("Kim, you can't add battery when you are ready", e.getMessage());
    }

    @Test
    void testChooseBatteryNewBattery() {
        BatteryComponent battery1 = (BatteryComponent) player4.getShip().getComponent(9, 5);
        BatteryComponent battery2 = (BatteryComponent) player4.getShip().getComponent(9, 6);

        state.chooseBattery(player4, battery1);
        assertEquals(1, state.getBattery().get(player4).size());

        state.chooseBattery(player4, battery2);
        assertEquals(2, state.getBattery().get(player4).size());
    }

    @Test
    void testReadyWithMismatchedBatteriesAndEngines() {
        DoubleEngine engine = (DoubleEngine) player2.getShip().getComponent(6, 7);
        state.chooseDoubleEngine(player2, engine);

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> state.ready(player2));
        assertEquals("Kim, you don't have selected the same number of batteries and Double cannons", e.getMessage());
    }

    @Test
    void testFinishState() {
        player1.getShip().removeComponent(7, 6);
        player1.getShip().removeComponent(8, 7);

        ActivateEngineState newState = new ActivateEngineState(game, card);
        assertEquals(0, newState.getPower().get(player1));

        newState.ready(player1);
        newState.ready(player2);
        newState.ready(player3);
        newState.ready(player4);
        assertEquals(2, game.getRanking().size());
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());

    }

    @Test
    void testReadyWithPositivePowerAddsBrownAlien() {
        Cabine cabin = new Cabine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1,false);
        cabin.addAlien(Color.BLACK);
        player1.getShip().putComponent(3, 3, cabin);
        state.ready(player1);
        state.ready(player2);
        state.ready(player3);
        state.ready(player4);
        assertEquals(4, state.getPower().get(player1));
    }

    @Test
    void testPopulateStateSnapshot() {
        GameStateSnapshot snapshot = new GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getOpenSpaceCard());
        assertNotNull(snapshot.getTimestamp());
        assertNotNull(snapshot.getEnginePowerMap());
    }

    @Test
    void testPopulateStateSnapshotWithNullCard() {
        ActivateEngineState stateWithNullCard = new ActivateEngineState(game, null);
        GameStateSnapshot snapshot = new GameStateSnapshot();

        assertDoesNotThrow(() -> stateWithNullCard.populateStateSnapshot(snapshot));
    }

    @Test
    void testGetters() {
        assertNotNull(state.getReady());
        assertNotNull(state.getPower());
        assertNotNull(state.getEngine());
        assertNotNull(state.getBattery());
        assertEquals(card, state.getCard());
    }

    @Test
    void testPlayerSpecificGetters() {
        assertFalse(state.isPlayerReady(player3));
        assertFalse(state.isPlayerReady(player1));

        assertEquals(2, state.getPlayerPower(player1));
        assertEquals(0, state.getPlayerPower(new Player("NonExistent", Color.BLACK, 1)));

        assertNotNull(state.getPlayerEngines(player1));
        assertTrue(state.getPlayerEngines(player1).isEmpty());

        assertNotNull(state.getPlayerBatteries(player1));
        assertTrue(state.getPlayerBatteries(player1).isEmpty());

        assertNotNull(state.getPlayerEngines(new Player("NonExistent", Color.BLACK, 1)));
        assertNotNull(state.getPlayerBatteries(new Player("NonExistent", Color.BLACK, 1)));
    }

    @Test
    void testGettersReturnCopies() {
        List<Player> ready1 = state.getReady();
        List<Player> ready2 = state.getReady();

        assertNotSame(ready1, ready2);
        assertEquals(ready1.size(), ready2.size());

        assertNotSame(state.getPower(), state.getPower());
        assertNotSame(state.getEngine(), state.getEngine());
        assertNotSame(state.getBattery(), state.getBattery());
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> state.finishShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.pass(player1));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.removeComponent(player1, 0, 0));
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
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, null));
    }
}