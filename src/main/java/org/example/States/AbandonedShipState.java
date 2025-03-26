package org.example.States;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;

import java.awt.Point;
import java.util.Arrays;
import java.util.List;
import java.util.Stack;

public class AbandonedShipState extends GameState {

    private Stack<String> phases;
    private int currentPlayer;

    public AbandonedShipState() {
        this.phases = new Stack<>();
        phases.addAll(Arrays.asList("Land", "Lost Astronaut"));
        this.currentPlayer = 0;
    }

    public void landToShip(Player player, boolean land) {
        if(!phases.peek().equals("Land")){
            throw new IllegalStateException(player.getNickname() + " isn't the moment to land");
        }
        Player p = game.getRanking().get(currentPlayer).getKey();
        if(!p.equals(player)) {
            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
        }
        if(land){
            phases.pop();
        }else{
            currentPlayer++;
        }
    }

    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){
        if(!phases.peek().equals("Lost Astronaut")){
            throw new IllegalStateException(player.getNickname() + " isn't the moment to remove astronaut");
        }
        if(!game.getRanking().get(currentPlayer).getKey().equals(player)){
            throw new IllegalStateException(player.getNickname() + ", you didn't land");
        }
        if(!controller.checkAstronaut(player, astronaut)){
            throw new IllegalStateException(player.getNickname() + ", you didn't select the correct astronauts");
        }
        AbandonedShip card = (AbandonedShip) game.getDeck().peek();
        card.giveCredit(player);
        card.removeAstronaut(player, astronaut);
    }

    public void drawCard(Player player){
        System.out.println(player.getNickname() + ", you can't draw a card now");
    }
    public void takeComponent(Player player, org.example.Components.Component component){
        System.out.println(player.getNickname() + ", you can't take a component in this game state");
    }
    public void bookComponent(Player player, org.example.Components.Component component){
        System.out.println(player.getNickname() + ", you can't book a component in this game state");
    }
    public void putComponent(Player player, Component component, int x, int y){
        System.out.println(player.getNickname() + ", you can't put a component in this game state");
    }
    public void declareCabines(Player player, List<Point> hitCabin){
        System.out.println(player.getNickname() + ", you can't declare cabines in this game state");
    }
    public void declareCannonPower(Player player, List<Point> cannon){
        System.out.println(player.getNickname() + ", you can't declare cannons in this game state");
    }
    public void declareEnginePower(Player player, List<Point> engine){
        System.out.println(player.getNickname() + ", you can't declare engines in this game state");
    }
    public void chooseEngineComponent(Player player, List<Point> engines){
        System.out.println(player.getNickname() + ", you can't chose engine component in this game state");
    }


}