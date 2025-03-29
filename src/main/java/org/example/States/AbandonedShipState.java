package org.example.States;

import org.example.AdventureCard.AbandonedShip;
import org.example.Components.CargoHold;
import org.example.DataStructures.MutablePair;
import org.example.GameState;
import org.example.Player;

import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.Stack;

public class AbandonedShipState extends GameState {

    private Stack<String> phases;
    private int currentPlayer;

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {

    }

    @Override
    public void shiftClockWise90(Player player, int idComponent) {

    }

    public AbandonedShipState() {
        super();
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

    public void drawCard(Player player){}
    public void bookComponent(Player player, org.example.Components.Component component){}
    public void declareCabines(Player player, List<Point> hitCabin){}
    public void declareCannonPower(Player player, List<Point> cannon){}
    public void declareEnginePower(Player player, List<Point> engine){}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {

    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {

    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {

    }

    public void chooseEngineComponent(Player player, List<Point> engines){}
    public void choosePlanet(Player player, int indexOfPlanet){}
    public void addCargo(Player player, Color color, CargoHold c){}

    @Override
    public void takeComponent(Player player, int idComponent) {
    }

    @Override
    public void bookComponent(Player player, int idComponent) {

    }

    @Override
    public void uncoverComponent(Player player, int idComponent) {

    }

    @Override
    public void pickDeck(Player player, int deckIndex) {

    }

    public void goBack(Player player) {}
    public void finishAction(Player player) {}
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
    public void landOnStation(Player player, boolean land){}
}