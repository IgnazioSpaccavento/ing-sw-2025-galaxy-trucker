package org.example.AdventureCard;
import java.util.List;
import java.util.ArrayList;

import org.example.AdventureCard.ExternalAttack.*;
import org.example.DataStructures.*;
import org.example.EnumerationType.*;
import org.example.Ship.Ship;
import org.example.*;

public class MeteorSwarm extends AdventureCard{
    private List<Meteor> meteor;

    public MeteorSwarm(List<Meteor> meteor){
        this.meteor = new ArrayList<>();
        this.meteor.addAll(meteor);
    }

    public void playCard(Game game, GameController controller) {
    }

    // Getters:
    public List<Meteor> getMeteorList(){return meteor;}

    @Override
    public void playCard(Game game) {

    }

    @Override
    public void nextState() {

    }

    @Override
    public void playerWhoChose(int playerWhoChose) {

    }

    @Override
    public void endCard() {

    }

    @Override
    public void stepBack(Player player) {

    }
}
