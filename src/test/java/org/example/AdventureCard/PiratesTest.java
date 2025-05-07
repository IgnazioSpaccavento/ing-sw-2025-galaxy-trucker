package org.example.AdventureCard;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.example.EnumerationType.Dimension.*;
import static org.example.EnumerationType.Direction.FRONT;
import static org.junit.jupiter.api.Assertions.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class PiratesTest {
    private Pirates pirates;
    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game();
        pirates = new Pirates(5, 10, Arrays.asList(new CannonFire(FRONT, BIG), new CannonFire(FRONT, SMALL)), 3, 1, 2);
    }

    @Test
    void testShowCard() {
        assertEquals("Pirates!", pirates.showCard());
    }

    @Test
    void testShowInfo() {
        assertEquals("You need at least " + 5 + " of cannon strength!\n" +
                "If you don't have this strength take these... " + pirates.getFire() + "\n" +
                "If you win, you can take " + 10 + " galaxy credits" +
                "but you will lose: " + 3 + " days of flight!", pirates.showInfo());
    }

    @Test
    void testPlayCardInitializesPhasesCorrectly() {
        pirates.playCard(game);
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName(), "Il primo stato dovrebbe essere DeclareCannonPowerState");
    }

    @Test
    void testNextStatePhasesNotEmpty() {
        pirates.playCard(game);
        pirates.nextState();
        assertEquals("ChooseToAttackState", game.getCurrState().getClass().getSimpleName(), "Lo stato successivo dovrebbe essere ChooseToAttackState");
    }

    @Test
    void testNextStateWhenPhasesEmptyAndCannonFireStateIs1() {
        pirates.playCard(game);
        pirates.nextState();
        pirates.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Quando cannonFireState è 1, il gioco dovrebbe passare a DrawCardState");
    }

    @Test
    void testNextStateWhenDefeatedPlayersNotEmpty() {
        pirates.playCard(game);
        pirates.addDefeatPlayer(new Player("Giacomo", Color.YELLOW, 1));
        pirates.addDefeatPlayer(new Player("Paolo", Color.RED, 1));
        pirates.nextState(); // Passa alla fase ChooseToAttackState
        pirates.nextState(); // Passa alla fase Big/Small Cannon Fire
        assertEquals("BigCannonFireState", game.getCurrState().getClass().getSimpleName(), "Lo stato successivo dovrebbe essere BigCannonFireState o SmallCannonFireState");
    }

    @Test
    void testNextPlayerAdvancesCorrectly() {
        pirates.playCard(game);
        pirates.nextPlayer();
        assertEquals("DeclareCannonPowerState", game.getCurrState().getClass().getSimpleName(), "Lo stato dovrebbe cambiare quando nextPlayer è chiamato");
    }

    @Test
    void testNextPlayerEnd() {
        Player player1 = new Player("Giovanni", Color.RED, 1);
        Player player2 = new Player("Allegra", Color.GREEN, 1);
        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        pirates.playCard(game);
        pirates.nextPlayer();
        pirates.nextPlayer();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

    @Test
    void testNextPlayerCannon() {
        pirates.playCard(game);
        pirates.nextState();
        pirates.addDefeatPlayer(new Player("Giacomo", Color.YELLOW, 1));
        pirates.addDefeatPlayer(new Player("Paolo", Color.RED, 1));
        pirates.nextState();
        assertEquals("BigCannonFireState", game.getCurrState().getClass().getSimpleName(), "Il primo stato di cannonFire dovrebbe essere BigCannonFireState o SmallCannonFireState");
        pirates.nextPlayerCannon();
        assertEquals("BigCannonFireState", game.getCurrState().getClass().getSimpleName(), "Il primo stato di cannonFire dovrebbe essere BigCannonFireState o SmallCannonFireState");
        pirates.nextPlayerCannon();
        assertEquals("SmallCannonFireState", game.getCurrState().getClass().getSimpleName(), "Il primo stato di cannonFire dovrebbe essere BigCannonFireState o SmallCannonFireState");
        pirates.nextPlayerCannon();
        assertEquals("SmallCannonFireState", game.getCurrState().getClass().getSimpleName(), "Il primo stato di cannonFire dovrebbe essere BigCannonFireState o SmallCannonFireState");
        pirates.nextPlayerCannon();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Dopo che tutti i giocatori hanno fatto il loro turno, il gioco dovrebbe passare a DrawCardState");
    }

    @Test
    void testCheckPlayerCannonReturnsTrueForCorrectPlayer() {
        pirates.playCard(game);
        pirates.nextState();
        Player player1 = new Player("Giovanni", Color.RED, 1);
        pirates.addDefeatPlayer(player1);
        pirates.nextState();
        assertTrue(pirates.checkPlayerCannon(player1), "checkPlayerCannon dovrebbe restituire true per il giocatore corrente");
    }

    @Test
    void testCheckPlayerCannonReturnsFalseForIncorrectPlayer() {
        pirates.playCard(game);
        pirates.nextState();
        Player player1 = new Player("Player1", Color.RED, 0);
        Player player2 = new Player("Player2", Color.YELLOW, 0);
        pirates.addDefeatPlayer(player1);
        pirates.nextState();
        assertFalse(pirates.checkPlayerCannon(player2), "checkPlayerCannon dovrebbe restituire false per giocatori non correnti");
    }

    @Test
    void testCheckPlayerCannonReturnsFalseForOutOfList() {
        Player player1 = new Player("Player1", Color.RED, 0);
        pirates.nextPlayerCannon();
        assertFalse(pirates.checkPlayerCannon(player1), "checkPlayerCannon dovrebbe restituire false per giocatori non correnti");
    }

    @Test
    void testSetDices() {
        pirates.setDices(2);
        assertEquals(2, pirates.getDices());
    }
}
