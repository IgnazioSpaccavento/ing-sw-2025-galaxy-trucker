package org.example;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.Cabine;
import org.example.DataStructures.MutablePair;
import org.example.States.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class Game {
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private GameState currState;

    public Game(){
        this.ranking = new ArrayList<>();
        this.deck = new Stack<>();
        this.currState = new GameStartState();
        makeDeck();
    }

    public void makeDeck(){
        // Inizializza il mazzo
    }

    public Stack<AdventureCard> getDeck(){return this.deck;}

    public List<MutablePair<Player, Integer>> getRanking(){return this.ranking;}

    public void setNewGameState(GameState newState){this.currState = newState;}

    public GameState getCurrState(){return this.currState;}

    public void declareCabines(Player player, List<Cabine> hitCabin){currState.declareCabines(player, hitCabin);}

    public void declareEnginePower(Player player, List<Point> engines){currState.declareEnginePower(player, engines);}

}
