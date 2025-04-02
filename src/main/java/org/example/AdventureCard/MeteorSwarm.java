//package org.example.AdventureCard;
//import java.util.Deque;
//import java.util.List;
//import java.util.ArrayList;
//
//import org.example.AdventureCard.ExternalAttack.*;
//import org.example.DataStructures.*;
//import org.example.EnumerationType.*;
//import org.example.Ship.*;
//import org.example.*;
//import org.example.States.MeteorSwarmState.*;
//import org.example.States.*;
//
//public class MeteorSwarm extends AdventureCard{
//    private Game game;
//    private List<Meteor> meteors;
//    private Deque<GameState> phases;
//
//
//    public MeteorSwarm(List<Meteor> meteors){
//        this.meteors = new ArrayList<>();
//        this.meteors.addAll(meteors);
//    }
//
//    @Override
//    public void playCard(Game game) {
//        this.game = game;
//        for(int i = 0; i < meteors.size(); i++){
//            if(meteors.get(i).getDimension() == Dimension.SMALL)
//                phases.add(new DefendSmallMeteor(game, meteors.get(i).getDirection()));
//            else
//                phases.add(new DefendBigMeteor(game, meteors.get(i).getDirection()));
//        }
//    }
//
//    @Override
//    public void nextState() {
//        if(phases.peek() != null)
//            game.setNewGameState(phases.pop());
//        else endCard();
//    }
//
//    @Override
//    public void endCard() {
//
//    }
//
//    // Getters:
//    public List<Meteor> getMeteorList(){return meteors;}
//
//}
