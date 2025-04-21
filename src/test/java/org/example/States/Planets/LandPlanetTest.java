package org.example.States.Planets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Stack;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Planets;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LandPlanetTest {
    private Game game;
    private LandPlanet landPlanet;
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
        landPlanet = (LandPlanet) game.getCurrState();
    }

    @Test
    void testChoosePlanet() {
        // Test scelta valida
        assertDoesNotThrow(() -> landPlanet.choosePlanet(player1, 0));

        // Test quando non è il turno del giocatore
        assertThrows(IllegalArgumentException.class, () -> landPlanet.choosePlanet(player2, 1));

        // Test giocatore che tenta di scegliere un secondo pianeta
        assertThrows(IllegalArgumentException.class, () -> landPlanet.choosePlanet(player1, 1));

        // Test giocatore che tenta di scegliere un pianeta già scelto
        landPlanet.ready(player1);
        assertThrows(IllegalArgumentException.class, () -> landPlanet.choosePlanet(player2, 0));

        // Test sequenza corretta di turni
        assertDoesNotThrow(() -> landPlanet.choosePlanet(player2, 1));
        landPlanet.ready(player2);
        assertDoesNotThrow(() -> landPlanet.choosePlanet(player3, 2));
    }

    @Test
    void testReady() {
        // Test ready senza aver scelto un pianeta
        assertThrows(IllegalArgumentException.class, () -> landPlanet.ready(player1));

        // Test ready quando non è il turno del giocatore
        assertThrows(IllegalArgumentException.class, () -> landPlanet.ready(player2));

        // Reset per test successivo
        setUp();
        // Test caso VERO: giocatore è in passPlayer
        landPlanet.pass(player1);
        assertThrows(IllegalArgumentException.class, () -> landPlanet.ready(player1));

        // Test caso FALSO: giocatore non è in passPlayer
        landPlanet.choosePlanet(player2, 0);
        assertDoesNotThrow(() -> landPlanet.ready(player2));

        landPlanet.choosePlanet(player3, 2);
        landPlanet.ready(player3);
        // Verifica che lo stato sia cambiato a PlanetCargo
        assertEquals(game.getCurrState().getClass(), PlanetCargo.class);
    }

    @Test
    void testPass() {
        // Test pass durante il proprio turno
        assertDoesNotThrow(() -> landPlanet.pass(player1));

        // Test pass quando si è già passato
        assertThrows(IllegalArgumentException.class, () -> landPlanet.pass(player1));

        // Reset per test successivo
        setUp();

        // Test pass dopo aver fatto una scelta
        landPlanet.choosePlanet(player1, 0);
        landPlanet.ready(player1);
        assertThrows(IllegalArgumentException.class, () -> landPlanet.pass(player1));
        landPlanet.pass(player2);
        landPlanet.pass(player3);
        assertTrue(game.getCurrState() instanceof PlanetCargo);

        setUp();

        landPlanet.pass(player3);
        assertThrows(IllegalArgumentException.class, () -> landPlanet.pass(player3));
        landPlanet.choosePlanet(player1, 0);
        landPlanet.ready(player1);
        landPlanet.pass(player2);

    }

}