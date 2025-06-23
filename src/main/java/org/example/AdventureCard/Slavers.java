package org.example.AdventureCard;

import org.example.Game;
import org.example.GameState;
import org.example.States.DrawCardState;
import org.example.States.Slavers.DefeatSlaversState;
import org.example.States.Slavers.ChooseToAttackState;
import org.example.States.Slavers.DeclareCannonPowerState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class Slavers extends AdventureCard {
    private final int numLostAstronauts;
    private final int lostDays;
    private final int credit;
    private final int cannonStrength;
    private Deque<GameState> phases;
    private int currentPlayer;
    private int defeat;

    public Slavers(int numLostAstronauts, int lostDays, int credit, int cannonStrength, int id, int level){
        super(id, level);
        this.numLostAstronauts = numLostAstronauts;
        this.lostDays = lostDays;
        this.credit = credit;
        this.cannonStrength = cannonStrength;
        this.phases = new ArrayDeque<>();
        this.currentPlayer = 0;
        this.defeat = 0;
    }

    @Override
    public void playCard(Game game) {
        System.out.println("entrato in slavers!!!!");
        System.out.println(game.getRanking());
        this.game = game;
        phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
        phases.add(new DefeatSlaversState(game, this, currentPlayer, numLostAstronauts));
        phases.add(new ChooseToAttackState(game, this, currentPlayer, lostDays, credit));
        this.game.setNewGameState(this.phases.pop());
    }
    public void nextState() {
        if (defeat == 1) {  //se slavers sconfitti
            this.phases.pop();
            this.game.setNewGameState(this.phases.pop());
        }
        if (defeat == 0) { //se slavers non sconfitti
            this.game.setNewGameState(this.phases.pop());
        }
    }

    public void nextPlayer() {
        currentPlayer++;
        if (currentPlayer != game.getRanking().size()) {
            phases = new ArrayDeque<>();
            phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
            phases.add(new DefeatSlaversState(game, this, currentPlayer, numLostAstronauts));
            phases.add(new ChooseToAttackState(game, this, currentPlayer, lostDays, credit));
            this.game.setNewGameState(this.phases.pop());
        } else {
            endCard();
        }
    }

    public void setDefeat(int defeat) {this.defeat = defeat;}

    public void endCard() {this.game.setNewGameState(new DrawCardState(game));}

    public int getCurrentPlayer() {return this.currentPlayer;}

    public int getCannonStrength() {
        return this.cannonStrength;
    }

    public int getNumLostAstronauts() {
        return this.numLostAstronauts;
    }

    public int getLostDays() {
        return this.lostDays;
    }

    public int getCredit() {
        return this.credit;
    }

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("numLostAstronauts", this.numLostAstronauts);
        specificData.put("lostDays", this.lostDays);
        specificData.put("credit", this.credit);
        specificData.put("cannonStrength", this.cannonStrength);
        return specificData;
    }
}