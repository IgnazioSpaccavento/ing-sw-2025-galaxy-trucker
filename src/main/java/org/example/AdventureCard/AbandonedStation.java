package org.example.AdventureCard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.awt.Color;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

public class AbandonedStation extends AdventureCard {
    private int numNeededAstronaut;
    private int lostDays;
    private int cardLevel;
    private List<Color> cargo;

    public AbandonedStation(int numNeededAstronaut, int lostDays, int cardLevel, List<Color> cargo){
        if(lostDays < 1)
            throw new IllegalArgumentException("Lost days cannot be less than 1");

        this.numNeededAstronaut = numNeededAstronaut;
        this.lostDays = lostDays;
        this.cardLevel = cardLevel;
        this.cargo = new ArrayList<>();
        for(Color good : cargo){
            this.cargo.add(good);
        }
    }

    public void playCard(Game game) {

    }
    /*
    Non va bene passare anche ranking non è Override
    @Override
    public void playCard(Game game, List<Player> ranking){

    }
    */

    public void playCard(List<MutablePair<Player, Integer>> ranking){
        int flag = 0;
        for(int i = 0; i < ranking.size() && flag != 1; i++){
            Player p = ranking.get(i).getKey();
            if(p.getShip().getNumAstronaut() >= this.numNeededAstronaut){
                //L'interfaccia chiede al giocatore se vuole visitare la stazione

                /*
                    ...
                 */

                if(p.visitStation()){
                    flag = 1;
                    //p.chooseCargoToAdd(this.cargo);
                    //p.redistributeCargo();
                    stepBack(ranking, ranking.get(i));
                }

            }
        }
    }

    public void stepBack(List<MutablePair<Player, Integer>> ranking, MutablePair<Player, Integer> visitingPlayer){
        for(int i = 0; i < lostDays; i++){
            visitingPlayer.setValue(visitingPlayer.getValue() - 1);
            for(int j = 0; j < ranking.size(); j++){
                if(!visitingPlayer.equals(ranking.get(j)) && visitingPlayer.getValue().equals(ranking.get(j).getValue()))
                    visitingPlayer.setValue(visitingPlayer.getValue() - 1);
            }
        }

        ranking.sort(Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    }


}
