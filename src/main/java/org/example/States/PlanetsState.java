//package org.example.States;
//
//import org.example.AdventureCard.Planets;
//import org.example.Components.*;
//import org.example.Components.Component;
//import org.example.DataStructures.MutablePair;
//import org.example.Game;
//import org.example.GameController;
//import org.example.GameState;
//import org.example.Player;
//
//import javax.smartcardio.Card;
//import java.awt.*;
//import java.util.*;
//import java.util.List;
//
//public class PlanetsState extends GameState {
//    int currentPlayer;
//    List<Stack<String>> phases;
//    HashMap<Player, HashMap<Color, Integer>> choices;
//    private List<Player> playersReady;
//
//
//    public PlanetsState(Game game, GameController controller) {
//        super(game, controller);
//        int numPlayers = game.getRanking().size();
//        currentPlayer = 0;
//        phases = new ArrayList<>(numPlayers);
//        choices = new HashMap<>(numPlayers);
//        for (int i = 0; i < numPlayers; i++) {
//            phases.get(i).addAll(Arrays.asList("Choose planet", "Take cargo"));
//        }
//        playersReady = new ArrayList<>(numPlayers);
//    }
//
//    public void choosePlanet(Player player, int indexOfPlanet){
//        int indexOfPlayer = game.getPlayerIndex(player);
//        if(!phases.get(indexOfPlayer).equals("Choose planet")){
//            throw new IllegalStateException(player + ", you can't choose a planet now");
//        }
//        Planets card = (Planets) game.getDeck().peek();
//        if(indexOfPlanet > card.getCargoPlanet().size()){
//            throw new IllegalStateException(player + ", you have choice a not existing planet");
//        }
//        choices.put(player, card.getCargoPlanet().get(indexOfPlanet));
//        phases.get(indexOfPlayer).pop();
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
//    public void addCargo(Player player, Color color, CargoHold c){
//        int indexOfPlayer = game.getPlayerIndex(player);
//        HashMap<Color, Integer> cargo = choices.get(player);
//        Planets card = (Planets) game.getDeck().peek();
//        if(!phases.get(indexOfPlayer).equals("Take cargo")){
//            throw new IllegalStateException(player + ", you can't take a cargo now");
//        }
//        if(cargo.get(color) == 0){
//            throw new IllegalArgumentException(player + ", this cargo is not available for you");
//        }
//        if(!controller.checkAddCargo(player, color, c)){
//            throw new IllegalArgumentException(player + ", you can't add a cargo here");
//        }
//        cargo.put(color, cargo.get(color) - 1);
//        card.addCargo(player, color, c);
//    }
//
//    public void ready(Player player) {
//        if(this.playersReady.contains(player)){
//            throw new IllegalStateException(player.getNickname() + " is already ready");
//        }
//        this.playersReady.add(player);
//        if(this.playersReady.size() == game.getRanking().size()){
//            game.setNewGameState(new DrawCardState(game, controller));
//        }
//    }
//
//    public void drawCard(Player player){}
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
//    public void putComponent(Player player, Component component, int x, int y){}
//    public void declareCabines(Player player, List<Point> hitCabin){}
//    public void declareCannonPower(Player player){}
//    public void declareEnginePower(Player player, List<Point> engine){}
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
//    public void chooseEngineComponent(Player player, List<Point> engines){}
//    public void removeAstronaut(Player player, Cabine cabine){}
//    public void landToShip(Player player, boolean land){}
//
//    @Override
//    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {
//
//    }
//
//    public void declareSingleCannon(Player player, SingleCannon cannon) {}
//    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {}
//    public void declarePurpleAlien(Player player, Cabine cabine) {}
//    public void removeBattery(Player player, BatteryComponent battery) {}
//    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
//    public void chooseToAttack(Player player, boolean choice) {}
//    public void endCard(Player player) {}
//
//    public void goBack(Player player){}
//    public void finishAction(Player player) {}
//    public void landOnStation(Player player, boolean land){}
//    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
//
//}
