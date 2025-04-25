package org.example;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.Component;
import org.example.GameStartHelpers.ComponentLoader;
import org.example.GameStartHelpers.SetGame;
import org.json.simple.parser.ParseException;

import java.io.IOException;
import java.util.List;
import java.util.Stack;

public class ProvaDaEliminare {
    public static void main(String[] args) throws IOException, ParseException {
        SetGame setGame = new SetGame();
        Game game = new Game();
        game.setLevel(2);

        /**
         * Testo i componenti:
         */

        Stack<Component> allComponents = game.getAllComponents();
        for(int i = 0; !allComponents.isEmpty(); i++){
            System.out.println(allComponents.peek() + ": " + (i+1) + ", id: " + allComponents.pop().getId());
        }

        /**
         * Testing the small deck and deck initialization
         */
//        List<List<AdventureCard>> smallDecks = game.getSmallDecks();
//        for(int i = 0; i < smallDecks.size(); i++){
//            System.out.println("Small deck number " + (i+1) + ": ");
//            for(int j = 0; j < smallDecks.get(i).size(); j++){
//                System.out.println(smallDecks.get(i).get(j) + ", lvl: " + smallDecks.get(i).get(j).getLevel() + ", id: " + smallDecks.get(i).get(j).getId());
//            }
//            System.out.println("");
//        }
//
//        Stack<AdventureCard> deck = game.getDeck();
//        System.out.println("Deck: ");
//        for(int i = 0; !deck.isEmpty(); i++){
//            System.out.println(deck.peek() + ", id: " + deck.pop().getId());
//        }


    }
}
