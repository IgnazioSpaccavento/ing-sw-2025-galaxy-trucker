package org.example.States.CombatZone;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import static org.junit.jupiter.api.Assertions.*;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeclareCannonStateTest {
    private Game game;
    private DeclareCannonState declareCannonState;
    private Player player1, player2, player3;
    private CombatZone combatZone;
    private BatteryComponent battery1, battery3, battery2;
    private DoubleCannon doubleCannon1, doubleCannon2, doubleCannon3;

    @BeforeEach
    void setUp() {
        game = new Game();
        player1 = new Player("Player1", Color.RED, 1);
        player2 = new Player("Player2", Color.BLUE, 1);
        player3 = new Player("Player3", Color.GREEN, 1);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        ranking.add(new MutablePair<>(player3, 2));
        game.setRanking(ranking);

        battery3 = new BatteryComponent(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 7, 2);
        battery1 = new BatteryComponent(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 1, 2);
        battery2 = new BatteryComponent(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 2, 1);
        doubleCannon1 = new DoubleCannon(ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 3);
        SingleCannon singleCannon1 = new SingleCannon(ConnectionType.UNIVERSAL, ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 5);
        doubleCannon2 = new DoubleCannon(ConnectionType.SMOOTH, ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 4);
        doubleCannon3 = new DoubleCannon(ConnectionType.SMOOTH, ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 6);
        SingleCannon singleCannon = new SingleCannon(ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 8);

        player1.getShip().putComponent(1, 1, singleCannon);
        player1.getShip().putComponent(2, 2, doubleCannon1);
        player1.getShip().putComponent(4, 2, doubleCannon3);
        player1.getShip().putComponent(3, 3, battery1);
        player1.getShip().putComponent(4, 3, battery3);

        player2.getShip().putComponent(1, 1, doubleCannon2);
        player2.getShip().putComponent(2, 2, singleCannon1);
        player2.getShip().putComponent(2, 2, battery2);


        combatZone = new CombatZone(1, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.DAY, 2,
                CombatZone.Cause.ENGINE, CombatZone.Effect.ASTRONAUT, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.CARGO,
                null);

        combatZone.playCard(game);

        declareCannonState = new DeclareCannonState(game, combatZone, 1);
    }

    @Test
    void chooseBattery() {
        declareCannonState.ready.add(player1);
        assertThrows(IllegalStateException.class, () ->
                declareCannonState.chooseBattery(player1, battery1));

        setUp();

        assertThrows(IllegalArgumentException.class, () -> declareCannonState.chooseBattery(player1, battery2));
        assertDoesNotThrow(() -> declareCannonState.chooseBattery(player1, battery3));
        assertDoesNotThrow(() -> declareCannonState.chooseBattery(player1, battery1));
        assertDoesNotThrow(() -> declareCannonState.chooseBattery(player1, battery1));
        assertDoesNotThrow(() -> declareCannonState.chooseBattery(player1, battery1));

    }

    @Test
    void declareDoubleCannon() {
        declareCannonState.ready.add(player1);
        assertThrows(IllegalArgumentException.class, () ->
                declareCannonState.declareDoubleCannon(player1, doubleCannon1));

        assertThrows(IllegalArgumentException.class, () ->
                declareCannonState.declareDoubleCannon(player2, doubleCannon1));

        setUp();

        assertDoesNotThrow(() -> declareCannonState.declareDoubleCannon(player1, doubleCannon1));
        assertDoesNotThrow(() -> declareCannonState.declareDoubleCannon(player1, doubleCannon3));

        assertDoesNotThrow(() -> declareCannonState.declareDoubleCannon(player1, doubleCannon1));

        assertDoesNotThrow(() -> declareCannonState.declareDoubleCannon(player2, doubleCannon2));

        assertDoesNotThrow(() -> declareCannonState.declareDoubleCannon(player2, doubleCannon2));
    }

    @Test
    void ready() {
        declareCannonState.ready.add(player1);
        assertThrows(IllegalStateException.class, () -> declareCannonState.ready(player1));

        setUp();

        declareCannonState.declareDoubleCannon(player1, doubleCannon1);
        assertThrows(IllegalStateException.class, () -> declareCannonState.ready(player1));

        assertTrue(declareCannonState.ready.contains(player3));
        declareCannonState.ready(player2);

        setUp();

        declareCannonState = new DeclareCannonState(game, combatZone, 1);

        declareCannonState.declareDoubleCannon(player1, doubleCannon1);
        declareCannonState.chooseBattery(player1, battery1);

        assertDoesNotThrow(() -> declareCannonState.ready(player1));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> declareCannonState.activate(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.addAstronaut(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.addCargo(player1, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.chooseDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.choosePlanet(player1, 0));
        assertThrows(IllegalStateException.class, () -> declareCannonState.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.finishShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> declareCannonState.pass(player1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.removeAstronaut(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.removeBattery(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.removeCargo(player1, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.throwDices(player1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.throwComponent(player1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.choosePartShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> declareCannonState.viewShip(player1, ""));
        assertThrows(IllegalStateException.class, () -> declareCannonState.hideEnemyShip(player1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.leaveDeck(player1));
    }

    @Test
    void testPopulateStateSnapshot() {
        GameStateSnapshot snapshot = new GameStateSnapshot();
        declareCannonState.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getCombatZoneCard());
    }
}
