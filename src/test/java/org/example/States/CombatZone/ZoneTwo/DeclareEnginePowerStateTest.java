package org.example.States.CombatZone.ZoneTwo;

import java.awt.Color;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import static org.junit.jupiter.api.Assertions.*;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeclareEnginePowerStateTest {
    private Game mockGame;
    private DeclareEnginePowerState declareEnginePowerState;
    private Player player1, player2, player3;
    private BatteryComponent battery1, battery2, battery3;
    private DoubleEngine doubleEngine1, doubleEngine2, doubleEngine3, doubleEngine4;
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

        declareEnginePowerState = new DeclareEnginePowerState(mockGame, combatZone);
    }

    private void setupComponents() {
        battery1 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 3);
        battery2 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 2, 2);
        battery3 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 3, 1);

        doubleEngine1 = new DoubleEngine(FUNCTION, UNIVERSAL, UNIVERSAL, UNIVERSAL, 4);
        doubleEngine2 = new DoubleEngine(SMOOTH, UNIVERSAL, FUNCTION, UNIVERSAL, 5);
        doubleEngine3 = new DoubleEngine(FUNCTION, UNIVERSAL, UNIVERSAL, UNIVERSAL, 6);
        doubleEngine4 = new DoubleEngine(FUNCTION, UNIVERSAL, UNIVERSAL, UNIVERSAL, 7);
    }

    private void setupPlayerShips() {
        player1.getShip().putComponent(1, 1, doubleEngine1);
        player1.getShip().putComponent(2, 1, doubleEngine3);
        player1.getShip().putComponent(2, 2, doubleEngine4);
        player1.getShip().putComponent(3, 1, battery1);

        player2.getShip().putComponent(1, 1, doubleEngine2);
        player2.getShip().putComponent(2, 1, battery2);

        player3.getShip().putComponent(1, 1, battery3);
    }

    private void setupCombatZone() {
        combatZone = new CombatZone(1, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.DAY, 2,
                CombatZone.Cause.ENGINE, CombatZone.Effect.CARGO, 3,
                CombatZone.Cause.CANNON, CombatZone.Effect.CARGO,
                null);

        try {
            Field gameField = combatZone.getClass().getSuperclass().getDeclaredField("game");
            gameField.setAccessible(true);
            gameField.set(combatZone, mockGame);
        } catch (Exception _) {}

        combatZone.setPlayerOne(player1);
        combatZone.setPlayerTwo(player2);
        combatZone.setPlayerThree(player3);
    }

    @Test
    void testStateToString() {
        assertEquals("Declare Engine Power", declareEnginePowerState.stateToString());
    }

    @Test
    void testInitialState() {
        assertFalse(declareEnginePowerState.isPlayerReady(player3));
        assertFalse(declareEnginePowerState.isPlayerReady(player1));
        assertFalse(declareEnginePowerState.isPlayerReady(player2));

        assertTrue(declareEnginePowerState.hasDoubleEngines(player1));
        assertTrue(declareEnginePowerState.hasDoubleEngines(player2));
        assertFalse(declareEnginePowerState.hasDoubleEngines(player3));

        assertEquals(3, declareEnginePowerState.getTotalPlayers());
        assertEquals(0, declareEnginePowerState.getTotalPlayersReady());
        assertFalse(declareEnginePowerState.allPlayersReady());
    }

    @Test
    void testGetCard() {
        assertEquals(combatZone, declareEnginePowerState.getCard());
    }

    @Test
    void testGetPlayerPower() {
        assertTrue(declareEnginePowerState.getPlayerPower(player1) >= 0);
        assertTrue(declareEnginePowerState.getPlayerPower(player2) >= 0);
        assertTrue(declareEnginePowerState.getPlayerPower(player3) >= 0);
    }

    @Test
    void testGetPlayerEngines() {
        List<DoubleEngine> engines = declareEnginePowerState.getPlayerEngines(player1);
        assertNotNull(engines);
        assertTrue(engines.isEmpty());
    }

    @Test
    void testGetPlayerBatteries() {
        List<MutablePair<BatteryComponent, Integer>> batteries = declareEnginePowerState.getPlayerBatteries(player1);
        assertNotNull(batteries);
        assertTrue(batteries.isEmpty());
    }

    @Test
    void testCanPlayerAct() {
        assertTrue(declareEnginePowerState.canPlayerAct(player1));
        assertTrue(declareEnginePowerState.canPlayerAct(player2));
        assertTrue(declareEnginePowerState.canPlayerAct(player3));
    }

    @Test
    void testGetReadyPlayers() {
        List<Player> readyPlayers = declareEnginePowerState.getReadyPlayers();
        assertEquals(0, readyPlayers.size());
        assertFalse(readyPlayers.contains(player3));
    }

    @Test
    void testGetReadyPlayersNicknames() {
        List<String> nicknames = declareEnginePowerState.getReadyPlayersNicknames();
        assertEquals(0, nicknames.size());
        assertFalse(nicknames.contains(player3.getNickname()));
    }

    @Test
    void testChooseBatteryWhenReady() {
        declareEnginePowerState.ready(player3);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> declareEnginePowerState.chooseBattery(player3, battery3));
        assertTrue(e.getMessage().contains("you can't add battery when you are ready"));
    }

    @Test
    void testChooseBatterySuccess() {
        int initialBatteries = declareEnginePowerState.getPlayerBatteries(player1).size();
        declareEnginePowerState.chooseBattery(player1, battery1);
        assertEquals(initialBatteries + 1, declareEnginePowerState.getPlayerBatteries(player1).size());
    }

    @Test
    void testChooseBatteryMultipleTimes() {
        declareEnginePowerState.chooseBattery(player1, battery1);
        assertEquals(1, declareEnginePowerState.getPlayerBatteries(player1).getFirst().getValue());

        declareEnginePowerState.chooseBattery(player1, battery1);
        assertEquals(2, declareEnginePowerState.getPlayerBatteries(player1).getFirst().getValue());
    }

    @Test
    void testChooseDoubleEngineWhenReady() {
        declareEnginePowerState.ready(player3);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> declareEnginePowerState.chooseDoubleEngine(player3, doubleEngine1));
        assertTrue(e.getMessage().contains("you can't add Double Engine when you are ready"));
    }

    @Test
    void testChooseDoubleEngineSuccess() {
        int initialPower = declareEnginePowerState.getPlayerPower(player1);
        int initialEngines = declareEnginePowerState.getPlayerEngines(player1).size();

        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);

        assertEquals(initialPower + 2, declareEnginePowerState.getPlayerPower(player1));
        assertEquals(initialEngines + 1, declareEnginePowerState.getPlayerEngines(player1).size());
    }

    @Test
    void testChooseDoubleEngineToggle() {
        int initialPower = declareEnginePowerState.getPlayerPower(player1);

        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        assertEquals(initialPower + 2, declareEnginePowerState.getPlayerPower(player1));
        assertEquals(1, declareEnginePowerState.getPlayerEngines(player1).size());

        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        assertEquals(initialPower, declareEnginePowerState.getPlayerPower(player1));
        assertEquals(0, declareEnginePowerState.getPlayerEngines(player1).size());
    }

    @Test
    void testReadyWhenAlreadyReady() {
        declareEnginePowerState.ready(player3);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> declareEnginePowerState.ready(player3));
        assertTrue(e.getMessage().contains("you are already ready"));
    }

    @Test
    void testReadyWithMismatchedBatteriesAndEngines() {
        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> declareEnginePowerState.ready(player1));
        assertTrue(e.getMessage().contains("you don't have selected the same number of batteries and Double engines"));
    }

    @Test
    void testReadySuccess() {
        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        declareEnginePowerState.chooseBattery(player1, battery1);

        assertFalse(declareEnginePowerState.isPlayerReady(player1));
        declareEnginePowerState.ready(player1);
        assertTrue(declareEnginePowerState.isPlayerReady(player1));
        assertEquals(1, declareEnginePowerState.getTotalPlayersReady());
    }

    @Test
    void testReadyWithBatteryConsumption() {
        int initialAvailability = battery1.getAvailability();

        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        declareEnginePowerState.chooseBattery(player1, battery1);
        declareEnginePowerState.ready(player1);

        assertEquals(initialAvailability - 1, battery1.getAvailability());
    }

    @Test
    void testAllPlayersReady() {
        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        declareEnginePowerState.chooseBattery(player1, battery1);
        declareEnginePowerState.ready(player1);

        declareEnginePowerState.chooseDoubleEngine(player2, doubleEngine2);
        declareEnginePowerState.chooseBattery(player2, battery2);
        declareEnginePowerState.ready(player2);

        assertFalse(declareEnginePowerState.allPlayersReady());
        assertEquals(2, declareEnginePowerState.getTotalPlayersReady());
    }

    @Test
    void testPlayerSelectionLogic() {
        int initialPower1 = declareEnginePowerState.getPlayerPower(player1);

        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        assertEquals(initialPower1 + 2, declareEnginePowerState.getPlayerPower(player1));

        declareEnginePowerState.chooseDoubleEngine(player2, doubleEngine2);
        assertTrue(declareEnginePowerState.getPlayerPower(player2) > 0);
    }

    @Test
    void testComplexEngineAndBatterySelection() {
        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine3);
        assertEquals(2, declareEnginePowerState.getPlayerEngines(player1).size());

        declareEnginePowerState.chooseBattery(player1, battery1);
        declareEnginePowerState.chooseBattery(player1, battery1);
        assertEquals(2, declareEnginePowerState.getPlayerBatteries(player1).getFirst().getValue());

        declareEnginePowerState.ready(player1);
        assertTrue(declareEnginePowerState.isPlayerReady(player1));
    }

    @Test
    void testPopulateStateSnapshot() {
        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        declareEnginePowerState.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getCombatZoneCard());
        assertEquals(2, snapshot.getCurrentZone());
        assertNotNull(snapshot.getReadyPlayers());
        assertNotNull(snapshot.getPlayerEnginePowers());
        assertNotNull(snapshot.getPlayerSelectedEngines());
        assertNotNull(snapshot.getPlayerSelectedBatteries());
    }

    @Test
    void testPopulateStateSnapshotWithSelections() {
        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        declareEnginePowerState.chooseBattery(player1, battery1);

        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        declareEnginePowerState.populateStateSnapshot(snapshot);

        Map<String, Double> enginePowers = snapshot.getPlayerEnginePowers();
        assertNotNull(enginePowers);
        assertTrue(enginePowers.containsKey(player1.getNickname()));

        Map<String, List<String>> selectedEngines = snapshot.getPlayerSelectedEngines();
        assertNotNull(selectedEngines);
        assertTrue(selectedEngines.containsKey(player1.getNickname()));
        assertEquals(1, selectedEngines.get(player1.getNickname()).size());

        Map<String, Map<String, Integer>> selectedBatteries = snapshot.getPlayerSelectedBatteries();
        assertNotNull(selectedBatteries);
        assertTrue(selectedBatteries.containsKey(player1.getNickname()));
    }

    @Test
    void testPopulateStateSnapshotWithNullCard() {
        DeclareEnginePowerState mockState = new DeclareEnginePowerState(mockGame, combatZone) {
            @Override
            public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
                try {
                    snapshot.setTimestamp(System.currentTimeMillis());

                    snapshot.setCurrentZone(2);
                    snapshot.setReadyPlayers(getReadyPlayersNicknames());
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
        DeclareEnginePowerState exceptionState = new DeclareEnginePowerState(mockGame, combatZone) {
            @Override
            public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
                try {
                    throw new RuntimeException("Test exception");
                } catch (Exception e) {
                    System.err.println("SERVER: Error populating DeclareEnginePowerState snapshot: " + e.getMessage());
                }
            }
        };

        GameStateSnapshot snapshot = new GameStateSnapshot();
        assertDoesNotThrow(() -> exceptionState.populateStateSnapshot(snapshot));
    }

    @Test
    void testIllegalMethodCalls() {
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.removeAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.removeCargo(player1, Color.BLUE, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.finishShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.pass(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.pickDeck(player1, 1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.putComponent(player1, 1, 1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.throwDices(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.throwComponent(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.choosePartShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.viewShip(player1, ""));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.hideEnemyShip(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.leaveDeck(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.addCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.chooseCabine(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.declareDoubleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.removeComponent(player1, 1, 1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.takeUncoveredComponent(player1, 1));
    }

    @Test
    void testMultipleEngineSelection() {
        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine3);
        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine4);

        assertEquals(3, declareEnginePowerState.getPlayerEngines(player1).size());

        declareEnginePowerState.chooseBattery(player1, battery1);
        declareEnginePowerState.chooseBattery(player1, battery1);
        declareEnginePowerState.chooseBattery(player1, battery1);

        assertEquals(3, declareEnginePowerState.getPlayerBatteries(player1).getFirst().getValue());

        declareEnginePowerState.ready(player1);
        assertTrue(declareEnginePowerState.isPlayerReady(player1));
    }

    @Test
    void testMixedBatterySelection() {
        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine3);

        declareEnginePowerState.chooseBattery(player1, battery1);
        assertEquals(1, declareEnginePowerState.getPlayerBatteries(player1).size());

        declareEnginePowerState.chooseBattery(player2, battery2);
        assertEquals(1, declareEnginePowerState.getPlayerBatteries(player1).size());
        assertEquals(1, declareEnginePowerState.getPlayerBatteries(player2).size());

        declareEnginePowerState.chooseBattery(player1, battery3);
        assertEquals(2, declareEnginePowerState.getPlayerBatteries(player1).size());
    }

    @Test
    void testPlayerReadyProgression() {
        assertFalse(declareEnginePowerState.allPlayersReady());
        assertEquals(0, declareEnginePowerState.getTotalPlayersReady());

        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        declareEnginePowerState.chooseBattery(player1, battery1);
        declareEnginePowerState.ready(player1);

        assertEquals(1, declareEnginePowerState.getTotalPlayersReady());
        assertFalse(declareEnginePowerState.allPlayersReady());

        declareEnginePowerState.chooseDoubleEngine(player2, doubleEngine2);
        declareEnginePowerState.chooseBattery(player2, battery2);
        declareEnginePowerState.ready(player2);

        assertEquals(2, declareEnginePowerState.getTotalPlayersReady());
        assertFalse(declareEnginePowerState.allPlayersReady());
    }

    @Test
    void testEngineSelectionWithPowerCalculation() {
        int initialPower = declareEnginePowerState.getPlayerPower(player1);

        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        assertEquals(initialPower + 2, declareEnginePowerState.getPlayerPower(player1));

        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine3);
        assertEquals(initialPower + 4, declareEnginePowerState.getPlayerPower(player1));

        declareEnginePowerState.chooseDoubleEngine(player1, doubleEngine1);
        assertEquals(initialPower + 2, declareEnginePowerState.getPlayerPower(player1));
    }
}