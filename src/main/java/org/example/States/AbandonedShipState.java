package org.example.States;

import org.example.AdventureCard.*;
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

    @Override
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

    @Override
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

    @Override
    public void ready(Player player) {
        if(this.playersReady.contains(player)){
            throw new IllegalStateException(player.getNickname() + " is already ready");
        }
        this.playersReady.add(player);
        if(this.playersReady.size() == game.getRanking().size()){
            game.setNewGameState(new DrawCardState());
        }
    }

    @Override
    public void drawCard(Player player){}
    @Override
    public void declareCabines(Player player, List<Point> hitCabin){}
    @Override
    public void declareCannonPower(Player player, List<Point> cannon){}
    @Override
    public void declareEnginePower(Player player, List<Point> engine){}
    @Override
    public void chooseEngineComponent(Player player, List<Point> engines){}
    @Override
    public void choosePlanet(Player player, int indexOfPlanet){}
    @Override
    public void addCargo(Player player, Color color, CargoHold c){}
    @Override
    public void goBack(Player player) {}
    @Override
    public void finishAction(Player player) {}
    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
    @Override
    public void landOnStation(Player player, boolean land){}
    @Override
    public void useShield(Player player, Point coordinates) {}
    @Override
    public void selectSmooth(Player player, Point coordinates) {}
    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {}
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {}
    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {}
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {}
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
    @Override
    public void chooseToAttack(Player player, boolean choice) {}
    @Override
    public void endCard(Player player) {}
    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {}
    @Override
    public void shiftClockWise90(Player player, int idComponent) {}
    @Override
    public void takeComponent(Player player, int idComponent) {}
    @Override
    public void bookComponent(Player player, int idComponent) {}
    @Override
    public void uncoverComponent(Player player, int idComponent) {}
    @Override
    public void pickDeck(Player player, int deckIndex) {}
    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {}
    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {}
    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {}
    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {}
}