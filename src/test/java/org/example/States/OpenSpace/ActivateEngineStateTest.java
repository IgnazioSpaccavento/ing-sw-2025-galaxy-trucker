package org.example.States.OpenSpace;

import org.example.*;
import org.example.AdventureCard.OpenSpace;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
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

    @BeforeEach
    void setup(){
        game = new Game();

        // Player 1:
        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 6, new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 12));
        ship1.putComponent(8, 7, new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 13));
        ship1.putComponent(7, 8, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 14));
        ship1.putComponent(6, 7, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 15, 3));
        player1 = new Player("Michele", Color.RED, 1);
        player1.setShip(ship1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 1);

        // Player 2:
        Ship ship2 = new ShipOne();
        ship2.putComponent(7, 5, new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 16));
        ship2.putComponent(8, 6, new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 17));
        ship2.putComponent(8, 7, new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 18));
        ship2.putComponent(8, 9, new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 19));
        ship2.putComponent(6, 7, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 20));
        ship2.putComponent(7, 8, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 21));
        ship2.putComponent(9, 5, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 22, 1));
        player2 = new Player("Kim", Color.GREEN, 1);
        player2.setShip(ship2);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 4);

        // Player 3:
        Ship ship3 = new ShipOne();
        ship3.putComponent(7, 5, new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 23));
        ship3.putComponent(8, 6, new SingleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 24));
        player3 =  new Player("Luca", Color.red, 1);
        player3.setShip(ship3);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 5);

        // Player 4:
        Ship ship4 = new ShipOne();
        ship4.putComponent(7, 8, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 30));
        ship4.putComponent(9, 5, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 31, 2));
        ship4.putComponent(9, 6, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, 0));
        player4 = new Player("Anna", Color.yellow, 1);
        player4.setShip(ship4);
        MutablePair<Player, Integer> p4 = new MutablePair<>(player4, 6);


        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(0, p1);
        ranking.add(1, p2);
        ranking.add(2, p3);
        ranking.add(3, p4);

        game.setRanking(ranking);
        OpenSpace card = new OpenSpace(3, 1);
        state = new ActivateEngineState(game, card);
        card.playCard(game);
    }

    @Test
    void testStateToString() {
        assertEquals("Activate Engine", state.stateToString());
    }

    @Test
    void constructorTest(){
        assertEquals(game, state.getGame());

        assertFalse(state.getReady().contains(player1));
        assertFalse(state.getReady().contains(player2));
        assertTrue(state.getReady().contains(player3));
        assertEquals(1, state.getReady().size());

        assertEquals(2, state.getPower().get(player1));
        assertEquals(4, state.getPower().get(player2));
        assertEquals(2, state.getPower().get(player3));
    }

    @Test
    void chooseDoubleEngineTest(){
        // Player 2 chooses a double engine using deselectDoubleEngine
        DoubleEngine engine2 = (DoubleEngine) player2.getShip().getComponent(6, 7);
        BatteryComponent battery2 = (BatteryComponent) player2.getShip().getComponent(9, 5);
        state.deselectDoubleEngine(player2, engine2);
        assertEquals(6, state.getPower().get(player2));
        assertEquals(1, battery2.getAvailability());
        assertTrue(state.getEngine().get(player2).contains(engine2));

        // chooseDoubleEngine should throw IllegalStateException
        IllegalStateException e2 = assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player2, engine2, battery2));
        assertEquals("Wrong State", e2.getMessage());

        // Player 4 tries to choose the same double engine twice using deselectDoubleEngine
        DoubleEngine engine4 = (DoubleEngine) player4.getShip().getComponent(7, 8);
        state.deselectDoubleEngine(player4, engine4);
        state.deselectDoubleEngine(player4, engine4); // This should remove it
        assertFalse(state.getEngine().get(player4).contains(engine4));
    }

    @Test
    void deselectDoubleEngineTest() {
        // Player one calls ready method, so he is now in the ready list. He can't call the deselectDoubleEngine method
        state.ready(player1);
        DoubleEngine engine1 = (DoubleEngine) player1.getShip().getComponent(7, 8);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player1, engine1));

        // Player 4 uses deselectDoubleEngine to add and then remove an engine
        DoubleEngine engine3 = (DoubleEngine) player4.getShip().getComponent(7, 8);
        state.deselectDoubleEngine(player4, engine3);
        assertTrue(state.getEngine().get(player4).contains(engine3));
        state.deselectDoubleEngine(player4, engine3);
        assertFalse(state.getEngine().get(player4).contains(engine3));
    }

    @Test
    void readyTest(){
        // Player 3 is already in the readyPlayer list, so when he calls the ready method, an IllegalStateException is thrown:
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()-> state.ready(player3));
        assertEquals("Already ready!", e1.getMessage());

        // Player 1 make a call to the ready method, so he is now in the readyPlayer list:
        state.ready(player1);
        assertTrue(state.getReady().contains(player1));
        assertTrue(state.getReady().contains(player3));
        assertEquals("ActivateEngineState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");

        // Player 2 and Player 4 aren't ready yet, so they mustn't be in the readyPlayer list:
        assertFalse(state.getReady().contains(player2));
        assertFalse(state.getReady().contains(player4));

        // All the players are ready now:
        state.ready(player2);
        state.ready(player4);
        assertTrue(state.getReady().contains(player2));
        assertTrue(state.getReady().contains(player4));
        assertEquals(state.getReady().size(), game.getRanking().size());
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");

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
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player1));
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player1, 0));
    }

    @Test
    void testChooseDoubleEngineThrowsException() {
        DoubleEngine engine = (DoubleEngine) player2.getShip().getComponent(6, 7);
        BatteryComponent battery = (BatteryComponent) player2.getShip().getComponent(9, 5);

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player2, engine, battery));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testChooseBattery() {
        BatteryComponent battery = (BatteryComponent) player2.getShip().getComponent(9, 5);

        // Test adding a battery
        state.chooseBattery(player2, battery);
        assertEquals(1, state.getBattery().get(player2).get(0).getValue());

        // Test adding the same battery again
        state.chooseBattery(player2, battery);
        assertEquals(2, state.getBattery().get(player2).get(0).getValue());

        // Aggiungi due motori doppi per bilanciare le due batterie
        DoubleEngine engine1 = (DoubleEngine) player2.getShip().getComponent(6, 7);
        DoubleEngine engine2 = (DoubleEngine) player2.getShip().getComponent(7, 8);
        state.deselectDoubleEngine(player2, engine1);
        state.deselectDoubleEngine(player2, engine2);

        // Test that ready player can't choose battery
        state.ready(player2);
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> state.chooseBattery(player2, battery));
        assertEquals("Kim, you can't add battery when you are ready", e.getMessage());
    }

    @Test
    void testAddPropertyChangeListener() {
        BatteryComponent battery = (BatteryComponent) player2.getShip().getComponent(9, 5);

        // This should not throw any exception
        assertDoesNotThrow(() -> state.addPropertyChangeListener(null, battery));
    }

    @Test
    void testAllPlayersReadyTransitionsState() {
        // Make all players ready
        state.ready(player1);
        state.ready(player2);
        state.ready(player4);

        // All players should be ready
        assertEquals(4, state.getReady().size());
        assertTrue(state.getReady().contains(player1));
        assertTrue(state.getReady().contains(player2));
        assertTrue(state.getReady().contains(player3));
        assertTrue(state.getReady().contains(player4));

        // State should have transitioned to DrawCardState
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testReadyWithMismatchedBatteriesAndEngines() {
        // Add a double engine without adding a battery
        DoubleEngine engine = (DoubleEngine) player2.getShip().getComponent(6, 7);
        state.deselectDoubleEngine(player2, engine);

        // Try to call ready - should fail because batteries != engines
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> state.ready(player2));
        assertEquals("Kim, you don't have selected the same number of batteries and Double cannons", e.getMessage());
    }
}
