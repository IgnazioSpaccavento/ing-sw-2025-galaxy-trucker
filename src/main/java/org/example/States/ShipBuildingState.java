//package org.example.States;
//
//import org.example.AdventureCard.AdventureCard;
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
//import java.util.ArrayList;
//import java.util.List;
//
//public class ShipBuildingState extends GameState {
//    private List<Component> allTheComponents;
//    private List<List<AdventureCard>> smallDeck;
//
//    public ShipBuildingState(Game game) {
//        super(game);
//        this.allTheComponents = new ArrayList<>();
//        this.smallDeck = new ArrayList<>();
//    }
//
//    @Override
//    public void goBack(Player player) {}
//
//    @Override
//    public void finishAction(Player player) {}
//
//    @Override
//    public void putComponent(Player player, int x, int y, int idComponent) {
//        Ship currentShip = player.getShip();
//        Component component = allTheComponents.get(idComponent);
//        boolean inFrontOfCannonEngine = controller.checkIfInFrontOfCannonEngine(player, x, y);
//        boolean putable = controller.checkPutableComponent(player, x, y, component);
//        boolean compatible = controller.checkLinkagesCompatibility(player, x, y, component);
//        if(inFrontOfCannonEngine) {
//            if (putable) {
//                if (compatible)
//                    currentShip.putComponent(x, y, component);
//                else System.out.println("Try again!");
//            } else System.out.println("Try again!");
//        }else System.out.println("Try again!");
//    }
//
//    @Override
//    public void shiftClockWise90(Player player, int idComponent) {
//        Component comp = this.allTheComponents.get(idComponent);
//        comp.shiftClockWise90();
//    }
//
//    @Override
//    public void takeComponent(Player player, int idComponent) {
//        Component component = allTheComponents.get(idComponent);
//        // Show component
//    }
//
//    @Override
//    public void bookComponent(Player player, int idComponent) {
//        if(controller.bookable(player)){
//            Component component = allTheComponents.get(idComponent);
//            player.getShip().bookComponent(idComponent);
//        }
//    }
//
//    @Override
//    public void uncoverComponent(Player player, int idComponent){
//        allTheComponents.get(idComponent).discoverComponent();
//    }
//
//    @Override
//    public void pickDeck(Player player, int deckIndex) {
//        List<AdventureCard> selectedSmallDeck = smallDeck.get(deckIndex);
//        /*
//        Show mini deck;
//         */
//    }
//
//    @Override
//    public void useShield(Player player, Point coordinates) {}
//    @Override
//    public void selectSmooth(Player player, Point coordinates) {}
//    @Override
//    public void declareCabines(Player player, List<Point> hitCabin) {}
//    @Override
//    public void drawCard(Player player){}
//    @Override
//    public void chooseToLand(Player player, boolean land) {}
//    @Override
//    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {}
//    @Override
//    public void chooseCargoToAdd(Player player, Color cargo) {}
//
//    @Override
//    public void addCargo(Player player, Color color, CargoHold c) {}
//
//    @Override
//    public void declareEnginePower(Player player, List<Point> engine) {}
//
//    @Override
//    public void landOnStation(Player player, boolean land) {}
//
//    @Override
//    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {}
//
//    @Override
//    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {}
//
//    @Override
//    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {}
//
//    @Override
//    public void chooseEngineComponent(Player player, List<Point> engines) {}
//
//    public void declareCannonPower(Player player){}
//    @Override
//    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut){}
//
//    @Override
//    public void ready(Player player) {}
//
//    @Override
//    public void choosePlanet(Player player, int indexOfPlanet){}
//    @Override
//    public void chooseSingleEngine(Player player, SingleEngine singleEngine) {}
//    @Override
//    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {}
//    @Override
//    public void chooseBrownAlien(Player player, Cabine chosenCabine) {}
//    @Override
//    public void declarePurpleAlien(Player player, Cabine cabine) {}
//    @Override
//    public void removeBattery(Player player, BatteryComponent battery) {}
//    @Override
//    public void removeAstronaut(Player player, Cabine cabine) {}
//
//    public void chooseToAttack(Player player, boolean choice) {}
//
//    @Override
//    public void endCard(Player player) {}
//
//    @Override
//    public void landToShip(Player player, boolean land) {
//
//    }
//
//    @Override
//    public void declareSingleCannon(Player player, SingleCannon cannon) {}
//
//    @Override
//    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {}
//
//    @Override
//    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {}
//
//    @Override
//    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
//}
