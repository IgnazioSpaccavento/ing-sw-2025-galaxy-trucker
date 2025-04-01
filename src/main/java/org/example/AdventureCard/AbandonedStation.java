package org.example.AdventureCard;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.awt.Color;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.*;

public class AbandonedStation extends AdventureCard {
    private int neededAstros;
    private int lostDays;
    private List<Color> cargos ;
    private List<Integer> enoughAstroPlayers;
    private Deque<GameState> phases;
    private Game game;
    private int landingPlayer;
    //private List<Integer> lostDaysByPlayer;

    public AbandonedStation(int neededAstros, int lostDays, List<Color> cargos){
        this.neededAstros = neededAstros;
        this.lostDays = lostDays;
        this.enoughAstroPlayers = new ArrayList<>();
        this.cargos = new ArrayList<>();
        this.cargos.addAll(cargos);
        /*
        this.lostDaysByPlayer = new ArrayList<>();
        for(int i = 0; i < game.getRanking().size(); i++)
            lostDaysByPlayer.add(0);
         */
    }

    @Override
    public void playerWhoChose(int landingPlayer){
        this.landingPlayer = landingPlayer;
        // this.lostDaysByPlayer.add(landingPlayer, this.lostDays);
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        List<MutablePair<Player, Integer>> ranking = game.getRanking();
        for(int i = 0; i < ranking.size(); i++){
            if(ranking.get(i).getKey().getShip().getNumAstronaut() >= neededAstros)
                enoughAstroPlayers.add(i, 1);
            else enoughAstroPlayers.add(i, 0);
        }
        phases.add(new LandState(game, this, enoughAstroPlayers));
        phases.add(new GainCargoState(game, this, cargos, landingPlayer));

        nextState();
    }

    @Override
    public void endCard(){
        this.game.stepBack(this.game.getRanking().get(landingPlayer).getKey(), this.lostDays);
        this.game.setNewGameState(new DrawCardState(this.game));
    }

    @Override
    public void stepBack(Player player) {

    }

    @Override
    public void nextState() {
        if(this.phases.peek() != null)
            this.game.setNewGameState(this.phases.pop());
        else endCard();
    }

    public int getNeededAstros(){return neededAstros;}
    public List<Color> getCargoList(){return this.cargos;}
    public int getLostDays(){return this.lostDays;}
}
