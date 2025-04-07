package org.example.AdventureCard;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Stack;

import org.example.Components.CargoHold;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;


public class Planets extends AdventureCard {
    private final List<HashMap<Color, Integer>> cargoPlanet;
    private final int lostDays;

    public Planets(int numPlanet, int lostDays, List<HashMap<Color, Integer>> cargoForPlanet, int id, int level){
        super(id, level);
        this.lostDays = lostDays;
        cargoPlanet = new ArrayList<>();
        for (HashMap<Color, Integer> cargo : cargoForPlanet) {
            HashMap<Color, Integer> planet = new HashMap<>(cargo);
            cargoPlanet.add(planet);
        }
    }

    public List<HashMap<Color, Integer>> getCargoPlanet(){
        return cargoPlanet;
    }

    public void playCard(Game game) {
    }

    public void addCargo(Player player, Color color, CargoHold c){
    }

    public void stepBack(List<MutablePair<Player, Integer>> ranking, Stack<Integer> players){
        while (!players.isEmpty()) {
            Integer p = players.pop();
            int newPosition = ranking.get(p).getValue() - lostDays;
            for(int i = p + 1; i < ranking.size(); i++){
                if(ranking.get(i).getValue() >= newPosition){
                    newPosition--;
                }else{
                    break;
                }
            }
            ranking.get(p).setValue(newPosition);
        }
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    }


    @Override
    public void nextState() {

    }

    @Override
    public void endCard() {

    }

    @Override
    public void nextPlayer() {

    }

}
