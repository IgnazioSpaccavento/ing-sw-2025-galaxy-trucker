package org.example.States;

import org.example.Components.Component;
import org.example.Components.*;
import org.example.DataStructures.*;
import org.example.*;
import org.example.Ship.Ship;

import java.awt.*;
import java.util.List;
import java.util.Stack;

public class EpidemicState extends GameState {
    @Override
    public void declareCabines(Player player, List<Point> infectedCabin) {
        if(gameController.checkInfectable(player, infectedCabin)){
            int size = infectedCabin.size();
            Ship ship = player.getShip();
            for(int i = 0; i < size; i++){
                Point currenPoint = infectedCabin.get(i);
                int x = (int) currenPoint.getX();
                int y = (int) currenPoint.getY();
                Cabine cabine = (Cabine) ship.getComponent(x, y);
                if(!cabine.isInfected()){
                    cabine.removeAstronaut(1);
                    cabine.infect();
                }
            }
        }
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
