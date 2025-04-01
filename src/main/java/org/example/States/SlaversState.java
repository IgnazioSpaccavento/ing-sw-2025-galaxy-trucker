//package org.example.States;
//
//import org.example.AdventureCard.Slavers;
//import org.example.AdventureCard.Smugglers;
//import org.example.Components.*;
//import org.example.Components.Component;
//import org.example.DataStructures.MutablePair;
//import org.example.EnumerationType.ConnectionType;
//import org.example.Game;
//import org.example.GameController;
//import org.example.GameState;
//import org.example.Player;
//
//import java.awt.*;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Stack;
//
//public class SlaversState extends GameState {
//
//    private Stack<String> phases;
//    private int currentPlayer;
//    int removedAstronauts;
//    double cannonPower;
//    private List<Player> playersReady;
//
//    public SlaversState(Game game) {
//        super(game);
//        this.phases = new Stack<>();
//        phases.add("Declare Cannon Power");
//        this.currentPlayer = 0;
//        playersReady = new ArrayList<>();
//    }
//
//    public void declareSingleCannon(Player player, SingleCannon cannon) {
//        if(!phases.peek().equals("Declare Cannon Power")){
//            throw new IllegalStateException(player.getNickname() + ", you can't declare cannon power now");
//        }
//        Player p = game.getRanking().get(currentPlayer).getKey();
//        if(!p.equals(player)) {
//            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
//        }
//        if (cannon.getFront() == ConnectionType.FUNCTION) {
//            cannonPower++;
//        } else {
//            cannonPower += 0.5;
//        }
//    }
//
//    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {
//        if(!phases.peek().equals("Declare Cannon Power")){
//            throw new IllegalStateException(player.getNickname() + ", you can't declare cannon power now");
//        }
//        Player p = game.getRanking().get(currentPlayer).getKey();
//        if(!p.equals(player)) {
//            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
//        }
//        if(!controller.checkBattery(player, battery)) {
//            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
//        }
//        if (cannon.getFront() == ConnectionType.FUNCTION) {
//            cannonPower += 2;
//        } else {
//            cannonPower++;
//        }
//    }
//
//    public void declarePurpleAlien(Player player, Cabine cabine) {
//        if(!phases.peek().equals("Declare Cannon Power")){
//            throw new IllegalStateException(player.getNickname() + ", you can't declare cannon power now");
//        }
//        Player p = game.getRanking().get(currentPlayer).getKey();
//        if(!p.equals(player)) {
//            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
//        }
//        if(!cabine.hasPurpleAlien()) {
//            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cabine");
//        }
//        cannonPower += 2;
//    }
//
//    // funzione quando ha finito di dichiarare la potenza di fuoco :
//    public void declareCannonPower(Player player) {
//        if(!phases.peek().equals("Declare Cannon Power")){
//            throw new IllegalStateException(player.getNickname() + ", you can't declare cannon power now");
//        }
//        Player p = game.getRanking().get(currentPlayer).getKey();
//        if(!p.equals(player)) {
//            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
//        }
//        Slavers card = (Slavers) game.getDeck().peek();
//        if (cannonPower > card.getCannonStrength()) {
//            phases.pop();
//            phases.add("Choose To Attack");
//        } else if (cannonPower < card.getCannonStrength()) {
//            phases.pop();
//            phases.add("Defeat");
//        }
//    }
//
//    public void chooseToAttack(Player player, boolean choice) {
//        int indexOfPlayer = game.getPlayerIndex(player);
//        if(!phases.peek().equals("Choose To Attack")){
//            throw new IllegalStateException(player.getNickname() + ", you can't choose to attack now");
//        }
//        phases.pop();
//        phases.add("Victory");
//        if (choice) {
//            Slavers card = (Slavers) game.getDeck().peek();
//            card.stepBack(indexOfPlayer, game.getRanking());
//            card.giveCredit(player);
//        }
//    }
//
//    public void removeAstronaut(Player player, Cabine cabine) {
//        if(!phases.peek().equals("Defeat")){
//            throw new IllegalStateException(player.getNickname() + ", you can't declare remove astronaut now");
//        }
//        if(!controller.checkAstronaut(player, cabine)) {
//            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct Cabin");
//        }
//        Slavers card = (Slavers) game.getDeck().peek();
//        card.removeAstronaut(player, cabine);
//        removedAstronauts++;
//    }
//
//    public void endCard(Player player) {
//        if (!(phases.peek().equals("Defeat") || phases.peek().equals("Victory"))) {
//            throw new IllegalStateException(player.getNickname() + ", you can't end your turn now");
//        }
//        Slavers card = (Slavers) game.getDeck().peek();
//        phases.pop();
//        if (phases.peek().equals("Defeat")) {
//            if ((removedAstronauts != card.getNumLostAstronauts())) {
//                throw new IllegalStateException(player.getNickname() + ", you didn't removed all astronauts");
//            }
//            if (currentPlayer < game.getRanking().size()) {
//                phases.add("Declare Cannon Power");
//                removedAstronauts = 0;
//                currentPlayer++;
//            }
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
//    public void putComponent(Player player, int x, int y, int idComponent) {
//
//    }
//
//
//    public void declareCabines(Player player, java.util.List<Point> hitCabin){}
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
//    public void removeBattery(Player player, BatteryComponent battery) {}
//    public void removeCargo(Player player, Color color, CargoHold cargoHold) {}
//
//    public void goBack(Player player){}
//    public void finishAction(Player player) {}
//    public void landOnStation(Player player, boolean land){}
//    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents){}
//}
