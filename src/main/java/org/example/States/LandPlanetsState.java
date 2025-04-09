//package org.example.States;
//
//import org.example.Components.*;
//import org.example.DataStructures.MutablePair;
//import org.example.Game;
//import org.example.GameState;
//import org.example.Player;
//
//import java.awt.*;
//import java.util.List;
//
//<<<<<<<< HEAD:src/main/java/org/example/States/LandPlanetsState.java
//public class LandPlanetsState extends GameState {
//
//    public LandPlanetsState(Game game) {
//========
//public class NoActionState extends GameState{
//
//    public NoActionState(Game game) {
//>>>>>>>> origin/greta:src/main/java/org/example/States/NoActionState.java
//        super(game);
//    }
//
//    @Override
//    public void activate(Player player, Point coordinates) //da eliminare
//    {
//
//    }
//
//    @Override
//    public void activate(Player player, BatteryComponent battery) {
//
//    }
//
//    @Override
//    public void addAstronaut(Player player, Cabine cabin) {
//
//    }
//
//    @Override
//    public void addBattery(Player player, Point component) {
//
//    }
//
//    @Override
//    public void addCargo(Player player, Color color, CargoHold cargoHold) {
//
//    }
//
//    @Override
//    public void addCargo(Player player, int indexChosen, CargoHold cargoHold) {
//
//    }
//
//    @Override
//    public void addCargos(Player player, java.util.List<MutablePair<Point, Color>> addedCargo) {
//
//    }
//
//    @Override
//    public void addBattery(Player player, BatteryComponent battery) {
//
//    }
//
//    @Override
//    public void bookComponent(Player player, int idComponent) {
//
//    }
//
//    @Override
//    public void chooseBatteryComponent(Player player, java.util.List<MutablePair<Point, Integer>> batteryComponents) {
//
//    }
//
//    @Override
//<<<<<<<< HEAD:src/main/java/org/example/States/LandPlanetsState.java
//========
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
//    public void endState(Player player) {
//
//    }
//
//    @Override
//    public void throwDices(Player player) {
//
//    }
//
//    @Override
//    public void selectSmooth(Player player, Point coordinates) {
//
//    }
//
//    @Override
//    public void declareCabines(Player player, java.util.List<Point> hitCabin) {
//
//    }
//
//    @Override
//    public void ready(Player player){}
//
//    @Override
//    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {
//
//    }
//
//    @Override
//    public void removeCargo(Player player, Color color, Point component) {
//
//    }
//
//    @Override
//    public void removeAstronaut(Player player, Point component) {
//
//    }
//
//    @Override
//    public void choosePlanet(Player player, int indexOfPlanet){}
//
//    @Override
//    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {
//
//    }
//
//    @Override
//    public void chooseEngineComponent(Player player, java.util.List<Point> engines) {
//
//    }
//
//    @Override
//>>>>>>>> origin/greta:src/main/java/org/example/States/NoActionState.java
//    public void chooseBrownAlien(Player player, Cabine chosenCabine) {
//
//    }
//
//    @Override
//    public void chooseCabine(Player player, Cabine cabine, int chosen) {
//
//    }
//
//    @Override
//    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {
//
//    }
//
//    @Override
//    public void chooseCabineComponent(Player player, java.util.List<MutablePair<Point, Integer>> chosenCabAndAstros) {
//
//    }
//
//    @Override
//    public void chooseCargoHoldComponent(Player player, java.util.List<Point> cargoHolds) {
//
//    }
//
//    @Override
//    public void chooseCargoToAdd(Player player, Color cargo) {
//
//    }
//
//    @Override
//    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {
//
//    }
//
//    @Override
//    public void chooseEngineComponent(Player player, List<Point> engines) {
//
//    }
//
//    @Override
//    public void choosePlanet(Player player, int indexOfPlanet) {
//
//    }
//
//    @Override
//    public void chooseToAttack(Player player, boolean choice) {
//
//    }
//
//    @Override
//    public void declareCabines(Player player, List<Point> hitCabin) {
//
//    }
//
//    @Override
//    public void declareCannonPower(Player player) {
//
//    }
//
//    @Override
//    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {
//
//    }
//
//    @Override
//    public void declareEnginePower(Player player, List<Point> engine) {
//
//    }
//
//    @Override
//    public void declarePurpleAlien(Player player, Cabine cabine) {
//
//    }
//
//    @Override
//    public void declareSingleCannon(Player player, SingleCannon cannon) {
//
//    }
//
//    @Override
//    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {
//
//    }
//
//    @Override
//    public void drawCard(Player player) {
//
//    }
//
//    @Override
//    public void endCard(Player player) {
//
//    }
//
//    @Override
//    public void endState(Player player) {
//
//    }
//
//    @Override
//    public void finishAction(Player player) {
//
//    }
//
//    @Override
//    public void goBack(Player player) {
//
//    }
//
//    @Override
//    public void land(Player player) {
//
//    }
//
//    @Override
//    public void landOnStation(Player player, boolean land) {
//
//    }
//
//    @Override
//    public void landToShip(Player player, boolean land) {
//
//    }
//
//    @Override
//    public void pass(Player player) {
//
//    }
//
//    @Override
//    public void pickDeck(Player player, int deckIndex) {
//
//    }
//
//    @Override
//    public void putComponent(Player player, int x, int y, int idComponent) {
//
//    }
//
//    @Override
//    public void ready(Player player) {
//
//    }
//
//    @Override
//    public void removeAstronaut(Player player, Cabine cabine) {
//
//    }
//
//    @Override
//    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {
//
//    }
//
//    @Override
//    public void removeBattery(Player player, BatteryComponent battery) {
//
//    }
//
//    @Override
//    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
//
//    }
//
//    @Override
//    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {
//
//    }
//
//    @Override
//    public void selectSmooth(Player player, Point coordinates) {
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
//    public void throwDices(Player player) {
//
//    }
//
//    @Override
//    public void uncoverComponent(Player player, int idComponent) {
//
//    }
//
//
//    public void endCard(Player player) {}
//}
