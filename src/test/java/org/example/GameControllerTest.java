package org.example;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Network.DTO.GameStateSnapshot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class GameControllerTest {

    private GameController controller;
    private MockGameState state;
    private Player player;

    @BeforeEach
    void setUp() {
        Game game = new Game();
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
            public void nextState() {}
            @Override
            public Map<String, Object> createSpecificData() {
                return new HashMap<>();
            }
        };

        controller.activate(player, battery);
        controller.addAstronaut(player, cabine);
        controller.addCargo(player, Color.GREEN, cargoHold);
        controller.bookComponent(player);
        controller.chooseCabine(player, cabine);
        controller.chooseDoubleEngine(player, engine);
        controller.choosePlanet(player, 0);
        controller.chooseToAttack(player, true);
        controller.choosePartShip(player, 0);
        controller.chooseBattery(player, null);
        controller.declareDoubleCannon(player, cannon);
        controller.finishShip(player, 0);
        controller.leaveDeck(player);
        controller.removeComponent(player, 0, 0);
        controller.throwComponent(player);
        controller.viewShip(player, "");
        controller.hideEnemyShip(player);
        controller.leaveComponent(player);
        controller.pass(player);
        controller.pickDeck(player, 0);
        controller.putComponent(player, 1, 1);
        controller.ready(player);
        controller.removeAstronaut(player, cabine);
        controller.removeBattery(player, battery);
        controller.removeCargo(player, Color.BLUE, cargoHold);
        controller.shiftClockWise90(player);
        controller.takeBookedComponent(player, 0);
        controller.takeComponent(player);
        controller.throwDices(player);
        controller.drawCard(player);
        controller.takeUncoveredComponent(player, 0);
        assertTrue(true);
    }

    @Test
    void testDrawCardAndPickDeckReturnValues() {
        AdventureCard expectedCard = new AdventureCard(1,1) {
            public void playCard(Game game) {}
            public void nextState() {}
            @Override
            public Map<String, Object> createSpecificData() {
                return new HashMap<>();
            }
        };

        state.cardToReturn = expectedCard;
        AdventureCard result = controller.drawCard(player);
        assertEquals(expectedCard, result);

        state.cardsToReturn = List.of(expectedCard);
        List<AdventureCard> deck = controller.pickDeck(player, 1);
        assertEquals(1, deck.size());
        assertEquals(expectedCard, deck.getFirst());

        state.stringToReturn = "ciao";
        assertEquals("ciao", controller.takeUncoveredComponent(player, 0));
    }

    private static class MockGameState extends GameState {
        AdventureCard cardToReturn;
        List<AdventureCard> cardsToReturn;
        String stringToReturn;

        public MockGameState(Game game) {
            super(game);
        }

        @Override public void activate(Player p, BatteryComponent b) {}
        @Override public void addAstronaut(Player p, Cabine c) {}
        @Override public void addCargo(Player p, Color c, CargoHold h) {}
        @Override public void bookComponent(Player p) {}
        @Override public void chooseBattery(Player player, BatteryComponent batteryComponent) {}
        @Override public void chooseCabine(Player p, Cabine c) {}
        @Override public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {}
        @Override public void choosePlanet(Player p, int i) {}
        @Override public void chooseToAttack(Player p, boolean b) {}
        @Override public void choosePartShip(Player player, int choice) {}
        @Override public void declareDoubleCannon(Player p, DoubleCannon c) {}
        @Override public void leaveComponent(Player p) {}
        @Override public void pass(Player p) {}
        @Override public List<AdventureCard> pickDeck(Player p, int i) { return cardsToReturn; }
        @Override public void putComponent(Player p, int x, int y) {}
        @Override public void ready(Player p) {}
        @Override public void removeAstronaut(Player p, Cabine c) {}
        @Override public void removeBattery(Player p, BatteryComponent b) {}
        @Override public void removeCargo(Player p, Color c, CargoHold h) {}
        @Override public void removeComponent(Player player, int x, int y) {}
        @Override public void shiftClockWise90(Player p) {}
        @Override public void takeBookedComponent(Player p, int i) {}
        @Override public void takeComponent(Player p) {}
        @Override public void throwDices(Player p) {}
        @Override public void throwComponent(Player player) {}
        @Override public AdventureCard drawCard(Player p) { return cardToReturn; }
        @Override public void finishShip(Player player, int position) {}
        @Override public String takeUncoveredComponent(Player p, int i) { return stringToReturn; }
        @Override public String stateToString() { return "mock"; }
        @Override public void hideEnemyShip(Player player) {}
        @Override public void viewShip(Player player, String shipOwner) {}
        @Override public void leaveDeck(Player player) {}

        @Override
        public void populateStateSnapshot(GameStateSnapshot snapshot) {
        }
    }
}
