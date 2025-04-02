package org.example.AdventureCard;

import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.*;
import org.example.States.Slavers.DefeatSlaversState;
import org.example.States.Smugglers.ChooseToAttackState;
import org.example.States.Smugglers.DeclareCannonPowerState;
import org.example.States.Smugglers.DefeatSmugglersState;
import org.example.States.Smugglers.VictorySmugglersState;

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
    private int currentPlayer;
    private int defeat = 0;
    private int finishChoose = 0;


    public Smugglers(int lostCargo, int lostDays, List<Color> cargo, int cannonStrength){
        this.lostCargo = lostCargo;
        this.lostDays = lostDays;
        this.cargo = cargo;
        this.cannonStrength = cannonStrength;
        this.currentPlayer = 0;
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
        phases.add(new DefeatSmugglersState(game, this, currentPlayer, lostCargo));
        phases.add(new ChooseToAttackState(game, this, currentPlayer));
        phases.add(new VictorySmugglersState(game, this, currentPlayer, cargo));
        this.game.setNewGameState(this.phases.pop());
    }

    public void setDefeat(int defeat) {this.defeat = defeat;}
    public void setFinishChoose(int pass) {this.finishChoose = pass;}

    public void nextState() {
        if (defeat == 1) {  //se smugglers sconfitti
            if (finishChoose == 0) {  //se siamo in declareCannonPower
                this.phases.pop();
                this.game.setNewGameState(this.phases.pop());
            } else if (finishChoose == 1) { //se siamo in chooseAttack e ha scelto di prendere le ricompense
                this.game.setNewGameState(this.phases.pop());
            }
        } else if (defeat == 0) { //se smugglers non sconfitti
            this.game.setNewGameState(this.phases.pop());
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

    public void nextPlayer() {
        currentPlayer++;
        if (currentPlayer != game.getRanking().size()) {
            defeat = 0;
            phases = new ArrayDeque<>();
            phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
            phases.add(new DefeatSmugglersState(game, this, currentPlayer, lostCargo));
            phases.add(new ChooseToAttackState(game, this, currentPlayer));
            phases.add(new VictorySmugglersState(game, this, currentPlayer, cargo));
            this.game.setNewGameState(this.phases.pop());
        } else {
            endCard();
        }
    }
}