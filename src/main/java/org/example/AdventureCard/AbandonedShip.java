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
import org.example.States.AbandonedShip.RemoveAstronautState;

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
        System.out.println("entrato in abbanoned ship!!!!");
        System.out.println(game.getRanking());
        this.game = game;
        phases.addFirst(new DrawCardState(game));
        phases.addFirst(new LandShip(game, this));
        nextState();
    }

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

    public void onLandShipFinished(boolean someoneHasChoosen, int playerWhoChoose) {
        if (someoneHasChoosen) {
            RemoveAstronautState removeAstronaut = new RemoveAstronautState(game, this);
            removeAstronaut.setPlayerWhoChoose(playerWhoChoose);
            phases.addFirst(removeAstronaut);
            setPhases(phases);
            playCard(game);
        } else {
            nextState();
        }
    }
}
