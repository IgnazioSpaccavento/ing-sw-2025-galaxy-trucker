package org.example.AdventureCard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.example.Game;
import org.example.GameState;
import org.example.Ship.Ship;


public class Epidemic extends AdventureCard {

    private Game game;
    private Deque<GameState> phases;
    
    public Epidemic(int id, int level) {
        super(id, level);
        this.phases = new ArrayDeque<>();
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        List<Ship> ships = new ArrayList<>();
        for(int i = 0; i < this.game.getRanking().size(); i++)
            infect(this.game.getRanking().get(i).getKey().getShip());
    }


    public void infect(Ship ship){

    }

    @Override
    public void nextState() {

    }

    @Override
    public void endCard() {

    }

    @Override
    public void nextPlayer() {

    }

}