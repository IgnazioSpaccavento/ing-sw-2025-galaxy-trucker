package org.example.AdventureCard;

import java.util.ArrayDeque;
import java.util.Deque;

import org.example.Game;
import org.example.GameState;
import org.example.States.DrawCardState;
import org.example.States.OpenSpace.ActivateEngineState;

public class OpenSpace extends AdventureCard {
    Deque<GameState> phases;
    
    public OpenSpace(int id, int level){
        super(id, level);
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
    public String showCard(){
        return "Open Space!"; 
    }

    @Override
    public String showInfo(){
        return "Let's move forward!";
    }
}
