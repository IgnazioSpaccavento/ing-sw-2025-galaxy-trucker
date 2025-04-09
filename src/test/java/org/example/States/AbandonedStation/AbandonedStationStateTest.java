package org.example.States.AbandonedStation;

import org.example.*;
import org.example.AdventureCard.*;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;


public class AbandonedStationStateTest {
    private int landingPlayer;
    private Game game;
    private AbandonedStation card;

    @BeforeEach
    void setup(){
        game = new Game(1);
        List<Color> cargos = new ArrayList<>();
        cargos.add(Color.red);
        cargos.add(Color.yellow);

        card = new AbandonedStation(2, 1, cargos, 32, 1);
    }




}
