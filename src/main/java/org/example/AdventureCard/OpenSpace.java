package org.example.AdventureCard;

import org.example.*;
import org.example.States.*;
import org.example.States.OpenSpace.ActivateEngineState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class OpenSpace extends AdventureCard {
    Game game;
    Deque<GameState> phases;

    public OpenSpace(){
        this.phases = new ArrayDeque<>();
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        this.phases.add(new ActivateEngineState(game, this));
        nextState();
    }

    @Override
    public void nextState() {
        if(phases.peek() != null)
            game.setNewGameState(phases.pop());
        else game.setNewGameState(new DrawCardState(game));
    }

    @Override
    public void endCard() {
    }

    @Override
    public void nextPlayer() {

    }
}
