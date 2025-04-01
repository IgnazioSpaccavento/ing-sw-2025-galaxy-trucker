//package org.example.States;
//
//import org.example.AdventureCard.AdventureCard;
//import org.example.Components.*;
//import org.example.DataStructures.MutablePair;
//import org.example.Game;
//import org.example.GameState;
//import org.example.Player;
//
//import java.awt.*;
//import java.util.HashMap;
//import java.util.List;
//
//public class SelectAstronautState extends GameState {
//    private int currentPlayerIndex;
//    private int selected;
//    private HashMap<Cabine, Integer> astronautSelected;
//    private final int numNeededAstronaut;
//    private AdventureCard card;
//
//    public SelectAstronautState(Game game, AdventureCard card, int numNeededAstronaut){
//        super(game);
//        this.currentPlayerIndex = 0;
//        selected = 0;
//        astronautSelected = new HashMap<>();
//        this.numNeededAstronaut = numNeededAstronaut;
//        this.card = card;
//    }
//
//    public void ready(Player player){
//        if(game.getRanking().get(currentPlayerIndex).equals(player)){
//            card.nextState();
//        }
//    }
//
//    public void pass(Player player){
//        if(game.getRanking().get(currentPlayerIndex).equals(player)){
//            currentPlayerIndex++;
//            astronautSelected.clear();
//            selected = 0;
//        }
//        else throw new IllegalArgumentException("GAy");
//    }
//
//    public void selectAstronaut(Player player, Cabine cabine){
//        if(!game.getRanking().get(currentPlayerIndex).equals(player))
//            throw new IllegalArgumentException("GAy");
//
//        if(selected == numNeededAstronaut){
//            throw new IllegalArgumentException("gay");
//        }
//        if(cabine.getNumAstronauts() == astronautSelected.get(cabine)){
//            throw new IllegalArgumentException("Gay");
//        }
//        astronautSelected.put(cabine, astronautSelected.get(cabine) + 1);
//    }
//
//    public void deselectAstronaut(Player player, Cabine cabine){
//
//    }
//
//    @Override
//    public void drawCard(Player player) {
//
//    }
//
//    @Override
//    public void goBack(Player player) {
//
//    }
//
//    @Override
//    public void finishAction(Player player) {
//
//    }
//
//    @Override
//    public void choosePlanet(Player player, int indexOfPlanet) {
//
//    }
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
//    public void declareEnginePower(Player player, List<Point> engine) {
//
//    }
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
//    public void addCargo(Player player, Color color, CargoHold c) {
//
//    }
//
//    @Override
//    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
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
//    public void declarePurpleAlien(Player player, Cabine cabine) {
//
//    }
//
//    @Override
//    public void removeBattery(Player player, BatteryComponent battery) {
//
//    }
//
//    @Override
//    public void chooseToAttack(Player player, boolean choice) {
//
//    }
//
//    @Override
//    public void endCard(Player player) {
//
//    }
//}
