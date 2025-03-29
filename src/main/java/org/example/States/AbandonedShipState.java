package org.example.States;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Stack;

public class AbandonedShipState extends GameState {

    private Stack<String> phases;
    private int currentPlayer;
    private List<Player> playersReady;

    public AbandonedShipState() {
        super();
        this.phases = new Stack<>();
        phases.addAll(Arrays.asList("Land", "Lost Astronaut"));
        this.currentPlayer = 0;
        playersReady = new ArrayList<>();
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

    public void ready(Player player) {
        if(this.playersReady.contains(player)){
            throw new IllegalStateException(player.getNickname() + " is already ready");
        }
        this.playersReady.add(player);
        if(this.playersReady.size() == game.getRanking().size()){
            game.setNewGameState(new DrawCardState());
        }
    }

    public void drawCard(Player player){}
    public void takeComponent(Player player, org.example.Components.Component component){}
    public void bookComponent(Player player, org.example.Components.Component component){}
    public void putComponent(Player player, Component component, int x, int y){}
    public void declareCabines(Player player, List<Point> hitCabin){}
    public void declareCannonPower(Player player){}
    public void declareEnginePower(Player player, List<Point> engine){}
    public void chooseEngineComponent(Player player, List<Point> engines){}
    public void choosePlanet(Player player, int indexOfPlanet){}
    public void addCargo(Player player, Color color, CargoHold c){}
    public void goBack(Player player) {}
    public void finishAction(Player player) {}
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
    public void landOnStation(Player player, boolean land){}
    public void declareSingleCannon(Player player, SingleCannon cannon) {}
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {}
    public void declarePurpleAlien(Player player, Cabine cabine) {}
    public void removeBattery(Player player, BatteryComponent battery) {}
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
    public void chooseToAttack(Player player, boolean choice) {}
    public void endCard(Player player) {}

}