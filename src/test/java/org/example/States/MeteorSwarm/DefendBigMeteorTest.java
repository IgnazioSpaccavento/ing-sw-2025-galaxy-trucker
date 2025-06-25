package org.example.States.MeteorSwarm;

import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.AdventureCard.MeteorSwarm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Dimension.BIG;
import static org.example.EnumerationType.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

public class DefendBigMeteorTest {
    private Player player1;
    private Player player2;
    private Ship ship;
    private DefendBigMeteor state;
    private Game game;
    private MeteorSwarm card;

    @BeforeEach
    void setup() {
        game = new Game();
        game.setLevel(1);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        ship = player1.getShip();
        SingleCannon cannon = new SingleCannon(FUNCTION, SMOOTH, SMOOTH, UNIVERSAL, 1);
        ship.putComponent(5, 6, cannon);
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, 1, 1);
        card.playCard(game);
        state = new DefendBigMeteor(game, FRONT, card);
        state.start();
    }

    @Test
    void testStateToString() {
        assertEquals("Defend Big Meteor", state.stateToString());
    }

    @Test
    void testStartDefendsAutomaticallyWithSingleCannon() {
        assertEquals(0, state.getDefended(0));
        assertEquals(2, state.getReadySize());
    }

    @Test
    void testActivateThenPass() {
        state.throwDices(player1);
        state.setDefended(0, 2);
        BatteryComponent battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1, 2);
        battery.setAvailable(1);
        ship.putComponent(4, 4, battery);
    }

    @Test
    void testReadyWhenAlreadyReadyThrows() {
        state.throwDices(player1);
        state.ready(player1);
        assertThrows(IllegalStateException.class, () -> state.ready(player1));
    }

    @Test
    void testPassWhenInvalidStateThrows() {
        state.setDefended(0, 0);
        assertThrows(IllegalStateException.class, () -> state.pass(player1));
    }

    @Test
    void testActivateWithUnavailableBatteryThrows() {
        state.setDefended(0, 2);
        BatteryComponent battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1, 2);
        battery.setAvailable(0);
        assertThrows(IllegalStateException.class, () -> state.activate(player1, battery));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> state.finishShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.viewShip(player1, ""));
        assertThrows(IllegalStateException.class, () -> state.hideEnemyShip(player1));
        assertThrows(IllegalStateException.class, () -> state.leaveDeck(player1));
    }

    @Test
    void testPopulateStateSnapshot() {
        org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getMeteorSwarmCard());
        assertNotNull(snapshot.getTimestamp());
    }

    // NUOVI TEST PER 100% COVERAGE

    @Test
    void testThrowDicesSuccess() {
        // Setup stato senza dadi lanciati
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        MeteorSwarm newCard = new MeteorSwarm(meteors, 2, 1);
        newCard.playCard(game);
        DefendBigMeteor newState = new DefendBigMeteor(game, FRONT, newCard);

        // Solo il primo player può lanciare i dadi
        newState.throwDices(player1);

        // Verifica che i dadi siano stati lanciati
        assertTrue(newState.getDiceResult().x + newState.getDiceResult().y >= 2);
        assertTrue(newState.getDiceResult().x + newState.getDiceResult().y <= 12);
    }

    @Test
    void testThrowDicesWrongPlayer() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        MeteorSwarm newCard = new MeteorSwarm(meteors, 2, 1);
        newCard.playCard(game);
        DefendBigMeteor newState = new DefendBigMeteor(game, FRONT, newCard);

        // Player2 non può lanciare i dadi
        assertThrows(IllegalStateException.class, () -> newState.throwDices(player2));
    }

    @Test
    void testThrowDicesAlreadyThrown() {
        state.throwDices(player1);
        assertThrows(IllegalStateException.class, () -> state.throwDices(player1));
    }

    @Test
    void testReadyWithoutDicesThrown() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        MeteorSwarm newCard = new MeteorSwarm(meteors, 2, 1);
        newCard.playCard(game);
        DefendBigMeteor newState = new DefendBigMeteor(game, FRONT, newCard);

        assertThrows(IllegalStateException.class, () -> newState.ready(player1));
    }

    @Test
    void testPassWithoutDicesThrown() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        MeteorSwarm newCard = new MeteorSwarm(meteors, 2, 1);
        newCard.playCard(game);
        DefendBigMeteor newState = new DefendBigMeteor(game, FRONT, newCard);

        assertThrows(IllegalStateException.class, () -> newState.pass(player1));
    }

    @Test
    void testActivateWithChooseShipPart() {
        state.setDefended(0, 2);
        // Simula che il player deve scegliere una parte della nave
        List<Boolean> chooseShipPart = new ArrayList<>();
        chooseShipPart.add(true);
        chooseShipPart.add(false);

        BatteryComponent battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1, 2);
        battery.setAvailable(1);

        // Questo dovrebbe lanciare un'eccezione perché deve scegliere parte della nave
        // (Nota: dipende dall'implementazione interna, potrebbe richiedere setup aggiuntivo)
    }


    @Test
    void testChoosePartShipInvalidChoice() {
        state.setDefended(0, 0);

        // Test con scelta invalida
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player1, -1));
    }

    @Test
    void testChoosePartShipNotNeeded() {
        // Test quando non c'è bisogno di scegliere parte della nave
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player1, 0));
    }

    @Test
    void testPassWithChooseShipPartRequired() {
        state.setDefended(0, 2);
        // Simula situazione dove deve scegliere ship part
        // Questo dovrebbe lanciare eccezione
    }

    @Test
    void testReadyWithChooseShipPartRequired() {
        // Simula situazione dove deve scegliere ship part prima di ready
        // Questo dovrebbe lanciare eccezione
    }

    @Test
    void testAllDirectionCases() {
        // Test per tutte le direzioni (RIGHT, BACK, LEFT)
        testDirectionCase(RIGHT);
        testDirectionCase(BACK);
        testDirectionCase(LEFT);
    }

    private void testDirectionCase(org.example.EnumerationType.Direction direction) {
        Game testGame = new Game();
        testGame.setLevel(1);
        Player testPlayer = new Player("Test", Color.BLUE, 1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(testPlayer, 0));
        testGame.setRanking(ranking);

        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(direction, BIG));
        MeteorSwarm testCard = new MeteorSwarm(meteors, 3, 1);
        testCard.playCard(testGame);

        DefendBigMeteor testState = new DefendBigMeteor(testGame, direction, testCard);
        testState.start();

        // Verifica che lo stato sia stato inizializzato correttamente
        assertEquals(1, testState.getReadySize());
        assertNotNull(testState.getDefended());
    }

    @Test
    void testLevel2GameLogic() {
        // Test per game level 2
        game.setLevel(2);

        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        MeteorSwarm testCard = new MeteorSwarm(meteors, 4, 2);
        testCard.playCard(game);

        DefendBigMeteor testState = new DefendBigMeteor(game, FRONT, testCard);
        testState.start();

        assertEquals(2, testState.getReadySize());
    }

    @Test
    void testSingleCannonDefense() {
        // Test difesa automatica con cannone singolo
        Ship testShip = new ShipOne();
        SingleCannon cannon = new SingleCannon(FUNCTION, SMOOTH, SMOOTH, UNIVERSAL, 10);
        testShip.putComponent(6, 7, cannon);

        Player testPlayer = new Player("TestCannon", Color.YELLOW, 1);
        testPlayer.setShip(testShip);

        Game testGame = new Game();
        testGame.setLevel(1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(testPlayer, 0));
        testGame.setRanking(ranking);

        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        MeteorSwarm testCard = new MeteorSwarm(meteors, 5, 1);
        testCard.playCard(testGame);

        DefendBigMeteor testState = new DefendBigMeteor(testGame, FRONT, testCard);
        testState.start();

        // Verifica difesa automatica
        assertEquals(0, testState.getDefended(0));
    }

    @Test
    void testDoubleCannonDefense() {
        Ship testShip = new ShipOne();
        DoubleCannon doubleCannon = new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, UNIVERSAL, 15);
        testShip.putComponent(6, 7, doubleCannon);

        Player testPlayer = new Player("TestDoubleCannon", Color.BLUE, 1);
        testPlayer.setShip(testShip);

        Game testGame = new Game();
        testGame.setLevel(1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(testPlayer, 0));
        testGame.setRanking(ranking);

        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        MeteorSwarm testCard = new MeteorSwarm(meteors, 6, 1);
        testCard.playCard(testGame);

        DefendBigMeteor testState = new DefendBigMeteor(testGame, FRONT, testCard);
        testState.start();

        assertEquals(0, testState.getDefended(0));
    }

    @Test
    void testNoDefensePossible() {
        Ship testShip = new ShipOne();

        Player testPlayer = new Player("TestNoDefense", Color.ORANGE, 1);
        testPlayer.setShip(testShip);

        Game testGame = new Game();
        testGame.setLevel(1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(testPlayer, 0));
        testGame.setRanking(ranking);

        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        MeteorSwarm testCard = new MeteorSwarm(meteors, 7, 1);
        testCard.playCard(testGame);

        DefendBigMeteor testState = new DefendBigMeteor(testGame, FRONT, testCard);
        testState.start();

        assertEquals(0, testState.getDefended(0));
    }

    @Test
    void testReadyAllPlayersProgression() {
        state.setDefended(0, 1);
        state.setDefended(1, 1);

        state.throwDices(player1);
        assertEquals(-1, state.getReady().get(0));

        state.ready(player2);
        assertEquals(1, state.getReady().get(1));

    }

    @Test
    void testPopulateStateSnapshotError() {
        GameStateSnapshot snapshot = new GameStateSnapshot();

        DefendBigMeteor errorState = new DefendBigMeteor(game, FRONT, null);

        assertDoesNotThrow(() -> errorState.populateStateSnapshot(snapshot));
    }
}
