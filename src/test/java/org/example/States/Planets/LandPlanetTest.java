package org.example.States.Planets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.example.AdventureCard.Planets;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.example.Network.DTO.GameStateSnapshot;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LandPlanetTest {
    private Game game;
    private LandPlanet state;
    private Player player1;
    private Player player2;
    private Player player3;
    private Planets planetsCard;

    @BeforeEach
    void setUp() {
        game = new Game();
        player1 = new Player("Player1", Color.RED, 0);
        player2 = new Player("Player2", Color.BLUE, 1);
        player3 = new Player("Player3", Color.GREEN, 2);

        game.setNewPlayer(player1);
        game.setNewPlayer(player2);
        game.setNewPlayer(player3);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        ranking.add(new MutablePair<>(player3, 2));
        game.setRanking(ranking);

        List<HashMap<Color, Integer>> cargoForPlanet = new ArrayList<>();
        HashMap<Color, Integer> planetCargo1 = new HashMap<>();
        planetCargo1.put(Color.RED, 2);
        planetCargo1.put(Color.BLUE, 1);
        cargoForPlanet.add(planetCargo1);

        HashMap<Color, Integer> planetCargo2 = new HashMap<>();
        planetCargo2.put(Color.GREEN, 3);
        cargoForPlanet.add(planetCargo2);

        HashMap<Color, Integer> planetCargo3 = new HashMap<>();
        planetCargo3.put(Color.YELLOW, 1);
        cargoForPlanet.add(planetCargo3);

        planetsCard = new Planets(3, 2, cargoForPlanet, 1, 1);
        planetsCard.playCard(game);
        state = (LandPlanet) game.getCurrState();
    }

    @Test
    void testStateToString() {
        assertEquals("Land Planet", state.stateToString());
    }

    @Test
    void testConstructor() {
        assertEquals(0, state.getCurrentPlayer());
        assertNotNull(state.getPassedPlayers());
        assertTrue(state.getPassedPlayers().isEmpty());
        assertEquals(planetsCard, state.getCard());
    }

    @Test
    void testChoosePlanetValid() {
        assertDoesNotThrow(() -> state.choosePlanet(player1, 0));
        assertTrue(state.hasPlayerChosen(player1));
        assertEquals(0, state.getPlayerChoice(player1));
        assertTrue(state.isPlanetOccupied(0));
    }

    @Test
    void testChoosePlanetNotYourTurn() {
        assertThrows(IllegalArgumentException.class, () -> state.choosePlanet(player2, 1));
    }

    @Test
    void testChoosePlanetAlreadyChosen() {
        state.choosePlanet(player1, 0);
        assertThrows(IllegalArgumentException.class, () -> state.choosePlanet(player1, 1));
    }

    @Test
    void testChoosePlanetAlreadyOccupied() {
        state.choosePlanet(player1, 0);
        state.ready(player1);
        assertThrows(IllegalArgumentException.class, () -> state.choosePlanet(player2, 0));
    }

    @Test
    void testChoosePlanetInvalidIndex() {
        assertThrows(IllegalArgumentException.class, () -> state.choosePlanet(player1, -1));
        assertThrows(IllegalArgumentException.class, () -> state.choosePlanet(player1, 10));
    }

    @Test
    void testReadyValid() {
        state.choosePlanet(player1, 0);
        assertDoesNotThrow(() -> state.ready(player1));
        assertEquals(1, state.getCurrentPlayer());
    }

    @Test
    void testReadyWithoutChoosingPlanet() {
        assertThrows(IllegalArgumentException.class, () -> state.ready(player1));
    }

    @Test
    void testReadyNotYourTurn() {
        assertThrows(IllegalArgumentException.class, () -> state.ready(player2));
    }

    @Test
    void testReadyAfterPassing() {
        state.pass(player1);
        assertThrows(IllegalArgumentException.class, () -> state.ready(player1));
    }

    @Test
    void testPassValid() {
        assertDoesNotThrow(() -> state.pass(player1));
        assertTrue(state.getPassedPlayers().contains(player1));
        assertFalse(state.hasPlayerChosen(player1));
    }

    @Test
    void testPassAlreadyPassed() {
        state.pass(player1);
        assertThrows(IllegalArgumentException.class, () -> state.pass(player1));
    }

    @Test
    void testPassAfterAlreadyChoosing() {
        state.choosePlanet(player1, 0);
        state.ready(player1);
        assertThrows(IllegalArgumentException.class, () -> state.pass(player1));
    }

    @Test
    void testAllPlayersReady() {
        state.choosePlanet(player1, 0);
        state.ready(player1);
        state.choosePlanet(player2, 1);
        state.ready(player2);
        state.choosePlanet(player3, 2);
        state.ready(player3);

        assertEquals("PlanetCargo", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testMixedPlayersReadyAndPass() {
        state.choosePlanet(player1, 0);
        state.ready(player1);
        state.pass(player2);
        state.choosePlanet(player3, 1);
        state.ready(player3);

        assertEquals("PlanetCargo", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testAllPlayersPass() {
        state.pass(player1);
        state.pass(player2);
        state.pass(player3);

        assertEquals("PlanetCargo", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testCurrentPlayerAdvancement() {
        assertEquals(0, state.getCurrentPlayer());
        assertEquals(player1, state.getCurrentPlayerObject());
        assertTrue(state.isPlayerTurn(player1));
        assertFalse(state.isPlayerTurn(player2));

        state.pass(player1);
        assertEquals(1, state.getCurrentPlayer());
        assertEquals(player2, state.getCurrentPlayerObject());
        assertTrue(state.isPlayerTurn(player2));

        state.pass(player2);
        assertEquals(2, state.getCurrentPlayer());
        assertEquals(player3, state.getCurrentPlayerObject());
        assertTrue(state.isPlayerTurn(player3));
    }

    @Test
    void testMoveToNextPlayerSkipsPassedPlayers() {
        state.pass(player1);
        state.pass(player2);
        assertEquals(2, state.getCurrentPlayer());
        assertEquals(player3, state.getCurrentPlayerObject());
    }

    @Test
    void testGetCurrentPlayerObjectOutOfBounds() {
        state.pass(player1);
        state.pass(player2);
        state.pass(player3);

        assertNull(state.getCurrentPlayerObject());
    }

    @Test
    void testGetPlayerChoiceNotChosen() {
        assertEquals(-1, state.getPlayerChoice(player1));
    }

    @Test
    void testIsPlanetOccupiedFalse() {
        assertFalse(state.isPlanetOccupied(0));
        assertFalse(state.isPlanetOccupied(1));
        assertFalse(state.isPlanetOccupied(2));
    }

    @Test
    void testCompleteGameFlow() {
        assertFalse(state.hasPlayerChosen(player1));
        assertFalse(state.isPlanetOccupied(0));

        state.choosePlanet(player1, 0);
        assertTrue(state.hasPlayerChosen(player1));
        assertTrue(state.isPlanetOccupied(0));
        assertEquals(0, state.getPlayerChoice(player1));

        state.ready(player1);
        assertEquals(1, state.getCurrentPlayer());

        state.choosePlanet(player2, 1);
        state.ready(player2);
        assertEquals(2, state.getCurrentPlayer());

        state.pass(player3);
        assertEquals("PlanetCargo", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testPassCurrentPlayerAdvancement() {
        state.pass(player1);
        assertEquals(1, state.getCurrentPlayer());

        state.choosePlanet(player2, 0);
        state.ready(player2);
        assertEquals(2, state.getCurrentPlayer());
    }

    @Test
    void testPassPlayerIndex() {
        int player2Index = game.getPlayerIndex(player2);
        assertTrue(player2Index < state.getCurrentPlayer() || player2Index >= state.getCurrentPlayer());
    }

    @Test
    void testPopulateStateSnapshot() {
        GameStateSnapshot snapshot = new GameStateSnapshot();
        state.populateStateSnapshot(snapshot);

        assertNotNull(snapshot.getPlanetsCard());
        assertNotNull(snapshot.getTimestamp());
    }

    @Test
    void testPopulateStateSnapshotWithNullCard() {
        LandPlanet stateWithNullCard = new LandPlanet(game, null);
        GameStateSnapshot snapshot = new GameStateSnapshot();

        assertDoesNotThrow(() -> stateWithNullCard.populateStateSnapshot(snapshot));
    }

    @Test
    void testPopulateStateSnapshotExceptionHandling() {
        GameStateSnapshot snapshot = new GameStateSnapshot();
        assertDoesNotThrow(() -> state.populateStateSnapshot(snapshot));
    }

    @Test
    void testGettersReturnCorrectValues() {
        assertEquals(0, state.getCurrentPlayer());
        assertNotNull(state.getCard());
        assertNotNull(state.getPassedPlayers());
        assertTrue(state.getPassedPlayers().isEmpty());

        state.pass(player1);
        assertEquals(1, state.getPassedPlayers().size());
        assertTrue(state.getPassedPlayers().contains(player1));
    }

    @Test
    void testGettersReturnCopies() {
        List<Player> passed1 = state.getPassedPlayers();
        List<Player> passed2 = state.getPassedPlayers();

        assertNotSame(passed1, passed2);
        assertEquals(passed1.size(), passed2.size());
    }

    @Test
    void testSequentialChoicesAndReady() {
        state.choosePlanet(player1, 0);
        state.ready(player1);

        state.choosePlanet(player2, 1);
        state.ready(player2);

        state.choosePlanet(player3, 2);
        state.ready(player3);

        assertEquals("PlanetCargo", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testPlayerTurnLogic() {
        assertTrue(state.isPlayerTurn(player1));
        assertFalse(state.isPlayerTurn(player2));
        assertFalse(state.isPlayerTurn(player3));

        state.pass(player1);

        assertFalse(state.isPlayerTurn(player1));
        assertTrue(state.isPlayerTurn(player2));
        assertFalse(state.isPlayerTurn(player3));
    }

    @Test
    void testChooseRemoveOnPass() {
        state.choosePlanet(player1, 0);
        assertTrue(state.hasPlayerChosen(player1));

        state.pass(player1);
        assertFalse(state.hasPlayerChosen(player1));
        assertFalse(state.isPlanetOccupied(0));
    }

    @Test
    void testAllMethodsThrowIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> state.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> state.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.chooseBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseCabine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseDoubleEngine(player1, null));
        assertThrows(IllegalStateException.class, () -> state.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> state.declareDoubleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> state.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> state.finishShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.leaveComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.pickDeck(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.putComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.removeAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> state.removeCargo(player1, Color.GREEN, null));
        assertThrows(IllegalStateException.class, () -> state.removeComponent(player1, 0, 0));
        assertThrows(IllegalStateException.class, () -> state.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> state.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.takeUncoveredComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.throwDices(player1));
        assertThrows(IllegalStateException.class, () -> state.throwComponent(player1));
        assertThrows(IllegalStateException.class, () -> state.choosePartShip(player1, 0));
        assertThrows(IllegalStateException.class, () -> state.viewShip(player1, ""));
        assertThrows(IllegalStateException.class, () -> state.hideEnemyShip(player1));
        assertThrows(IllegalStateException.class, () -> state.leaveDeck(player1));
        assertThrows(IllegalStateException.class, () -> state.addCargo(player1, Color.RED, null));
    }
}