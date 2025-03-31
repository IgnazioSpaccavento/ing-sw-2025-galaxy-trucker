package org.example.States;

import org.example.Components.*;
import org.example.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.lang.module.ModuleDescriptor;
import java.util.ArrayList;
import java.util.List;
import java.util.*;
import java.awt.*;
import java.util.ArrayList;

public class OpenSpaceState extends GameState{
    private List<Stack<String>> phases;

    public OpenSpaceState(Game game, GameController controller) {
        super(game, controller);
        int size = game.getRanking().size();
        phases = new ArrayList<>();
        for(int i = 0; i < size; i++){
            Stack<String> phasesP = new Stack<>();
            phasesP.push("Choose Engines");
            phasesP.push("Choose Battery Component");
            phases.add(phasesP);
        }
    }

    /*
    NON DEVI FARE PIU' I CHECK SUI TIPI
    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {
        int indexOfPlayer = game.getPlayerIndex(player);
        Stack<String> phaseP = phases.get(indexOfPlayer);
        if(!phaseP.peek().equals("Choose Engines"))
            System.out.println("Not the right time!");

        phaseP.pop();
        int countDoubleEngine = controller.checkIfAllEngines(player, engines);
        if(countDoubleEngine == -1)
            System.out.println("Not engines or brown aliens!");
        if(player.getShip().getNumBatteries() < countDoubleEngine)
            System.out.println("Not enough Batteries!");
    }

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteries){
        int indexOfPlayer = game.getPlayerIndex(player);
        Stack<String> phaseP = phases.get(indexOfPlayer);
        if(!phaseP.peek().equals("Choose Battery Component"))
            System.out.println("It's not time to pick batteries!");

        phaseP.pop();
        if(controller.checkIfAllBatteries(player, batteries) == -1)
            System.out.println("They are not battery components!");
        else if(controller.checkIfAllBatteries(player, batteries) == 0)
            System.out.println("There are no enough batteries in a Battery Component");

    }
    */

    public void ready(Player player){}

    @Override
    public void goBack(Player player) {
        System.out.println("Not the right time!");
    }

    @Override
    public void finishAction(Player player) {
        System.out.println("Not the right time!");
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

    @Override
    public void useShield(Player player, Point coordinates) {

    }

    @Override
    public void selectSmooth(Player player, Point coordinates) {

    }

    public void putComponent(Player player, Component component, int x, int y){}


    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
    public void declareCannonPower(Player player){}
    public void declareEnginePower(Player player, java.util.List<Point> engine){}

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

    @Override
    public void landOnStation(Player player, boolean land) {
        System.out.println("Not the right time!");
    }
    public void removeAstronaut(Player player, Cabine cabine){}
    public void landToShip(Player player, boolean land){}

    public void choosePlanet(Player player, int indexOfPlanet){}
    public void addCargo(Player player, Color color, CargoHold c){}

    public void declareSingleCannon(Player player, SingleCannon cannon) {}
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {}
    public void declarePurpleAlien(Player player, Cabine cabine) {}
    public void removeBattery(Player player, BatteryComponent battery) {}
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
    public void chooseToAttack(Player player, boolean choice) {}
    public void endCard(Player player) {}
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}
}
