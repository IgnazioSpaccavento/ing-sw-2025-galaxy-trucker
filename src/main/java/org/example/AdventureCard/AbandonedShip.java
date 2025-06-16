package org.example.AdventureCard;

import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

import org.example.Components.Cabine;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.AbandonedShip.LandShip;
import org.example.States.DrawCardState;

public class AbandonedShip extends AdventureCard {
    Deque<GameState> phases;
    List<Integer> enoughAstroPlayers;

    private final int numNeededAstronaut;
    private final int reward;
    private final int lostDays;
    
    public AbandonedShip(int numNeededAstronaut, int reward, int lostDays, int id, int level){
        super(id, level);
        this.numNeededAstronaut = numNeededAstronaut;
        this.lostDays = lostDays;
        this.reward = reward;
        this.enoughAstroPlayers = new ArrayList<>();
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

    @Override
    public String showCard(){
        return "Abandoned Ship!";
    }

    @Override
    public String showInfo(){
        return "You lose: " + numNeededAstronaut + " astronauts!"+ "\n" + "You lose: " + lostDays + " days of flight!" + "\n" + "You win " + reward + " galaxy credits!";
    }

    public int getNumNeededAstronaut() {
        return numNeededAstronaut;
    }
    public int getReward() {
        return reward;
    }
    public int getLostDays() {return lostDays;}
    public void nextState(){
        if(this.phases.peek() != null)
            this.game.setNewGameState(this.phases.pop());
        else game.setNewGameState(new DrawCardState(this.game));
    }
    public void giveCredit(Player player){
        player.setCredit(player.getCredit() + reward);
    }
    public void removeAstronaut(Player player, Cabine cabine){
        Ship ship = player.getShip();
        ship.setNumAstronaut(ship.getNumAstronaut() - 1);
    }
    public Deque<GameState> getPhases() {return phases;}
    public void setPhases(Deque<GameState> phases) {this.phases = phases;}
    public void setGame(Game game) {this.game = game;}
}
