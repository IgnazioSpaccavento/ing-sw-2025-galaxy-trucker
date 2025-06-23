package org.example.States.Smugglers;

import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Smugglers;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Player;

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
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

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
    public void chooseBattery(Player player, BatteryComponent battery) {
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
        if (card != null) {
            org.example.Network.DTO.AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
            snapshot.setSmugglersCard(cardData);
        }
    }

    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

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
