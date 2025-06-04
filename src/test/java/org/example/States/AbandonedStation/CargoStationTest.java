package org.example.States.AbandonedStation;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.example.States.DrawCardState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.*;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class CargoStationTest {

    private Game game;
    private Player player1;
    private Player player2;
    private CargoStation state;
    private AbandonedStation card;
    private List<Color> cargos;

    @BeforeEach
    public void setup() {
        game = new Game();
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.BLUE, 1);

        CargoHold hold1 = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3);
        CargoHold hold2 = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3);
        player1.getShip().putComponent(6, 6, hold1);
        player2.getShip().putComponent(6, 7, hold2);

        cargos = new ArrayList<>(Arrays.asList(Color.RED, Color.BLUE));

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 10));
        ranking.add(new MutablePair<>(player2, 5));
        game.setRanking(ranking);

        card = new AbandonedStation(2, 1, cargos, 1, 2 );

        state = new CargoStation(game, card, cargos);
        state.setLandingPlayer(0); // player1
    }

    @Test
    public void testStateToString() {
        assertEquals("Cargo Station", state.stateToString());
    }

    @Test
    void testGetAvailableCommands() {
        assertEquals("  quit                   - Exit the game\n" +
                "  state                  - Shows the current game status\n" +
                "  chat                   - Send a message to the chat\n" +
                "  print ship             - Display a visualization of your ship\n" +
                "  print ship legend      - Show components legend\n" +
                "  ready\n" +
                "  add cargo\n" +
                "  remove cargo\n",state.getAvailableCommands());
    }


    @Test
    public void testReadyWithWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.ready(player2));
    }


    @Test
    public void testAddCargoWrongPlayer() {
        CargoHold hold = (CargoHold) player2.getShip().getComponent(6, 7);
        assertThrows(IllegalStateException.class, () -> state.addCargo(player2, Color.RED, hold));
    }

    @Test
    public void testAddCargoInvalidColor() {
        CargoHold hold = (CargoHold) player1.getShip().getComponent(6, 6);
        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.GREEN, hold));
    }

    @Test
    public void testRemoveCargoValid() {
        CargoHold hold = (CargoHold) player1.getShip().getComponent(6, 6);
        hold.addCargo(Color.RED);
        state.removeCargo(player1, Color.RED, hold);
        assertTrue(hold.getCargo().isEmpty());
        assertTrue(cargos.contains(Color.RED));
    }

    @Test
    public void testRemoveCargoWrongPlayer() {
        CargoHold hold = (CargoHold) player1.getShip().getComponent(6, 6);
        hold.addCargo(Color.RED);
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player2, Color.RED, hold));
    }

    @Test
    public void testRemoveCargoInvalid() {
        CargoHold hold = (CargoHold) player1.getShip().getComponent(6, 6);
        assertThrows(IllegalArgumentException.class, () -> state.removeCargo(player1, Color.GREEN, hold));
    }

    @Test
    public void testReadyThrowsIfWrongPlayer() {
        state.setLandingPlayer(1);
        assertThrows(IllegalStateException.class, () -> state.ready(player1));
    }

    @Test
    public void testAddCargoThrowsIfWrongPlayer() {
        state.setLandingPlayer(1);
        CargoHold hold = (CargoHold) player1.getShip().getComponent(6, 6);
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.RED, hold));
    }

    @Test
    public void testAddCargoThrowsIfNotSpecialWithRed() {
        CargoHold hold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 3);
        player1.getShip().putComponent(6, 6, hold);
        cargos = new ArrayList<>(List.of(Color.RED));
        state = new CargoStation(game, card, cargos);
        state.setLandingPlayer(0);

        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.RED, hold));
    }

    @Test
    public void testAddCargoThrowsIfHoldIsFull() {
        CargoHold hold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, true, 1); // size 1
        hold.addCargo(Color.RED);
        player1.getShip().putComponent(6, 6, hold);
        cargos = new ArrayList<>(List.of(Color.RED));
        state = new CargoStation(game, card, cargos);
        state.setLandingPlayer(0);

        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.RED, hold));
    }

    @Test
    public void testAddCargoThrowsIfColorUnavailable() {
        CargoHold hold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, true, 3);
        player1.getShip().putComponent(6, 6, hold);
        cargos = new ArrayList<>();
        state = new CargoStation(game, card, cargos);
        state.setLandingPlayer(0);

        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.RED, hold));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.RED));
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
        assertThrows(IllegalStateException.class, () -> state.pass(player1));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.printBookedComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.printTookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.printUncoveredComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, 0, null, 1, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player1));
    }
}
