package org.example.AdventureCard;

import org.example.Game;
import org.example.GameState;
import org.example.States.*;
import org.example.States.Smugglers.ChooseToAttackState;
import org.example.States.Smugglers.DeclareCannonPowerState;
import org.example.States.Smugglers.DefeatSmugglersState;
import org.example.States.Smugglers.VictorySmugglersState;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Smugglers extends AdventureCard {
    private final int lostCargo;
    private final int lostDays;
    private final List<Color> cargo;
    private final int cannonStrength;
    private Deque<GameState> phases;
    private int currentPlayer;
    private int defeat;
    private int finishChoose;


    public Smugglers(int lostCargo, int lostDays, List<Color> cargo, int cannonStrength, int id, int level){
        super(id, level);
        this.lostCargo = lostCargo;
        this.lostDays = lostDays;
        this.cargo = cargo;
        this.cannonStrength = cannonStrength;
        this.currentPlayer = 0;
        this.defeat = 0;
        this.finishChoose = 0;
        this.phases = new ArrayDeque<>();
    }

    @Override
    public void playCard(Game game) {
        System.out.println("entrato in smugglers!!!!");
        System.out.println(game.getRanking());
        this.game = game;
        phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
        phases.add(new DefeatSmugglersState(game, this, currentPlayer, lostCargo));
        phases.add(new ChooseToAttackState(game, this, currentPlayer));
        phases.add(new VictorySmugglersState(game, this, currentPlayer, cargo, lostDays));
        this.game.setNewGameState(this.phases.pop());
    }
    public int getCurrentPlayer(){return this.currentPlayer;}
    public void setDefeat(int defeat) {this.defeat = defeat;}
    public void setFinishChoose(int pass) {this.finishChoose = pass;}

    public void nextState() {
        if (defeat == 1) {  //se smugglers sconfitti
            if (finishChoose == 0) {  //se siamo in declareCannonPower
                this.phases.pop();
                this.game.setNewGameState(this.phases.pop());
            }
            if (finishChoose == 1) { //se siamo in chooseAttack e ha scelto di prendere le ricompense
                this.game.setNewGameState(this.phases.pop());
            }
        }
        if (defeat == 0) { //se smugglers non sconfitti
            this.game.setNewGameState(this.phases.pop());
        }
    }

    public void endCard() {this.game.setNewGameState(new DrawCardState(game));}

    public void nextPlayer() {
        currentPlayer++;
        if (currentPlayer != game.getRanking().size()) {
            phases = new ArrayDeque<>();
            phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
            phases.add(new DefeatSmugglersState(game, this, currentPlayer, lostCargo));
            phases.add(new ChooseToAttackState(game, this, currentPlayer));
            phases.add(new VictorySmugglersState(game, this, currentPlayer, cargo, lostDays));
            this.game.setNewGameState(this.phases.pop());
        } else {
            endCard();
        }
    }

    public int getCannonStrength() {
        return this.cannonStrength;
    }

    public List<Color> getCargo() {
        return this.cargo;
    }

    public int getLostCargo() {
        return lostCargo;
    }

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("cannonStrength", this.cannonStrength);
        specificData.put("lostCargo", this.lostCargo);
        specificData.put("lostDays", this.lostDays);
        specificData.put("cargo", new ArrayList<>(this.cargo));
        return specificData;
    }
}