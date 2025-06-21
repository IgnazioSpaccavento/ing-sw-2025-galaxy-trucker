package org.example.States.Smugglers;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Smugglers;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;

import java.awt.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

public class DefeatSmugglersState extends SmugglersState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Smugglers card;
    private int removedBatteries;
    private int batteriesToRemove;
    private final List<Color> removedCargos;
    private final List<Color> cargoToRemove;
    private final int currentPlayer;

    public DefeatSmugglersState(Game game, Smugglers card, int currentPlayer, int lostCargo) {
        super(game);
        this.card = card;
        this.currentPlayer = currentPlayer;
        this.removedBatteries = 0;
        this.removedCargos = new ArrayList<>();
        this.cargoToRemove = game.getRanking().get(currentPlayer).getKey().getShip().getCargoToRemove(lostCargo);
        int availableBatteries = game.getRanking().get(currentPlayer).getKey().getShip().getNumBatteries();
        if (lostCargo - cargoToRemove.size() > availableBatteries) {
            this.batteriesToRemove = availableBatteries;
        } else {
            this.batteriesToRemove = lostCargo - cargoToRemove.size();
        }
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (!cargoToRemove.contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargo to remove");
        }
        if(!cargoHold.getCargo().contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargoHold");
        }
        cargoHold.removeCargo(color);
        removedCargos.add(color);
        cargoToRemove.remove(color);
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (!removedCargos.contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargo");
        }
        if(cargoHold.getAvailableSpace() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargoHold");
        }
        cargoHold.addCargo(color);
        removedCargos.remove(color);
        cargoToRemove.add(color);
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (batteriesToRemove == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you don't have to remove a battery");
        }
        if(battery.getAvailability() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }
        battery.removeBattery();
        removedBatteries++;
        batteriesToRemove--;
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void addBattery(Player player, BatteryComponent battery) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if(battery.getAvailability() == battery.getCapacity()) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }
        if (removedBatteries == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't retake a battery that isn't been removed");
        }
        battery.setAvailable(battery.getAvailability()+1);
        removedBatteries--;
        batteriesToRemove++;
        support.firePropertyChange(null, null, null);
    }


    @Override
    public void ready(Player player) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");
        if (batteriesToRemove != 0 || !cargoToRemove.isEmpty()) {
            throw new IllegalStateException(player.getNickname() + ", you didn't removed all cargos");
        }
        card.nextPlayer();
        support.firePropertyChange(null, null, null);
    }

    @Override
    public String stateToString(){
        return "Defeat Smugglers";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {

    }

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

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
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {throw new IllegalStateException("Wrong State");}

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
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }
}
