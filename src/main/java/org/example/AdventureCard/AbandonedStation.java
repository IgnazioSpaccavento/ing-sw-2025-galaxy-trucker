package org.example.AdventureCard;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.example.Game;
import org.example.GameState;
import org.example.States.AbandonedStation.CargoStation;
import org.example.States.AbandonedStation.LandStation;
import org.example.States.DrawCardState;

public class AbandonedStation extends AdventureCard {
    private int neededAstros;
    private int lostDays;
    private List<Color> cargos ;

    private Deque<GameState> phases;
    private Deque<Integer> enoughAstroPlayers;
    
    public AbandonedStation(int neededAstros, int lostDays, List<Color> cargos, int id, int level){
        super(id, level);
        this.neededAstros = neededAstros;
        this.lostDays = lostDays;
        this.cargos = new ArrayList<>();
        this.cargos.addAll(cargos);
        this.phases = new ArrayDeque<>();
        this.enoughAstroPlayers = new ArrayDeque<>();
    }

    @Override
    public void playCard(Game game) {
        this.game = game;

        for(int i = 0; i < game.getRanking().size(); i++)
            if(game.getRanking().get(i).getKey().getShip().getNumAstronaut() >= this.neededAstros)
                this.enoughAstroPlayers.add(i);

        if(!enoughAstroPlayers.isEmpty()){
            phases.add(new LandStation(game, this, enoughAstroPlayers));
            phases.add(new CargoStation(game, this, cargos));
        }
        nextState();
    }

    @Override
    public void nextState() {
        if(this.phases.peek() != null){
            this.game.setNewGameState(this.phases.pop());
        }
        else game.setNewGameState(new DrawCardState(this.game));
    }

    @Override
    public String showCard(){
        String s1 = "Abandoned Station!\n";
        String s2 = "You need " + neededAstros + " (you don't lose them)!\n";
        String s3 = "You lose: " + lostDays + " days of flight!\n";
        String s4 = "You can choose between: " + cargos + "!\n";

        return s1 + s2 + s3 +s4;
    }

    public List<Color> getCargoList(){return this.cargos;}
    public int getLostDays(){return this.lostDays;}
}
