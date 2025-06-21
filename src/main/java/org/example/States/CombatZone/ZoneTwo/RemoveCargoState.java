package org.example.States.CombatZone.ZoneTwo;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

public class RemoveCargoState extends CombatZoneState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private HashMap<Color, Integer> cargoToRemove;
    private final Player playerWeak;
    public HashMap<Color, Integer> cargoRemoved;
    private final HashMap<BatteryComponent, Integer> batteryRemoved;
    private int batteryToRemove;
    public boolean cargoAllRemoved;

    public RemoveCargoState(Game game, CombatZone card) {
        super(game, card);
        setCargoHashMap();
        playerWeak = card.getPlayerTwo();
        cargoAllRemoved = checkIfCargoIsPresent();
        batteryRemoved = new HashMap<>();
        cargoRemoved = new HashMap<>();
        batteryToRemove = card.getNumZoneTwo();
        for(Color c : cargoToRemove.keySet()){
            batteryToRemove -= cargoToRemove.get(c);
        }
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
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
        for(BatteryComponent b : batteryRemoved.keySet()){
            b.addBattery(batteryRemoved.get(b));
        }
        batteryRemoved.clear();
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + "aren't able to remove cargo");
        }
        if(cargoAllRemoved) {
            throw new IllegalArgumentException(player.getNickname() + ", you have to remove batteries");
        }
        if(!cargoHold.getCargo().contains(color)) {
            throw new IllegalArgumentException(color + "aren't able to remove this color of cargo from this Cargo Hold");
        }
        cargoRemoved.put(color, cargoRemoved.getOrDefault(color, 0) + 1);
        cargoHold.removeCargo(color);
        cargoAllRemoved = checkIfCargoIsPresent();
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + "aren't able to remove cargo");
        }

        if(!cargoAllRemoved) {
            throw new IllegalArgumentException(player.getNickname() + ", you have to remove all cargo before");
        }

        boolean flag = false;

        List<MutablePair<Component, Point>> playerBattery = player.getShip().getComponentType(BatteryComponent.class);
        for(MutablePair<Component, Point> p : playerBattery){
            BatteryComponent b = (BatteryComponent) p.getKey();
            if(b.equals(battery)){
                flag = true;
            }
        }
        if(!flag){
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this battery");
        }

        flag = false;

        for(BatteryComponent b: batteryRemoved.keySet()){
            if(b.equals(battery)){
                if(batteryRemoved.get(b) == b.getAvailability()){
                    batteryRemoved.put(b, 0);
                }else{
                    batteryRemoved.put(b, batteryRemoved.get(b) + 1);
                }
                flag = true;
                break;
            }
        }
        if(!flag){
            batteryRemoved.put(battery, 1);
        }
        support.firePropertyChange(null, null, null);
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
        int lessBattery = 0;
        for(BatteryComponent b : batteryRemoved.keySet()){
            lessBattery += batteryRemoved.get(b);
        }
        if(lessBattery != batteryToRemove) {
            throw new IllegalArgumentException();
        }
        card.nextState();
        support.firePropertyChange(null, null, null);
    }

    @Override
    public String stateToString(){
        return "Remove Cargo State";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {

    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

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
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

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

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }
}
