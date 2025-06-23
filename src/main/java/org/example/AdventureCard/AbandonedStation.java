package org.example.AdventureCard;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import org.example.Game;
import org.example.GameState;
import org.example.States.AbandonedStation.CargoStation;
import org.example.States.AbandonedStation.LandStation;
import org.example.States.DrawCardState;

public class AbandonedStation extends AdventureCard {
    private final int neededAstros;
    private final int lostDays;
    private final List<Color> cargos ;
    private final Deque<GameState> phases;
    private final Deque<Integer> enoughAstroPlayers;
    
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

//    @Override
//    public String showCard(){
//        return "Abandoned Station!";
//    }
//
//    @Override
//    public String showInfo(){
//        return "You need (don't lose): " + neededAstros + " astronauts!\n" + "You lose: " + lostDays + " days of flight!\n" + "You can have: " + cargos + "!\n";
//    }

    public List<Color> getCargoList(){return this.cargos;}
    public int getLostDays(){return this.lostDays;}

    public int getNeededAstros() {
        return this.neededAstros;
    }

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("neededAstros", this.neededAstros);
        specificData.put("lostDays", this.lostDays);
        
        // Converte la lista di colori in una rappresentazione serializzabile
        List<String> cargoNames = new ArrayList<>();
        for (Color color : this.cargos) {
            cargoNames.add(color.toString());
        }
        specificData.put("cargos", cargoNames);
        
        return specificData;
    }
}
