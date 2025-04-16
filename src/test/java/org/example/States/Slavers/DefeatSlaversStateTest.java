package org.example.States.Slavers;

import org.example.Components.*;
import org.example.Game;
import org.example.Player;
import org.example.AdventureCard.Slavers;
import org.example.States.Slavers.DefeatSlaversState;
import org.example.DataStructures.MutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class DefeatSlaversStateTest {

    private Game game;
    private Slavers slavers;
    private DefeatSlaversState state;
    private Player player;
    private Player player1;
    private Player player2;
    private Cabine cabine;
    private List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    public void setup() {
        game = new Game();
        slavers = new Slavers(2, 2, 2, 2, 2, 1);
        player = new Player("TestPlayer", Color.RED, 1);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        cabine = new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL,1, false);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        player1.getShip().putComponent(1, 1, cabine);
        state = new DefeatSlaversState(game, slavers, 0, 1);
        slavers.playCard(game);
        slavers.setDefeat(0);
        slavers.nextState();
    }

    @Test
    public void testRemoveAstronautWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player2, cabine));
    }

    @Test
    public void testRemoveAstronautRemovesOne() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        assertEquals(1, cabine.getNumAstronauts());
        state.removeAstronaut(player1, cabine);
        assertEquals(0, cabine.getNumAstronauts());
    }

    @Test
    public void testRemoveAstronautThrowsIfEmpty() {
        assertThrows(IllegalArgumentException.class, () -> state.removeAstronaut(player1, cabine));
    }

    @Test
    public void testAddAstronautWrongPlayer() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player2, cabine));
    }

    @Test
    public void testAddAstronautAddsBack() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        state.removeAstronaut(player1, cabine);
        state.addAstronaut(player1, cabine);
        assertEquals(1, cabine.getNumAstronauts());
    }

    @Test
    public void testAddAstronautThrowsIfNoneRemoved() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        assertThrows(IllegalArgumentException.class, () -> state.addAstronaut(player1, cabine));
    }

    @Test
    public void testAddAstronautThrowsIfCabinIsFull() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 2);
        state.removeAstronaut(player1, cabine);
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        assertThrows(IllegalArgumentException.class, () -> state.addAstronaut(player1, cabine));
    }

    @Test
    public void testReadyProceedsIfCorrectlyRemoved() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        state.removeAstronaut(player1, cabine);
        assertDoesNotThrow(() -> state.ready(player1));
    }

    @Test
    public void testReadyThrowsIfNotEnoughRemoved() {
        cabine.setNumAstronauts(cabine.getNumAstronauts() + 1);
        assertThrows(IllegalStateException.class, () -> state.ready(player1));
    }

    @Test
    public void testReadyThrowsIfWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.ready(player2));
    }

    @Test
    public void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.chooseBatteryComponent(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.chooseBrownAlien(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoHoldComponent(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoToAdd(player, Color.BLUE));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.chooseEngineComponent(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player, 0));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player, true));
        assertThrows(IllegalStateException.class, () -> state.declareCabines(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.declareCannonPower(player));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH,SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.declareEnginePower(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.declarePurpleAlien(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> state.declareSingleCannon(player, new SingleCannon(FUNCTION, SMOOTH, SMOOTH,SMOOTH, 1)));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleCannon(player, new DoubleCannon(FUNCTION, SMOOTH, SMOOTH,SMOOTH, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player));
        assertThrows(IllegalStateException.class, () -> state.endState(player));
        assertThrows(IllegalStateException.class, () -> state.finishAction(player));
        assertThrows(IllegalStateException.class, () -> state.goBack(player));
        assertThrows(IllegalStateException.class, () -> state.land(player));
        assertThrows(IllegalStateException.class, () -> state.landOnStation(player, true));
        assertThrows(IllegalStateException.class, () -> state.landToShip(player, true));
        assertThrows(IllegalStateException.class, () -> state.pass(player));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player, 0, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, 0, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2), 1, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
        assertThrows(IllegalStateException.class, () -> state.uncoverComponent(player, 0));
    }
}
