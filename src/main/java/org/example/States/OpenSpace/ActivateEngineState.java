package org.example.States.OpenSpace;

import org.example.Components.*;
import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.AdventureCard.*;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;

import java.awt.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

public class ActivateEngineState extends OpenSpaceState{
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final OpenSpace card;

    public ActivateEngineState(Game game, OpenSpace card){
        super(game);
        this.card = card;

        initReadyPlayer();
        initNumDoubleEngines(game.getRanking().size());
        initEnginePower(game.getRanking().size());
        initSelectedEngines(game.getRanking().size());

        for(int i = 0; i < game.getRanking().size(); i++){
            Player currentPlayer = game.getRanking().get(i).getKey();
            Ship ship = currentPlayer.getShip();
            List<MutablePair<Component, Point>> listOfSingleEngines = ship.getComponentType(SingleEngine.class);
            List<MutablePair<Component, Point>> listOfDoubleEngines = ship.getComponentType(DoubleEngine.class);

            setEnginePower(i, listOfSingleEngines.size());
            if(listOfDoubleEngines.isEmpty()){
                setReady(currentPlayer);
                setNumDoubleEngines(i, 0);
            }
            else setNumDoubleEngines(i, listOfDoubleEngines.size());

            List<MutablePair<Component, Point>> listOfBatteries = ship.getComponentType(BatteryComponent.class);
            if (getEnginePower(i) == 0 && (getNumDoubleEngines(i) == 0 || listOfBatteries.isEmpty())) {
                card.addEliminatedPlayer(currentPlayer);
            }
        }

        if(getReady().size() == game.getRanking().size()){
            game.stepForwardGroup(getEnginePower());
            card.nextState();
        }
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engine, BatteryComponent batteryComponent) {
        if(getReady().contains(player))
            throw new IllegalStateException("Already ready!");
        if(batteryComponent.getAvailability() <= 0)
            throw new IllegalStateException("Not enough batteries in this battery component");
        int playerIndex = game.getPlayerIndex(player);
        int availableDouble = getNumDoubleEngines(playerIndex);
        if(getSelectedEngines(playerIndex).contains(engine))
            throw new IllegalStateException("You have already activated this double engine");

        int currentPower = getEnginePower(playerIndex);
        setNumDoubleEngines(playerIndex, availableDouble-1);
        setEnginePower(playerIndex, currentPower+2);
        setSelectedEngines(playerIndex, engine);

        batteryComponent.removeBattery();
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent batteryComponent){
        if(getReady().contains(player))
            throw new IllegalStateException("Already ready!");
        int playerIndex = game.getPlayerIndex(player);
        List<DoubleEngine> selectedEngines = getSelectedEngines(playerIndex);
        if(!(selectedEngines.contains(engine)))
            throw new IllegalStateException("You didn't activate this engine");
        if(batteryComponent.getAvailableSpace() <= 0)
            throw new IllegalStateException("Not enough space in this battery component");

        int availableDouble = getNumDoubleEngines(playerIndex);
        int currentPower = getEnginePower(playerIndex);
        setNumDoubleEngines(playerIndex, availableDouble+1);
        setEnginePower(playerIndex, currentPower-2);
        batteryComponent.addBattery();
        getSelectedEngines(playerIndex).remove(engine);
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void ready(Player player) {
        if(getReady().contains(player))
            throw new IllegalStateException("Already ready!");

        setReady(player);
        if(getReady().size() == game.getRanking().size()){
            game.stepForwardGroup(getEnginePower());
            card.nextState();
        }
        support.firePropertyChange(null, null, null);
    }

    @Override
    public String stateToString(){
        return "Activate Engine";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {

    }

    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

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
    public void chooseEngineComponent(Player player, List<Point> engines) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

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
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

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

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

}
