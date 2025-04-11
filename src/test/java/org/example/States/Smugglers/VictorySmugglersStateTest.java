package org.example.States.Smugglers;

import org.example.AdventureCard.Smugglers;
import org.example.Components.CargoHold;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import static org.junit.jupiter.api.Assertions.*;

class VictorySmugglersStateTest {

    Game game;
    Player player1;
    Player player2;
    Smugglers smugglers;
    CargoHold specialCargoHold;
    CargoHold normalCargoHold;
    VictorySmugglersState state;
    List<MutablePair<Player, Integer>> ranking;


    @BeforeEach
    void setUp() {
        game = new Game(1);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        smugglers = new Smugglers(2, 3, Arrays.asList(Color.RED, Color.BLUE), 2, 1, 2);
        specialCargoHold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 2, true, 2);
        normalCargoHold = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 2, false, 2);
        state = new VictorySmugglersState(game, smugglers, 0, new ArrayList<>(List.of(Color.RED, Color.BLUE)), 2);
        smugglers.playCard(game);
        smugglers.setDefeat(1);
        smugglers.setFinishChoose(0);
        smugglers.nextState();
        smugglers.setFinishChoose(1);
        smugglers.nextState();
    }

    @Test
    void addCargoWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.addCargo(player2, Color.RED, normalCargoHold));
    }

    @Test
    void addCargoWithRedAndSpecialCargoHold() {
        state.addCargo(player1, Color.RED, specialCargoHold);
        assertTrue(specialCargoHold.getCargo().contains(Color.RED));
    }

    @Test
    void addCargoWithRedAndNonSpecialCargoHold() {
        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.RED, normalCargoHold));
    }

    @Test
    void addCargoWithCargoToAddNotContainsCargo() {
        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.YELLOW, normalCargoHold));
    }

    @Test
    void addCargoWhenFull() {
        normalCargoHold.addCargo(Color.GREEN);
        normalCargoHold.addCargo(Color.YELLOW);
        assertThrows(IllegalArgumentException.class, () -> state.addCargo(player1, Color.BLUE, normalCargoHold));
    }

    @Test
    void removeCargoWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player2, Color.RED, normalCargoHold));
    }

    @Test
    void removeCargoValid() {
        specialCargoHold.addCargo(Color.RED);
        state.removeCargo(player1, Color.RED, specialCargoHold);
        assertFalse(specialCargoHold.getCargo().contains(Color.RED));
    }

    @Test
    void removeCargoNonValid() {
        assertThrows(IllegalArgumentException.class, () -> state.removeCargo(player1, Color.GREEN, normalCargoHold));
    }

    @Test
    void readyValid() {
        state.ready(player1);
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    void readyWrongPlayerShouldThrow() {
        assertThrows(IllegalStateException.class, () -> state.ready(player2));
    }
}
