package org.example.States;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.Cabine;
import org.example.Components.SingleCannon;
import org.example.Components.SingleEngine;
import org.example.Components.StructuralModules;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.example.AdventureCard.CombatZone.Cause.ASTRONAUT;
import static org.example.AdventureCard.CombatZone.Effect.DAY;
import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

class DrawCardStateTest {
    private Game game;
    private Player player, nonLeader;
    private DrawCardState state;
    List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    void setUp() {
        game = new Game();
        game.setLevel(1);
        player = new Player("leader", Color.RED, 1);
        nonLeader = new Player("nonLeader", Color.YELLOW, 1);
        Cabine cab1 = new Cabine(SINGLE, SMOOTH, SMOOTH, SMOOTH, 1, false);
        Cabine cab2 = new Cabine(SMOOTH, SMOOTH, SMOOTH, SINGLE, 2, false);
        player.getShip().putComponent(4, 8, cab1);
        nonLeader.getShip().putComponent(1, 1, cab2);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player, 0));
        ranking.add(new MutablePair<>(nonLeader, 1));
        game.setRanking(ranking);
        state = new DrawCardState(game);
        game.setNewGameState(state);
    }

    @Test
    void testStateToString() {
        assertEquals("Draw Card", state.stateToString());
    }

//    @Test
//    void testGetAvailableCommands() {
//        assertEquals("""
//                  quit                   - Exit the game
//                  state                  - Shows the current game status
//                  chat                   - Send a message to the chat
//                  print ship             - Display a visualization of your ship
//                  print ship legend      - Show components legend
//                  draw card       - Take a card from the deck
//                """,state.getAvailableCommands());
//    }

    @Test
    void testDrawsCardLeader() {
        assertNotNull(state.drawCard(player));
    }

    @Test
    void testDrawsCardThrows() {
        game.setDeck(new Stack<>());
        assertNull(state.drawCard(player));
    }

    @Test
    void testDrawCardWrongPlayer() {
        assertThrows(IllegalStateException.class, () -> state.drawCard(nonLeader));
    }

    @Test
    void testOnePlayerDrawsCard() {
        state.pass(nonLeader);
        assertEquals(1, game.getRanking().size());
        Stack<AdventureCard> deck = new Stack<>();
        List<CannonFire> fire = new ArrayList<>();
        fire.add(new CannonFire(Direction.FRONT, Dimension.BIG));

        deck.add(new CombatZone(1, 1,
                ASTRONAUT, DAY, 1,
                CombatZone.Cause.ENGINE, CombatZone.Effect.CARGO, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.CANNONFIRE, fire));
        game.setDeck(deck);
        state.drawCard(player);
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> state.addCargos(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.addBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player, null, 0));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player, null, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseCabineComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoHoldComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.chooseCargoToAdd(player, Color.YELLOW));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.chooseEngineComponent(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.choosePlanet(player, 1));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player, true));
        assertThrows(IllegalStateException.class, () -> state.declareCabines(player, java.util.List.of()));
        assertThrows(IllegalStateException.class, () -> state.declareCannonPower(player));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player, null));
        assertThrows(IllegalStateException.class, () -> state.declareEnginePower(player, List.of()));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleCannon(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player, null));
        assertThrows(IllegalStateException.class, () -> state.deselectDoubleEngine(player, null, null));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player, 0));
        assertThrows(IllegalStateException.class, () -> state.printBookedComponent(player));
        assertThrows(IllegalStateException.class, () -> state.printTookComponent(player));
        assertThrows(IllegalStateException.class, () -> state.printUncoveredComponent(player));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.ready(player));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player, 0, null, 1, null));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player));
    }
}
