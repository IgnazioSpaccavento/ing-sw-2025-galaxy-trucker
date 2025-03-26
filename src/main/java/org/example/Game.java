package org.example;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.States.*;

import java.awt.*;
import java.awt.font.GlyphMetrics;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class Game {
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private List<List<AdventureCard>> smallDeck;
    private Stack<Component> availableComponent;
    private GameState currState;

    public Game(){
        this.ranking = new ArrayList<>();
        this.deck = new Stack<>();
        this.currState = new GameStartState();
        makeDeck();
    }

    public void setNewGameState(GameState newState){this.currState = newState;}
    public GameState getCurrState(){return this.currState;}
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


}
