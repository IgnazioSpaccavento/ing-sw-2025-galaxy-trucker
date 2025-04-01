//package org.example.States;
//
//import org.example.Components.*;
//import org.example.Components.Cabine;
//import org.example.Components.Component;
//import org.example.DataStructures.MutablePair;
//import org.example.Components.CargoHold;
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
//public class GameStartState extends GameState {
//
//    public GameStartState(Game game) {
//        super(game);
//    }
//
//    @Override
//    public void ready(Player player){}
//    @Override
//    public void drawCard(Player player){}
//    @Override
//    public void goBack(Player player) {}
//    @Override
//    public void finishAction(Player player) {}
//    @Override
//    public void putComponent(Player player, int x, int y, int idComponent) {}
//    @Override
//    public void takeComponent(Player player, int idComponent) {}
//    @Override
//    public void bookComponent(Player player, int idComponent) {}
//    @Override
//    public void uncoverComponent(Player player, int idComponent) {}
//    @Override
//    public void pickDeck(Player player, int deckIndex) {}
//    @Override
//    public void useShield(Player player, Point coordinates) {}
//    @Override
//    public void shiftClockWise90(Player player, int idComponent) {}
//
//    public void selectSmooth(Player player, Point coordinates) {}
//    @Override
//    public void chooseToLand(Player player, boolean land) {}
//    @Override
//    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {}
//    @Override
//    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
//    @Override
//    public void declareCannonPower(Player player){}
//
//    @Override
//    public void declareEnginePower(Player player, List<Point> engine) {
//
//    }
//
//    @Override
//    public void chooseCargoToAdd(Player player, Color cargo) {}
//    @Override
//    public void landOnStation(Player player, boolean land) {}
//
//    @Override
//    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {
//
//    }
//
//    @Override
//    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {
//
//    }
//
//    @Override
//    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {
//
//    }
//
//    @Override
//    public void chooseEngineComponent(Player player, List<Point> engines) {
//
//    }
//
//    @Override
//    public void declareSingleCannon(Player player, SingleCannon cannon) {
//
//    }
//
//    @Override
//    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {
//
//    }
//
//    @Override
//    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {
//
//    }
//
//    public void removeAstronaut(Player player, Cabine cabine){}
//    public void landToShip(Player player, boolean land){}
//
//    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){}
//    @Override
//    public void choosePlanet(Player player, int indexOfPlanet){}
//    @Override
//    public void chooseSingleEngine(Player player, SingleEngine singleEngine) {}
//    @Override
//    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {}
//    @Override
//    public void chooseBrownAlien(Player player, Cabine chosenCabine) {}
//    @Override
//    public void addCargo(Player player, Color color, CargoHold c){}
//    @Override
//    public void declarePurpleAlien(Player player, Cabine cabine) {}
//    @Override
//    public void removeBattery(Player player, BatteryComponent battery) {}
//    @Override
//    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
//    @Override
//    public void chooseToAttack(Player player, boolean choice) {}
//    @Override
//    public void endCard(Player player) {}
//}
