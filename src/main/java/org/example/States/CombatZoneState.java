//package org.example.States;
//
//import org.example.Components.*;
//import org.example.Components.Component;
//import org.example.DataStructures.MutablePair;
//import org.example.Game;
//import org.example.GameController;
//import org.example.GameState;
//import org.example.Player;
//
//import java.awt.*;
//import java.util.List;
//
//public class CombatZoneState extends GameState {
//
//    public CombatZoneState(Game game, GameController controller) {
//        super(game, controller);
//    }
//
//    public void drawCard(Player player){}
//
//    public void ready(Player player){}
//
//    //Ship Making Phase:
//    public void takeComponent(Player player, Component component){}
//    public void bookComponent(Player player, Component component){}
//
//    @Override
//    public void putComponent(Player player, int x, int y, int idComponent) {
//
//    }
//
//    @Override
//    public void shiftClockWise90(Player player, int idComponent) {
//
//    }
//
//    @Override
//    public void takeComponent(Player player, int idComponent) {
//
//    }
//
//    @Override
//    public void bookComponent(Player player, int idComponent) {
//
//    }
//
//    @Override
//    public void uncoverComponent(Player player, int idComponent) {
//
//    }
//
//    @Override
//    public void pickDeck(Player player, int deckIndex) {
//
//    }
//
//    @Override
//    public void useShield(Player player, Point coordinates) {
//
//    }
//
//    @Override
//    public void selectSmooth(Player player, Point coordinates) {
//
//    }
//
//    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
//    public void declareCannonPower(Player player){}
//    public void declareEnginePower(Player player, java.util.List<Point> engine){}
//
//    @Override
//    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {
//
//    }
//
//    @Override
//    public void chooseToLand(Player player, boolean land) {
//
//    }
//
//    @Override
//    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {
//
//    }
//
//    @Override
//    public void chooseCargoToAdd(Player player, Color cargo) {
//
//    }
//
//    @Override
//    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {
//
//    }
//
//    @Override
//    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {
//
//    }
//
//    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}
//
//    public void removeAstronaut(Player player, Cabine cabine){}
//    public void landToShip(Player player, boolean land){}
//
//    @Override
//    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {
//
//    }
//
//    public void choosePlanet(Player player, int indexOfPlanet){}
//
//    @Override
//    public void chooseSingleEngine(Player player, SingleEngine singleEngine) {
//
//    }
//
//    @Override
//    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {
//
//    }
//
//    @Override
//    public void chooseBrownAlien(Player player, Cabine chosenCabine) {
//
//    }
//
//    public void addCargo(Player player, Color color, CargoHold c){}
//
//    @Override
//    public void goBack(Player player) {}
//
//    @Override
//    public void finishAction(Player player) {}
//
//    @Override
//    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
//
//    public void landOnStation(Player player, boolean land){}
//
//    public void declareSingleCannon(Player player, SingleCannon cannon) {}
//    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {}
//    public void declarePurpleAlien(Player player, Cabine cabine) {}
//    public void removeBattery(Player player, BatteryComponent battery) {}
//    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
//    public void chooseToAttack(Player player, boolean choice) {}
//    public void endCard(Player player) {}
//}