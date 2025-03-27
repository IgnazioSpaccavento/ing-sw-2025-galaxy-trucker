package org.example.States;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Direction;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;


import java.awt.*;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Dimension.*;
import static org.example.EnumerationType.Direction.*;

public class CannonFireState extends GameState {


    @Override
    public void drawCard(Player player) {

    }

    @Override
    public void goBack(Player player) {

    }

    @Override
    public void finishAction(Player player) {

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

    }

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {

    }

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {

    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {

    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstro) {

    }

    @Override
    public void landOnStation(Player player, boolean land) {

    }
}
