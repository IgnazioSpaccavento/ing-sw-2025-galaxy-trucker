package org.example.States.Planets;

import java.util.HashMap;

import org.example.AdventureCard.Planets;
import org.example.Game;
import org.example.GameState;
import org.example.Player;

public abstract class PlanetsState extends GameState {
    protected HashMap<Player, Integer> choices;
    protected Planets card;

    public PlanetsState(Game game, Planets card) {
        super(game);
        this.card = card;
    }
}
