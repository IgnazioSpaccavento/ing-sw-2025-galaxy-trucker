package org.example.States.Planets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Stack;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Planets;
import org.example.Components.CargoHold;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Player;
import org.example.States.DrawCardState;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlanetCargoTest {
    private Game game;
    private PlanetCargo planetCargoState;
    private Player player1;
    private Player player2;
    private Player player3;
    private Planets planetsCard;
    private CargoHold cargo1;
    private CargoHold cargo2;
    private CargoHold cargo3;
    private LandPlanet landPlanet;

    @BeforeEach
    void setUp() {
        game = new Game(1);
        player1 = new Player("Player1", Color.RED, 0);
        player2 = new Player("Player2", Color.BLUE, 1);
        player3 = new Player("Player3", Color.GREEN, 2);

        // Inizializzazione delle navi con CargoHold
        cargo1 = new CargoHold(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 1, true, 3);
        cargo2 = new CargoHold(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 2, false, 2);
        cargo3 = new CargoHold(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 3, false, 1);

        player1.getShip().putComponent(6, 7, cargo1);
        player2.getShip().putComponent(6, 7, cargo2);
        player3.getShip().putComponent(6, 7, cargo3);
        
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 0));
        ranking.add(new MutablePair<>(player3, 0));
        game.setRanking(ranking);

        List<HashMap<Color, Integer>> cargoForPlanet = new ArrayList<>();

        // Cargo per il primo pianeta
        HashMap<Color, Integer> planetCargo1 = new HashMap<>();
        planetCargo1.put(Color.RED, 2);
        planetCargo1.put(Color.BLUE, 1);
        cargoForPlanet.add(planetCargo1);

        // Cargo per il secondo pianeta
        HashMap<Color, Integer> planetCargo2 = new HashMap<>();
        planetCargo2.put(Color.BLUE, 1);
        planetCargo2.put(Color.RED, 1);
        planetCargo2.put(Color.YELLOW, 1);

        cargoForPlanet.add(planetCargo2);

        planetsCard = new Planets(2, 2, cargoForPlanet, 1, 1);

        Stack<AdventureCard> deck = new Stack<>();
        deck.push(planetsCard);
        game.setDeck(deck);

        planetsCard.playCard(game);
        landPlanet = (LandPlanet) game.getCurrState();

        // Simulo le scelte dei giocatori in LandPlanet
        landPlanet.choosePlanet(player1, 0);
        landPlanet.ready(player1);
        landPlanet.pass(player2);
        landPlanet.choosePlanet(player3, 1);
        landPlanet.ready(player3);

        // Ora siamo in PlanetCargo
        planetCargoState = (PlanetCargo) game.getCurrState();
        
    }

    @Test
    void testAddCargo() {

        assertThrows(IllegalArgumentException.class, () -> planetCargoState.addCargo(player3, Color.BLUE, cargo1));

        assertThrows(IllegalArgumentException.class, () -> planetCargoState.addCargo(player2, Color.BLUE, cargo2));

        assertThrows(IllegalArgumentException.class, () -> planetCargoState.addCargo(player3, Color.GREEN, cargo3));

        planetCargoState.addCargo(player3, Color.BLUE, cargo3);
        assertThrows(IllegalArgumentException.class, () -> planetCargoState.addCargo(player3, Color.BLUE, cargo3));

        assertThrows(IllegalArgumentException.class, () -> planetCargoState.addCargo(player3, Color.YELLOW, cargo3));

        setUp();

        assertThrows(IllegalArgumentException.class, () -> planetCargoState.addCargo(player3, Color.RED, cargo3));

        assertDoesNotThrow(() -> planetCargoState.addCargo(player1, Color.RED, cargo1));

        setUp();

        // Verifica che il giocatore abbia scelto un pianeta
        assertTrue(planetCargoState.getChoices().containsKey(player1));
        int chosenPlanet = planetCargoState.getChoices().get(player1);
        
        // Verifica che il pianeta scelto abbia il carico richiesto
        HashMap<Color, Integer> planetCargo = planetsCard.getCargoPlanet().get(chosenPlanet);
        assertTrue(planetCargo.containsKey(Color.RED) && planetCargo.get(Color.RED) > 0);
        
        // Aggiunge il carico
        assertDoesNotThrow(() -> this.planetCargoState.addCargo(player1, Color.BLUE, cargo1));
        
        // Verifica che il carico sia stato aggiunto al CargoHold
        assertEquals(1, cargo1.getNumOfCargoByColor(Color.BLUE));
        assertEquals(2, cargo1.getAvailableSpace());
    }

    @Test
    void testRemoveCargo() {
        // Aggiunge un carico
        planetCargoState.addCargo(player1, Color.BLUE, cargo1);
        
        // Rimuove il carico
        assertDoesNotThrow(() -> planetCargoState.removeCargo(player1, Color.BLUE, cargo1));
        
        // Verifica che il carico sia stato rimosso dal CargoHold
        assertEquals(0, cargo1.getNumOfCargoByColor(Color.BLUE));
        assertEquals(3, cargo1.getAvailableSpace());

        // Tenta di rimuovere un carico non presente
        assertThrows(IllegalArgumentException.class, () -> planetCargoState.removeCargo(player1, Color.BLUE, cargo1));
    }

    @Test
    void testReady() {
        // Primo giocatore preme ready
        assertDoesNotThrow(() -> planetCargoState.ready(player1));

        // Lo stesso giocatore tenta di premere ready di nuovo
        assertThrows(IllegalArgumentException.class, () -> planetCargoState.ready(player1));

        // Secondo giocatore preme ready (dovrebbe passare allo stato DrawCardState)
        assertDoesNotThrow(() -> planetCargoState.ready(player2));
        
        // Verifica che siamo passati allo stato DrawCardState
        assertEquals(DrawCardState.class, game.getCurrState().getClass());
    }
}