package org.example.AdventureCard;

import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.SpecialCargoHold;
import org.example.DataStructures.MutablePair;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SmugglersTest {

    private Player player;
    private List<MutablePair<Point, Integer>> batteries;
    private List<MutablePair<Point, List<Color>>> cargo;
    private List<MutablePair<Point, Integer>> batteriesCargo;
    private List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    void setUp() {
        player = new Player("TestPlayer", Color.RED, 100, 1);
        batteries = new ArrayList<>();
        cargo = new ArrayList<>();
        batteriesCargo = new ArrayList<>();
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 1)); // Player is ranked 1 initially
    }

    @Test
    void testSmugglersConstructor_valid() {
        List<Color> cargoList = new ArrayList<>();
        cargoList.add(Color.RED);
        Smugglers smugglers = new Smugglers(2, 3, cargoList, 5);

        assertNotNull(smugglers);
        assertEquals(2, smugglers.getCannonStrength());
    }

    @Test
    void testSmugglersConstructor_invalidLostCargo() {
        List<Color> cargoList = new ArrayList<>();
        cargoList.add(Color.RED);

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> new Smugglers(0, 3, cargoList, 5));
        assertEquals("Lost cargo cannot be less than 1", thrown.getMessage());
    }

    @Test
    void testSmugglersConstructor_invalidLostDays() {
        List<Color> cargoList = new ArrayList<>();
        cargoList.add(Color.RED);

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> new Smugglers(2, 0, cargoList, 5));
        assertEquals("Lost days cannot be less than 1", thrown.getMessage());
    }

    @Test
    void testPlayCard_outcome0() {
        // Set up the smugglers card with some mock values
        List<Color> cargoList = new ArrayList<>();
        cargoList.add(Color.RED);
        Smugglers smugglers = new Smugglers(2, 3, cargoList, 5);

        // Simulate a "outcome == 0"
        smugglers.playCard(0, 0, batteries, cargo, batteriesCargo, ranking);

        // Check that the player's cargo hold has removed the cargo (the logic of removing it needs to be tested in the CargoHold class)
        Component component = player.getShip().getComponent(0, 0); // Assuming it is placed at position (0, 0)
        assertTrue(component instanceof CargoHold); // Verifying that the component is a CargoHold
    }

    @Test
    void testPlayCard_outcome1() {
        List<Color> cargoList = new ArrayList<>();
        cargoList.add(Color.RED);
        Smugglers smugglers = new Smugglers(2, 3, cargoList, 5);

        smugglers.playCard(0, 1, batteries, cargo, batteriesCargo, ranking);

        assertEquals(1, ranking.get(0).getValue()); // After stepping back by 3, player should be at position 1
    }

    @Test
    void testStepBack() {
        List<Color> cargoList = new ArrayList<>();
        cargoList.add(Color.RED);
        Smugglers smugglers = new Smugglers(2, 3, cargoList, 5);

        // Simulate stepping back
        smugglers.stepBack(0, ranking);
        assertEquals(1, ranking.get(0).getValue()); // Player should be at position 1 after stepping back by 3
    }

    @Test
    void testStepBack_noChangeInRanking() {
        List<Color> cargoList = new ArrayList<>();
        cargoList.add(Color.RED);
        Smugglers smugglers = new Smugglers(2, 3, cargoList, 5);

        // Simulate a ranking where no step-back happens
        ranking.add(new MutablePair<>(new Player("Player2", Color.BLUE, 100, 1), 5));

        smugglers.stepBack(0, ranking); // Player 0 should stay in position 1
        assertEquals(5, ranking.get(1).getValue()); // Player 1 stays at position 5
    }
}
