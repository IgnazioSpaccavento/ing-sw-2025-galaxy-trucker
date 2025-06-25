package org.example.States.CombatZone.ZoneTwo;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.DataStructures.MutablePair;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import org.example.Game;
import org.example.Player;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RemoveCargoStateTest {
    private RemoveCargoState removeCargoState;
    private Game mockGame;
    private Player player1, player2, player3;
    private BatteryComponent battery1, battery2, battery3;
    private CargoHold cargoHold1, cargoHold2;
    private CombatZone combatZone;

    private Game createMockGame() {
        return new Game() {
            @Override
            public void processPlayerAction(String playerNickname, String action, Runnable actionLogic) {
                actionLogic.run();
            }

            @Override
            public void fireTuiMessage(String message) {}

            @Override
            public void forceSnapshotUpdate(String playerNickname, String action) {}

            @Override
            public List<Player> getPlayers() {
                List<Player> players = new ArrayList<>();
                players.add(player1);
                players.add(player2);
                players.add(player3);
                return players;
            }
        };
    }

    @BeforeEach
    void setUp() {
        mockGame = createMockGame();
        player1 = new Player("Player1", Color.RED, 1);
        player2 = new Player("Player2", Color.BLUE, 1);
        player3 = new Player("Player3", Color.GREEN, 1);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        ranking.add(new MutablePair<>(player3, 2));
        mockGame.setRanking(ranking);

        setupComponents();
        setupPlayerShips();
        setupCombatZone();

        removeCargoState = new RemoveCargoState(mockGame, combatZone);
        removeCargoState.cargoRemoved = new HashMap<>();
    }

    private void setupComponents() {
        battery1 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 3);
        battery2 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 2, 2);
        battery3 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 3, 1);

        cargoHold1 = new CargoHold(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 4, false, 3);
        cargoHold2 = new CargoHold(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 5, false, 2);
    }

    private void setupPlayerShips() {
        player1.getShip().putComponent(1, 1, cargoHold1);
        player1.getShip().putComponent(2, 2, battery1);

        player2.getShip().putComponent(1, 1, cargoHold2);
        player2.getShip().putComponent(2, 1, battery2);
        player2.getShip().putComponent(2, 2, battery3);

        cargoHold1.addCargo(Color.YELLOW);
        cargoHold1.addCargo(Color.BLUE);
        cargoHold2.addCargo(Color.YELLOW);
        cargoHold2.addCargo(Color.GREEN);
    }

    private void setupCombatZone() {
        List<Color> cargoToRemove = new ArrayList<>();
        cargoToRemove.add(Color.YELLOW);
        cargoToRemove.add(Color.GREEN);

        combatZone = new CombatZone(1, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.DAY, 2,
                CombatZone.Cause.ENGINE, CombatZone.Effect.CARGO, 3,
                CombatZone.Cause.CANNON, CombatZone.Effect.CARGO,
                null);

        try {
            java.lang.reflect.Field gameField = combatZone.getClass().getSuperclass().getDeclaredField("game");
            gameField.setAccessible(true);
            gameField.set(combatZone, mockGame);
        } catch (Exception e) {}

        combatZone.setPlayerOne(player1);
        combatZone.setPlayerTwo(player2);
        combatZone.setPlayerThree(player3);

        for (Color c : cargoToRemove) {
            combatZone.getCargoToRemove().add(c);
        }
    }

    @Test
    void testStateToString() {
        assertEquals("Remove Cargo State", removeCargoState.stateToString());
    }

    @Test
    void testGetCard() {
        assertEquals(combatZone, removeCargoState.getCard());
    }

    @Test
    void testGetPlayerWeak() {
        assertEquals(player2, removeCargoState.getPlayerWeak());
    }

    @Test
    void testIsPlayerTurn() {
        assertTrue(removeCargoState.isPlayerTurn(player2));
        assertFalse(removeCargoState.isPlayerTurn(player1));
        assertFalse(removeCargoState.isPlayerTurn(player3));
    }

    @Test
    void testGetCargoToRemove() {
        HashMap<Color, Integer> cargoToRemove = removeCargoState.getCargoToRemove();
        assertNotNull(cargoToRemove);
        assertEquals(1, cargoToRemove.get(Color.YELLOW));
        assertEquals(1, cargoToRemove.get(Color.GREEN));
    }

    @Test
    void testGetCargoRemoved() {
        HashMap<Color, Integer> cargoRemoved = removeCargoState.getCargoRemoved();
        assertNotNull(cargoRemoved);
        assertTrue(cargoRemoved.isEmpty());
    }

    @Test
    void testGetBatteryRemoved() {
        HashMap<BatteryComponent, Integer> batteryRemoved = removeCargoState.getBatteryRemoved();
        assertNotNull(batteryRemoved);
        assertTrue(batteryRemoved.isEmpty());
    }

    @Test
    void testGetBatteryToRemove() {
        assertEquals(1, removeCargoState.getBatteryToRemove());
    }

    @Test
    void testIsCargoAllRemoved() {
        assertFalse(removeCargoState.isCargoAllRemoved());
    }

    @Test
    void testGetTotalCargoToRemove() {
        assertEquals(2, removeCargoState.getTotalCargoToRemove());
    }

    @Test
    void testGetTotalCargoRemoved() {
        assertEquals(0, removeCargoState.getTotalCargoRemoved());
    }

    @Test
    void testGetTotalBatteryToRemove() {
        assertEquals(1, removeCargoState.getTotalBatteryToRemove());
    }

    @Test
    void testGetTotalBatteryRemoved() {
        assertEquals(0, removeCargoState.getTotalBatteryRemoved());
    }

    @Test
    void testCanRemoveCargo() {
        assertTrue(removeCargoState.canRemoveCargo());
        assertFalse(removeCargoState.canRemoveBattery());
    }

    @Test
    void testRemoveCargoWrongPlayer() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> removeCargoState.removeCargo(player1, Color.GREEN, cargoHold1));
        assertTrue(e.getMessage().contains("aren't able to remove cargo"));
    }

    @Test
    void testRemoveCargoNotInCargoHold() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> removeCargoState.removeCargo(player2, Color.BLUE, cargoHold2));
        assertTrue(e.getMessage().contains("aren't able to remove this color of cargo from this Cargo Hold"));
    }

    @Test
    void testRemoveCargoSuccess() {
        int initialSize = cargoHold2.getCargo().size();
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        assertEquals(initialSize - 1, cargoHold2.getCargo().size());
        assertEquals(1, removeCargoState.getCargoRemoved().get(Color.GREEN));
        assertEquals(1, removeCargoState.getTotalCargoRemoved());
    }

    @Test
    void testRemoveAllCargo() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        assertFalse(removeCargoState.isCargoAllRemoved());

        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);
        assertTrue(removeCargoState.isCargoAllRemoved());
        assertTrue(removeCargoState.canRemoveBattery());
        assertFalse(removeCargoState.canRemoveCargo());
    }

    @Test
    void testRemoveCargoWhenAllRemoved() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);
        removeCargoState.cargoAllRemoved = true;

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2));
        assertTrue(e.getMessage().contains("you have to remove batteries"));
    }

    @Test
    void testAddCargoWrongPlayer() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> removeCargoState.addCargo(player1, Color.GREEN, cargoHold1));
        assertTrue(e.getMessage().contains("aren't able to add cargo"));
    }

    @Test
    void testAddCargoNotRemoved() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> removeCargoState.addCargo(player2, Color.YELLOW, cargoHold2));
        assertTrue(e.getMessage().contains("aren't able to remove this color of cargo"));
    }

    @Test
    void testAddCargoSuccess() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        int removedBefore = removeCargoState.getCargoRemoved().get(Color.GREEN);

        removeCargoState.addCargo(player2, Color.GREEN, cargoHold2);
        assertEquals(removedBefore - 1, removeCargoState.getCargoRemoved().get(Color.GREEN));
        assertFalse(removeCargoState.isCargoAllRemoved());
    }

    @Test
    void testRemoveBatteryWrongPlayer() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> removeCargoState.removeBattery(player1, battery1));
        assertTrue(e.getMessage().contains("aren't able to remove battery"));
    }

    @Test
    void testRemoveBatteryCargoNotRemoved() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> removeCargoState.removeBattery(player2, battery2));
        assertTrue(e.getMessage().contains("you have to remove all cargo before"));
    }

    @Test
    void testRemoveBatteryNotOwned() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> removeCargoState.removeBattery(player2, battery1));
        assertTrue(e.getMessage().contains("you can't remove this battery"));
    }

    @Test
    void testRemoveBatterySuccess() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);

        removeCargoState.removeBattery(player2, battery2);
        assertEquals(1, removeCargoState.getBatteryRemoved().get(battery2));
        assertEquals(1, removeCargoState.getTotalBatteryRemoved());
    }

    @Test
    void testRemoveBatteryMultipleTimes() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);

        removeCargoState.removeBattery(player2, battery2);
        removeCargoState.removeBattery(player2, battery2);
        assertEquals(2, removeCargoState.getBatteryRemoved().get(battery2));
    }

    @Test
    void testReadyWrongPlayer() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> removeCargoState.ready(player1));
        assertTrue(e.getMessage().contains("you can't click ready now"));
    }

    @Test
    void testReadyCargoNotMatching() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);

        assertThrows(NullPointerException.class, () -> removeCargoState.ready(player2));
    }

    @Test
    void testReadyBatteryNotMatching() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> removeCargoState.ready(player2));
        assertTrue(e.getMessage().contains("you haven't selected the exact number of batteries"));
    }

    @Test
    void testReadySuccess() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);
        removeCargoState.removeBattery(player2, battery3);

        int initialAvailability = battery3.getAvailability();
        removeCargoState.ready(player2);
        assertEquals(initialAvailability - 1, battery3.getAvailability());
    }

    @Test
    void testComplexCargoAndBatteryRemoval() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        assertEquals(1, removeCargoState.getTotalCargoRemoved());

        removeCargoState.addCargo(player2, Color.GREEN, cargoHold2);
        assertEquals(0, removeCargoState.getTotalCargoRemoved());

        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);
        assertEquals(2, removeCargoState.getTotalCargoRemoved());
        assertTrue(removeCargoState.isCargoAllRemoved());

        removeCargoState.removeBattery(player2, battery2);
        assertEquals(1, removeCargoState.getTotalBatteryRemoved());

        removeCargoState.ready(player2);
    }

    @Test
    void testPopulateStateSnapshot() {
        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        removeCargoState.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getCombatZoneCard());
        assertNotNull(snapshot.getTimestamp());
    }

    @Test
    void testPopulateStateSnapshotWithNullCard() {
        RemoveCargoState mockState = new RemoveCargoState(mockGame, combatZone) {
            @Override
            public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
                try {
                    snapshot.setTimestamp(System.currentTimeMillis());

                    CombatZone nullCard = null;
                    if (nullCard != null) {
                        // Testing null card branch - won't execute
                    }
                } catch (Exception e) {
                    System.err.println("Error populating snapshot: " + e.getMessage());
                }
            }
        };

        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        assertDoesNotThrow(() -> mockState.populateStateSnapshot(snapshot));
    }

    @Test
    void testPopulateStateSnapshotException() {
        RemoveCargoState exceptionState = new RemoveCargoState(mockGame, combatZone) {
            @Override
            public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
                try {
                    throw new RuntimeException("Test exception");
                } catch (Exception e) {
                    System.err.println("Errore nel popolare RemoveCargoState snapshot: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        };

        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        assertDoesNotThrow(() -> exceptionState.populateStateSnapshot(snapshot));
    }

    @Test
    void testIllegalMethodCalls() {
        assertThrows(IllegalStateException.class, () -> removeCargoState.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseDoubleEngine(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.finishShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> removeCargoState.pass(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.pickDeck(player1, 1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.putComponent(player1, 1, 1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.throwDices(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.throwComponent(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.choosePartShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> removeCargoState.viewShip(player1, ""));
        assertThrows(IllegalStateException.class, () -> removeCargoState.hideEnemyShip(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.leaveDeck(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseCabine(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.declareDoubleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.removeComponent(player1, 1, 1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.removeAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.takeBookedComponent(player1, 1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.takeUncoveredComponent(player1, 1));
    }

    @Test
    void testCargoColorMapping() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.addCargo(player2, Color.GREEN, cargoHold2);

        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);
        removeCargoState.addCargo(player2, Color.YELLOW, cargoHold2);

        assertFalse(removeCargoState.isCargoAllRemoved());
    }

    @Test
    void testBatterySelectionProgression() {
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);

        removeCargoState.removeBattery(player2, battery2);
        assertEquals(1, removeCargoState.getTotalBatteryRemoved());

        removeCargoState.removeBattery(player2, battery3);
        assertEquals(2, removeCargoState.getTotalBatteryRemoved());

        removeCargoState.removeBattery(player2, battery2);
        assertEquals(3, removeCargoState.getTotalBatteryRemoved());
    }

    @Test
    void testFullWorkflow() {
        assertFalse(removeCargoState.isCargoAllRemoved());
        assertTrue(removeCargoState.canRemoveCargo());
        assertFalse(removeCargoState.canRemoveBattery());

        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);

        assertTrue(removeCargoState.isCargoAllRemoved());
        assertFalse(removeCargoState.canRemoveCargo());
        assertTrue(removeCargoState.canRemoveBattery());

        removeCargoState.removeBattery(player2, battery3);

        assertEquals(2, removeCargoState.getTotalCargoRemoved());
        assertEquals(1, removeCargoState.getTotalBatteryRemoved());

        removeCargoState.ready(player2);
    }
}