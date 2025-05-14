package org.example.States.AbandonedStation;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.BatteryComponent;
import org.example.Components.DoubleEngine;
import org.example.Components.DoubleCannon;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Player;
import org.example.States.DrawCardState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.*;
import java.util.List;

import static java.awt.Color.*;
import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class LandStationTest {

    private Game game;
    private AbandonedStation card;
    private List<MutablePair<Player, Integer>> ranking;
    private Player player1;
    private Player player2;
    private LandStation state;
    private List<Color> cargos;

    @BeforeEach
    void setup() {
        game = new Game();
        cargos = new ArrayList<>(Arrays.asList(Color.RED, Color.BLUE));
        card = new AbandonedStation(1, 1, cargos, 32, 1);
        ranking = new ArrayList<>();
        Deque<Integer> enoughAstroPlayers = new ArrayDeque<>();
        enoughAstroPlayers.add(0);
        state = new LandStation(game, card, enoughAstroPlayers);

        // Player 1
        player1 = new Player("Michele", red, 1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 4);
        player1.setShip(new org.example.Ship.ShipOne());
        Cabine cabine1 = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        player1.getShip().putComponent(7, 6, cabine1);
        cabine1.setNumAstronauts(2);
        ranking.add(p1);

        // Player 2
        player2 = new Player("Barbero", green, 1);
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 2);
        player2.setShip(new org.example.Ship.ShipOne());
        ranking.add(p2);

        game.setRanking(ranking);
    }

    @Test
    void testReadyValidPlayer() {
        card.playCard(game);
        LandStation state = (LandStation) game.getCurrState();

        assertDoesNotThrow(() -> state.ready(player1));
        assertEquals(0, state.getLandingPlayer());
        assertInstanceOf(CargoStation.class, game.getCurrState());
    }

    @Test
    void testReadyInvalidPlayerThrows() {
        card.playCard(game);
        LandStation state = (LandStation) game.getCurrState();

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.ready(player2));
        assertEquals("Barbero isn't your turn now", ex.getMessage());
    }

    @Test
    void testPassChangesStateTwiceIfLastPlayer() {
        card.playCard(game);
        LandStation state = (LandStation) game.getCurrState();

        assertDoesNotThrow(() -> state.pass(player1));
        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void testPassInvalidPlayerThrows() {
        card.playCard(game);
        LandStation state = (LandStation) game.getCurrState();

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> state.pass(player2));
        assertEquals("Barbero isn't your turn now", ex.getMessage());
    }

    @Test
    public void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoHoldComponent(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoToAdd(player1, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.chooseEngineComponent(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> state.declareCabines(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.declareCannonPower(player1));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 1)));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.declareEnginePower(player1, new ArrayList<>()));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleCannon(player1, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1)));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player1));
    }

    @Test
    void testToStringMethods() {
        card.playCard(game);
        LandStation state = (LandStation) game.getCurrState();

        assertEquals("Land Station", state.stateToString());
        assertTrue(state.getAvailableCommands().contains("ready"));
        assertTrue(state.getAvailableCommands().contains("pass"));
    }
}
