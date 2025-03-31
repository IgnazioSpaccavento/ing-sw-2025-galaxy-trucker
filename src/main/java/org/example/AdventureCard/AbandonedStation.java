package org.example.AdventureCard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.awt.Color;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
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

    @Override
    public void playCard(Game game, GameController controller) {
        game.setNewGameState(new AbandonedStationState(game, controller));
    }

    public List<Color> getCargoList(){
        return this.cargo;
    }
    public int getLostDays(){return this.lostDays;}
}
