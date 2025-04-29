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

        for(int i = 0; i < game.getRanking().size(); i++) {
            Player player = game.getRanking().get(i).getKey();
            battery.put(player, new ArrayList<>());
            cannon.put(player, new ArrayList<>());
            power.put(player, 0.0);
        }

        for(int i = 0; i < game.getRanking().size(); i++) {
            Player player = game.getRanking().get(i).getKey();
            List<MutablePair<Component, Point>> singleCannons = player.getShip().getComponentType(SingleCannon.class);
            for(MutablePair<Component, Point> p : singleCannons){
                if(p.getKey().getFront() == ConnectionType.FUNCTION){
                    power.put(player, power.get(player) + 1);
                }else{
                    power.put(player, power.get(player) + 0.5);
                }
            }
            if(player.getShip().getComponentType(DoubleCannon.class).isEmpty()){
                ready.add(player);
            }
        }

        if(ready.size() == game.getRanking().size()){
            if(currentZone == 1){
                card.setPlayerOne(getLessCannonPower());
            }else{
                card.setPlayerThree(getLessCannonPower());
            }
            card.nextState();
        }
    }

    @Override
    public void addBattery(Player player, BatteryComponent batteryComponent) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add battery when you are ready");
        }

        boolean flag = false;

        List<MutablePair<Component, Point>> playerBattery = player.getShip().getComponentType(BatteryComponent.class);
        for(MutablePair<Component, Point> p : playerBattery){
            BatteryComponent b = (BatteryComponent) p.getKey();
            if(b.equals(batteryComponent)){
                flag = true;
            }
        }
        if(!flag){
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this battery");
        }

        flag = false;

        List<MutablePair<BatteryComponent, Integer>> batterys = battery.get(player);
        for(MutablePair<BatteryComponent, Integer> b: batterys){
            if(b.getKey().equals(batteryComponent)){
                if(b.getValue() == b.getKey().getAvailability()){
                    b.setValue(0);
                }else{
                    b.setValue(b.getValue() + 1);
                }
                flag = true;
                break;
            }
        }
        if(!flag){
            batterys.add(new MutablePair<BatteryComponent, Integer>(batteryComponent, 1));
        }
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannonComponent) {
        if(ready.contains(player)){
            throw new IllegalArgumentException(player.getNickname() + ", you can't add Double Cannon when you are ready");
        }

        boolean flag = false;

        List<MutablePair<Component, Point>> playerCannon = player.getShip().getComponentType(DoubleCannon.class);
        for(MutablePair<Component, Point> p : playerCannon){
            DoubleCannon c = (DoubleCannon) p.getKey();
            if(c.equals(cannonComponent)){
                flag = true;
                break;
            }
        }
        if(!flag){
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this battery");
        }

        flag = false;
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
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {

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
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {

    }

    public void bookComponent(Player player, int idComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBrownAlien(Player player, Cabine chosenCabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}


    @Override
    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCannonPower(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishAction(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void goBack(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void land(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void landOnStation(Player player, boolean land) {throw new IllegalStateException("Wrong State");}

    @Override
    public void landToShip(Player player, boolean land) {throw new IllegalStateException("Wrong State");}

    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        return List.of();
    }

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void putComponent(Player player, int x, int y) {

    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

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

    public void shiftClockWise90(Player player, int idComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void endState(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}
}
