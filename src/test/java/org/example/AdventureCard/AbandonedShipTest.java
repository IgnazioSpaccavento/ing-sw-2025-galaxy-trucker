package org.example.AdventureCard;

import org.example.Game;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
class AbandonedShipTest {
    Game game;
    AbandonedShip card;

    @BeforeEach
    void setUp() {
        game = new Game();
        card = new AbandonedShip(2, 1, 2, 1, 1);
        card.playCard(game);
    }

    @Test
    void testShowCard() {
        assertEquals("Abandoned Ship!", card.showCard());
    }

    @Test
    void testShowInfo() {
        assertEquals("You lose: " + 2 + " astronauts!"+ "\n" + "You lose: " + 2 + " days of flight!" + "\n" + "You win " + 1 + " galaxy credits!", card.showInfo());
    }



}