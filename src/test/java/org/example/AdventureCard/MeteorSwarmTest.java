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
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import static org.example.EnumerationType.Dimension.*;
import static org.example.EnumerationType.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

class MeteorSwarmTest {

    private Deque<Meteor> meteorQueue;
    private MeteorSwarm card;
    private Game game;
    Player player1;
    Player player2;
    List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    void setUp() {
        game = new Game();
        meteorQueue = new ArrayDeque<>();
        meteorQueue.add(new Meteor(BACK, BIG));
        meteorQueue.add(new Meteor(FRONT, SMALL));
        card = new MeteorSwarm(new ArrayDeque<>(meteorQueue), 1, 2);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
    }

    @Test
    void testShowCard() {
        assertEquals("Meteor Swarm!", card.showCard());
    }

    @Test
    void testShowInfo() {
        String info = card.showInfo();
        assertTrue(info.contains("Big Meteor"));
        assertTrue(info.contains("Small Meteor"));
        assertTrue(info.contains("from the"));
    }

    @Test
    void testGetMeteorList() {
        assertEquals(2, card.getMeteorList().size());
    }

}
