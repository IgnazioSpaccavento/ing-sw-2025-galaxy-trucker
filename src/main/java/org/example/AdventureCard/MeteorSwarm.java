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

import static org.example.EnumerationType.Dimension.*;
import static org.example.EnumerationType.Direction.*;

public class MeteorSwarm extends AdventureCard{
    private Deque<Meteor> meteors;

    public MeteorSwarm(Deque<Meteor> meteors, int id, int level){
        super(id, level);
        this.meteors = meteors;
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        nextState();
    }

    @Override
    public void nextState() {
        if(!meteors.isEmpty()){
            if (meteors.getFirst().getDimension() == SMALL)
                game.setNewGameState(new DefendSmallMeteor(game, meteors.getFirst().getDirection(), this));
            else if(meteors.getFirst().getDimension() == BIG)
                game.setNewGameState(new DefendBigMeteor(game, meteors.getFirst().getDirection(), this));

            meteors.pop();
        }
        else game.setNewGameState(new DrawCardState(game));
    }

    // Getters:
    public Deque<Meteor> getMeteorList(){return meteors;}

}