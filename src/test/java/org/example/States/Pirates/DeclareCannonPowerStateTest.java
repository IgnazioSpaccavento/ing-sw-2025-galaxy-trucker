package org.example.States.Pirates;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Dimension.BIG;
import static org.example.EnumerationType.Direction.FRONT;
import static org.junit.jupiter.api.Assertions.*;

public class DeclareCannonPowerStateTest {

    private Game game;
    private Pirates pirates;
    private DeclareCannonPowerState state;
    private Player player;
    private Player player1;
    private Player player2;
    private BatteryComponent battery;
    private DoubleCannon cannon;
    private DoubleCannon cannon2;
    List<MutablePair<Player, Integer>> ranking;


    @BeforeEach
    public void setup() {
        game = new Game();
        CannonFire fire = new CannonFire(FRONT, BIG);
        pirates = new Pirates(2, 3, Arrays.asList(fire), 3, 1, 2);
        player = new Player("TestPlayer", Color.RED, 1);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2);
        cannon = new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, UNIVERSAL, 2);
        cannon2 = new DoubleCannon(SMOOTH, FUNCTION, SMOOTH, UNIVERSAL, 5);
        player1.getShip().putComponent(1, 1, battery);
        player1.getShip().putComponent(1, 2, cannon);
        player1.getShip().putComponent(1, 3, cannon2);
        state = new DeclareCannonPowerState(game, pirates, 0, 2);
    }

    @Test
    void testStateToString() {
        assertEquals("Declare Cannon Power",  state.stateToString());
    }

    @Test
    void testGetAvailableCommands() {
        assertEquals("  quit                   - Exit the game\n" +
                "  state                  - Shows the current game status\n" +
                "  chat                   - Send a message to the chat\n" +
                "  print ship             - Display a visualization of your ship\n" +
                "  print ship legend      - Show components legend\n" +
                "  ready\n" +
                "  declare double cannon + battery\n" +
                "  deselect double cannon + battery\n",state.getAvailableCommands());
    }

    @Test
    public void testDeclareDoubleCannonWithFunctionFrontAddsTwo() {
        int initialAvailability = battery.getAvailability();
        double initialCannonPower = state.getCannonPower();
        state.declareDoubleCannon(player1, cannon, battery);
        assertEquals(initialAvailability - 1, battery.getAvailability(), "Batteria non rimossa");
        assertEquals(initialCannonPower + 2, state.getCannonPower(), "Non aggiunta 2 di Cannon Power");
    }

    @Test
    public void testDeclareDoubleCannonWithFunctionFrontAddsOne() {
        double initialCannonPower = state.getCannonPower();
        state.declareDoubleCannon(player1, cannon2, battery);
        assertEquals(initialCannonPower + 1, state.getCannonPower(), "Non aggiunta 2 di Cannon Power");
    }

    @Test
    public void testDeclareDoubleCannonWithWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> {
            state.declareDoubleCannon(player2, cannon, battery);
        });
    }

    @Test
    public void testDeclareDoubleCannonThrowsIfBatteryUnavailable() {
        battery.setAvailable(0);
        assertThrows(IllegalArgumentException.class, () -> {
            state.declareDoubleCannon(player1, cannon, battery);
        });
    }

    @Test
    public void testDeselectDoubleCannonWithFunctionFrontAddsTwo() {
        battery.setAvailable(1);
        double initialCannonPower = state.getCannonPower();
        state.declareDoubleCannon(player1, cannon, battery);
        state.deselectDoubleCannon(player1, cannon, battery);
        assertEquals(initialCannonPower, state.getCannonPower(), "Non aggiunta 2 di Cannon Power");
    }

    @Test
    public void testDeselectDoubleCannonWithFunctionFrontAddsOne() {
        battery.setAvailable(1);
        double initialCannonPower = state.getCannonPower();
        state.declareDoubleCannon(player1, cannon2, battery);
        state.deselectDoubleCannon(player1, cannon2, battery);
        assertEquals(initialCannonPower, state.getCannonPower(), "Non aggiunta 2 di Cannon Power");
    }

    @Test
    public void testDeselectDoubleCannonRestoresBattery() {
        battery.setAvailable(1);
        state.declareDoubleCannon(player1, cannon, battery);
        state.deselectDoubleCannon(player1, cannon, battery);
        assertEquals(1, battery.getAvailability(), "Problema nell'aggiunta batteria");
    }

    @Test
    public void testDeselectDoubleCannonWithWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> {
            state.deselectDoubleCannon(player2, cannon, battery);
        });
    }

    @Test
    public void testDeselectDoubleCannonThrowsIfBatteryUnavailable() {
        battery.setAvailable(2);
        assertThrows(IllegalArgumentException.class, () -> {
            state.deselectDoubleCannon(player1, cannon, battery);
        });
    }

    @Test
    public void testReadyTie() {
        pirates.playCard(game);
        battery.setAvailable(1);
        state.declareDoubleCannon(player1, cannon, battery);
        state.ready(player1);
        assertEquals(1, pirates.getCurrentPlayer());
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    public void testReadyVictory() {
        pirates.playCard(game);
        battery.setAvailable(2);
        state.declareDoubleCannon(player1, cannon, battery);
        state.declareDoubleCannon(player1, cannon2, battery);
        state.ready(player1);
        assertEquals("ChooseToAttackState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    public void testReadyDefeat() {
        pirates.playCard(game);
        state.ready(player1);
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    public void testReadyWithWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> {
            state.ready(player2);
        });
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player));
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
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null));
        assertThrows(IllegalStateException.class, () -> state.declareEnginePower(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player, null));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player));
        assertThrows(IllegalStateException.class, () -> state.pass(player));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> state.printBookedComponent(player));
        assertThrows(IllegalStateException.class, () -> state.printTookComponent(player));
        assertThrows(IllegalStateException.class, () -> state.printUncoveredComponent(player));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, 0, null, 1, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
    }
}
