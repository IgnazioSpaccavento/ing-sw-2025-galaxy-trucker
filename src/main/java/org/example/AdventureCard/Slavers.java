package org.example.AdventureCard;

import org.example.Components.Cabine;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.*;
import org.example.States.SmugglersState.ChooseToAttackState;
import org.example.States.SmugglersState.DeclareCannonPowerState;


import java.util.Deque;

public class Slavers extends AdventureCard {
    private int numLostAstronauts;
    private int lostDays;
    private int credit;
    private int cannonStrength;
    Deque<GameState> phases;
    Game game;

    public Slavers(int numLostAstronauts, int lostDays, int credit, int cannonStrength){
        this.numLostAstronauts = numLostAstronauts;
        this.lostDays = lostDays;
        this.credit = credit;
        this.cannonStrength = cannonStrength;
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        phases.add(new DeclareCannonPowerState(game, this, cannonStrength));
        phases.add(new DefeatSlaversState(game, this, numLostAstronauts));
        phases.add(new ChooseToAttackState(game, this));
        //phases.add(new VictorySlaversState(game, this));
        nextState();
    }


    public void removeAstronaut(Player player, Cabine cabine) {cabine.removeAstronaut(1);}

    public void giveCredit(Player player) {player.setCredit(player.getCredit() + credit);}

    @Override
    public void nextState() {

    }
    @Override
    public void endCard() {

    }
    @Override
    public void stepBack(Player player) {

    }
}