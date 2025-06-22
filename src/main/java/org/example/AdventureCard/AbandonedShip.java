package org.example.AdventureCard;

import java.util.Deque;
import java.util.LinkedList;
import java.util.Map;
import java.util.HashMap;

import org.example.Components.Cabine;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.AbandonedShip.LandShip;
import org.example.States.DrawCardState;

public class AbandonedShip extends AdventureCard {
    private Deque<GameState> phases;
    private final int numNeededAstronaut;
    private final int reward;
    private final int lostDays;
    
    public AbandonedShip(int numNeededAstronaut, int reward, int lostDays, int id, int level){
        super(id, level);
        this.numNeededAstronaut = numNeededAstronaut;
        this.lostDays = lostDays;
        this.reward = reward;
        this.phases = new LinkedList<>();
        this.game = null;
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        phases.addFirst(new DrawCardState(game));
        phases.addFirst(new LandShip(game, this));
        nextState();
    }
//
//    @Override
//    public String showCard(){
//        return "Abandoned Ship!";
//    }
//
//    @Override
//    public String showInfo(){
//        return "You lose: " + numNeededAstronaut + " astronauts!"+ "\n" + "You lose: " + lostDays + " days of flight!" + "\n" + "You win " + reward + " galaxy credits!";
//    }

    public int getNumNeededAstronaut() {
        return numNeededAstronaut;
    }

    public int getReward() {
        return reward;
    }

    public int getLostDays() {
        return lostDays;
    }

    public Deque<GameState> getPhases() {
        return phases;
    }

    public void setPhases(Deque<GameState> phases) {
        this.phases = phases;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("numNeededAstronaut", this.numNeededAstronaut);
        specificData.put("reward", this.reward);
        specificData.put("lostDays", this.lostDays);
        return specificData;
    }

    public void nextState(){
        if(this.phases.peek() != null)
            this.game.setNewGameState(this.phases.pop());
        else
            game.setNewGameState(new DrawCardState(this.game));
    }
    public void giveCredit(Player player){
        player.setCredit(player.getCredit() + reward);
    }
}
