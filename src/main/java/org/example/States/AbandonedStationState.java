package org.example.States;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;
import org.example.Ship.Ship;

import java.awt.*;
import java.util.List;
import java.util.Stack;


public class AbandonedStationState extends GameState {
    // Class fields:
    List<Color> cargoOnStation;
    int neededAstros;
    int currentPlayerIndex;
    int lostDays;
    Stack<String> phases;

    // Constructor:
    //NON VA BENE, QUESTI VALORI TU LI PRENDI DALLA CARTA: game.getDeck().peek()
    public AbandonedStationState(List<Color> cargos, int neededAstros, int lostDays) {
        super();
        /*
        this.cargoOnStation = cargos;
        this.neededAstros = neededAstros;
        this.currentPlayerIndex = 0;
        this.lostDays = lostDays;
        this.phases = new Stack<>();
        phases.push("Add Cargos");
        phases.push("Choose Cargo Holds");
        for(int i = 0; i < cargoOnStation.size(); i++){
            phases.push("Choose cargo");
        }
        phases.push("Choose astros");
        phases.push("Land");
        */
    }


    /*
    DA MODIFICARE NON DEVI CONTROLLARE SE SONO TUTTI CARGO
    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {
        if (!phases.peek().equals("Choose Cargo Holds")) {
            System.out.println("Not the right time!");
            return;
        }
        if(controller.allowedToChoose(player, currentPlayerIndex)){
            if(controller.checkIfAllCargoHolds(player, cargoHolds)){
                System.out.println("Cargos added to your ship!");
            }
        }else System.out.println("Not your turn!");
    }
    */

    public void ready(Player player){}

    @Override
    public void landOnStation(Player player, boolean land) {
        if (!(phases.peek().equals("Land"))) {
            System.out.println("Not the right time!");
            return;
        }
        Player allowedPlayer = game.getRanking().get(currentPlayerIndex).getKey();
        if (controller.allowedToChoose(player, currentPlayerIndex)) {
            if (land) {
                System.out.println("Let's land!");
                phases.pop();
            } else currentPlayerIndex++;
        } else System.out.println("Not your turn!");
    }

    @Override
    public void goBack(Player player){
        /*
        The player can decide to rethink the decision
         */
    }

    @Override
    public void finishAction(Player player){
        /*

         */
    }

    public void drawCard(Player player){}

    //Ship Making Phase:
    public void takeComponent(Player player, Component component){}
    public void bookComponent(Player player, Component component){}
    public void putComponent(Player player, Component component, int x, int y){}

    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
    public void declareCannonPower(Player player){}
    public void declareEnginePower(Player player, java.util.List<Point> engine){}

    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}

    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){}
    public void landToShip(Player player, boolean land){}

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {
        System.out.println("Not the right time!");
    }
    public void choosePlanet(Player player, int indexOfPlanet){}
    public void addCargo(Player player, Color color, CargoHold c){}

    public void declareSingleCannon(Player player, SingleCannon cannon) {}
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {}
    public void declarePurpleAlien(Player player, Cabine cabine) {}
    public void removeBattery(Player player, BatteryComponent battery) {}
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
    public void chooseToAttack(Player player, boolean choice) {}
    public void endCard(Player player) {}
}
