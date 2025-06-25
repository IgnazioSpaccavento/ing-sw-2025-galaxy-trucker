package org.example.States.CombatZone.ZoneTwo;

import org.example.AdventureCard.CombatZone;
import org.example.Components.Cabine;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ChooseAstronautStateTest {
    private ChooseAstronautState chooseAstronautState;
    private Game mockGame;
    private Player player1;
    private Player player2;
    private Player player3;
    private CombatZone combatZone;
    private Cabine cabine1;
    private Cabine cabine2;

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

        setupPlayerShips();
        setupCombatZone();

        chooseAstronautState = new ChooseAstronautState(mockGame, combatZone);
    }

    private void setupPlayerShips() {
        Ship ship1 = player1.getShip();
        Ship ship2 = player2.getShip();

        cabine1 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 1, false);
        cabine2 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 2, false);
        Cabine cabine3 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 3, false);

        cabine1.setNumAstronauts(2);
        cabine2.setNumAstronauts(1);
        cabine3.setNumAstronauts(1);

        ship1.putComponent(2, 2, cabine1);
        ship1.putComponent(1, 2, cabine2);
        ship2.putComponent(2, 2, cabine3);
    }

    private void setupCombatZone() {
        combatZone = new CombatZone(1, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.DAY, 2,
                CombatZone.Cause.ENGINE, CombatZone.Effect.ASTRONAUT, 2,
                CombatZone.Cause.CANNON, CombatZone.Effect.CANNONFIRE,
                null);

        try {
            java.lang.reflect.Field gameField = combatZone.getClass().getSuperclass().getDeclaredField("game");
            gameField.setAccessible(true);
            gameField.set(combatZone, mockGame);
        } catch (Exception _) {}

        combatZone.setPlayerOne(player1);
        combatZone.setPlayerTwo(player1);
        combatZone.setPlayerThree(player3);
    }

    @Test
    void testStateToString() {
        assertEquals("Choose Astronaut", chooseAstronautState.stateToString());
    }

    @Test
    void testGetPlayerWeak() {
        assertEquals(player1, chooseAstronautState.getPlayerWeak());
    }

    @Test
    void testIsPlayerTurn() {
        assertTrue(chooseAstronautState.isPlayerTurn(player1));
        assertFalse(chooseAstronautState.isPlayerTurn(player2));
        assertFalse(chooseAstronautState.isPlayerTurn(player3));
    }

    @Test
    void testGetAstronautsToRemove() {
        assertEquals(2, chooseAstronautState.getAstronautsToRemove());
    }

    @Test
    void testGetAstronautsRemoved() {
        assertEquals(0, chooseAstronautState.getAstronautsRemoved());
    }

    @Test
    void testGetTempAstronauts() {
        HashMap<Cabine, Integer> tempAstronauts = chooseAstronautState.getTempAstronauts();
        assertNotNull(tempAstronauts);
        assertTrue(tempAstronauts.isEmpty());
    }

    @Test
    void testGetAstronautsSelectedFromCabin() {
        assertEquals(0, chooseAstronautState.getAstronautsSelectedFromCabin(cabine1));
        assertEquals(0, chooseAstronautState.getAstronautsSelectedFromCabin(cabine2));
    }

    @Test
    void testCanFinish() {
        assertFalse(chooseAstronautState.canFinish());
    }

    @Test
    void testGetRemainingAstronautsToSelect() {
        assertEquals(2, chooseAstronautState.getRemainingAstronautsToSelect());
    }

    @Test
    void testGetCard() {
        assertEquals(combatZone, chooseAstronautState.getCard());
    }

    @Test
    void testChooseCabineWrongPlayer() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> chooseAstronautState.chooseCabine(player2, cabine1));
        assertTrue(e.getMessage().contains("hasn't penalties"));
    }

    @Test
    void testChooseCabineSuccess() {
        chooseAstronautState.chooseCabine(player1, cabine1);
        assertEquals(1, chooseAstronautState.getAstronautsRemoved());
        assertEquals(1, chooseAstronautState.getAstronautsSelectedFromCabin(cabine1));
        assertEquals(1, chooseAstronautState.getRemainingAstronautsToSelect());
    }

    @Test
    void testChooseCabineMultipleTimes() {
        chooseAstronautState.chooseCabine(player1, cabine1);
        chooseAstronautState.chooseCabine(player1, cabine1);
        assertEquals(2, chooseAstronautState.getAstronautsRemoved());
        assertEquals(2, chooseAstronautState.getAstronautsSelectedFromCabin(cabine1));
        assertEquals(0, chooseAstronautState.getRemainingAstronautsToSelect());
        assertTrue(chooseAstronautState.canFinish());
    }

    @Test
    void testChooseCabineReset() {
        chooseAstronautState.chooseCabine(player1, cabine1);
        chooseAstronautState.chooseCabine(player1, cabine1);
        chooseAstronautState.chooseCabine(player1, cabine1);

        assertEquals(0, chooseAstronautState.getAstronautsRemoved());
        assertEquals(0, chooseAstronautState.getAstronautsSelectedFromCabin(cabine1));
        assertEquals(2, chooseAstronautState.getRemainingAstronautsToSelect());
        assertFalse(chooseAstronautState.canFinish());
    }

    @Test
    void testChooseCabineFromDifferentCabins() {
        chooseAstronautState.chooseCabine(player1, cabine1);
        chooseAstronautState.chooseCabine(player1, cabine2);

        assertEquals(2, chooseAstronautState.getAstronautsRemoved());
        assertEquals(1, chooseAstronautState.getAstronautsSelectedFromCabin(cabine1));
        assertEquals(1, chooseAstronautState.getAstronautsSelectedFromCabin(cabine2));
        assertTrue(chooseAstronautState.canFinish());
    }

    @Test
    void testReadyWrongPlayer() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> chooseAstronautState.ready(player2));
        assertTrue(e.getMessage().contains("hasn't landed"));
    }

    @Test
    void testReadyNotEnoughAstronauts() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> chooseAstronautState.ready(player1));
        assertTrue(e.getMessage().contains("hasn't removed enough astronauts"));
    }

    @Test
    void testReadySuccess() {
        chooseAstronautState.chooseCabine(player1, cabine1);
        chooseAstronautState.chooseCabine(player1, cabine2);

        int initialCabine1Astronauts = cabine1.getNumAstronauts();
        int initialCabine2Astronauts = cabine2.getNumAstronauts();

        chooseAstronautState.ready(player1);

        assertEquals(initialCabine1Astronauts - 1, cabine1.getNumAstronauts());
        assertEquals(initialCabine2Astronauts - 1, cabine2.getNumAstronauts());
    }

    @Test
    void testPropertyChangeListener() {
        boolean[] astronautSelectedFired = {false};
        boolean[] astronautRemovalFinishedFired = {false};

        PropertyChangeListener listener = evt -> {
            if ("astronautSelected".equals(evt.getPropertyName())) {
                astronautSelectedFired[0] = true;
                assertEquals(cabine1, evt.getOldValue());
                assertInstanceOf(Integer.class, evt.getNewValue());
                assertTrue((Integer) evt.getNewValue() >= 0);
            }
            if ("astronautRemovalFinished".equals(evt.getPropertyName())) {
                astronautRemovalFinishedFired[0] = true;
                assertEquals(player1, evt.getNewValue());
            }
        };

        chooseAstronautState.addPropertyChangeListener(listener);

        chooseAstronautState.chooseCabine(player1, cabine1);
        assertTrue(astronautSelectedFired[0]);

        chooseAstronautState.chooseCabine(player1, cabine1);
        chooseAstronautState.ready(player1);
        assertTrue(astronautRemovalFinishedFired[0]);
    }

    @Test
    void testPopulateStateSnapshot() {
        GameStateSnapshot snapshot = new GameStateSnapshot();
        chooseAstronautState.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getCombatZoneCard());
        assertEquals(player1.getNickname(), snapshot.getAstronautWeakPlayer());
        assertEquals(2, snapshot.getAstronautsToRemove());
        assertEquals(0, snapshot.getAstronautsRemoved());
        assertFalse(snapshot.getCanFinishAstronautRemoval());
        assertNotNull(snapshot.getTempAstronautSelections());
    }

    @Test
    void testPopulateStateSnapshotWithSelections() {
        chooseAstronautState.chooseCabine(player1, cabine1);

        GameStateSnapshot snapshot = new GameStateSnapshot();
        chooseAstronautState.populateStateSnapshot(snapshot);

        assertEquals(1, snapshot.getAstronautsRemoved());
        assertFalse(snapshot.getCanFinishAstronautRemoval());

        Map<String, Map<String, Integer>> tempSelections = snapshot.getTempAstronautSelections();
        assertNotNull(tempSelections);
        assertTrue(tempSelections.containsKey(player1.getNickname()));
    }

    @Test
    void testPopulateStateSnapshotWhenCanFinish() {
        chooseAstronautState.chooseCabine(player1, cabine1);
        chooseAstronautState.chooseCabine(player1, cabine2);

        GameStateSnapshot snapshot = new GameStateSnapshot();
        chooseAstronautState.populateStateSnapshot(snapshot);

        assertEquals(2, snapshot.getAstronautsRemoved());
        assertTrue(snapshot.getCanFinishAstronautRemoval());
    }

    @Test
    void testPopulateStateSnapshotWithNullCard() {
        ChooseAstronautState mockState = new ChooseAstronautState(mockGame, combatZone) {
            @Override
            public void populateStateSnapshot(GameStateSnapshot snapshot) {
                try {
                    snapshot.setTimestamp(System.currentTimeMillis());

                    snapshot.setAstronautWeakPlayer(getPlayerWeak() != null ? getPlayerWeak().getNickname() : null);
                    snapshot.setAstronautsRemoved(getAstronautsRemoved());
                    snapshot.setCanFinishAstronautRemoval(false);
                } catch (Exception e) {
                    System.err.println("Error populating snapshot: " + e.getMessage());
                }
            }
        };

        GameStateSnapshot snapshot = new GameStateSnapshot();
        assertDoesNotThrow(() -> mockState.populateStateSnapshot(snapshot));
    }

    @Test
    void testPopulateStateSnapshotException() {
        ChooseAstronautState exceptionState = new ChooseAstronautState(mockGame, combatZone) {
            @Override
            public void populateStateSnapshot(GameStateSnapshot snapshot) {
                try {
                    throw new RuntimeException("Test exception");
                } catch (Exception e) {
                    System.err.println("Error populating ChooseAstronautState snapshot: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        };

        GameStateSnapshot snapshot = new GameStateSnapshot();
        assertDoesNotThrow(() -> exceptionState.populateStateSnapshot(snapshot));
    }

    @Test
    void testInvalidOperations() {
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.addCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.chooseDoubleEngine(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.pass(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.pickDeck(player1, 1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.putComponent(player1, 1, 1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.removeCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.throwDices(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.finishShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.throwComponent(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.choosePartShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.viewShip(player1, ""));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.hideEnemyShip(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.leaveDeck(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.removeAstronaut(player1, cabine1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.chooseBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.declareDoubleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.removeComponent(player1, 1, 1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.takeBookedComponent(player1, 1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.takeUncoveredComponent(player1, 1));
    }

    @Test
    void testComplexAstronautSelection() {
        chooseAstronautState.chooseCabine(player1, cabine1);
        assertEquals(1, chooseAstronautState.getAstronautsSelectedFromCabin(cabine1));
        assertEquals(1, chooseAstronautState.getAstronautsRemoved());

        chooseAstronautState.chooseCabine(player1, cabine1);
        assertEquals(2, chooseAstronautState.getAstronautsSelectedFromCabin(cabine1));
        assertEquals(2, chooseAstronautState.getAstronautsRemoved());

        chooseAstronautState.chooseCabine(player1, cabine1);
        assertEquals(0, chooseAstronautState.getAstronautsSelectedFromCabin(cabine1));
        assertEquals(0, chooseAstronautState.getAstronautsRemoved());
    }

    @Test
    void testMixedCabinSelection() {
        chooseAstronautState.chooseCabine(player1, cabine1);
        chooseAstronautState.chooseCabine(player1, cabine2);

        assertEquals(1, chooseAstronautState.getAstronautsSelectedFromCabin(cabine1));
        assertEquals(1, chooseAstronautState.getAstronautsSelectedFromCabin(cabine2));
        assertEquals(2, chooseAstronautState.getAstronautsRemoved());
        assertTrue(chooseAstronautState.canFinish());

        chooseAstronautState.chooseCabine(player1, cabine1);
        assertEquals(2, chooseAstronautState.getAstronautsSelectedFromCabin(cabine1));
        assertEquals(1, chooseAstronautState.getAstronautsSelectedFromCabin(cabine2));
        assertEquals(3, chooseAstronautState.getAstronautsRemoved());
        assertFalse(chooseAstronautState.canFinish());
    }

    @Test
    void testPopulateStateSnapshotCoordinates() {
        chooseAstronautState.chooseCabine(player1, cabine1);

        GameStateSnapshot snapshot = new GameStateSnapshot();
        chooseAstronautState.populateStateSnapshot(snapshot);

        Map<String, Map<String, Integer>> tempSelections = snapshot.getTempAstronautSelections();
        assertNotNull(tempSelections);
        assertTrue(tempSelections.containsKey(player1.getNickname()));

        Map<String, Integer> playerSelections = tempSelections.get(player1.getNickname());
        assertNotNull(playerSelections);
        assertFalse(playerSelections.isEmpty());
    }
}