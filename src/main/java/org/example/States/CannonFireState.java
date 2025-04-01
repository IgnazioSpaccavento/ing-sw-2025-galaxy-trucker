//package org.example.States;
//
//import org.example.AdventureCard.ExternalAttack.CannonFire;
//import org.example.AdventureCard.Pirates;
//import org.example.Components.*;
//import org.example.Components.Component;
//import org.example.DataStructures.MutablePair;
//import org.example.Game;
//import org.example.GameController;
//import org.example.GameState;
//import org.example.Player;
//
//
//import java.awt.*;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Stack;
//
//public class CannonFireState extends GameState {
//
//    private Stack<String> phases;
//    List<Player> players;
//    private int currentPlayer;
//    private int currentCannonFire;
//    private List<Player> playersReady;
//    private int dices;
//
//    //igna: andrebbe passato solo game e controller
//    public CannonFireState(Game game, GameController controller, List<Player> defeatedPlayers) {
//        super(game, controller);
//        this.phases = new Stack<>();
//        phases.addAll(Arrays.asList("Dices", "Defense"));
//        this.players = defeatedPlayers;
//        this.currentPlayer = 0;
//        this.currentCannonFire = 0;
//        playersReady = new ArrayList<>();
//    }
//
//    public void throwDices(Player player) {
//        if(!phases.peek().equals("Dices")){
//            throw new IllegalStateException(player.getNickname() + ", you can't declare cannon power now");
//        }
//        Player p = game.getRanking().getFirst().getKey();
//        if(!p.equals(player)) {
//            throw new IllegalStateException(player.getNickname() + " you can't throw dices");
//        }
//        dices = 1; //tiro dadi
//        phases.pop();
//    }
//
//    public void declareShield(Player player, Shield shield, BatteryComponent battery) {
//        if(!phases.peek().equals("Defense")){
//            throw new IllegalStateException(player.getNickname() + ", you can't declare use shield now");
//        }
//        Player p = game.getRanking().get(currentPlayer).getKey();
//        if(!p.equals(player)) {
//            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
//        }
//        if(!controller.checkBattery(player, battery)) {
//            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
//        }
//        Pirates card = (Pirates) game.getDeck().peek();
//        CannonFire fire = card.getCannonFire().get(currentCannonFire);
//        /*if (!(shield.getDir1().equals(fire.getDirection()) || shield.getDir2().equals(fire.getDirection()))) {
//            throw new IllegalArgumentException(player.getNickname() + ", wrong shield direction");
//        }*/
//        card.removeBattery(player, battery);
//        if (currentPlayer == players.size()) {
//            currentCannonFire++;
//        }
//        else {
//            currentPlayer++;
//        }
//    }
//
//    public void ready(Player player) {
//        if (!phases.isEmpty()) {
//            throw new IllegalStateException(player.getNickname() + " card didn't finished");
//        }
//        if(this.playersReady.contains(player)){
//            throw new IllegalStateException(player.getNickname() + " is already ready");
//        }
//        this.playersReady.add(player);
//        if(this.playersReady.size() == game.getRanking().size()){
//            game.setNewGameState(new DrawCardState(game, controller));
//        }
//    }
//
//
//    public void drawCard(Player player){}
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
//    @Override
//    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {
//
//    }
//
//    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
//
//    @Override
//    public void declareCannonPower(Player player) {
//
//    }
//
//    public void declareEnginePower(Player player, java.util.List<Point> engine){}
//
//    @Override
//    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {}
//
//    @Override
//    public void chooseToLand(Player player, boolean land) {}
//
//    @Override
//    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {}
//
//    @Override
//    public void chooseCargoToAdd(Player player, Color cargo) {}
//
//    @Override
//    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {}
//
//    @Override
//    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {}
//
//    public void chooseEngineComponent(Player player, java.util.List<Point> engines){}
//
//    public void removeAstronaut(Player player, Cabine cabine){}{}
//    public void landToShip(Player player, boolean land){}
//
//    @Override
//    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {
//
//    }
//
//    @Override
//    public void landOnStation(Player player, boolean land) {}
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
//
//}
