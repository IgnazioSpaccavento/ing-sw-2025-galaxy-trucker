package org.example.AdventureCard;

import org.example.Game;
import org.example.GameState;
import org.example.States.Planets.PlanetsState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.Color;
import java.util.*;

class PlanetsTest {
    private Planets planet;
    private final int ID = 1;
    private final int LEVEL = 2;
    private final int LOST_DAYS = 3;

    @BeforeEach
    void setUp() {
        List<HashMap<Color, Integer>> cargoForPlanet = new ArrayList<>();
        HashMap<Color, Integer> cargo1 = new HashMap<>();
        cargo1.put(Color.RED, 2);
        cargo1.put(Color.BLUE, 1);
        cargoForPlanet.add(cargo1);
        
        planet = new Planets(1, LOST_DAYS, cargoForPlanet, ID, LEVEL);
    }

    @Test
    void testConstructor() {
        assertNotNull(planet);
        assertEquals(ID, planet.getId());
        assertEquals(LEVEL, planet.getLevel());
        assertEquals(LOST_DAYS, planet.getLostDays());
    }

    @Test
    void testGetCargoPlanet() {
        List<Map<Color, Integer>> cargo = planet.getCargoPlanet();
        assertNotNull(cargo);
        assertEquals(1, cargo.size());
        assertEquals(2, cargo.getFirst().get(Color.RED));
        assertEquals(1, cargo.getFirst().get(Color.BLUE));
    }

    @Test
    void testPlayCard() {
        Game game = new Game();
        planet.playCard(game);
        assertNotNull(planet.getPhases());
    }

    @Test
    void testNextState() {
        Game game = new Game();
        planet.playCard(game);
        planet.nextState();
        assertTrue(planet.getPhases().isEmpty());
    }

    @Test
    void testSetAndGetPhases() {
        Deque<GameState> newPhases = new ArrayDeque<>();
        planet.setPhases(newPhases);
        assertEquals(newPhases, planet.getPhases());
    }

    @Test
    void testGetId() {
        assertEquals(ID, planet.getId());
    }

    @Test
    void testGetLevel() {
        assertEquals(LEVEL, planet.getLevel());
    }

    @Test
    void testGetLostDays() {
        assertEquals(LOST_DAYS, planet.getLostDays());
    }
}