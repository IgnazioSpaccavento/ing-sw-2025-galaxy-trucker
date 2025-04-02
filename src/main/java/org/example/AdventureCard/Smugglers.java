package org.example.AdventureCard;

import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.*;
import org.example.States.SmugglersState.ChooseToAttackState;
import org.example.States.SmugglersState.DeclareCannonPowerState;
import org.example.States.SmugglersState.DefeatSmugglersState;
import org.example.States.SmugglersState.VictorySmugglersState;

import java.awt.*;
import java.util.*;
import java.util.List;

public class Smugglers extends AdventureCard {
    private final int lostCargo;
    private final int lostDays;
    private final List<Color> cargo;
    private final int cannonStrength;
    Deque<GameState> phases;
    Game game;
    int currentPlayer;
    int outcome = 0;




    public Smugglers(int lostCargo, int lostDays, List<Color> cargo, int cannonStrength){
        this.lostCargo = lostCargo;
        this.lostDays = lostDays;
        this.cargo = cargo;
        this.cannonStrength = cannonStrength;
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        phases.add(new DeclareCannonPowerState(game, this, cannonStrength));
        phases.add(new DefeatSmugglersState(game, this, lostCargo));
        phases.add(new ChooseToAttackState(game, this));
        phases.add(new VictorySmugglersState(game, this, cargo));
        nextState();
    }

    public void setOutcome(int outcome) {this.outcome = outcome;}

    public void nextState() {
        if (phases.isEmpty()){
            currentPlayer++;
            if (outcome == 1 || currentPlayer == game.getRanking().size()) {
                endCard();
            } else {
                phases.add(new DeclareCannonPowerState(game, this, cannonStrength));
                phases.add(new DefeatSmugglersState(game, this, lostCargo));
                phases.add(new ChooseToAttackState(game, this));
                phases.add(new VictorySmugglersState(game, this, cargo));
            }
        }
        if (outcome == 1) {
            this.phases.pop();
            this.game.setNewGameState(this.phases.pop());
        }else if (outcome == 0){
            this.game.setNewGameState(this.phases.pop());
        } else { //se giocatore pareggia
            phases = new ArrayDeque<>();
            currentPlayer++;
            phases.add(new DeclareCannonPowerState(game, this, cannonStrength));
            phases.add(new DefeatSmugglersState(game, this, lostCargo));
            phases.add(new ChooseToAttackState(game, this));
            phases.add(new VictorySmugglersState(game, this, cargo));
        }
    }

    @Override
    public void endCard() {this.game.setNewGameState(new DrawCardState(game));}


    public void stepBack(Player player) {
        /*int newPosition = ranking.get(index).getValue() - lostDays;
        for(int i = index + 1; i < ranking.size(); i++){
            if(ranking.get(i).getValue() >= newPosition){
                newPosition--;
            }
            else{
                break;
            }
        }
        ranking.get(index).setValue(newPosition);
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    */
    }
}