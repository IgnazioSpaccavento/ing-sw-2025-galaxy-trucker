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
        this.game = game;
        nextState();
    }

    @Override
    public void nextState() {
        if(!meteors.isEmpty()){
            Meteor currMet = meteors.pop();
            if (currMet.getDimension().equals(SMALL)){
                game.setNewGameState(new DefendSmallMeteor(game, currMet.getDirection(), this));
            }
            else if(currMet.getDimension().equals(BIG)){
                game.setNewGameState(new DefendBigMeteor(game, currMet.getDirection(), this));
            }
        }
        else game.setNewGameState(new DrawCardState(this.game));
    }

    // Getters:
    public Deque<Meteor> getMeteorList(){return meteors;}

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        List<Map<String, Object>> meteorData = new ArrayList<>();

        int bigMeteorCount = 0;
        int smallMeteorCount = 0;

        for (Meteor meteor : this.meteors) {
            Map<String, Object> meteorMap = new HashMap<>();
            meteorMap.put("dimension", meteor.getDimension().toString());
            meteorMap.put("direction", meteor.getDirection().toString());
            meteorData.add(meteorMap);

            // Conta le meteore per dimensione
            if (meteor.getDimension().equals(BIG)) {
                bigMeteorCount++;
            } else {
                smallMeteorCount++;
            }
        }

        specificData.put("meteors", meteorData);
        specificData.put("numBigMeteor", bigMeteorCount);
        specificData.put("numSmallMeteor", smallMeteorCount);

        return specificData;
    }
}
