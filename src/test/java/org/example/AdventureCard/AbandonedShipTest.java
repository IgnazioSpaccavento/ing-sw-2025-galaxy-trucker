package org.example.AdventureCard;

import org.example.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AbandonedShipTest {
    private Game game;
    private AbandonedShip card;

    @BeforeEach
    void setUp() {
        game = new Game();
        card = new AbandonedShip(2, 1, 2, 1, 1);
        card.playCard(game);
    }

    @Test
    void testPhases(){
        card.playCard(game);
        assertEquals("LandShip", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
        card.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

}