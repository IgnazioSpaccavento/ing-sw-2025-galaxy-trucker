package org.example.AdventureCard;

import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.example.States.DrawCardState;
import org.example.States.MeteorSwarm.DefendBigMeteor;
import org.example.States.MeteorSwarm.DefendSmallMeteor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.*;
import java.util.List;

import static org.example.EnumerationType.Dimension.*;
import static org.example.EnumerationType.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

class MeteorSwarmTest {
    private Game game;
    private MeteorSwarm card;

    @BeforeEach
    void setUp() {
        game = new Game();
        game.setLevel(1);

        Player player1 = new Player("Giovanni", Color.RED, 1);
        Player player2 = new Player("Allegra", Color.GREEN, 1);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);

        Deque<Meteor> meteorQueue = new ArrayDeque<>();
        meteorQueue.add(new Meteor(BACK, BIG));
        meteorQueue.add(new Meteor(FRONT, SMALL));
        card = new MeteorSwarm(meteorQueue, 1, 2);
    }

    @Test
    void testGetMeteorList() {
        assertEquals(2, card.getMeteorList().size());
        assertEquals(BIG, card.getMeteorList().peekFirst().getDimension());
        assertEquals(BACK, card.getMeteorList().peekFirst().getDirection());
    }

    @Test
    void testPlayCardWithBigMeteor() {
        Deque<Meteor> bigMeteorQueue = new ArrayDeque<>();
        bigMeteorQueue.add(new Meteor(FRONT, BIG));
        MeteorSwarm bigMeteorCard = new MeteorSwarm(bigMeteorQueue, 2, 1);

        bigMeteorCard.playCard(game);
        assertEquals("DefendBigMeteor", game.getCurrState().getClass().getSimpleName());
        assertEquals(game, bigMeteorCard.game);
    }

    @Test
    void testPlayCardWithSmallMeteor() {
        Deque<Meteor> smallMeteorQueue = new ArrayDeque<>();
        smallMeteorQueue.add(new Meteor(LEFT, SMALL));
        MeteorSwarm smallMeteorCard = new MeteorSwarm(smallMeteorQueue, 3, 1);

        smallMeteorCard.playCard(game);
        assertEquals("DefendSmallMeteor", game.getCurrState().getClass().getSimpleName());
        assertEquals(game, smallMeteorCard.game);
    }

    @Test
    void testNextStateWithBigMeteor() {
        card.playCard(game);
        assertEquals("DefendBigMeteor", game.getCurrState().getClass().getSimpleName());
        assertEquals(1, card.getMeteorList().size());
    }

    @Test
    void testNextStateWithSmallMeteor() {
        card.playCard(game);
        card.nextState();
        assertEquals("DefendSmallMeteor", game.getCurrState().getClass().getSimpleName());
        assertEquals(0, card.getMeteorList().size());
    }

    @Test
    void testNextStateWithEmptyQueue() {
        card.playCard(game);
        card.nextState();
        card.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
        assertTrue(card.getMeteorList().isEmpty());
    }

    @Test
    void testNextStateMultipleCalls() {
        card.playCard(game);
        card.nextState();
        card.nextState();
        card.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testCreateSpecificData() {
        Map<String, Object> data = card.createSpecificData();

        assertNotNull(data);
        assertTrue(data.containsKey("meteors"));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> meteorData = (List<Map<String, Object>>) data.get("meteors");
        assertEquals(2, meteorData.size());

        Map<String, Object> firstMeteor = meteorData.getFirst();
        assertEquals("BIG", firstMeteor.get("dimension"));
        assertEquals("BACK", firstMeteor.get("direction"));

        Map<String, Object> secondMeteor = meteorData.get(1);
        assertEquals("SMALL", secondMeteor.get("dimension"));
        assertEquals("FRONT", secondMeteor.get("direction"));
    }

    @Test
    void testCreateSpecificDataWithEmptyMeteors() {
        Deque<Meteor> emptyQueue = new ArrayDeque<>();
        MeteorSwarm emptyCard = new MeteorSwarm(emptyQueue, 5, 1);

        Map<String, Object> data = emptyCard.createSpecificData();

        assertNotNull(data);
        assertTrue(data.containsKey("meteors"));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> meteorData = (List<Map<String, Object>>) data.get("meteors");
        assertEquals(0, meteorData.size());
    }

    @Test
    void testConstructor() {
        Deque<Meteor> testQueue = new ArrayDeque<>();
        testQueue.add(new Meteor(RIGHT, BIG));
        testQueue.add(new Meteor(LEFT, SMALL));
        testQueue.add(new Meteor(FRONT, BIG));

        MeteorSwarm testCard = new MeteorSwarm(testQueue, 42, 5);

        assertEquals(42, testCard.getId());
        assertEquals(5, testCard.getLevel());
        assertEquals(3, testCard.getMeteorList().size());
    }

    @Test
    void testMeteorQueueModification() {
        int originalSize = card.getMeteorList().size();

        card.playCard(game);
        assertEquals(originalSize - 1, card.getMeteorList().size());

        card.nextState();
        assertEquals(originalSize - 2, card.getMeteorList().size());
    }

    @Test
    void testGameReferenceSetOnPlayCard() {
        assertNull(card.game);
        card.playCard(game);
        assertEquals(game, card.game);
    }

    @Test
    void testMixedMeteorTypes() {
        Deque<Meteor> mixedQueue = new ArrayDeque<>();
        mixedQueue.add(new Meteor(FRONT, SMALL));
        mixedQueue.add(new Meteor(BACK, BIG));
        mixedQueue.add(new Meteor(LEFT, SMALL));
        mixedQueue.add(new Meteor(RIGHT, BIG));

        MeteorSwarm mixedCard = new MeteorSwarm(mixedQueue, 10, 3);
        mixedCard.playCard(game);

        assertEquals("DefendSmallMeteor", game.getCurrState().getClass().getSimpleName());
        assertEquals(3, mixedCard.getMeteorList().size());

        mixedCard.nextState();
        assertEquals("DefendBigMeteor", game.getCurrState().getClass().getSimpleName());
        assertEquals(2, mixedCard.getMeteorList().size());

        mixedCard.nextState();
        assertEquals("DefendSmallMeteor", game.getCurrState().getClass().getSimpleName());
        assertEquals(1, mixedCard.getMeteorList().size());

        mixedCard.nextState();
        assertEquals("DefendBigMeteor", game.getCurrState().getClass().getSimpleName());
        assertEquals(0, mixedCard.getMeteorList().size());

        mixedCard.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testAllDirections() {
        Deque<Meteor> allDirectionsQueue = new ArrayDeque<>();
        allDirectionsQueue.add(new Meteor(FRONT, SMALL));
        allDirectionsQueue.add(new Meteor(RIGHT, SMALL));
        allDirectionsQueue.add(new Meteor(BACK, SMALL));
        allDirectionsQueue.add(new Meteor(LEFT, SMALL));

        MeteorSwarm allDirectionsCard = new MeteorSwarm(allDirectionsQueue, 15, 2);

        Map<String, Object> data = allDirectionsCard.createSpecificData();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> meteorData = (List<Map<String, Object>>) data.get("meteors");

        assertEquals("FRONT", meteorData.get(0).get("direction"));
        assertEquals("RIGHT", meteorData.get(1).get("direction"));
        assertEquals("BACK", meteorData.get(2).get("direction"));
        assertEquals("LEFT", meteorData.get(3).get("direction"));
    }

    @Test
    void testSingleMeteorCard() {
        Deque<Meteor> singleMeteorQueue = new ArrayDeque<>();
        singleMeteorQueue.add(new Meteor(FRONT, BIG));

        MeteorSwarm singleMeteorCard = new MeteorSwarm(singleMeteorQueue, 20, 1);
        singleMeteorCard.playCard(game);

        assertEquals("DefendBigMeteor", game.getCurrState().getClass().getSimpleName());
        assertEquals(0, singleMeteorCard.getMeteorList().size());

        singleMeteorCard.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testPlayCardDirectlyCallsNextState() {
        Deque<Meteor> testQueue = new ArrayDeque<>();
        testQueue.add(new Meteor(FRONT, BIG));
        MeteorSwarm testCard = new MeteorSwarm(testQueue, 25, 1);

        assertNull(testCard.game);
        assertEquals(1, testCard.getMeteorList().size());

        testCard.playCard(game);

        assertEquals(game, testCard.game);
        assertEquals(0, testCard.getMeteorList().size());
        assertEquals("DefendBigMeteor", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testNextStateDirectCallWithoutPlayCard() {
        Deque<Meteor> testQueue = new ArrayDeque<>();
        testQueue.add(new Meteor(LEFT, SMALL));
        MeteorSwarm testCard = new MeteorSwarm(testQueue, 30, 2);

        testCard.game = game;

        assertEquals(1, testCard.getMeteorList().size());
        testCard.nextState();
        assertEquals(0, testCard.getMeteorList().size());
        assertEquals("DefendSmallMeteor", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testNextStateWithEmptyQueueDirectCall() {
        Deque<Meteor> emptyQueue = new ArrayDeque<>();
        MeteorSwarm emptyCard = new MeteorSwarm(emptyQueue, 35, 1);

        emptyCard.game = game;
        assertTrue(emptyCard.getMeteorList().isEmpty());

        emptyCard.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testCreateSpecificDataAfterPlayCard() {
        Deque<Meteor> testQueue = new ArrayDeque<>();
        testQueue.add(new Meteor(FRONT, BIG));
        testQueue.add(new Meteor(BACK, SMALL));
        testQueue.add(new Meteor(LEFT, BIG));

        MeteorSwarm testCard = new MeteorSwarm(testQueue, 40, 3);

        Map<String, Object> dataBefore = testCard.createSpecificData();
        List<Map<String, Object>> meteorDataBefore = (List<Map<String, Object>>) dataBefore.get("meteors");
        assertEquals(3, meteorDataBefore.size());

        testCard.playCard(game);
        Map<String, Object> dataAfter = testCard.createSpecificData();
        List<Map<String, Object>> meteorDataAfter = (List<Map<String, Object>>) dataAfter.get("meteors");
        assertEquals(2, meteorDataAfter.size());

        assertEquals("SMALL", meteorDataAfter.get(0).get("dimension"));
        assertEquals("BACK", meteorDataAfter.get(0).get("direction"));
        assertEquals("BIG", meteorDataAfter.get(1).get("dimension"));
        assertEquals("LEFT", meteorDataAfter.get(1).get("direction"));
    }

    @Test
    void testGetMeteorListReturnsActualDeque() {
        Deque<Meteor> originalQueue = new ArrayDeque<>();
        originalQueue.add(new Meteor(RIGHT, BIG));

        MeteorSwarm testCard = new MeteorSwarm(originalQueue, 45, 1);

        Deque<Meteor> returnedQueue = testCard.getMeteorList();
        assertSame(originalQueue, returnedQueue);

        returnedQueue.add(new Meteor(LEFT, SMALL));
        assertEquals(2, testCard.getMeteorList().size());
    }

    @Test
    void testConstructorWithNullQueue() {
        assertThrows(NullPointerException.class, () -> {
            MeteorSwarm testCard = new MeteorSwarm(null, 50, 1);
            testCard.getMeteorList().isEmpty();
        });
    }

    @Test
    void testCreateSpecificDataPreservesOrder() {
        Deque<Meteor> orderedQueue = new ArrayDeque<>();
        orderedQueue.add(new Meteor(FRONT, BIG));
        orderedQueue.add(new Meteor(RIGHT, SMALL));
        orderedQueue.add(new Meteor(BACK, BIG));
        orderedQueue.add(new Meteor(LEFT, SMALL));

        MeteorSwarm testCard = new MeteorSwarm(orderedQueue, 55, 2);
        Map<String, Object> data = testCard.createSpecificData();

        List<Map<String, Object>> meteorData = (List<Map<String, Object>>) data.get("meteors");

        assertEquals(4, meteorData.size());
        assertEquals("BIG", meteorData.get(0).get("dimension"));
        assertEquals("FRONT", meteorData.get(0).get("direction"));
        assertEquals("SMALL", meteorData.get(1).get("dimension"));
        assertEquals("RIGHT", meteorData.get(1).get("direction"));
        assertEquals("BIG", meteorData.get(2).get("dimension"));
        assertEquals("BACK", meteorData.get(2).get("direction"));
        assertEquals("SMALL", meteorData.get(3).get("dimension"));
        assertEquals("LEFT", meteorData.get(3).get("direction"));
    }

    @Test
    void testMultipleNextStateCallsOnEmptyQueue() {
        Deque<Meteor> singleMeteorQueue = new ArrayDeque<>();
        singleMeteorQueue.add(new Meteor(FRONT, SMALL));

        MeteorSwarm testCard = new MeteorSwarm(singleMeteorQueue, 60, 1);
        testCard.playCard(game);

        assertTrue(testCard.getMeteorList().isEmpty());
        assertEquals("DefendSmallMeteor", game.getCurrState().getClass().getSimpleName());

        testCard.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());

        testCard.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }
}