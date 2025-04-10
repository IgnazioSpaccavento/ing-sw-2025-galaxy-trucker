package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Stack;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

public class Game {
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private List<List<AdventureCard>> smallDecks;
    private Stack<Component> availableComponent;
    private int level;

    private GameState currState;

    public Game(int level){
        this.ranking = new ArrayList<>();
        this.deck = new Stack<>();
        this.availableComponent = new Stack<>();
        this.smallDecks = new ArrayList<>();
        this.level = level;
    }

    public int getLevel(){return this.level;}

    public void setNewGameState(GameState newState){
        this.currState = newState;
    }

    public GameState getCurrState(){
        return this.currState;
    }

    public void setRanking(List<MutablePair<Player, Integer>> ranking) {this.ranking = ranking;}
    
    public List<MutablePair<Player, Integer>> getRanking(){return this.ranking;}

    public Stack<AdventureCard> getDeck(){return this.deck;}
    
    public void setDeck(Stack<AdventureCard> deck) {this.deck = deck;}
    
    public Stack<Component> getAvailableComponents() {return this.availableComponent;}
    
    public void setAvailableComponents(Stack<Component> components) {this.availableComponent = components;}
    
    public List<List<AdventureCard>> getSmallDecks() {return this.smallDecks;}
    
    public void setSmallDecks(List<List<AdventureCard>> smallDecks) {this.smallDecks = smallDecks;}

    public void stepForward(Player player, int steps){
        int playerIndex = getPlayerIndex(player);
        for(int i = 0; i < steps; i++){
            int currentPosition = ranking.get(playerIndex).getValue();
            currentPosition += 1;
            ranking.get(playerIndex).setValue(currentPosition);
            for(int j = 0; j < ranking.size(); j++){
                if(j != i && ranking.get(j).getValue() == currentPosition){
                    currentPosition += 1;
                    ranking.get(playerIndex).setValue(currentPosition);
                }
                // Bisogna gestire l'eliminazione del giocatore in caso di doppiaggio
            }
        }
    }

    public void stepForwardGroup(List<Integer> steps){
        for(int i = 0; i < this.ranking.size(); i++){
            for(int j = 0; j < steps.get(i); j++){
                int currentPosition = ranking.get(i).getValue();
                currentPosition += 1;
                ranking.get(i).setValue(currentPosition);
                for(int k = 0; k < ranking.size(); k++){
                    if(k != i && ranking.get(k).getValue() == currentPosition){
                        currentPosition += 1;
                        ranking.get(i).setValue(currentPosition);
                    }
                    // Bisogna gestire l'eliminazione del giocatore in caso di doppiaggio
                }
            }
        }

        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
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
