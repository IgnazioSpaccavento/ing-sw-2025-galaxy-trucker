package org.example.States.MeteorSwarm;

import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.GameController;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.AdventureCard.MeteorSwarm;
import org.example.States.DrawCardState;
import org.example.States.Pirates.BigCannonFireState;
import org.jline.reader.impl.LineReaderImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.*;
import java.util.List;

import static java.awt.Color.RED;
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
        player1 = new Player("Giovanni", RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
    }

    @Test
    void testStateToString() {
        state = new DefendBigMeteor(game, FRONT, card);
        assertEquals("Defend Big Meteor", state.stateToString());
    }

    @Test
    void testStartDefendsAutomaticallyWithSingleCannon() {
        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, meteors.pop().getDirection(), card);
        Ship ship = new ShipOne();
        player1.setShip(ship);
        player2.setShip(ship);
        ship.putComponent(7, 7, new SingleEngine(FUNCTION, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));
        state.setDiceResultTesting(new Point(3, 4));
        state.start();
        assertEquals(0, state.getDefended(0));
        assertEquals(0, state.getDefended(1));
        assertEquals(2, state.getReadySize());
    }

    @Test
    void testActivateThenPass() {
        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, meteors.pop().getDirection(), card);
        state.setDicesThrowsTrue();
        state.initUsedComponent();

        ship = new ShipOne();
        state.initDefended();
        state.setDefended(0, 2);
        BatteryComponent battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1, 2);
        state.activate(player1, battery);
        ship.putComponent(4, 4, battery);
        player1.setShip(ship);
        state.pass(player1);
        assertEquals(2, state.getDefended().getFirst());
    }

    @Test
    void testYouDontHaveToPass1() {
        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, meteors.pop().getDirection(), card);
        state.setDicesThrowsTrue();
        state.initUsedComponent();

        ship = new ShipOne();
        state.initDefended();
        state.setDefended(0, 2);
        BatteryComponent battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1, 2);
        ship.putComponent(4, 4, battery);
        player1.setShip(ship);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->state.pass(player1));
        assertEquals("You don't have to pass!", e1.getMessage());
    }

    @Test
    void testYouDontHaveToPass2() {
        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, meteors.pop().getDirection(), card);
        state.setDicesThrowsTrue();
        state.initUsedComponent();

        ship = new ShipOne();
        state.initDefended();
        state.setDefended(0, 1);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->state.pass(player1));
        assertEquals("You don't have to pass!", e1.getMessage());
    }

    @Test
    void testAlreadyReady(){
        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, meteors.pop().getDirection(), card);
        state.setChosenShipPartTrue(0);
        state.setDicesThrowsTrue();
        state.initReady();
        state.setReady(0);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> state.ready(player1));
        assertEquals("Already ready", e1.getMessage());
    }

    @Test
    void testReadyChoosePartTrue(){
        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, meteors.pop().getDirection(), card);
        state.setChosenShipPartTrue(0);
        state.setDicesThrowsTrue();
        state.initReady();
        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> state.ready(player1));
        assertEquals("You have to choose a part of the ship now!", e1.getMessage());
    }

    @Test
    void testActivateWithChoosePartTrue() {
        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, meteors.pop().getDirection(), card);
        state.setDicesThrowsTrue();
        state.initUsedComponent();

        ship = new ShipOne();
        BatteryComponent battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1, 2);
        ship.putComponent(4, 4, battery);
        player1.setShip(ship);

        state.initDefended();
        state.setDefended(0, 2);
        state.setChosenShipPartTrue(0);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->state.activate(player1, battery));
        assertEquals("You have to choose a part of the ship now!", e1.getMessage());
    }

    @Test
    void passExceptionChoose(){
        Deque<Meteor> meteors = new ArrayDeque<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, meteors.pop().getDirection(), card);
        state.setDicesThrowsTrue();

        ship = new ShipOne();
        state.initDefended();
        state.initUsedComponent();
        state.setChosenShipPartTrue(0);
        state.setDefended(0, 2);
        BatteryComponent battery = new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1, 2);
        ship.putComponent(4, 4, battery);
        player1.setShip(ship);
        state.setUsedComponent(player1, battery);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->state.pass(player1));
        assertEquals("You have to choose a part of the ship now!", e1.getMessage());
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        state = new DefendBigMeteor(game, BACK, card);
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, RED, null));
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
    void testThrowDicesSuccess() {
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

        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> newState.pass(player1));
        assertEquals("Throw the dices first", e1.getMessage());
    }

    // READY:
    @Test
    void testReadyAllPlayers() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        ship1.putComponent(7, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));
        ship2.putComponent(7, 7, new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);

        state = new DefendBigMeteor(game, FRONT, card);
        card.playCard(game);
        state.setDicesThrowsTrue();
        state.setChosenShipPartFalse(0);
        state.setChosenShipPartFalse(1);
        state.initReady();
        state.initDefended();
        state.setDefended(0, 0);
        state.setDefended(1, 2);
        state.ready(player2);
        state.ready(player1);
    }

    // ACTIVATE
    @Test
    void activateExceptionThrowFirst(){
        state = new DefendBigMeteor(game, FRONT, card);
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1, 0);
        state.initReady();
        state.initDefended();
        state.setDefended(0, 2);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->state.activate(player1, battery));
        assertEquals("Throw the dices first", e1.getMessage());
    }
    @Test
    void activateExceptionNotYourTime(){
        state = new DefendBigMeteor(game, FRONT, card);
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1, 0);
        state.initReady();
        state.initDefended();
        state.setDicesThrowsTrue();
        state.setDefended(0, 1);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->state.activate(player1, battery));
        assertEquals("Not your time to choose", e1.getMessage());
    }
    @Test
    void activateExceptionBattery(){
        state = new DefendBigMeteor(game, FRONT, card);
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1, 0);
        state.initReady();
        state.initDefended();
        state.setDicesThrowsTrue();
        state.setDefended(0, 2);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->state.activate(player1, battery));
        assertEquals("Not enough batteries", e1.getMessage());
    }

    @Test
    void activateExceptionChooseShipPart(){
        state = new DefendBigMeteor(game, FRONT, card);
        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1, 1);
        state.initReady();
        state.initDefended();
        state.setDicesThrowsTrue();
        state.setDefended(0, 2);
        state.setChosenShipPartTrue(0);
        IllegalStateException e1 = assertThrows(IllegalStateException.class, ()->state.activate(player1, battery));
        assertEquals("You have to choose a part of the ship now!", e1.getMessage());
    }

    // PopulateStateSnapshot
    @Test
    void testPopulateStateSnapshotError() {
        GameStateSnapshot snapshot = new GameStateSnapshot();

        DefendBigMeteor errorState = new DefendBigMeteor(game, FRONT, null);

        assertDoesNotThrow(() -> errorState.populateStateSnapshot(snapshot));
    }

    @Test
    void testReadySuccessWithoutProgression() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);
        card.playCard(game);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        player1.setShip(ship1);
        player2.setShip(ship2);

        state.setDicesThrowsTrue();
        state.initReady();
        state.initDefended();
        state.setChosenShipPartFalse(0);
        state.setDefended(0, 1);
        state.setDefended(1, 1);

        state.ready(player1);

        assertEquals(1, state.getReady().get(0));
        assertFalse(state.allReady());
        assertInstanceOf(DefendBigMeteor.class, game.getCurrState());
    }

    @Test
    void testReadyAllPlayersDefended1AutoProgression() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);
        card.playCard(game);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        player1.setShip(ship1);
        player2.setShip(ship2);

        state.setDicesThrowsTrue();
        state.initReady();
        state.initDefended();
        state.setChosenShipPartFalse(0);
        state.setChosenShipPartFalse(1);

        state.setDefended(0, 1);
        state.setDefended(1, 1);
        state.setReady(0);

        state.ready(player2);
        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void testReadyWithDefended0DirectionEven() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);
        card.playCard(game);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        ship1.putComponent(5, 5, new StructuralModules(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));
        ship2.putComponent(5, 5, new StructuralModules(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);

        state.setDicesThrowsTrue();
        state.setDiceResultTesting(new Point(3, 2));
        state.initReady();
        state.initDefended();
        state.setChosenShipPartFalse(0);
        state.setChosenShipPartFalse(1);

        state.setDefended(0, 0);
        state.setDefended(1, 1);
        state.setReady(0);

        state.ready(player2);

        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void testReadyWithLoseComponentReturnsNull() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(LEFT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, LEFT, card);
        card.playCard(game);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        player1.setShip(ship1);
        player2.setShip(ship2);

        state.setDicesThrowsTrue();
        state.setDiceResultTesting(new Point(3, 2));
        state.initReady();
        state.initDefended();
        state.setChosenShipPartFalse(0);
        state.setChosenShipPartFalse(1);

        state.setDefended(0, 0);
        state.setDefended(1, 1);
        state.setReady(0);

        state.ready(player2);
        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void testReadyWithDefended0DirectionOddWithLoseComponent() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(RIGHT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, RIGHT, card);
        card.playCard(game);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        ship1.putComponent(5, 5, new StructuralModules(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));
        ship1.putComponent(6, 6, new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1, 1));
        ship2.putComponent(5, 5, new StructuralModules(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);

        state.setDicesThrowsTrue();
        state.setDiceResultTesting(new Point(3, 2));
        state.initReady();
        state.initDefended();
        state.setChosenShipPartFalse(0);
        state.setChosenShipPartFalse(1);

        state.setDefended(0, 0);
        state.setDefended(1, 1);
        state.setReady(0);

        state.ready(player2);

        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void testReadyDirectionOddWithNullLoseComponent() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(LEFT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, LEFT, card);
        card.playCard(game);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();

        player1.setShip(ship1);
        player2.setShip(ship2);

        state.setDicesThrowsTrue();
        state.setDiceResultTesting(new Point(1, 1));
        state.initReady();
        state.initDefended();
        state.setChosenShipPartFalse(0);
        state.setChosenShipPartFalse(1);

        state.setDefended(0, 0);
        state.setDefended(1, 1);
        state.setReady(0);

        state.ready(player2);

        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }
    @Test
    void testChoosePartShipExceptionNotRequired() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);
        state.setDicesThrowsTrue();
        state.setChosenShipPartFalse(0);

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> state.choosePartShip(player1, 0));
        assertEquals("You don't have to choose a part of the ship now!", exception.getMessage());
    }

    @Test
    void testChoosePartShipExceptionInvalidChoiceNegative() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);
        state.setDicesThrowsTrue();
        state.setChosenShipPartTrue(0);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> state.choosePartShip(player1, -1));
        assertEquals("Index of the choice invalid", exception.getMessage());
    }

    @Test
    void testChoosePartShipExceptionInvalidChoiceTooHigh() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);

        Ship ship = new ShipOne();
        player1.setShip(ship);

        state.setDicesThrowsTrue();
        state.setChosenShipPartTrue(0);

        List<Point> part1 = Arrays.asList(new Point(1, 1), new Point(1, 2));
        List<Point> part2 = Arrays.asList(new Point(2, 1), new Point(2, 2));
        List<List<Point>> brokenParts = Arrays.asList(part1, part2);
        state.setShipPart(0, brokenParts);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> state.choosePartShip(player1, -1));
        assertEquals("Index of the choice invalid", exception.getMessage());
    }

    @Test
    void testChoosePartShipSuccessWithProgression() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);
        card.playCard(game);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        player1.setShip(ship1);
        player2.setShip(ship2);

        state.setDicesThrowsTrue();
        state.initReady();
        state.initDefended();

        state.setReady(0);
        state.setReady(1);
        state.setChosenShipPartTrue(0);
        state.setChosenShipPartFalse(1);

        List<Point> part1 = Arrays.asList(new Point(1, 1), new Point(1, 2));
        List<Point> part2 = Arrays.asList(new Point(2, 1), new Point(2, 2));
        List<List<Point>> brokenParts = Arrays.asList(part1, part2);
        state.setShipPart(0, brokenParts);

        state.choosePartShip(player1, 1);

        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void testChoosePartShipSinglePlayer() {
        List<MutablePair<Player, Integer>> singlePlayerRanking = new ArrayList<>();
        singlePlayerRanking.add(new MutablePair<>(player1, 4));
        game.setRanking(singlePlayerRanking);

        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);
        card.playCard(game);

        Ship ship1 = new ShipOne();
        player1.setShip(ship1);

        state.setDicesThrowsTrue();
        state.initReady();
        state.initDefended();

        state.setReady(0);
        state.setChosenShipPartTrue(0);

        List<Point> part1 = Arrays.asList(new Point(3, 3));
        List<Point> part2 = Arrays.asList(new Point(4, 4));
        List<List<Point>> brokenParts = Arrays.asList(part1, part2);
        state.setShipPart(0, brokenParts);

        state.choosePartShip(player1, 1);

        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void testChoosePartShipSuccessWithoutProgression() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);
        card.playCard(game);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        player1.setShip(ship1);
        player2.setShip(ship2);

        state.initDefended();
        state.initReady();
        state.initUsedComponent();

        state.setReady(0);
        state.setReady(1);
        state.setChosenShipPartTrue(0);
        state.setChosenShipPartTrue(1);

        List<Point> part1 = Arrays.asList(new Point(1, 1), new Point(1, 2));
        List<Point> part2 = Arrays.asList(new Point(2, 1), new Point(2, 2));
        List<List<Point>> brokenParts = Arrays.asList(part1, part2);
        state.setShipPart(0, brokenParts);

        state.choosePartShip(player1, 0);

        assertFalse(state.getChooseShipPart().get(0));
        assertTrue(state.getChooseShipPart().get(1));

        assertInstanceOf(DefendBigMeteor.class, game.getCurrState());
    }

    @Test
    void testChoosePartShipMultiplePlayersNeedToChoose() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);

        card.playCard(game);
        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        player1.setShip(ship1);
        player2.setShip(ship2);

        state.initDefended();
        state.initReady();
        state.initUsedComponent();

        state.setReady(0);
        state.setReady(1);
        state.setChosenShipPartTrue(0);
        state.setChosenShipPartTrue(1);

        List<Point> part1 = Arrays.asList(new Point(1, 1));
        List<Point> part2 = Arrays.asList(new Point(2, 2));
        List<List<Point>> brokenParts1 = Arrays.asList(part1);
        List<List<Point>> brokenParts2 = Arrays.asList(part2);
        state.setShipPart(0, brokenParts1);
        state.setShipPart(1, brokenParts2);

        state.choosePartShip(player1, 0);

        assertFalse(state.getChooseShipPart().get(0));
        assertTrue(state.getChooseShipPart().get(1));

        assertInstanceOf(DefendBigMeteor.class, game.getCurrState());

        state.choosePartShip(player2, 0);

        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }

    @Test
    void testChoosePartShipNotAllReady() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);
        card.playCard(game);
        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        player1.setShip(ship1);
        player2.setShip(ship2);

        state.initDefended();
        state.initReady();
        state.initUsedComponent();

        state.setReady(0);
        state.setChosenShipPartTrue(0);
        state.setChosenShipPartFalse(1);

        List<Point> part1 = Arrays.asList(new Point(1, 1));
        List<List<Point>> brokenParts = Arrays.asList(part1);
        state.setShipPart(0, brokenParts);

        state.choosePartShip(player1, 0);

        assertInstanceOf(DefendBigMeteor.class, game.getCurrState());
    }

    @Test
    void start_front() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(FRONT, BIG));
        Player player3 = new Player("Ale", RED, 1);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 0);
        List<MutablePair<Player, Integer>> newRanking = new ArrayList<>();
        newRanking.addAll(game.getRanking());
        newRanking.add(p3);

        game.setRanking(newRanking);

        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, FRONT, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));

        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleCannon(FUNCTION, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));
        Ship ship2 = new ShipOne();
        Ship ship3 = new ShipOne();
        ship3.putComponent(7, 7, new DoubleCannon(FUNCTION, UNIVERSAL, UNIVERSAL, UNIVERSAL, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);
        player3.setShip(ship3);
        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
    }

    @Test
    void start_right() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(RIGHT, BIG));
        Player player3 = new Player("Ale", RED, 1);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 0);
        List<MutablePair<Player, Integer>> newRanking = new ArrayList<>();
        newRanking.addAll(game.getRanking());
        newRanking.add(p3);

        game.setRanking(newRanking);

        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, RIGHT, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));

        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleCannon(UNIVERSAL, UNIVERSAL, FUNCTION, UNIVERSAL, -1));
        Ship ship2 = new ShipOne();
        Ship ship3 = new ShipOne();
        ship3.putComponent(7, 7, new DoubleCannon(UNIVERSAL, UNIVERSAL, FUNCTION, UNIVERSAL, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);
        player3.setShip(ship3);
        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
    }

    @Test
    void start_right2() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(RIGHT, BIG));
        Player player3 = new Player("Ale", RED, 1);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 0);
        List<MutablePair<Player, Integer>> newRanking = new ArrayList<>();
        newRanking.addAll(game.getRanking());
        newRanking.add(p3);

        game.setLevel(2);
        game.setRanking(newRanking);

        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, RIGHT, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));

        Ship ship1 = new ShipOne();
        ship1.putComponent(8, 7, new SingleCannon(UNIVERSAL, UNIVERSAL, FUNCTION, UNIVERSAL, -1));
        Ship ship2 = new ShipOne();
        Ship ship3 = new ShipOne();
        ship3.putComponent(8, 7, new DoubleCannon(UNIVERSAL, UNIVERSAL, FUNCTION, UNIVERSAL, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);
        player3.setShip(ship3);
        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
    }
    @Test
    void start_right3() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(RIGHT, BIG));
        Player player3 = new Player("Ale", RED, 1);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 0);
        List<MutablePair<Player, Integer>> newRanking = new ArrayList<>();
        newRanking.addAll(game.getRanking());
        newRanking.add(p3);

        game.setLevel(2);
        game.setRanking(newRanking);

        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, RIGHT, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));

        Ship ship1 = new ShipOne();
        ship1.putComponent(6, 7, new SingleCannon(UNIVERSAL, UNIVERSAL, FUNCTION, UNIVERSAL, -1));
        Ship ship2 = new ShipOne();
        Ship ship3 = new ShipOne();
        ship3.putComponent(6, 7, new DoubleCannon(UNIVERSAL, UNIVERSAL, FUNCTION, UNIVERSAL, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);
        player3.setShip(ship3);
        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
    }

    @Test
    void start_back() {
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(BACK, BIG));
        Player player3 = new Player("Ale", RED, 1);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 0);
        List<MutablePair<Player, Integer>> newRanking = new ArrayList<>();
        newRanking.addAll(game.getRanking());
        newRanking.add(p3);

        game.setRanking(newRanking);

        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, BACK, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));

        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleCannon(UNIVERSAL, UNIVERSAL, UNIVERSAL, FUNCTION, -1));
        Ship ship2 = new ShipOne();
        Ship ship3 = new ShipOne();
        ship3.putComponent(7, 7, new DoubleCannon(UNIVERSAL, UNIVERSAL, UNIVERSAL, FUNCTION, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);
        player3.setShip(ship3);
        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
    }

    @Test
    void start_left(){
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(LEFT, BIG));
        Player player3 = new Player("Ale", RED, 1);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 0);
        List<MutablePair<Player, Integer>> newRanking = new ArrayList<>();
        newRanking.addAll(game.getRanking());
        newRanking.add(p3);

        game.setRanking(newRanking);

        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, LEFT, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));

        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleCannon(UNIVERSAL, FUNCTION, UNIVERSAL, UNIVERSAL, -1));
        Ship ship2 = new ShipOne();
        Ship ship3 = new ShipOne();
        ship3.putComponent(7, 7, new DoubleCannon(UNIVERSAL, FUNCTION, UNIVERSAL, UNIVERSAL, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);
        player3.setShip(ship3);
        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
    }
    @Test
    void start_left2(){
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(LEFT, BIG));
        Player player3 = new Player("Ale", RED, 1);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 0);
        List<MutablePair<Player, Integer>> newRanking = new ArrayList<>();
        newRanking.addAll(game.getRanking());
        newRanking.add(p3);

        game.setLevel(2);
        game.setRanking(newRanking);

        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, LEFT, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));

        Ship ship1 = new ShipOne();
        ship1.putComponent(6, 7, new SingleCannon(UNIVERSAL, FUNCTION, UNIVERSAL, UNIVERSAL, -1));
        Ship ship2 = new ShipOne();
        Ship ship3 = new ShipOne();
        ship3.putComponent(6, 7, new DoubleCannon(UNIVERSAL, FUNCTION, UNIVERSAL, UNIVERSAL, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);
        player3.setShip(ship3);
        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
    }

    @Test
    void start_left3(){
        Deque<Meteor> meteors = new LinkedList<>();
        meteors.add(new Meteor(LEFT, BIG));
        Player player3 = new Player("Ale", RED, 1);
        MutablePair<Player, Integer> p3 = new MutablePair<>(player3, 0);
        List<MutablePair<Player, Integer>> newRanking = new ArrayList<>();
        newRanking.addAll(game.getRanking());
        newRanking.add(p3);

        game.setLevel(2);
        game.setRanking(newRanking);

        card = new MeteorSwarm(meteors, -1, 1);
        state = new DefendBigMeteor(game, LEFT, card);

        state.initDefended();
        state.setDiceResultTesting(new Point(3, 4));

        Ship ship1 = new ShipOne();
        ship1.putComponent(8, 7, new SingleCannon(UNIVERSAL, FUNCTION, UNIVERSAL, UNIVERSAL, -1));
        Ship ship2 = new ShipOne();
        Ship ship3 = new ShipOne();
        ship3.putComponent(8, 7, new DoubleCannon(UNIVERSAL, FUNCTION, UNIVERSAL, UNIVERSAL, -1));
        player1.setShip(ship1);
        player2.setShip(ship2);
        player3.setShip(ship3);
        state.start();

        assertEquals(1, state.getDefended().getFirst());
        assertEquals(0, state.getDefended().get(1));
        assertEquals(2, state.getDefended().get(2));
    }
}
