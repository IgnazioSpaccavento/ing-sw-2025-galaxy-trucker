package org.example.States;

import org.example.AdventureCard.AbandonedShip;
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
    int currentPlayerIndex;
    Stack<String> phases;

    // Constructor:
    public AbandonedStationState() {
        super();
        this.currentPlayerIndex = 0;
        this.phases = new Stack<>();
        phases.push("Add Cargos");
        phases.push("Choose Cargo Holds");
        AbandonedStation card = (AbandonedStation) game.getDeck().peek();
        List<Color> cargoOnStation = card.getCargoList();
        for(int i = 0; i < cargoOnStation.size(); i++){
            phases.push("Choose cargo");
        }
        phases.push("Choose astros");
        phases.push("Land");
    }


    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo){
        if(!phases.peek().equals("Add Cargos")){
            System.out.println("Not the right time!");
            return;
        }
        AbandonedStation card = (AbandonedStation) game.getDeck().peek();
        if(controller.allowedToChoose(player, currentPlayerIndex)){
            phases.pop();
            /*
                add the new cargos
            */
            System.out.println("Cargos added!");
            game.stepBack(player, card.getLostDays());
        } else System.out.println("Not your turn!");
    }


    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {
        if (!phases.peek().equals("Choose Cargo Holds")) {
            System.out.println("Not the right time!");
            return;
        }
        if(controller.allowedToChoose(player, currentPlayerIndex))
            System.out.println("Cargos added to your ship!");
        else System.out.println("Not your turn!");
    }


    @Override
    public void chooseCargoToAdd(Player player, Color cargo){
        if (!phases.peek().equals("Choose cargo")) {
            System.out.println("Not the right time!");
            return;
        }
        if(controller.allowedToChoose(player, currentPlayerIndex)){
            AbandonedStation card = (AbandonedStation) game.getDeck().peek();
            List<Color> cargoOnStation = card.getCargoList();
            //if(controller.checkCargoMatch(cargo, cargoOnStation)){
            phases.pop();
            System.out.println(cargo.toString() + " cargo chosen!");
            for(int i = 0; i < cargoOnStation.size(); i++)
                if(cargoOnStation.get(i).equals(cargo))
                    cargoOnStation.remove(i);
            //}
        }
        else System.out.println("Not your turn!");
    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros){
        if(!(phases.peek().equals("Choose astros"))) {
            System.out.println("Not the right time!");
            return;
        }
        if(controller.allowedToChoose(player, currentPlayerIndex)){
            System.out.println("Bye bye astronauts!");
            phases.pop();
        }
        else System.out.println("Not your turn!");
    }

    @Override
    public void landOnStation(Player player, boolean land) {
        if (!(phases.peek().equals("Land"))) {
            System.out.println("Not the right time!");
            return;
        }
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

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {

    }

    @Override
    public void shiftClockWise90(Player player, int idComponent) {

    }

    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
    public void declareCannonPower(Player player, java.util.List<Point> cannon){}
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

}
