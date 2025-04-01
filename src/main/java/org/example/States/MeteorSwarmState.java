//package org.example.States;
//
//import org.example.AdventureCard.ExternalAttack.Meteor;
//import org.example.AdventureCard.MeteorSwarm;
//import org.example.Components.Cabine;
//import org.example.Components.CargoHold;
//import org.example.Components.*;
//import org.example.DataStructures.MutablePair;
//import org.example.EnumerationType.Dimension;
//import org.example.Game;
//import org.example.GameController;
//import org.example.GameState;
//import org.example.Player;
//import org.example.Ship.Ship;
//
//import java.awt.*;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Stack;
//
//public class MeteorSwarmState extends GameState {
//    List<Stack<String>> phases;
//    List<Player> readyPlayers;
//    int meteorIndex;
//
//
//    public MeteorSwarmState(Game game, GameController controller) {
//        super(game, controller);
//        MeteorSwarm card = (MeteorSwarm) game.getDeck().peek();
//        List<Meteor> meteors = card.getMeteorList();
//        int size = meteors.size();
//        readyPlayers = new ArrayList<>();
//        phases = new Stack<>();
//        meteorIndex = 0;
//
//        for(int i = 0; i < game.getRanking().size(); i++) {
//            for (int j = size - 1; j >= 0; j--) {
//                if (meteors.get(i).getDimension() == Dimension.BIG) {
//                    phases.get(i).push("Choose Battery Component");
//                    phases.get(i).push("Defend Big");
//                }
//                if (meteors.get(j).getDimension() == Dimension.SMALL) {
//                    phases.get(i).push("Choose Battery Component");
//                    phases.get(i).push("Defend Small");
//                }
//            }
//        }
//    }
//
//    @Override
//    public void ready(Player player) {
//        int indexPlayer = game.getPlayerIndex(player);
//        if(phases.get(indexPlayer).isEmpty())
//            readyPlayers.add(indexPlayer, player);
//        else System.out.println("You still haven't completed all the phases!");
//    }
//
//    @Override
//    public void useShield(Player player, Point coordinates){
//        int indexPlayer = game.getPlayerIndex(player);
//        if(!phases.get(indexPlayer).peek().equals("Defend Small")){
//            System.out.println("Not the right time!");
//            return;
//        }
//        int x = (int) coordinates.getX();
//        int y = (int) coordinates.getY();
//        Ship ship = player.getShip();
//        Shield shield = (Shield) ship.getComponent(x, y);
//    }
//
//    @Override
//    public void selectSmooth(Player player, Point coordinates){
//
//    }
//
//    @Override
//    public void declareSingleCannon(Player player, SingleCannon cannon) {}
//    @Override
//    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {}
//
//
//    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//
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
//    @Override
//    public void drawCard(Player player){}
//    @Override
//    public void putComponent(Player player, int x, int y, int idComponent) {}
//    @Override
//    public void shiftClockWise90(Player player, int idComponent) {}
//    @Override
//    public void takeComponent(Player player, int idComponent) {}
//    @Override
//    public void bookComponent(Player player, int idComponent) {}
//    @Override
//    public void uncoverComponent(Player player, int idComponent) {}
//    @Override
//    public void pickDeck(Player player, int deckIndex) {}
//    @Override
//    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
//    @Override
//    public void declareCannonPower(Player player){}
//    @Override
//    public void declareEnginePower(Player player, java.util.List<Point> engine){}
//    @Override
//    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {}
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
//    public void chooseCargoToAdd(Player player, Color cargo) {}
//    @Override
//    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {}
//    @Override
//    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {}
//    @Override
//    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}
//    @Override
//    public void removeAstronaut(Player player, Cabine cabine){}
//    @Override
//    public void landToShip(Player player, boolean land){}
//
//    @Override
//    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {
//
//    }
//
//    @Override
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
//    @Override
//    public void addCargo(Player player, Color color, CargoHold c){}
//    @Override
//    public void goBack(Player player){}
//    @Override
//    public void finishAction(Player player) {}
//    @Override
//    public void landOnStation(Player player, boolean land){}
//    @Override
//    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
//}
