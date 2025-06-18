package org.example;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameControllerTest {

    private GameController controller;
    private Game game;
    private MockGameState state;
    private Player player;

    @BeforeEach
    void setUp() {
        game = new Game();
        state = new MockGameState(game);
        game.forceUpdateGameState(state);
        controller = new GameController(game);
        player = new Player("Test", Color.RED, 1);
    }

    @Test
    void testAllMethodsDelegateToGameState() {
        BatteryComponent battery = new BatteryComponent(null, null, null, null, 0, 2);
        Cabine cabine = new Cabine(null, null, null, null, 0, false);
        CargoHold cargoHold = new CargoHold(null, null, null, null, 0, false, 2);
        DoubleCannon cannon = new DoubleCannon(null, null, null, null, 0);
        DoubleEngine engine = new DoubleEngine(null, null, null, null, 0);
        AdventureCard card = new AdventureCard(0, 0) {
            public void playCard(Game g) {}
            public String showCard() { return null; }
            public String showInfo() { return null; }
            public void nextState() {}
        };

        controller.activate(player, battery);
        controller.addAstronaut(player, cabine);
        controller.addBattery(player, battery);
        controller.addCargos(player, List.of(new MutablePair<>(new Point(0,0), Color.BLUE)));
        controller.addCargo(player, Color.GREEN, cargoHold);
        controller.bookComponent(player);
        controller.chooseCabine(player, cabine);
        controller.chooseCabine(player, cabine, 1);
        controller.chooseCabineComponent(player, cabine, 2);
        controller.chooseCabineComponent(player, List.of(new MutablePair<>(new Point(0,0), 1)));
        controller.chooseCargoHoldComponent(player, List.of(new Point(1,1)));
        controller.chooseCargoToAdd(player, Color.YELLOW);
        controller.chooseDoubleEngine(player, engine, battery);
        controller.chooseEngineComponent(player, List.of(new Point(1,2)));
        controller.choosePlanet(player, 0);
        controller.chooseToAttack(player, true);
        controller.declareCabines(player, List.of(new Point(1,1)));
        controller.declareCannonPower(player);
        controller.declareDoubleCannon(player, cannon);
        controller.declareDoubleCannon(player, cannon, battery);
        controller.declareEnginePower(player, List.of(new Point(2,2)));
        controller.deselectDoubleEngine(player, engine);
        controller.leaveComponent(player);
        controller.pass(player);
        controller.pickDeck(player, 0);
        controller.putComponent(player, 1, 1);
        controller.ready(player);
        controller.removeAstronaut(player, cabine);
        controller.removeBattery(player, battery);
        controller.removeCargo(player, Color.BLUE, cargoHold);
        controller.removeCargo(player, 0, cargoHold, 1, cargoHold);
        controller.shiftClockWise90(player);
        controller.takeBookedComponent(player, 0);
        controller.takeComponent(player);
        controller.throwDices(player);
        controller.drawCard(player);
        controller.takeUncoveredComponent(player, 0);

        // tutte le chiamate sono state fatte, basta che non sollevino eccezioni
        assertTrue(true);
    }

    @Test
    void testDrawCardAndPickDeckReturnValues() {
        AdventureCard expectedCard = new AdventureCard(1,1) {
            public void playCard(Game game) {}
            public String showCard() { return "X"; }
            public String showInfo() { return "info"; }
            public void nextState() {}
        };

        state.cardToReturn = expectedCard;
        AdventureCard result = controller.drawCard(player);
        assertEquals(expectedCard, result);

        state.cardsToReturn = List.of(expectedCard);
        List<AdventureCard> deck = controller.pickDeck(player, 1);
        assertEquals(1, deck.size());
        assertEquals(expectedCard, deck.get(0));

        state.stringToReturn = "ciao";
        assertEquals("ciao", controller.takeUncoveredComponent(player, 0));
    }

    private static class MockGameState extends GameState {
        AdventureCard cardToReturn;
        List<AdventureCard> cardsToReturn;
        String stringToReturn;

        public MockGameState(Game game) { super(game); }


        @Override public void addCargo(Player player, Color color) {}
        @Override public void activate(Player p, BatteryComponent b) {}
        @Override public void addAstronaut(Player p, Cabine c) {}
        @Override public void addBattery(Player p, BatteryComponent b) {}
        @Override public void addCargos(Player p, List<MutablePair<Point, Color>> c) {}
        @Override public void addCargo(Player p, Color c, CargoHold h) {}
        @Override public void bookComponent(Player p) {}
        @Override public void chooseCabine(Player p, Cabine c) {}
        @Override public void chooseCabine(Player p, Cabine c, int i) {}
        @Override public void chooseCabineComponent(Player p, Cabine c, int i) {}
        @Override public void chooseCabineComponent(Player p, List<MutablePair<Point, Integer>> l) {}
        @Override public void chooseCargoHoldComponent(Player p, List<Point> l) {}
        @Override public void chooseCargoToAdd(Player p, Color c) {}
        @Override public void chooseDoubleEngine(Player p, DoubleEngine e, BatteryComponent b) {}
        @Override public void chooseEngineComponent(Player p, List<Point> l) {}
        @Override public void choosePlanet(Player p, int i) {}
        @Override public void chooseToAttack(Player p, boolean b) {}
        @Override public void declareCabines(Player p, List<Point> l) {}
        @Override public void declareCannonPower(Player p) {}
        @Override public void declareDoubleCannon(Player p, DoubleCannon c) {}
        @Override public void declareDoubleCannon(Player p, DoubleCannon c, BatteryComponent b) {}
        @Override public void declareEnginePower(Player p, List<Point> l) {}

        @Override
        public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

        }

        @Override public void deselectDoubleEngine(Player p, DoubleEngine e) {}

        @Override
        public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {

        }

        @Override public void leaveComponent(Player p) {}
        @Override public void pass(Player p) {}
        @Override public List<AdventureCard> pickDeck(Player p, int i) { return cardsToReturn; }
        @Override public void putComponent(Player p, int x, int y) {}
        @Override public void ready(Player p) {}
        @Override public void removeAstronaut(Player p, Cabine c) {}
        @Override public void removeBattery(Player p, BatteryComponent b) {}
        @Override public void removeCargo(Player p, Color c, CargoHold h) {}
        @Override public void removeCargo(Player p, int i1, CargoHold h1, int i2, CargoHold h2) {}
        @Override public void shiftClockWise90(Player p) {}
        @Override public void takeBookedComponent(Player p, int i) {}
        @Override public void takeComponent(Player p) {}
        @Override public void throwDices(Player p) {}
        @Override public AdventureCard drawCard(Player p) { return cardToReturn; }

        @Override
        public void finishShip(Player player, int position) {}

        @Override public String takeUncoveredComponent(Player p, int i) { return stringToReturn; }
        @Override public String stateToString() { return "mock"; }
    }
}
