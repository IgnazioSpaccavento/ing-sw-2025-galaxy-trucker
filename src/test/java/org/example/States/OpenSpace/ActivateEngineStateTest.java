package org.example.States.OpenSpace;

import org.example.*;
import org.example.AdventureCard.OpenSpace;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.States.DrawCardState;
import org.junit.jupiter.api.*;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.DoubleAdder;

public class ActivateEngineStateTest {
    Game game;
    Player player1, player2, player3, player4;
    OpenSpace card;
    ActivateEngineState state;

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
        card = new OpenSpace(3, 1);
        state = new ActivateEngineState(game, card);
        card.playCard(game);
    }

    @Test
    void testStateToString() {
        assertEquals("Activate Engine", state.stateToString());
    }

    @Test
    void testGetAvailableCommands() {
        assertEquals("  quit                   - Exit the game\n" +
                "  state                  - Shows the current game status\n" +
                "  chat                   - Send a message to the chat\n" +
                "  print ship             - Display a visualization of your ship\n" +
                "  print ship legend      - Show components legend\n" +
                "  choose double engine + battery\n" +
                "  deselect double engine + battery\n" +
                "  ready\n",state.getAvailableCommands());
    }

    @Test
    void constructorTest(){
        assertEquals(game, state.getGame());

        assertFalse(state.getReady().contains(player1));
        assertFalse(state.getReady().contains(player2));
        assertTrue(state.getReady().contains(player3));
        assertEquals(1, state.getReady().size());

        assertEquals(2, state.getEnginePower(0));
        assertEquals(4, state.getEnginePower(1));
        assertEquals(2, state.getEnginePower(2));

        assertEquals(1, state.getNumDoubleEngines(0));
        assertEquals(2, state.getNumDoubleEngines(1));
        assertEquals(0, state.getNumDoubleEngines(2));
    }

    @Test
    void chooseDoubleEngineTest(){
        // Player 2 chooses a double engine, and he's allowed to
        DoubleEngine engine2 = (DoubleEngine) player2.getShip().getComponent(6, 7);
        BatteryComponent battery2 = (BatteryComponent) player2.getShip().getComponent(9, 5);
        state.chooseDoubleEngine(player2, engine2, battery2);
        assertEquals(1, state.getNumDoubleEngines(1));
        assertEquals(6, state.getEnginePower(1));
        assertEquals(0, battery2.getAvailability());
        assertTrue(state.getSelectedEngines(1).contains(engine2));

        // Player one calls ready method, so he is now in the ready list. He can't call the chooseDoubleEngine method
        state.ready(player1);
        DoubleEngine engine1 = (DoubleEngine) player1.getShip().getComponent(7, 8);
        BatteryComponent battery1 = (BatteryComponent) player1.getShip().getComponent(6, 7);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->{state.chooseDoubleEngine(player1, engine1, battery1);});
        assertEquals("Not your time to choose!", e1.getMessage());

        // Player 2 hasn't got any battery anymore, so he can't call the chooseDoubleEngine method
        IllegalStateException e2 = assertThrows(IllegalStateException.class, () -> {state.chooseDoubleEngine(player2, engine2, battery2);});
        assertEquals("Not enough batteries", e2.getMessage());

        // Player 4 chooses twice the same double engine
        DoubleEngine engine4 = (DoubleEngine) player4.getShip().getComponent(7, 8);
        BatteryComponent battery4 = (BatteryComponent) player4.getShip().getComponent(9, 5);
        state.chooseDoubleEngine(player4, engine4, battery4);
        IllegalStateException e3 = assertThrows(IllegalStateException.class, ()->{state.chooseDoubleEngine(player4, engine4, battery4);});
        assertEquals("You have already activated this", e3.getMessage());
    }

    @Test
    void deselectDoubleEngineTest() {
        // Player one calls ready method, so he is now in the ready list. He can't call the deselectDoubleEngine method
        state.ready(player1);
        DoubleEngine engine1 = (DoubleEngine) player1.getShip().getComponent(7, 8);
        BatteryComponent battery1 = (BatteryComponent) player1.getShip().getComponent(6, 7);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> {
            state.deselectDoubleEngine(player1, engine1, battery1);
        });
        assertEquals("Already ready!", e1.getMessage());

        // Player 2 hasn't activated any Double Engine, but he calls the deselectDoubleEngine method
        DoubleEngine engine2 = (DoubleEngine) player2.getShip().getComponent(6, 7);
        BatteryComponent battery2 = (BatteryComponent) player2.getShip().getComponent(9, 5);
        IllegalStateException e2 = assertThrows(IllegalStateException.class, ()->{state.deselectDoubleEngine(player2, engine2, battery2);});
        assertEquals("You didn't activate this engine", e2.getMessage());

        // Player 2 activates then disables the same double engine
        state.chooseDoubleEngine(player2, engine2, battery2);
        assertTrue(state.getSelectedEngines(1).contains(engine2));
        assertEquals(0, battery2.getAvailability());
        state.deselectDoubleEngine(player2, engine2, battery2);
        assertFalse(state.getSelectedEngines(1).contains(engine2));
        assertEquals(1, battery2.getAvailability());

        // Player
        DoubleEngine engine3 = (DoubleEngine) player4.getShip().getComponent(7, 8);
        BatteryComponent battery3 = (BatteryComponent) player4.getShip().getComponent(9, 5);
        BatteryComponent battery4 = (BatteryComponent) player4.getShip().getComponent(9, 6);

        state.chooseDoubleEngine(player4, engine3, battery3);
        IllegalStateException e3 = assertThrows(IllegalStateException.class, ()->{state.deselectDoubleEngine(player4, engine3, battery4);});
        assertEquals("Not enough space in this battery component", e3.getMessage());
    }

    @Test
    void readyTest(){
        // Player 3 is already in the readyPlayer list, so when he calls the ready method, an IllegalStateException is thrown:
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->{state.ready(player3);});
        assertEquals("Already ready!", e1.getMessage());

        // Player 1 make a call to the ready method, so he is now in the readyPlayer list:
        state.ready(player1);
        assertTrue(state.getReady().contains(player1));
        assertTrue(state.getReady().contains(player3));
        assertInstanceOf(ActivateEngineState.class, game.getCurrState());

        // Player 2 and Player 4 aren't ready yet, so they mustn't be in the readyPlayer list:
        assertFalse(state.getReady().contains(player2));
        assertFalse(state.getReady().contains(player4));

        // All the players are ready now:
        state.ready(player2);
        state.ready(player4);
        assertTrue(state.getReady().contains(player2));
        assertTrue(state.getReady().contains(player4));
        assertEquals(state.getReady().size(), game.getRanking().size());
        assertInstanceOf(DrawCardState.class, game.getCurrState());

        /*
        1) Player 1 should now be in the position 3 (initial position = 1 + 2 * SingleEngine)
        2) Player 2 should now be in the position 11 (initial position = 4 + 4 * SingleEngine + 2 * player surpassed)
        3) Player 3 should now be in the position 8
        4) Player 4 should now be in the position 6
        the ranking order should now be
        1- Player 2 -> 11
        2- Player 3 -> 8
        3- Player 4 -> 6
        4- Player 1 -> 3
         */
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
        assertThrows(IllegalStateException.class, () -> state.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.pass(player1));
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
