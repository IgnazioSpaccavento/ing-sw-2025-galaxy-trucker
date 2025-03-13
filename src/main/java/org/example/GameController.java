package org.example;


import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AdventureCard;
import org.example.DataStructures.MutablePair;
import org.example.Components.*;
import java.util.*;


public class GameController {
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private List<List<AdventureCard>> smallDeck;
    private Stack<Component> availableComponent;

    //i player passati per parametro sono già in ordine di ranking
    public void chooseToLand(List<MutablePair<Player, Integer>> choices){
        AbandonedShip card = (AbandonedShip) deck.peek();
        int necessaryNumAstronaut = card.getNumNeededAstronaut();
        for(int i = 0; i < choices.size(); i++){
            Player p = choices.get(i).getKey();
            if(choices.get(i).getValue() == -1){
                break;
            }
            if(choices.get(i).getValue() == 1 && p.getShip().getNumAstronaut() >= necessaryNumAstronaut){
                card.playCard(ranking, i);
                break;
            }
        }
    }

    public static void main(String args[]){
    }
}
