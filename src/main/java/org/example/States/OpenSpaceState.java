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

public class OpenSpaceState extends GameState{
    private List<Stack<String>> phases;

    public OpenSpaceState(){
        int size = game.getRanking().size();
        phases = new ArrayList<>();
        for(int i = 0; i < size; i++){
            Stack<String> phasesP = new Stack<>();
            phasesP.push("Choose Engines");
            phasesP.push("Choose Battery Component");
            phases.add(phasesP);
        }
    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {
        int indexOfPlayer = game.getPlayerIndex(player);
        Stack<String> phaseP = phases.get(indexOfPlayer);
        if(!phaseP.peek().equals("Choose Engines"))
            System.out.println("Not the right time!");

        phaseP.pop();
        int countDoubleEngine = gameController.checkIfAllEngines(player, engines);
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
        if(gameController.checkIfAllBatteries(player, batteries) == -1)
            System.out.println("They are not battery components!");
        else if(gameController.checkIfAllBatteries(player, batteries) == 0)
            System.out.println("There are no enough batteries in a Battery Component");

    }

    @Override
    public void drawCard(Player player) {
        System.out.println("Not the right time!");
    }

    @Override
    public void goBack(Player player) {
        System.out.println("Not the right time!");
    }

    @Override
    public void finishAction(Player player) {
        System.out.println("Not the right time!");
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
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {
        System.out.println("Not the right time!");
    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {
        System.out.println("Not the right time!");
    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {
        System.out.println("Not the right time!");
    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstro) {
        System.out.println("Not the right time!");
    }

    @Override
    public void landOnStation(Player player, boolean land) {
        System.out.println("Not the right time!");
    }
}
