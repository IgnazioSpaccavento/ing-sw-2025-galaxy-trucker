package org.example.AdventureCard;

import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.Game;
import org.example.States.DrawCardState;
import org.example.States.MeteorSwarm.*;

import static org.example.EnumerationType.Dimension.*;

public class MeteorSwarm extends AdventureCard{
    private final Deque<Meteor> meteors;

    public MeteorSwarm(Deque<Meteor> meteors, int id, int level){
        super(id, level);
        this.meteors = meteors;
    }

    @Override
    public void playCard(Game game) {
        System.out.println("entrato in meteor swarm!!!!");
        System.out.println(game.getRanking());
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

    // Getters:
    public Deque<Meteor> getMeteorList(){return meteors;}

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        
        // Converte la lista di Meteor in una rappresentazione serializzabile
        List<Map<String, Object>> meteorData = new ArrayList<>();
        for (Meteor meteor : this.meteors) {
            Map<String, Object> meteorMap = new HashMap<>();
            meteorMap.put("dimension", meteor.getDimension().toString());
            meteorMap.put("direction", meteor.getDirection().toString());
            meteorData.add(meteorMap);
        }
        specificData.put("meteors", meteorData);
        
        return specificData;
    }
}