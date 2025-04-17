package org.example.States;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.*;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class ShipBuildingStateTest {
    private Game game;
    private ShipBuildingState state;
    private Player player;
    SingleCannon cannon = new SingleCannon(FUNCTION, SMOOTH, SMOOTH, UNIVERSAL, 0);

    @BeforeEach
    void setUp() {
        game = new Game();
        state = new ShipBuildingState(game);
        player = new Player("Giacomo", Color.BLUE, 1);
        state.addAllTheComponents(cannon);
    }

    @Test
    void testShiftClockWise90() {
        state.shiftClockWise90(player, 0);
        assertEquals(SMOOTH, cannon.getFront(), "shiftClockWise90 didn't gone well");
    }

    @Test
    void testUncoverComponent() {
        assertTrue(cannon.getCovered());
        state.uncoverComponent(player, 0);
        assertFalse(cannon.getCovered());
    }

    @Test
    public void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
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
        assertThrows(IllegalStateException.class, () -> state.ready(player));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, 0, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2), 1, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
    }
}
