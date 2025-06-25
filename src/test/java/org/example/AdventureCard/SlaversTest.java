package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class SlaversTest {
    private Slavers slavers;
    private Game game;
    private Player player1;
    private Player player2;

    @BeforeEach
    void setUp() throws IOException, ParseException {
        game = new Game();
        game.setLevel(1);
        game.setNumPlayers(2);

        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);

        game.setNewPlayer(player1);
        game.setNewPlayer(player2);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);

        slavers = new Slavers(3, 2, 10, 5, 1, 2);
    }

    @Test
    void testConstructor() {
        assertEquals(3, slavers.getNumLostAstronauts());
        assertEquals(2, slavers.getLostDays());
        assertEquals(10, slavers.getCredit());
        assertEquals(5, slavers.getCannonStrength());
        assertEquals(1, slavers.getId());
        assertEquals(2, slavers.getLevel());
        assertEquals(0, slavers.getCurrentPlayer());
    }

    @Test
    void testPlayCardInitializesPhasesCorrectly() {
        slavers.playCard(game);
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName());
        assertEquals(game, slavers.game);
    }

    @Test
    void testNextStateWhenDefeated() {
        slavers.playCard(game);
        slavers.setDefeat(1);
        slavers.nextState();
        assertEquals("ChooseToAttackState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testNextStateWhenNotDefeated() {
        slavers.playCard(game);
        slavers.setDefeat(0);
        slavers.nextState();
        assertEquals("DefeatSlaversState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testNextPlayerAdvancesCorrectly() {
        slavers.playCard(game);
        int initialPlayer = slavers.getCurrentPlayer();
        slavers.nextPlayer();
        assertEquals(initialPlayer + 1, slavers.getCurrentPlayer());
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testNextPlayerEndGame() {
        slavers.playCard(game);
        slavers.nextPlayer();
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName());
        slavers.nextPlayer();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testSetDefeat() {
        slavers.setDefeat(1);
        slavers.playCard(game);
        slavers.nextState();
        assertEquals("ChooseToAttackState", game.getCurrState().getClass().getSimpleName());

        }

    @Test
    void testEndCard() {
        slavers.playCard(game);
        slavers.endCard();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testGetters() {
        assertEquals(3, slavers.getNumLostAstronauts());
        assertEquals(2, slavers.getLostDays());
        assertEquals(10, slavers.getCredit());
        assertEquals(5, slavers.getCannonStrength());
        assertEquals(0, slavers.getCurrentPlayer());
    }

    @Test
    void testCreateSpecificData() {
        Map<String, Object> data = slavers.createSpecificData();

        assertNotNull(data);
        assertEquals(3, data.get("numLostAstronauts"));
        assertEquals(2, data.get("lostDays"));
        assertEquals(10, data.get("credit"));
        assertEquals(5, data.get("cannonStrength"));
        assertEquals(4, data.size());
    }

    @Test
    void testNextStateLogicWithDifferentDefeatValues() {
        slavers.playCard(game);

        slavers.setDefeat(1);
        slavers.nextState();
        String stateAfterDefeat1 = game.getCurrState().getClass().getSimpleName();

        slavers.playCard(game);
        slavers.setDefeat(0);
        slavers.nextState();
        String stateAfterDefeat0 = game.getCurrState().getClass().getSimpleName();

        assertNotEquals(stateAfterDefeat1, stateAfterDefeat0);
    }

    @Test
    void testNextPlayerWithSinglePlayer() {
        Game singlePlayerGame = new Game();
        singlePlayerGame.setLevel(1);

        Player singlePlayer = new Player("Solo", Color.BLUE, 1);
        singlePlayerGame.setNewPlayer(singlePlayer);

        List<MutablePair<Player, Integer>> singleRanking = new ArrayList<>();
        singleRanking.add(new MutablePair<>(singlePlayer, 0));
        singlePlayerGame.setRanking(singleRanking);

        Slavers singlePlayerSlavers = new Slavers(1, 1, 5, 3, 2, 1);
        singlePlayerSlavers.playCard(singlePlayerGame);

        singlePlayerSlavers.nextPlayer();
        assertEquals("DrawCardState", singlePlayerGame.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testNextPlayerWithMultiplePlayers() throws IOException, ParseException {
        Game multiPlayerGame = new Game();
        multiPlayerGame.setLevel(1);
        multiPlayerGame.setNumPlayers(3);

        Player p1 = new Player("P1", Color.RED, 1);
        Player p2 = new Player("P2", Color.GREEN, 1);
        Player p3 = new Player("P3", Color.BLUE, 1);

        multiPlayerGame.setNewPlayer(p1);
        multiPlayerGame.setNewPlayer(p2);
        multiPlayerGame.setNewPlayer(p3);

        List<MutablePair<Player, Integer>> multiRanking = new ArrayList<>();
        multiRanking.add(new MutablePair<>(p1, 0));
        multiRanking.add(new MutablePair<>(p2, 1));
        multiRanking.add(new MutablePair<>(p3, 2));
        multiPlayerGame.setRanking(multiRanking);

        Slavers multiPlayerSlavers = new Slavers(2, 3, 15, 7, 3, 2);
        multiPlayerSlavers.playCard(multiPlayerGame);

        assertEquals(0, multiPlayerSlavers.getCurrentPlayer());
        multiPlayerSlavers.nextPlayer();
        assertEquals(1, multiPlayerSlavers.getCurrentPlayer());
        assertEquals("DeclareCannonPowerState", multiPlayerGame.getCurrState().getClass().getSimpleName());

        multiPlayerSlavers.nextPlayer();
        assertEquals(2, multiPlayerSlavers.getCurrentPlayer());
        assertEquals("DeclareCannonPowerState", multiPlayerGame.getCurrState().getClass().getSimpleName());

        multiPlayerSlavers.nextPlayer();
        assertEquals("DrawCardState", multiPlayerGame.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testPhaseQueueReinitialization() {
        slavers.playCard(game);
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName());

        slavers.nextPlayer();
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName());
        assertEquals(1, slavers.getCurrentPlayer());
    }

    @Test
    void testConstructorWithDifferentValues() {
        Slavers customSlavers = new Slavers(5, 4, 20, 10, 99, 3);

        assertEquals(5, customSlavers.getNumLostAstronauts());
        assertEquals(4, customSlavers.getLostDays());
        assertEquals(20, customSlavers.getCredit());
        assertEquals(10, customSlavers.getCannonStrength());
        assertEquals(99, customSlavers.getId());
        assertEquals(3, customSlavers.getLevel());
        assertEquals(0, customSlavers.getCurrentPlayer());
    }

    @Test
    void testNextStateAfterEndCard() {
        slavers.playCard(game);
        slavers.endCard();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());

        slavers.endCard();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testGameReferenceSetOnPlayCard() {
        assertNull(slavers.game);
        slavers.playCard(game);
        assertEquals(game, slavers.game);
    }

    @Test
    void testMultipleSetDefeatCalls() {
        slavers.setDefeat(1);
        slavers.setDefeat(0);
        slavers.setDefeat(1);

        slavers.playCard(game);
        slavers.nextState();
        assertEquals("ChooseToAttackState", game.getCurrState().getClass().getSimpleName());
    }
}