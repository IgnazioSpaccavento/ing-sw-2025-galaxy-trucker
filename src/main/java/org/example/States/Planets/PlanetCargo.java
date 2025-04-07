package org.example.States.Planets;

import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

import java.awt.*;
import java.util.List;

public class PlanetCargo extends PlanetsState{

    public PlanetCargo(Game game) {
        super(game);
    }

    @Override
    public void ready(Player player) {
        /*if(!allowedToChoose(player, landingPlayer))
            throw new IllegalStateException("Not your turn!");
        */
//        game.stepBack(player, card.getLostDays());
//        card.nextState();
    }

    @Override
    public void addCargo(Player player, int indexChosenCargo, Point component) {
//        if(!allowedToChoose(player, landingPlayer))
//            throw new IllegalStateException("Not your turn!");
//        CargoHold c = (CargoHold) player.getShip().getComponent(component.x, component.y);
//        if(availableCargos.get(indexChosenCargo) != null){
//            Color chosenCargo = availableCargos.get(indexChosenCargo);
//
//            if(chosenCargo != Color.RED && c.getAvailableSpace() > 0){
//                c.addCargo(indexChosenCargo, chosenCargo);
//                availableCargos.add(indexChosenCargo, null);
//                chosenCargosList.add(chosenCargo);
//            }
//            else if(chosenCargo == Color.RED && c.getSpecial() && c.getAvailableSpace() > 0){
//                c.addCargo(indexChosenCargo, chosenCargo);
//                availableCargos.add(indexChosenCargo, null);
//                chosenCargosList.add(chosenCargo);
//            }
//            else System.out.println("Try again!");
//        }

    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {
//        if(!allowedToChoose(player, landingPlayer))
//            throw new IllegalStateException("Not your turn!");
//
//        // Removal:
//        if(cargoHold1.equals(cargoHold2))
//            cargoHold1.removeCargo(indexCargo1);
//
//        // Redistribution:
//        Color chosenCargo1 = cargoHold1.getCargo(indexCargo1);
//        Color chosenCargo2 = cargoHold2.getCargo(indexCargo2);
//        Color temp = chosenCargo2;
//        cargoHold2.addCargo(indexCargo2, chosenCargo1);
//        cargoHold1.addCargo(indexCargo1, chosenCargo2);
    }


    @Override
    public void activate(Player player, Point coordinates) {

    }

    @Override
    public void addAstronaut(Player player, Point component) {

    }

    @Override
    public void addBattery(Player player, Point component) {

    }

    @Override
    public void addCargo(Player player, Color color, Point component) {

    }

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void addBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void bookComponent(Player player, int idComponent) {

    }

    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {

    }

    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {

    }

    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {

    }

    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {

    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {

    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {

    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {

    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {

    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {

    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {

    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {

    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {

    }

    @Override
    public void declareCannonPower(Player player) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, Point component) {

    }

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {

    }

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {

    }

    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {

    }

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, Point component) {

    }

    @Override
    public void drawCard(Player player) {

    }

    @Override
    public void endCard(Player player) {

    }

    @Override
    public void endState(Player player) {

    }

    @Override
    public void finishAction(Player player) {

    }

    @Override
    public void goBack(Player player) {

    }

    @Override
    public void land(Player player) {

    }

    @Override
    public void landOnStation(Player player, boolean land) {

    }

    @Override
    public void landToShip(Player player, boolean land) {

    }

    @Override
    public void pass(Player player) {

    }

    @Override
    public void pickDeck(Player player, int deckIndex) {

    }

    @Override
    public void putComponent(Player player, int x, int y, int idComponent) {

    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {

    }

    @Override
    public void removeAstronaut(Player player, List<MutablePair<Point, Integer>> astronaut) {

    }

    @Override
    public void removeAstronaut(Player player, Point component) {

    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void removeBattery(Player player, Point component) {

    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void removeCargo(Player player, Color color, Point component) {

    }

    @Override
    public void selectSmooth(Player player, Point coordinates) {

    }

    @Override
    public void shiftClockWise90(Player player, int idComponent) {

    }

    @Override
    public void takeComponent(Player player, int idComponent) {

    }

    @Override
    public void throwDices(Player player) {

    }

    @Override
    public void uncoverComponent(Player player, int idComponent) {

    }
}
