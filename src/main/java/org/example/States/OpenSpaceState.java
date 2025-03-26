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
    private Stack<String> phases;

    public OpenSpaceState(){
        phases = new Stack<>();
        phases.add("Battery Component");
        phases.add("Choose the engines");
    }

    @Override
    public void drawCard(Player player) {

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

    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {
        if(!phases.peek().equals("Choose the Engines"))
            throw new IllegalArgumentException("It's not time to activate engines!");
        phases.pop();
        int countDoubleEngine = gameController.checkIfAllEngines(player, engines);
        if(countDoubleEngine == -1)
            System.out.println("Not engines or brown aliens!");
        if(player.getShip().getNumBatteries() < countDoubleEngine)
            System.out.println("Not enough Batteries!");

    }

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteries){
        if(!phases.peek().equals("Battery Component"))
            System.out.println("It's not time to pick batteries!");
        phases.pop();
        if(gameController.checkIfAllBatteries(player, batteries) == -1)
            System.out.println("They are not battery components!");
        else if(gameController.checkIfAllBatteries(player, batteries) == 0)
            System.out.println("There are no enough batteries in a Battery Component");
    }
}
