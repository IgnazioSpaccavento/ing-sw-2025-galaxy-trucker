//package org.example.States;
//
//import org.example.AdventureCard.AbandonedStation;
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
//import java.util.Stack;
//
//
//public class AbandonedStationState extends GameState {
//    // Class fields:
//    int currentPlayerIndex;
//    int chosenAstros;
//    Player readyPlayer;
//    List<Color> chosenCargos;
//    Stack<String> phases;
//
//    // Constructor:
//    public AbandonedStationState(Game game, GameController controller) {
//        super(game, controller);
//        this.currentPlayerIndex = 0;
//        this.chosenAstros = 0;
//        this.chosenCargos = new ArrayList<>();
//        this.phases = new Stack<>();
//        AbandonedStation card = (AbandonedStation) game.getDeck().peek();
//        List<Color> cargoOnStation = card.getCargoList();
//        phases.push("Choose cargo");
//        phases.push("Choose astros");
//        phases.push("Land");
//    }
//
//    @Override
//    public void ready(Player player){
//        if(player.equals(readyPlayer))
//            game.setNewGameState(new DrawCardState(game, controller));
//    }
//
//    @Override
//    public void chooseToLand(Player player, boolean land) {
//        if (!(phases.peek().equals("Land"))) {
//            System.out.println("Not the right time!");
//            return;
//        }
//        AbandonedStation card = (AbandonedStation) game.getDeck().peek();
//        if (controller.allowedToChoose(player, currentPlayerIndex)) {
//            if (land) {
//                if(controller.checkEnoughAstronauts(player, card.getNeededAstros())){
//                    System.out.println("Let's land!");
//                    phases.pop();
//                } else{
//                    System.out.println("You don't have enough astros!");
//                    currentPlayerIndex++;
//                }
//            } else currentPlayerIndex++;
//        } else System.out.println("Not your turn!");
//    }
//
//    @Override
//    public void chooseCabineComponent(Player player, Cabine cabine, int chosen){
//        if(!(phases.peek().equals("Choose astros"))) {
//            System.out.println("Not the right time!");
//            return;
//        }
//        AbandonedStation card = (AbandonedStation) game.getDeck().peek();
//        if(controller.allowedToChoose(player, currentPlayerIndex)){
//            if(controller.checkAstronaut(player, cabine, chosen)){
//                this.chosenAstros += chosen;
//                System.out.println(this.chosenAstros + "/" + card.getNeededAstros() + " astros declared!");
//                if(this.chosenAstros == card.getNeededAstros())
//                    phases.pop();
//            }
//        }
//        else System.out.println("Not your turn!");
//    }
//
//    @Override
//    public void chooseCargoToAdd(Player player, Color cargo){
//        if (!phases.peek().equals("Choose cargo")) {
//            System.out.println("Not the right time!");
//            return;
//        }
//        AbandonedStation card = (AbandonedStation) game.getDeck().peek();
//        if(card.getCargoList().isEmpty()){
//            System.out.println("No more cargos!");
//            return;
//        }
//        if(controller.allowedToChoose(player, currentPlayerIndex)){
//            List<Color> cargoOnStation = card.getCargoList();
//            if(controller.checkCargoMatch(cargo, cargoOnStation)){
//                System.out.println(cargo.toString() + " cargo chosen!");
//                cargoOnStation.remove(cargo);
//                this.chosenCargos.add(cargo);
//            }
//        }
//        else System.out.println("Not your turn!");
//    }
//
//    @Override
//    public void addCargo(Player player, Color cargo, CargoHold cargoHold) {
//        if (!phases.peek().equals("Choose cargo")) {
//            System.out.println("Not the right time!");
//            return;
//        }
//        if(controller.allowedToChoose(player, currentPlayerIndex)){
//            if(controller.checkCargoMatch(cargo, chosenCargos)){
//                if(controller.checkAddCargo(player, cargo, cargoHold)){
//                    cargoHold.addCargo(cargo);
//                    chosenCargos.remove(cargo);
//                    if(chosenCargos.isEmpty())
//                        phases.pop();
//                } else System.out.println("Try Again!");
//            } else System.out.println("Try Again!");
//        } else System.out.println("Not your turn!");
//    }
//
//    @Override
//    public void removeCargo(Player player, Color cargo, CargoHold cargoHold) {
//        if (!phases.peek().equals("Choose cargo")) {
//            System.out.println("Not the right time!");
//            return;
//        }
//
//        List<Color> cargosOnComponent = cargoHold.getCargoList();
//        if(controller.checkCargoPresent(cargo, cargoHold)){
//            cargoHold.removeCargo(cargo);
//        }
//    }
//
//
//    /////////////////////////////////////////////////////////////////////////////////////////////////////////
//
//    @Override
//    public void goBack(Player player){}
//    @Override
//    public void finishAction(Player player){}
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
//    public void useShield(Player player, Point coordinates) {}
//    @Override
//    public void selectSmooth(Player player, Point coordinates) {}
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
//    public void landOnStation(Player player, boolean land) {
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
//    public void removeAstronaut(Player player, Cabine cabine){}
//
//    @Override
//    public void landToShip(Player player, boolean land) {
//
//    }
//
//    @Override
//    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {
//
//    }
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
//    public void chooseToAttack(Player player, boolean choice) {}
//    @Override
//    public void endCard(Player player) {}
//}
//
