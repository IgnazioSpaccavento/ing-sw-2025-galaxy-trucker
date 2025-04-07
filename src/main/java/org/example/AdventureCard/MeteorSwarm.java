package org.example.AdventureCard;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.EnumerationType.Dimension;
import org.example.Game;
import org.example.GameState;
import org.example.States.DrawCardState;
import org.example.States.MeteorSwarm.DefendBigMeteor;
import org.example.States.MeteorSwarm.DefendSmallMeteor;

public class MeteorSwarm extends AdventureCard{
    private Game game;
    private List<Meteor> meteors;
    private Deque<GameState> phases;
    
    public MeteorSwarm(List<Meteor> meteors, int id, int level){
        super(id, level);
        this.meteors = new ArrayList<>();
        this.meteors.addAll(meteors);
        this.phases = new ArrayDeque<>();
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        for(int i = 0; i < meteors.size(); i++){
            if(meteors.get(i).getDimension() == Dimension.SMALL)
                phases.add(new DefendSmallMeteor(game, meteors.get(i).getDirection(), this));
            else
                phases.add(new DefendBigMeteor(game, meteors.get(i).getDirection(), this));
        }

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

    // Getters:
    public List<Meteor> getMeteorList(){return meteors;}

}
