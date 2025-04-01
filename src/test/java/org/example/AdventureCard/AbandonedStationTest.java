package org.example.AdventureCard;
import org.example.*;
import org.example.States.AbandonedStationState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AbandonedStationTest {
    private AbandonedStation abandonedStation;
    private Game game;
    private GameController controller;
    private Player player;

    @BeforeEach
    void setUp(){
        List<Color> cargos = new ArrayList<>();
        cargos.add(Color.RED);
        cargos.add(Color.GREEN);
        cargos.add(Color.BLUE);
        this.abandonedStation = new AbandonedStation(3, 1, cargos);
        this.game = new Game();
        this.controller = new GameController(this.game);
        this.player = new Player("TestPlayer", Color.RED, 1, game.getCurrState());
    }

    @Test
    void testPlayCard(){
        abandonedStation.playCard(this.game, this.controller);
        assertTrue(this.game.getCurrState() instanceof AbandonedStationState);
    }


}
