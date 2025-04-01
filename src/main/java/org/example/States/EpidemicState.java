//package org.example.States;
//
//import org.example.Components.*;
//import org.example.Components.Component;
//import org.example.DataStructures.MutablePair;
//import org.example.Game;
//import org.example.GameController;
//import org.example.GameState;
//import org.example.Player;
//import org.example.Ship.Ship;
//
//import java.awt.*;
//import java.util.List;
//
//public class EpidemicState extends GameState {
//
//    public EpidemicState(Game game, GameController controller) {
//        super(game, controller);
//    }
//
//    @Override
//    public void declareCabines(Player player, List<Point> infectedCabin) {
//        if(controller.checkInfectable(player, infectedCabin)){
//            int size = infectedCabin.size();
//            Ship ship = player.getShip();
//            for(int i = 0; i < size; i++){
//                Point currenPoint = infectedCabin.get(i);
//                int x = (int) currenPoint.getX();
//                int y = (int) currenPoint.getY();
//                Cabine cabine = (Cabine) ship.getComponent(x, y);
//                if(!cabine.isInfected()){
//                    cabine.removeAstronaut(1);
//                    cabine.infect();
//                }
//            }
//        }
//    }
//
//    public void ready(Player player){}
//
//    @Override
//    public void goBack(Player player) {
//        System.out.println("Not the right time!");
//    }
//
//    @Override
//    public void finishAction(Player player) {
//        System.out.println("Not the right time!");
//    }
//
//    public void drawCard(Player player){}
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
//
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
//    @Override
//    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {
//        System.out.println("Not the right time!");
//    }
//    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}
//
//    @Override
//    public void landOnStation(Player player, boolean land) {
//        System.out.println("Not the right time!");
//    }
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
//    public void declareSingleCannon(Player player, SingleCannon cannon) {}
//    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {}
//    public void declarePurpleAlien(Player player, Cabine cabine) {}
//    public void removeBattery(Player player, BatteryComponent battery) {}
//    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
//    public void chooseToAttack(Player player, boolean choice) {}
//    public void endCard(Player player) {}
//}
