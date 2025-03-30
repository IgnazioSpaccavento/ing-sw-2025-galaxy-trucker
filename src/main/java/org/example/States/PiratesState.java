package org.example.States;

import org.example.AdventureCard.Pirates;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PiratesState extends GameState {

    public void drawCard(Player player){}

    public void ready(Player player){}



    public void defendPirates(Player player, boolean defend){
        if(defend){
            if(controller.checkIfCanDefend())
                
        }
    }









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

    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}

    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){}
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

    public void goBack(Player player){}
    public void finishAction(Player player) {}
    public void landOnStation(Player player, boolean land){}
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
}
