package org.example.States.CombatZone.ZoneTwo;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

public class RemoveCargoState extends CombatZoneState {
    HashMap<Color, Integer> cargoToRemove;
    Player playerWeak;
    HashMap<Color, Integer> cargoRemoved;
    List<BatteryComponent> batteryRemoved;
    int batteryToRemove;
    boolean cargoAllRemoved;

    public RemoveCargoState(Game game, CombatZone card) {
        super(game, card);
        setCargoHashMap();
        playerWeak = card.getPlayerTwo();
        cargoAllRemoved = checkIfCargoIsPresent();
        batteryRemoved = new ArrayList<>();
        batteryToRemove = card.getNumZoneTwo();
        for(Color c : cargoToRemove.keySet()){
            batteryToRemove -= cargoToRemove.get(c);
        }
    }

    private boolean checkIfCargoIsPresent() {
        boolean cargoFound = true;
        List<MutablePair<Component, Point>> cargoComponents = playerWeak.getShip().getComponentType(CargoHold.class);
        for(MutablePair<Component, Point> cargoComponent : cargoComponents) {
            CargoHold c = (CargoHold) cargoComponent.getKey();
            if(!c.getCargo().isEmpty()){
                cargoFound = false;
            }
        }
        return cargoFound;
    }

    private void setCargoHashMap() {
        cargoToRemove = new HashMap<>();
        List<Color> cargo = card.getCargoToRemove();
        for (Color c : cargo) {
            cargoToRemove.put(c, cargoToRemove.getOrDefault(c, 0) + 1);
        }
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + "aren't able to add cargo");
        }
        if(!cargoRemoved.containsKey(color)){
            throw new IllegalArgumentException(color + "aren't able to remove this color of cargo");
        }
        cargoRemoved.put(color, cargoRemoved.get(color) - 1);
        cargoHold.addCargo(color);
        cargoAllRemoved = false;
        for(BatteryComponent b : batteryRemoved){
            b.addBattery();
        }
        batteryRemoved.clear();
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + "aren't able to remove cargo");
        }
        if(!cargoHold.getCargo().contains(color)) {
            throw new IllegalArgumentException(color + "aren't able to remove this color of cargo from this Cargo Hold");
        }
        if(cargoAllRemoved) {
            throw new IllegalArgumentException(player.getNickname() + ", you have to remove batteries");
        }
        cargoRemoved.put(color, cargoRemoved.getOrDefault(color, 0) + 1);
        cargoHold.removeCargo(color);
        cargoAllRemoved = checkIfCargoIsPresent();
    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + "aren't able to remove cargo");
        }
        if(!cargoAllRemoved) {
            throw new IllegalArgumentException(player.getNickname() + ", you have to remove all cargo before");
        }
        batteryRemoved.add(battery);
        battery.removeBattery();
    }

    @Override
    public void ready(Player player) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't click ready now.");
        }
        for(Color c : cargoToRemove.keySet()) {
            if(!cargoRemoved.get(c).equals(cargoToRemove.get(c))) {
                throw new IllegalArgumentException(player.getNickname() + ", you haven't selected the exact number of " + c + " cargo.");
            }
        }
        if(batteryRemoved.size() != batteryToRemove) {
            throw new IllegalArgumentException();
        }
        card.nextState();
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {

    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {

    }

    @Override
    public void addBattery(Player player, BatteryComponent batteryComponent) {

    }

    @Override
    public void addCargo(Player player, Color color) {

    }

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {

    }

    @Override
    public void bookComponent(Player player) {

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
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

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
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent) {

    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {

    }

    @Override
    public void drawCard(Player player) {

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
    public void leaveComponent(Player player) {

    }

    @Override
    public void pass(Player player) {

    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        return List.of();
    }

    @Override
    public void putComponent(Player player, int x, int y) {

    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {

    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {

    }

    @Override
    public void shiftClockWise90(Player player) {

    }

    @Override
    public String stateToString() {
        return "";
    }

    @Override
    public void takeComponent(Player player) {

    }

    @Override
    public void takeBookedComponent(Player player, int index) {

    }

    @Override
    public void throwDices(Player player) {

    }
}
