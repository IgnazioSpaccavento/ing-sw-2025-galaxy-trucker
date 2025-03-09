package org.example.AdventureCard;

import java.util.*;
import java.awt.Color;
import org.example.DataStructures.MutablePair;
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

    public void playCard(List<MutablePair<Player, Integer>> ranking) throws IndexOutOfBoundsException {
        Stack<Integer> playersWhoChoose = new Stack<>();
        for(int i=0; i<ranking.size(); i++) {
            if(cargoPlanet.isEmpty()) break;
            Player p = ranking.get(i).getKey();
            int choice = p.choosePlanet(this.cargoPlanet);
            if(choice != -1){
                p.chooseCargoToAdd(cargoPlanet.get(choice));
                playersWhoChoose.push(i);
                cargoPlanet.remove(choice);
            }
        }
        stepBack(playersWhoChoose, ranking);
    }

    public void stepBack(Stack<Integer> players, List<MutablePair<Player, Integer>> ranking){
        while (!players.isEmpty()) {
            Integer p = players.pop();
            int newPosition = ranking.get(p).getValue() - this.lostDays;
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
