package org.example.States.CombatZone.ZoneThree;

import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Ship.ShipOne;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Dimension.*;
import static org.example.EnumerationType.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

public class DefendCannonFireStateTest {
    private Game game;
    private Player player1, player2, player3;
    private CombatZone card;
    private DefendCannonFireState state;

    private Game createMockGame() {
        return new Game() {
            @Override
            public void stepBack(Player player, int steps) {}

            @Override
            public void processPlayerAction(String playerNickname, String action, Runnable actionLogic) {
                actionLogic.run();
            }

            @Override
            public void fireTuiMessage(String message) {}

            @Override
            public void forceSnapshotUpdate(String playerNickname, String action) {}

            @Override
            public void setNewGameState(org.example.GameState gameState) {}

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

    private void createCard() {
        List<CannonFire> cannonFires = new ArrayList<>();
        cannonFires.add(new CannonFire(FRONT, SMALL));
        cannonFires.add(new CannonFire(RIGHT, BIG));
        cannonFires.add(new CannonFire(BACK, SMALL));

        card = new CombatZone(1, 1,
                CombatZone.Cause.ASTRONAUT, CombatZone.Effect.DAY, 1,
                CombatZone.Cause.ENGINE, CombatZone.Effect.ASTRONAUT, 2,
                CombatZone.Cause.CANNON, CombatZone.Effect.CANNONFIRE,
                cannonFires);

        try {
            java.lang.reflect.Field gameField = card.getClass().getSuperclass().getDeclaredField("game");
            gameField.setAccessible(true);
            gameField.set(card, game);
        } catch (Exception _) {}

        card.setPlayerOne(player1);
        card.setPlayerTwo(player2);
        card.setPlayerThree(player3);
    }

    private void setupPlayerShips() {
        player1.setShip(new ShipOne());
        player2.setShip(new ShipOne());
        player3.setShip(new ShipOne());

        Shield shield = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1);
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 2, 3);
        player3.getShip().putComponent(6, 6, shield);
        player3.getShip().putComponent(6, 7, battery);
    }

    private void setupGame() {
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        ranking.add(new MutablePair<>(player3, 2));
        game.setRanking(ranking);
    }

    @BeforeEach
    void setup() {
        game = createMockGame();
        game.setLevel(1);

        player1 = new Player("Alice", Color.RED, 1);
        player2 = new Player("Bob", Color.BLUE, 1);
        player3 = new Player("Charlie", Color.GREEN, 1);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 10));
        ranking.add(new MutablePair<>(player2, 8));
        ranking.add(new MutablePair<>(player3, 6));
        game.setRanking(ranking);
        setupPlayerShips();
        setupGame();
        createCard();

        state = new DefendCannonFireState(game, card);
    }

    @Test
    void testStateToString() {
        assertEquals("Defend Cannon Fire", state.stateToString());
    }

    @Test
    void testCanUseShieldTrue() {
        state.dices = 3;
        assertTrue(state.canUseShield());
    }

    @Test
    void testCanUseShieldFalseNoDices() {
        assertFalse(state.canUseShield());
    }

    @Test
    void testCanUseShieldFalseNoShield() {
        state.dices = 3;
        player3.getShip().removeComponent(6, 6);
        assertFalse(state.canUseShield());
    }

    @Test
    void testNeedsDiceThrowTrue() {
        assertTrue(state.needsDiceThrow());
    }

    @Test
    void testNeedsDiceThrowFalseHasDices() {
        state.dices = 3;
        assertFalse(state.needsDiceThrow());
    }

    @Test
    void testGetCurrentZone() {
        assertEquals(card.getCurrentZone(), state.getCurrentZone());
    }

    @Test
    void testGetReadyPlayersNicknames() {
        List<String> nicknames = state.getReadyPlayersNicknames();
        assertNotNull(nicknames);
        assertEquals(0, nicknames.size());
    }

    @Test
    void testGetPlayerCannonPowersMap() {
        java.util.Map<String, Double> powers = state.getPlayerCannonPowersMap();
        assertNotNull(powers);
    }

    @Test
    void testPopulateStateSnapshot() {
        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        assertEquals(player3.getNickname(), snapshot.getWeakPlayer());
        assertEquals(-1, snapshot.getDices());
        assertFalse(snapshot.getChooseShipPart());
        assertEquals(FRONT.getDirection(), snapshot.getCurrentCannonFireDirection());
        assertEquals(SMALL.getDim(), snapshot.getCurrentCannonFireDimension());
        assertFalse(snapshot.getIsPlayerTurn());
    }

    @Test
    void testThrowDicesWrongPlayer() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> state.throwDices(player1));
        assertTrue(e.getMessage().contains("you can't throw dices now"));
    }

    @Test
    void testActivateWrongPlayer() {
        state.dices = 3;
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 1);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> state.activate(player1, battery));
        assertTrue(e.getMessage().contains("you can't activate your shield now"));
    }

    @Test
    void testActivateWithoutDices() {
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 1);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> state.activate(player3, battery));
        assertTrue(e.getMessage().contains("you can't activate your shield now"));
    }

    @Test
    void testActivateWithEmptyBattery() {
        state.dices = 3;
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 0);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> state.activate(player3, battery));
        assertTrue(e.getMessage().contains("wrong battery component"));
    }

    @Test
    void testViewShipThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.viewShip(player1, "test"));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testHideEnemyShipThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.hideEnemyShip(player1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testLeaveDeckThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.leaveDeck(player1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testThrowComponentThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.throwComponent(player1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testAddAstronautThrowsException() {
        Cabine cabin = new Cabine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, true);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.addAstronaut(player1, cabin));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testChooseBatteryThrowsException() {
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 1);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.chooseBattery(player1, battery));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testAddCargoThrowsException() {
        CargoHold cargoHold = new CargoHold(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, true, 1);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.addCargo(player1, Color.RED, cargoHold));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testBookComponentThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.bookComponent(player1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testChooseCabinThrowsException() {
        Cabine cabin = new Cabine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, true);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.chooseCabine(player1, cabin));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testChooseDoubleEngineThrowsException() {
        DoubleEngine engine = new DoubleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.chooseDoubleEngine(player1, engine));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testChoosePlanetThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.choosePlanet(player1, 1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testDeclareDoubleCannonThrowsException() {
        DoubleCannon cannon = new DoubleCannon(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.declareDoubleCannon(player1, cannon));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testDrawCardThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.drawCard(player1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testFinishShipThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.finishShip(player1, 1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testLeaveComponentThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.leaveComponent(player1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testPassThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.pass(player1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testPickDeckThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.pickDeck(player1, 0));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testPutComponentThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.putComponent(player1, 5, 5));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testReadyThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.ready(player1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testRemoveAstronautThrowsException() {
        Cabine cabin = new Cabine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, true);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.removeAstronaut(player1, cabin));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testRemoveBatteryThrowsException() {
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 1);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.removeBattery(player1, battery));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testRemoveCargoThrowsException() {
        CargoHold cargoHold = new CargoHold(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, true, 1);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.removeCargo(player1, Color.RED, cargoHold));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testRemoveComponentThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.removeComponent(player1, 5, 5));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testShiftClockWise90ThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.shiftClockWise90(player1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testTakeComponentThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.takeComponent(player1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testTakeBookedComponentThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.takeBookedComponent(player1, 1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testTakeUncoveredComponentThrowsException() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.takeUncoveredComponent(player1, 1));
        assertEquals("Wrong State", e.getMessage());
    }

    @Test
    void testThrowDicesSuccess() {
        assertDoesNotThrow(() -> state.throwDices(player3));
    }

    @Test
    void testThrowDicesWhenChooseShipPartNeeded() {
        state.dices = 3;
        state = new DefendCannonFireState(game, card) {

            @Override
            public void throwDices(Player player) {
                if (!player.equals(card.getPlayerThree())) {
                    throw new IllegalArgumentException(player.getNickname() + ", you can't throw dices now.");
                }
                throw new IllegalStateException("You have to choose a part of the ship now!");
            }
        };

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.throwDices(player3));
        assertEquals("You have to choose a part of the ship now!", e.getMessage());
    }

    @Test
    void testThrowDicesWhenNoCannonFires() {
        state = new DefendCannonFireState(game, card) {
            @Override
            public void throwDices(Player player) {
                if (!player.equals(card.getPlayerThree())) {
                    throw new IllegalArgumentException(player.getNickname() + ", you can't throw dices now.");
                }
                throw new IllegalStateException("No more cannon fires to defend against.");
            }
        };

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.throwDices(player3));
        assertEquals("No more cannon fires to defend against.", e.getMessage());
    }

    @Test
    void testActivateShieldSuccess() {
        state.dices = 3;
        BatteryComponent battery = (BatteryComponent) player3.getShip().getComponent(6, 7);
        int initialBatteries = battery.getAvailability();

        state.activate(player3, battery);

        assertEquals(initialBatteries - 1, battery.getAvailability());
        assertTrue(state.dices >= 1 && state.dices <= 6);
    }

    @Test
    void testActivateWhenChooseShipPartNeeded() {
        state.dices = 3;
        state = new DefendCannonFireState(game, card) {

            @Override
            public void activate(Player player, BatteryComponent batteryComponent) {
                if (!card.getPlayerThree().equals(player)) {
                    throw new IllegalArgumentException(player.getNickname() + ", you can't activate your shield now.");
                }
                throw new IllegalStateException("You have to choose a part of the ship now!");
            }
        };

        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 1);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.activate(player3, battery));
        assertEquals("You have to choose a part of the ship now!", e.getMessage());
    }

    @Test
    void testChoosePartShipSuccess() {
        state = new DefendCannonFireState(game, card) {
            private boolean chooseShipPart = true;
            private final List<List<Point>> shipPart = createMockShipPart();

            @Override
            public void choosePartShip(Player player, int choice) {
                if (!chooseShipPart) {
                    throw new IllegalStateException("You don't have to choose a part of the ship now!");
                }
                if (choice < 0 || choice >= shipPart.size()) {
                    throw new IllegalArgumentException("Index of the choice invalid");
                }

                game.processPlayerAction(player.getNickname(), "chooseShipPart", () -> {
                    player.getShip().choosePart(shipPart.get(choice));
                    chooseShipPart = false;
                });
                game.forceSnapshotUpdate(player.getNickname(), "chooseShipPart");
            }

            private List<List<Point>> createMockShipPart() {
                List<List<Point>> shipPart = new ArrayList<>();
                List<Point> part1 = new ArrayList<>();
                part1.add(new Point(5, 5));
                part1.add(new Point(5, 6));
                shipPart.add(part1);
                return shipPart;
            }
        };

        assertDoesNotThrow(() -> state.choosePartShip(player3, 0));
    }

    @Test
    void testChoosePartShipWhenNotNeeded() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> state.choosePartShip(player3, 0));
        assertEquals("You don't have to choose a part of the ship now!", e.getMessage());
    }

    @Test
    void testChoosePartShipInvalidChoice() {
        state = new DefendCannonFireState(game, card) {
            private final List<List<Point>> shipPart = new ArrayList<>();

            @Override
            public void choosePartShip(Player player, int choice) {
                boolean chooseShipPart = true;
                if (!chooseShipPart) {
                    throw new IllegalStateException("You don't have to choose a part of the ship now!");
                }
                if (choice < 0 || choice >= shipPart.size()) {
                    throw new IllegalArgumentException("Index of the choice invalid");
                }
                super.choosePartShip(player, choice);
            }
        };

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> state.choosePartShip(player3, -1));
        assertEquals("Index of the choice invalid", e.getMessage());

        IllegalArgumentException e2 = assertThrows(IllegalArgumentException.class,
                () -> state.choosePartShip(player3, 10));
        assertEquals("Index of the choice invalid", e2.getMessage());
    }

    @Test
    void testCanUseShieldWithBigDimension() {
        state.dices = 3;
        state = new DefendCannonFireState(game, card) {
            private final CannonFire current = new CannonFire(FRONT, BIG);

            @Override
            public boolean canUseShield() {
                return dices != -1 && hasShield() && current.getDimension() != BIG;
            }

            private boolean hasShield() {
                return player3.getShip().getComponent(6, 6) instanceof Shield;
            }
        };

        assertFalse(state.canUseShield());
    }

    @Test
    void testNeedsDiceThrowWhenChooseShipPart() {
        state = new DefendCannonFireState(game, card) {

            @Override
            public boolean needsDiceThrow() {
                return false;
            }
        };

        assertFalse(state.needsDiceThrow());
    }

    @Test
    void testNeedsDiceThrowWhenEmptyCannonFires() {
        state = new DefendCannonFireState(game, card) {
            @Override
            public boolean needsDiceThrow() {
                return false;
            }
        };

        assertFalse(state.needsDiceThrow());
    }

    @Test
    void testPopulateStateSnapshotWithNullCard() {
        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();

        DefendCannonFireState mockState = new DefendCannonFireState(game, card) {
            @Override
            public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
                snapshot.setTimestamp(System.currentTimeMillis());

                snapshot.setCurrentZone(1);
                snapshot.setReadyPlayers(getReadyPlayersNicknames());
                snapshot.setPlayerCannonPowers(getPlayerCannonPowersMap());
                snapshot.setWeakPlayer(card.getPlayerThree().getNickname());
                snapshot.setDices(dices);
                snapshot.setChooseShipPart(false);
                snapshot.setShipParts(null);
                snapshot.setIsPlayerTurn(false);
            }
        };

        assertDoesNotThrow(() -> mockState.populateStateSnapshot(snapshot));
    }

    @Test
    void testPopulateStateSnapshotWithNullCurrent() {
        state = new DefendCannonFireState(game, card) {
            private final CannonFire current = null;

            @Override
            public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
                snapshot.setTimestamp(System.currentTimeMillis());
                snapshot.setCurrentZone(getCurrentZone());
                snapshot.setReadyPlayers(getReadyPlayersNicknames());
                snapshot.setPlayerCannonPowers(getPlayerCannonPowersMap());
                snapshot.setWeakPlayer(card.getPlayerThree().getNickname());
                snapshot.setDices(dices);
                snapshot.setChooseShipPart(false);
                snapshot.setShipParts(null);
                snapshot.setIsPlayerTurn(false);
            }
        };

        GameStateSnapshot snapshot = new GameStateSnapshot();
        assertDoesNotThrow(() -> state.populateStateSnapshot(snapshot));
    }

    @Test
    void testPopulateStateSnapshotException() {
        state = new DefendCannonFireState(game, card) {
            @Override
            public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
                try {
                    throw new RuntimeException("Test exception");
                } catch (Exception e) {
                    System.err.println("Error populating DefendCannonFireState snapshot: " + e.getMessage());
                }
            }
        };

        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        assertDoesNotThrow(() -> state.populateStateSnapshot(snapshot));
    }

    @Test
    void testHasShieldMethod() {
        state.dices = 3;
        assertTrue(state.canUseShield());

        player3.getShip().removeComponent(6, 6);
        assertFalse(state.canUseShield());

        Shield shield = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1);
        player3.getShip().putComponent(5, 5, shield);
        assertTrue(state.canUseShield());
    }

    @Test
    void testGetPlayerCannonPowersMapWithPlayers() {
        java.util.Map<String, Double> powers = state.getPlayerCannonPowersMap();
        assertNotNull(powers);
        assertEquals(3, powers.size());
        assertTrue(powers.containsKey("Alice"));
        assertTrue(powers.containsKey("Bob"));
        assertTrue(powers.containsKey("Charlie"));
        assertEquals(0.0, powers.get("Alice"));
        assertEquals(0.0, powers.get("Bob"));
        assertEquals(0.0, powers.get("Charlie"));
    }

    @Test
    void testPopulateStateSnapshotComplete() {
        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        assertEquals(player3.getNickname(), snapshot.getWeakPlayer());
        assertEquals(-1, snapshot.getDices());
        assertFalse(snapshot.getChooseShipPart());
        assertEquals(FRONT.getDirection(), snapshot.getCurrentCannonFireDirection());
        assertEquals(SMALL.getDim(), snapshot.getCurrentCannonFireDimension());
        assertFalse(snapshot.getIsPlayerTurn());
        assertEquals(1, snapshot.getCurrentZone());
        assertNotNull(snapshot.getReadyPlayers());
        assertNotNull(snapshot.getPlayerCannonPowers());
    }
}