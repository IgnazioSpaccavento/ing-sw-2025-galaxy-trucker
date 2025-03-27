package org.example.States;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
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
    public AbandonedStationState(List<Color> cargos, int neededAstros, int lostDays) {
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
    }

    // Methods implementation:

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo){
        if(!phases.peek().equals("Add Cargos")){
            System.out.println("Not the right time!");
            return;
        }
        if(gameController.allowedToChoose(player, currentPlayerIndex)){
            if(gameController.checkCargoAvailability(player, addedCargo)){
                phases.pop();
                /*
                    add the new cargos
                 */
                System.out.println("Cargos added!");
                game.stepBack(player, this.lostDays);
            }else System.out.println("Wrong cargo hold matching!");
        } else System.out.println("Not your turn!");
    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo){
        if (!phases.peek().equals("Choose cargo")) {
            System.out.println("Not the right time!");
            return;
        }
        if(gameController.allowedToChoose(player, currentPlayerIndex)){
            if(gameController.checkCargoMatch(cargo, cargoOnStation)){
                phases.pop();
                System.out.println(cargo.toString() + " cargo chosen!");
                for(int i = 0; i < cargoOnStation.size(); i++)
                    if(cargoOnStation.get(i).equals(cargo))
                        cargoOnStation.remove(i);
            }
            else System.out.println(cargo.toString() + " cargo not available!");
        }
    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {
        if (!phases.peek().equals("Choose Cargo Holds")) {
            System.out.println("Not the right time!");
            return;
        }
        if(gameController.allowedToChoose(player, currentPlayerIndex)){
            if(gameController.checkIfAllCargoHolds(player, cargoHolds)){
                System.out.println("Cargos added to your ship!");
            }
        }else System.out.println("Not your turn!");
    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros){
        if(!(phases.peek().equals("Choose astros"))) {
            System.out.println("Not the right time!");
            return;
        }
        if(gameController.allowedToChoose(player, currentPlayerIndex)){
            if(gameController.checkIfAllCabines(player, chosenCabAndAstros, neededAstros)){
                System.out.println("Bye bye astronauts!");
                phases.pop();
            } else System.out.println("Try again!");
        } else System.out.println("Not your turn!");
    }
    @Override
    public void landOnStation(Player player, boolean land) {
        if (!(phases.peek().equals("Land"))) {
            System.out.println("Not the right time!");
            return;
        }
        Player allowedPlayer = game.getRanking().get(currentPlayerIndex).getKey();
        if (gameController.allowedToChoose(player, currentPlayerIndex)) {
            if (land) {
                System.out.println("Let's land!");
                phases.pop();
            } else currentPlayerIndex++;
        } else System.out.println("Not your turn!");
    }

    @Override
    public void drawCard(Player player) {
        System.out.println("Not the right time!");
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

    @Override
    public void takeComponent(Player player, Component component) {
        System.out.println("Not the right time!");
    }

    @Override
    public void bookComponent(Player player, Component component) {
        System.out.println("Not the right time!");
    }

    @Override
    public void putComponent(Player player, Component component, int x, int y) {
        System.out.println("Not the right time!");
    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {
        System.out.println("Not the right time!");
    }

    @Override
    public void declareCannonPower(Player player, List<Point> cannon) {
        System.out.println("Not the right time!");
    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {
        System.out.println("Not the right time!");
    }

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {
        System.out.println("Not the right time!");
    }

}
