package org.example.States.Planets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Stack;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Planets;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LandPlanetTest {
    private Game game;
    private LandPlanet state;
    private Player player1;
    private Player player2;
    private Player player3;
    private Planets planetsCard;


    @BeforeEach
    void setUp() {
        game = new Game();
        player1 = new Player("Player1", Color.RED, 0);
        player2 = new Player("Player2", Color.BLUE, 1);
        player3 = new Player("Player3", Color.GREEN, 2);
        
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        ranking.add(new MutablePair<>(player3, 2));
        game.setRanking(ranking);

        List<HashMap<Color, Integer>> cargoForPlanet = new ArrayList<>();
        HashMap<Color, Integer> planetCargo = new HashMap<>();
        planetCargo.put(Color.RED, 2);
        planetCargo.put(Color.BLUE, 1);
        cargoForPlanet.add(planetCargo);
        
        planetsCard = new Planets(1, 2, cargoForPlanet, 1, 1);
        
        Stack<AdventureCard> deck = new Stack<>();
        deck.push(planetsCard);
        game.setDeck(deck);
        
        planetsCard.playCard(game);
        state = (LandPlanet) game.getCurrState();
    }

    @Test
    void testStateToString() {
        assertEquals("Land Planet", state.stateToString());
    }

    @Test
    void testGetAvailableCommands() {
        assertEquals("  quit                   - Exit the game\n" +
                "  state                  - Shows the current game status\n" +
                "  chat                   - Send a message to the chat\n" +
                "  print ship             - Display a visualization of your ship\n" +
                "  print ship legend      - Show components legend\n" +
                "  choose planet {integer}\n" +
                "  ready\n" +
                "  pass\n",state.getAvailableCommands());
    }

    @Test
    void testChoosePlanet() {
        // Test scelta valida
        assertDoesNotThrow(() -> state.choosePlanet(player1, 0));

        // Test quando non è il turno del giocatore
        assertThrows(IllegalArgumentException.class, () -> state.choosePlanet(player2, 1));

        // Test giocatore che tenta di scegliere un secondo pianeta
        assertThrows(IllegalArgumentException.class, () -> state.choosePlanet(player1, 1));

        // Test giocatore che tenta di scegliere un pianeta già scelto
        state.ready(player1);
        assertThrows(IllegalArgumentException.class, () -> state.choosePlanet(player2, 0));

        // Test sequenza corretta di turni
        assertDoesNotThrow(() -> state.choosePlanet(player2, 1));
        state.ready(player2);
        assertDoesNotThrow(() -> state.choosePlanet(player3, 2));
    }

    @Test
    void testReady() {
        // Test ready senza aver scelto un pianeta
        assertThrows(IllegalArgumentException.class, () -> state.ready(player1));

        // Test ready quando non è il turno del giocatore
        assertThrows(IllegalArgumentException.class, () -> state.ready(player2));

        // Reset per test successivo
        setUp();
        // Test caso VERO: giocatore è in passPlayer
        state.pass(player1);
        assertThrows(IllegalArgumentException.class, () -> state.ready(player1));

        // Test caso FALSO: giocatore non è in passPlayer
        state.choosePlanet(player2, 0);
        assertDoesNotThrow(() -> state.ready(player2));

        state.choosePlanet(player3, 2);
        state.ready(player3);
        // Verifica che lo stato sia cambiato a PlanetCargo
        assertEquals(game.getCurrState().getClass(), PlanetCargo.class);
    }

    @Test
    void testPass() {
        // Test pass durante il proprio turno
        assertDoesNotThrow(() -> state.pass(player1));

        // Test pass quando si è già passato
        assertThrows(IllegalArgumentException.class, () -> state.pass(player1));

        // Reset per test successivo
        setUp();

        // Test pass dopo aver fatto una scelta
        state.choosePlanet(player1, 0);
        state.ready(player1);
        assertThrows(IllegalArgumentException.class, () -> state.pass(player1));
        state.pass(player2);
        state.pass(player3);
        assertTrue(game.getCurrState() instanceof PlanetCargo);

        setUp();

        state.pass(player3);
        assertThrows(IllegalArgumentException.class, () -> state.pass(player3));
        state.choosePlanet(player1, 0);
        state.ready(player1);
        state.pass(player2);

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
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, null, null));
        assertThrows(IllegalStateException.class, () -> state.chooseEngineComponent(player1, java.util.List.of()));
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