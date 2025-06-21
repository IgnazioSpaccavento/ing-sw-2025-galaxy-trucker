//package org.example.States.OpenSpace;
//
//import org.example.*;
//import org.example.AdventureCard.*;
//import org.example.Components.*;
//import org.example.DataStructures.MutablePair;
//import org.example.EnumerationType.ConnectionType;
//import org.example.Ship.*;
//import org.example.States.DrawCardState;
//import org.junit.jupiter.api.*;
//
//import java.awt.*;
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//public class OpenSpaceStateTest {
//    Game game;
//    Player player1, player2, player3;
//    ActivateEngineState state;
//    OpenSpace card;
//
//    @BeforeEach
//    void setup(){
//        game = new Game();
//
//        // Player 1:
//        Ship ship1 = new ShipOne();
//        ship1.putComponent(7, 6, new SingleEngine(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 12));
//        ship1.putComponent(8, 7, new SingleEngine(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 13));
//        ship1.putComponent(7, 8, new DoubleEngine(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 14));
//        ship1.putComponent(6, 7, new BatteryComponent(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 15, 3));
//        player1 = new Player("Michele", Color.RED, 1);
//        player1.setShip(ship1);
//        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 1);
//
//        // Player 2:
//        Ship ship2 = new ShipOne();
//        ship2.putComponent(7, 5, new SingleEngine(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 16));
//        ship2.putComponent(8, 6, new SingleEngine(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 17));
//        ship2.putComponent(8, 7, new SingleEngine(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 18));
//        ship2.putComponent(8, 9, new SingleEngine(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 19));
//        ship2.putComponent(6, 7, new DoubleEngine(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 20));
//        ship2.putComponent(7, 8, new DoubleEngine(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 21));
//        ship2.putComponent(9, 5, new BatteryComponent(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 22, 1));
//        player2 = new Player("Kim", Color.GREEN, 1);
//        player2.setShip(ship2);
//        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 4);
//
//        // Player 3:
//        Ship ship3 = new ShipOne();
//        ship3.putComponent(7, 5, new SingleEngine(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 23));
//        ship3.putComponent(8, 6, new SingleEngine(ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, ConnectionType.SMOOTH, 24));
//        player3 =  new Player("Luca", Color.red, 1);
//        player3.setShip(ship3);
//        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 5);
//
//        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
//        ranking.add(0, p1);
//        ranking.add(1, p2);
//        ranking.add(2, p3);
//
//        game.setRanking(ranking);
//        card = new OpenSpace(3, 1);
//        state = new ActivateEngineState(game, card);
//        card.playCard(game);
//    }
//
//    @Test
//    void checkNumDoubleEnginesAndInitialEnginePower(){
//        assertEquals(1, state.getNumDoubleEngines(0));
//        assertEquals(2, state.getEnginePower(0));
//
//        assertEquals(2, state.getNumDoubleEngines(1));
//        assertEquals(4, state.getEnginePower(1));
//
//        assertEquals(0, state.getNumDoubleEngines(2));
//        assertEquals(2, state.getEnginePower(2));
//    }
//
//    @Test
//    void checkReadyList(){
//        assertNotNull(state.getReady());
//        assertEquals(state.getReady(0), player3);
//
//        assertFalse(state.getReady().contains(player2));
//        state.ready(player2);
//        assertTrue(state.getReady().contains(player2));
//
//        // When all the Players are ready, we go to a new DrawCardState
//        state.ready(player1);
//        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
//    }
//
//    @Test
//    void checkEngineSelection(){
//        assertEquals("DoubleEngine", player2.getShip().getComponent(6, 7).getClass().getSimpleName(), "Il componente non è quello corretto.");
//
//        state.chooseDoubleEngine(player2, (DoubleEngine) player2.getShip().getComponent(6, 7), (BatteryComponent) player2.getShip().getComponent(9, 5));
//        assertEquals(1, state.getSelectedEngines(1).size());
//        assertEquals(0, ((BatteryComponent) player2.getShip().getComponent(9, 5)).getAvailability());
//
//        state.deselectDoubleEngine(player2, (DoubleEngine) player2.getShip().getComponent(6, 7), (BatteryComponent) player2.getShip().getComponent(9, 5));
//        assertEquals(0, state.getSelectedEngines(1).size());
//        assertEquals(1, ((BatteryComponent) player2.getShip().getComponent(9, 5)).getAvailability());
//    }
//}
