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

}