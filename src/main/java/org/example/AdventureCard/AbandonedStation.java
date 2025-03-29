package org.example.AdventureCard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.awt.Color;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.example.States.AbandonedStationState;

public class AbandonedStation extends AdventureCard {
    private int neededAstros;
    private int lostDays;
    private List<Color> cargo ;

    public AbandonedStation(int neededAstros, int lostDays, List<Color> cargo){
        this.neededAstros = neededAstros;
        this.lostDays = lostDays;
        this.cargo = new ArrayList<>();
        for(Color good : cargo){
            this.cargo.add(good);
        }
    }

    //NEL PLAY CARD SOLO CAMBIO DI STATO
    @Override
    public void playCard(Game game){
        List<MutablePair<Player, Integer>> ranking = game.getRanking();
        System.out.println(ranking.get(0).getKey().getNickname() + " drawed an Abandoned Station card!");
        game.setNewGameState(new AbandonedStationState());
    }

    public List<Color> getCargoList(){
        return this.cargo;
    }
    public int getLostDays(){return this.lostDays;}
}
