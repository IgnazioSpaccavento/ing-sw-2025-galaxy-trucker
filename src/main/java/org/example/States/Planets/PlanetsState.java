package org.example.States.Planets;

import org.example.Game;
import org.example.GameState;
import org.example.Player;

import java.util.*;

public abstract class PlanetsState extends GameState {
    protected HashMap<Player, Integer> choices;

    public PlanetsState(Game game) {
        super(game);
    }
}
