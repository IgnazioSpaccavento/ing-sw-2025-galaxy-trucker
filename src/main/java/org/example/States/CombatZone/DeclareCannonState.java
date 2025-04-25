package org.example.States.CombatZone;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Player;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DeclareCannonState extends CombatZoneState {
    HashMap<Player, List<MutablePair<BatteryComponent, Integer>>> battery;
    HashMap<Player, List<DoubleCannon>> cannon;
    HashMap<Player, Double> power;
    List<Player> ready;
    int currentZone;


    public DeclareCannonState(Game game, CombatZone card, int currentZone) {
        super(game, card);
        ready = new ArrayList<>();
        cannon = new HashMap<>();
        power = new HashMap<>();
        battery = new HashMap<>();
        this.currentZone = currentZone;
        for(int i = 0; i<game.getRanking().size(); i++) {
            Player player = game.getRanking().get(i).getKey();
            List<MutablePair<Component, Point>> singleCannons = player.getShip().getComponentType(SingleCannon.class);
            for(MutablePair<Component, Point> p : singleCannons){
                if(p.getKey().getFront() == ConnectionType.FUNCTION){
                    power.put(player, power.get(player)+1);
                }else{
                    power.put(player, power.get(player)+0.5);
                }
            }
            if(player.getShip().getComponentType(DoubleCannon.class).isEmpty()){
                ready.add(player);
            }
        }
    }

    @Override
    public void addBattery(Player player, BatteryComponent batteryComponent) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add battery when you are ready");
        }
        boolean flag = false;
        List<MutablePair<BatteryComponent, Integer>> batterys = battery.get(player);
        for(MutablePair<BatteryComponent, Integer> b: batterys){
            if(b.getKey().equals(batteryComponent)){
                b.setValue(b.getValue()+1);
                flag = true;
            }
        }
        if(!flag){
            batterys.add(new MutablePair<BatteryComponent, Integer>(batteryComponent, 1));
        }
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannonComponent) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add Double Cannon when you are ready");
        }
        boolean flag = false;
        List<DoubleCannon> cannons = cannon.get(player);
        for(DoubleCannon d: cannons){
            if(cannonComponent.equals(d)){
                flag = true;
                if(cannonComponent.getFront() == ConnectionType.FUNCTION){
                    power.put(player, power.get(player) - 2);
                }else{
                    power.put(player, power.get(player) - 1);
                }
                cannons.remove(d);
                break;
            }
        }
        if(!flag){
            if(cannonComponent.getFront() == ConnectionType.FUNCTION){
                power.put(player, power.get(player) + 2);
            }else{
                power.put(player, power.get(player) + 1);
            }
            cannons.add(cannonComponent);
        }
    }

    @Override
    public void ready(Player player) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you are already ready");
        }
        if(battery.get(player).size() != cannon.get(player).size()){
            throw new IllegalStateException(player.getNickname() + ", you don't have selected the same number of batteries and Double cannons");
        }
        ready.add(player);
        if(ready.size() == game.getRanking().size()){
            if(currentZone == 1){
                card.setPlayerOne(getLessCannonPower());
            }else{
                card.setPlayerThree(getLessCannonPower());
            }
            card.nextState();
        }
    }

    private Player getLessCannonPower() {
        Double min = Double.MAX_VALUE;
        Player result = null;
        for(int i = 0; i<game.getRanking().size(); i++){
            if(min > power.get(game.getRanking().get(i).getKey())){
                min = power.get(game.getRanking().get(i).getKey());
                result = game.getRanking().get(i).getKey();
            }
        }
        return result;
    }

    @Override
    public String stateToString(){
        return "Declare Cannon";
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {

    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {

    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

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
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {

    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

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
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {

    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        throw new IllegalStateException("Wrong state!");
    }

    @Override
    public void putComponent(Player player, int x, int y) {

    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {

    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {

    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {

    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {

    }

    @Override
    public void shiftClockWise90(Player player) {

    }

    @Override
    public void takeComponent(Player player) {

    }

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwDices(Player player) {

    }
}
