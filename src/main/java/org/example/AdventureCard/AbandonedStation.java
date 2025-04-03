package org.example.AdventureCard;

import java.awt.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.example.States.AbandonedStation.*;
import org.example.DataStructures.*;
import org.example.States.*;
import org.example.*;

public class AbandonedStation extends AdventureCard {
    private int neededAstros;
    private int lostDays;
    private List<Color> cargos ;

    private Game game;
    private Deque<GameState> phases;
    private List<Integer> enoughAstroPlayers;

    public AbandonedStation(int neededAstros, int lostDays, List<Color> cargos){
        this.neededAstros = neededAstros;
        this.lostDays = lostDays;
        this.cargos = new ArrayList<>();
        this.cargos.addAll(cargos);
        this.phases = new ArrayDeque<>();

        List<MutablePair<Player, Integer>> ranking = game.getRanking();
        for(int i = 0; i < ranking.size(); i++){
            if(ranking.get(i).getKey().getShip().getNumAstronaut() >= neededAstros)
                enoughAstroPlayers.add(i, 1);
            else enoughAstroPlayers.add(i, 0);
        }
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        phases.add(new LandStation(game, enoughAstroPlayers));
        phases.add(new CargoStation(game, this, cargos));
        nextState();
    }

    @Override
    public void endCard(){
        this.game.setNewGameState(new DrawCardState(this.game));
    }

    @Override
    public void nextPlayer() {

    }


    @Override
    public void nextState() {
        if(this.phases.peek() != null)
            this.game.setNewGameState(this.phases.pop());
        else game.setNewGameState(new DrawCardState(this.game));
    }


    public int getNeededAstros(){return this.neededAstros;}
    public List<Color> getCargoList(){return this.cargos;}
    public int getLostDays(){return this.lostDays;}
}
