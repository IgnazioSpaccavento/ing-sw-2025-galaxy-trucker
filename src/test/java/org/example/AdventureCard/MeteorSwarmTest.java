package org.example.AdventureCard;

import org.example.*;

import static java.awt.Color.*;
import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Direction.*;
import static org.example.EnumerationType.Dimension.*;
import static org.junit.jupiter.api.Assertions.*;
import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.AdventureCard.*;
import org.example.Components.SingleEngine;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Dimension.*;
import org.example.EnumerationType.Direction.*;
import org.example.Ship.*;
import org.example.States.DrawCardState;
import org.example.States.MeteorSwarm.DefendBigMeteor;
import org.example.States.MeteorSwarm.DefendSmallMeteor;
import org.junit.jupiter.api.*;
import java.util.*;


public class MeteorSwarmTest {
    Game game;
    Player player1;
    List<MutablePair<Player, Integer>> ranking;
    MeteorSwarm card1;
    MeteorSwarm card2;
    Deque<Meteor> bigMeteors;
    Deque<Meteor> smallMeteors;

    @BeforeEach
    void setUp(){
        // Game:
        game = new Game(1);

        // Player1:
        player1 = new Player("Michele", red, 1);
        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 1);
        Ship ship1 = new ShipOne();
        ship1.putComponent(7, 7, new SingleEngine(FUNCTION, FUNCTION, FUNCTION, FUNCTION, -1));

        // Ranking:
        ranking = new ArrayList<>();
        ranking.add(p1);
        game.setRanking(ranking);

        // Meteor lists:
        bigMeteors = new ArrayDeque<>();
        smallMeteors = new ArrayDeque<>();
        bigMeteors.add(new Meteor(FRONT, BIG));
        bigMeteors.add(new Meteor(RIGHT, BIG));
        bigMeteors.add(new Meteor(BACK, BIG));
        bigMeteors.add(new Meteor(LEFT, BIG));
        smallMeteors.add(new Meteor(FRONT, SMALL));
        smallMeteors.add(new Meteor(RIGHT, SMALL));
        smallMeteors.add(new Meteor(BACK, SMALL));
        smallMeteors.add(new Meteor(LEFT, SMALL));

        // Card:
        card1 = new MeteorSwarm(bigMeteors, 0, 1);
        card2 = new MeteorSwarm(smallMeteors, 1, 1);
    }

    @Test
    void MeteorSwarmTest(){
        assertEquals(bigMeteors, card1.getMeteorList());
        assertEquals(smallMeteors, card2.getMeteorList());

        assertEquals(4, card1.getMeteorList().size());
        assertEquals(BIG, card1.getMeteorList().getFirst().getDimension());
        assertEquals(FRONT, card1.getMeteorList().getFirst().getDirection());
        card1.playCard(game);
        assertInstanceOf(DefendBigMeteor.class, game.getCurrState());
        assertEquals(3, card1.getMeteorList().size());
        assertEquals(BIG, card1.getMeteorList().getFirst().getDimension());
        assertEquals(RIGHT, card1.getMeteorList().getFirst().getDirection());

        card1.nextState();
        card1.nextState();
        card1.nextState();
        card1.nextState();
        assertEquals(0, card1.getMeteorList().size());
        assertInstanceOf(DrawCardState.class, game.getCurrState());

        card2.playCard(game);
        assertInstanceOf(DefendSmallMeteor.class, game.getCurrState());
        card2.nextState();
        assertInstanceOf(DefendSmallMeteor.class, game.getCurrState());
        card2.nextState();
        assertFalse(card2.getMeteorList().isEmpty());
        card2.nextState();
        card2.nextState();
        assertTrue(card2.getMeteorList().isEmpty());
        assertEquals(0, card1.getMeteorList().size());
        assertInstanceOf(DrawCardState.class, game.getCurrState());
    }
}