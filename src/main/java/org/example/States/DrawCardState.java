package org.example.States;
import org.example.*;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.awt.*;
import java.util.List;

public class DrawCardState extends GameState {
    @Override
    public void drawCard(Player player) {
        if(!(player.equals(game.getRanking().get(0).getKey())))
            System.out.println("Only the leader can draw the card!");

        if(game.getDeck().peek() != null){
            AdventureCard card = game.getDeck().pop();
            card.playCard(game);
        }
    }

    @Override
    public void takeComponent(Player player, Component component) {

    }

    @Override
    public void bookComponent(Player player, Component component) {

    }

    @Override
    public void putComponent(Player player, Component component, int x, int y) {

    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {

    }

    @Override
    public void declareCannonPower(Player player, List<Point> cannon) {
        System.out.println("Non puoi farlo ora");
    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {

    }

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {

    }
}
