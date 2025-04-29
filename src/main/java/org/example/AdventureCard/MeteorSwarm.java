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
import org.example.States.MeteorSwarm.*;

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
            Meteor currMet = meteors.pop();
            if (currMet.getDimension().equals(SMALL)){
                DefendSmallMeteor state = new DefendSmallMeteor(this.game, currMet.getDirection(), this);
                game.setNewGameState(state);
                state.start();
            }
            else if(currMet.getDimension() == BIG){
                DefendBigMeteor state = new DefendBigMeteor(this.game, currMet.getDirection(), this);
                game.setNewGameState(state);
                state.start();
            }
        }
        else
            game.setNewGameState(new DrawCardState(this.game));
    }


    @Override
    public String showCard(){
        return "Meteor Swarm!\n";
    }

    @Override
    public String showInfo(){
        String s = "";
        for(Meteor m : meteors){
            if(m.getDimension() == BIG){
               s = s.concat("Big Meteor ");
            }
            else s = s.concat("Small Meteor ");

            switch (m.getDirection().getDirection()){
                case 0: s = s.concat("from the FRONT!\n");
                case 1: s = s.concat("from the RIGHT!\n");
                case 2: s = s.concat("from the BACK!\n");
                case 3: s = s.concat("from the LEFT!\n");
            }
        }

        return s; 
    }

    // Getters:
    public Deque<Meteor> getMeteorList(){return meteors;}

}