package org.example.AdventureCard;

import java.awt.*;
import java.util.*;
import java.util.List;

import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.SpecialCargoHold;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;


public class Planets extends AdventureCard {
    private final List<List<Color>> cargoPlanet;
    private final int lostDays;

    public Planets(int numPlanet, int lostDays, List<List<Color> > cargoForPlanet){
        if (lostDays < 1) {
            throw new IllegalArgumentException("Lost days cannot be less than 1");
        }
        this.lostDays = lostDays;
        this.cargoPlanet = new ArrayList<>();
        for (List<Color> cargo : cargoForPlanet){
            List<Color> planet = new ArrayList<>(cargo);
            cargoPlanet.add(planet);
        }
    }

    public void playCard(Game game) {

    }

    public List<List<Color>> getCargoPlanet() {
        return cargoPlanet;
    }

    public void playCard(List<MutablePair<Player, Integer>> ranking, Stack<Integer> indexOfPlayers, List<List<MutablePair<Point, List<Color>>>> cargoHold){
        Stack<Integer> copy = new Stack<>();
        copy.addAll(indexOfPlayers);

        while (!indexOfPlayers.isEmpty()) {
            int index = indexOfPlayers.pop();
            Player p = ranking.get(index).getKey();
            List<MutablePair<Point, List<Color>>> cargo = cargoHold.get(index);
            for (MutablePair<Point, List<Color>> cargoPair : cargo) {
                Component c = p.getShip().getComponent(cargoPair.getKey().x, cargoPair.getKey().y);
                if(c instanceof CargoHold){
                    ((CargoHold) c).addCargo(cargoPair.getValue());
                }else{
                    ((SpecialCargoHold) c).addCargo(cargoPair.getValue());
                }
            }
        }
        stepBack(ranking, copy);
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
}
