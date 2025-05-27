package org.example;

import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.DataStructures.MutablePair;
import org.example.Ship.ShipOne;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import static org.junit.jupiter.api.Assertions.*;

public class GameTest {
    private Game game;
    private Player player1;
    private Player player2;
    List<MutablePair<Player, Integer>> ranking;


    @BeforeEach
    public void setUp() {
        game = new Game();
        game.setLevel(1);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        player1.setShip(new ShipOne());
        player2.setShip(new ShipOne());
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 1));
        ranking.add(new MutablePair<>(player2, 2));
        game.setRanking(ranking);
    }

    @Test
    public void testAddPlayersAndSetRanking() {
        assertEquals(2, game.getRanking().size());
        assertEquals(player1, game.getRanking().getFirst().getKey());
        assertEquals(1, game.getRanking().getFirst().getValue());
    }

    @Test
    public void testStepForward() {
        game.stepForward(player1, 1);
        assertEquals(3, game.getRanking().getFirst().getValue());
    }

    @Test
    public void testStepBack() {
        game.stepBack(player1, 1);
        assertEquals(2, game.getRanking().getFirst().getValue());
    }

    @Test
    public void testStepForwardGroup() {
        game.stepForwardGroup(List.of(1, 2));
        assertEquals(5, game.getRanking().get(0).getValue());
        assertEquals(3, game.getRanking().get(1).getValue());
    }

    @Test
    public void testGetMinAstronautPlayer() {
        Cabine cabin1 = new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, true);
        Cabine cabin2 = new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 2, true);
        cabin1.setNumAstronauts(0);
        cabin2.setNumAstronauts(2);
        player1.getShip().putComponent(0, 0, cabin1);
        player2.getShip().putComponent(0, 0, cabin2);
        assertEquals(player1, game.getMinAstronautPlayer());
    }


    @Test
    public void testGetPlayerIndex() {
        assertEquals(0, game.getPlayerIndex(player1));
        assertEquals(1, game.getPlayerIndex(player2));
    }

    @Test
    public void testSetAndGetDeck() {
        Stack<org.example.AdventureCard.AdventureCard> deck = new Stack<>();
        game.setDeck(deck);
        assertEquals(deck, game.getDeck());
    }

    @Test
    public void testColorAssignment() {
        Color c1 = game.getFirstAvailableColor();
        Color c2 = game.getFirstAvailableColor();
        assertNotEquals(c1, c2);
    }

    @Test
    public void testGetPlayerFromNickname() {
        assertEquals(player2, game.getPlayerFromNickname("Allegra"));
    }

    @Test
    public void testGetPlayerFromNicknameError() {
        assertThrows(IllegalStateException.class, () -> game.getPlayerFromNickname("Gigi"));
    }

    @Test
    public void testSetNumPlayersValid() {
        game.setNumPlayers(3);
        assertEquals(3, game.getNumPlayers());
    }

    @Test
    public void testSetNumPlayersInvalid() {
        assertThrows(IllegalArgumentException.class, () -> game.setNumPlayers(1));
        assertThrows(IllegalArgumentException.class, () -> game.setNumPlayers(5));
    }

    @Test
    public void testGetAvailableColors() {
        List<Color> available = game.getAvailableColors();
        assertTrue(available.contains(Color.RED));
    }

    @Test
    public void testGetPlayerFromNickname2() {
        game.setNewPlayer(player1);
        assertEquals(player1, game.getPlayerFromNickname2("Giovanni"));
    }

    @Test
    public void testGetPlayerFromNickname2Throws() {
        assertThrows(IllegalStateException.class, () -> game.getPlayerFromNickname2("Ghost"));
    }

    @Test
    public void testSetLevelInitializesGameAndState() {
        game.setLevel(1);
        assertEquals("NoActionState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    public void testStartWithEnoughPlayers() throws IOException, ParseException {
        game.setNewPlayer(player1);
        game.setNewPlayer(player2);
        game.start();
        assertEquals("ShipBuildingState", game.getCurrState().getClass().getSimpleName(), "Lo stato iniziale dovrebbe essere NoActionState.");
    }

    @Test
    public void testStartWithNotEnoughPlayers() {
        game.setNewPlayer(player1);
        assertThrows(IllegalStateException.class, () -> game.start());
    }

    @Test
    public void testCheckPlayers() {
        Cabine cabin = new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, true);
        CargoHold cargoHold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 2, false, 2);
        CargoHold cargoHold2 = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 3, true, 2);
        cargoHold.addCargo(Color.BLUE);
        cargoHold.addCargo(Color.YELLOW);
        cargoHold2.addCargo(Color.RED);
        cargoHold2.addCargo(Color.GREEN);
        player1.getShip().putComponent(0, 0, cabin);
        player2.getShip().putComponent(0, 0, cargoHold);
        player2.getShip().putComponent(1, 0, cargoHold2);
        game.checkPlayers();
        assertEquals(1, game.getRanking().size());
        assertEquals(6, player2.getCredit());
    }

    @Test
    public void testDisconnectAndReconnectPlayer() {
        game.setNewPlayer(player1);
        game.setNewPlayer(player2);
        game.disconnectPlayer(player1);
        assertEquals(1, game.getConnectedPlayers());
        game.reconnectPlayer(player1);
        assertEquals(2, game.getConnectedPlayers());
    }

    @Test
    public void testEndGame() {
        Player player3 = new Player("Giuseppe", Color.GREEN, 1);
        game.setNewPlayer(player1);
        game.setNewPlayer(player2);
        game.setNewPlayer(player3);
        game.lostPlayer(player3);
        CargoHold cargoHold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2);
        CargoHold cargoHold2 = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 2, true, 2);
        cargoHold.addCargo(Color.BLUE);
        cargoHold.addCargo(Color.YELLOW);
        cargoHold2.addCargo(Color.RED);
        cargoHold2.addCargo(Color.GREEN);
        player1.getShip().putComponent(0, 0, cargoHold2);
        player2.getShip().putComponent(0, 0, cargoHold);
        assertEquals("""
                1^ place : Giovanni with 12 points
                2^ place : Allegra with 9 points
                3^ place : Giuseppe with 0 points
                """, game.endGame());
    }

}
