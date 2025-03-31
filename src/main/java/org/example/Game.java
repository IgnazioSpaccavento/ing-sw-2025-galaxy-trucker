package org.example;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.States.*;

import java.awt.*;
import java.util.*;
import java.util.List;

public class Game {
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private List<List<AdventureCard>> smallDeck;
    private Stack<Component> availableComponent;

    private GameState currState;
    private final GameController controller;

    public Game(){
        this.ranking = new ArrayList<>();
        this.deck = new Stack<>();
        controller = new GameController(this);
        this.currState = new GameStartState(this, controller);
        makeDeck();
    }

    public void setNewGameState(GameState newState){
        this.currState = newState;
    }

    public GameState getCurrState(){
        return this.currState;
    }

    public void makeDeck(){
        // Inizializza il mazzo
    }

    public Stack<AdventureCard> getDeck(){return this.deck;}
    public List<MutablePair<Player, Integer>> getRanking(){return this.ranking;}

    public void stepForward(List<MutablePair<Player, Integer>> steps){
        for(int i = 0; i < ranking.size(); i++){
            MutablePair<Player, Integer> currentPair = ranking.get(i);
            int currentPosition = ranking.get(i).getValue();
            currentPosition += 1;
            currentPair.setValue(currentPosition);
            for(int j = 0; j < ranking.size(); j++){
                if(j != i && ranking.get(j).getValue() == currentPosition){
                    currentPosition += 1;
                    currentPair.setValue(currentPosition);
                }
                // Bisogna gestire l'eliminazione del giocatore in caso di doppiaggio
            }
        }
    }

    public void stepBack(Player player, int lostDays){
        int indexOfPlayer = getPlayerIndex(player);
        int newPosition = ranking.get(indexOfPlayer).getValue() - lostDays;
        for(int i = indexOfPlayer + 1; i < ranking.size(); i++){
            if(ranking.get(i).getValue() >= newPosition){
                newPosition--;
            }else{
                break;
            }
        }
        ranking.get(indexOfPlayer).setValue(newPosition);
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    }

    public int getPlayerIndex(Player player){
        for(int i = 0; i < ranking.size(); i++){
            if(ranking.get(i).getKey().equals(player)){
                return i;
            }
        }
        return -1;
    }

}
