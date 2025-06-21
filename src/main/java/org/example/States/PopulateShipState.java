package org.example.States;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.VitalSupport;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Player;

public class PopulateShipState extends GameState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    List<Player> playersReady = new ArrayList<>();

    public PopulateShipState(Game game){
        super(game);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void chooseCabine(Player player, Cabine cabin) {
        int x = 0, y = 0;
        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        for(MutablePair<Component, Point> pair : cabins){
            if(pair.getKey().equals(cabin)) {
                x = pair.getValue().x;
                y = pair.getValue().y;
            }
        }

        if ((!hasBrownVitalSupport(player, x, y) && !hasPurpleVitalSupport(player, x, y)) || cabin.getIsCentral()) {
            throw new IllegalArgumentException("You can't change the astronauts in this cabin");
        }
        if (cabin.getNumAstronauts() > 1){ //se c'erano astronauti
            if(hasBrownVitalSupport(player, x, y)) {
                cabin.addAlien(Color.BLACK);
            }
            else if (hasPurpleVitalSupport(player, x, y)){
                cabin.addAlien(Color.PINK);
            }
        } else { //se c'è un alieno
            if (cabin.hasBrownAlien()) {
                cabin.removeAlien();
                cabin.addAlien(Color.PINK);
            }
            else {
                cabin.removeAlien();
                cabin.setNumAstronauts(2);
            }
        }
        support.firePropertyChange(null, null, null);
    }

    private boolean hasBrownVitalSupport(Player player, int x, int y) {
        List<MutablePair<Component, Point>> list = player.getShip().getComponentType(VitalSupport.class);
        List<VitalSupport> brownVitalSupports = new ArrayList<>();
        for (MutablePair<Component, Point> pair : list) {
            VitalSupport vitalSupport = (VitalSupport) pair.getKey();
            if (vitalSupport.getAlienColor().equals(Color.BLACK)) {
                brownVitalSupports.add(vitalSupport);
            }
        }
        return brownVitalSupports.contains(player.getShip().getComponent(x, y + 1)) || brownVitalSupports.contains(player.getShip().getComponent(x + 1, y)) || brownVitalSupports.contains(player.getShip().getComponent(x, y + 1)) || brownVitalSupports.contains(player.getShip().getComponent(x, y - 1));
    }

    private boolean hasPurpleVitalSupport(Player player, int x, int y) {
        List<MutablePair<Component, Point>> list = player.getShip().getComponentType(VitalSupport.class);
        List<VitalSupport> purpleVitalSupports = new ArrayList<>();
        for (MutablePair<Component, Point> pair : list) {
            VitalSupport vitalSupport = (VitalSupport) pair.getKey();
            if (vitalSupport.getAlienColor().equals(Color.PINK)) {
                purpleVitalSupports.add(vitalSupport);
            }
        }
        return purpleVitalSupports.contains(player.getShip().getComponent(x, y + 1)) || purpleVitalSupports.contains(player.getShip().getComponent(x + 1, y)) || purpleVitalSupports.contains(player.getShip().getComponent(x, y + 1)) || purpleVitalSupports.contains(player.getShip().getComponent(x, y - 1));
    }

    @Override
    public void ready(Player player) {
        if (playersReady.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + " you are already ready");
        }
        playersReady.add(player);
        if (playersReady.size() == game.getNumPlayers()) {
            game.setNewGameState(new DrawCardState(game));
        }
        support.firePropertyChange(null, null, null);
    }

    @Override
    public String stateToString() {
        return "Populate Ship State";
    }

    @Override
    public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
        // PopulateShipState non ha informazioni specifiche da aggiungere allo snapshot
        // Implementazione di default vuota
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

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
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void takeBookedComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public String takeUncoveredComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}
}
