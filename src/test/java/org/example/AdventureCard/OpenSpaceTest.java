package org.example.AdventureCard;

import org.example.*;
import org.example.AdventureCard.*;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Ship.*;
import org.example.States.DrawCardState;
import org.example.States.OpenSpace.ActivateEngineState;
import org.junit.jupiter.api.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OpenSpaceTest {
    private Game game;
    private OpenSpace card;

    @BeforeEach
    void setup(){
        game = new Game();
        game.setLevel(1);
        card = new OpenSpace(1, 1);
    }
    @Test
    void testPlayCard(){
        card.playCard(game);

        assertEquals("ActivateEngineState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
        card.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
    }

}
