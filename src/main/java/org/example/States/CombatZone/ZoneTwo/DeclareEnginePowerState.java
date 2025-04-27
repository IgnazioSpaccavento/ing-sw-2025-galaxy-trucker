package org.example.States.CombatZone.ZoneTwo;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DeclareEnginePowerState extends CombatZoneState {
    HashMap<Player, List<MutablePair<BatteryComponent, Integer>>> battery;
    HashMap<Player, List<DoubleEngine>> engine;
    HashMap<Player, Double> power;
    List<Player> ready;

    public DeclareEnginePowerState(Game game, CombatZone card) {
        super(game, card);
        ready = new ArrayList<>();
        engine = new HashMap<>();
        power = new HashMap<>();
        battery = new HashMap<>();
        for(int i = 0; i<game.getRanking().size(); i++) {
            Player player = game.getRanking().get(i).getKey();
            power.put(player, 0.0);
            engine.put(player, new ArrayList<>());
            battery.put(player, new ArrayList<>());
            List<MutablePair<Component, Point>> singleEngine = player.getShip().getComponentType(SingleEngine.class);
            for(MutablePair<Component, Point> p : singleEngine){
                if(p.getKey().getFront() == ConnectionType.FUNCTION){
                    power.put(player, power.get(player)+1);
                }else{
                    power.put(player, power.get(player)+0.5);
                }
            }
            if(player.getShip().getComponentType(DoubleEngine.class).isEmpty()){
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
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add Double Engine when you are ready");
        }
        boolean flag = false;
        List<DoubleEngine> engines = engine.get(player);
        for(DoubleEngine d: engines){
            if(engineComponent.equals(d)){
                flag = true;
                if(engineComponent.getFront() == ConnectionType.FUNCTION){
                    power.put(player, power.get(player) - 2);
                }else{
                    power.put(player, power.get(player) - 1);
                }
                engines.remove(d);
                break;
            }
        }
        if(!flag){
            if(engineComponent.getFront() == ConnectionType.FUNCTION){
                power.put(player, power.get(player) + 2);
            }else{
                power.put(player, power.get(player) + 1);
            }
            engines.add(engineComponent);
        }
    }

    @Override
    public void ready(Player player) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", ou are already ready");
        }
        if(battery.get(player).size() != engine.get(player).size()){
            throw new IllegalStateException(player.getNickname() + ", you don't have selected the same number of batteries and Double engine");
        }
        ready.add(player);
        if(ready.size() == game.getRanking().size()){
            card.setPlayerTwo(getLessEnginePower());
            card.nextState();
        }
    }

    private Player getLessEnginePower() {
        Double min = Double.MAX_VALUE;
        Player result = null;
        
        for(int i = 0; i < game.getRanking().size(); i++){
            Player player = game.getRanking().get(i).getKey();
            Double currentPower = power.get(player);
            
            if(currentPower < min){
                min = currentPower;
                result = player;
            }
        }
        return result;
    }

    @Override
    public String stateToString(){
        return "Declare Engine Power";
    }

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void declareCabines(Player player, List<Point> hitCabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCannonPower(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declarePurpleAlien(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareSingleCannon(Player player, SingleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {throw new IllegalStateException("Wrong State");}

    @Override
    public void drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void endState(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}
}
