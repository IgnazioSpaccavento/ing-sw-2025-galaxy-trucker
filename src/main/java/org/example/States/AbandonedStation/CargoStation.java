package org.example.States.AbandonedStation;

import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

import org.example.AdventureCard.AbandonedStation;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.Player;

/**
 * In this State, the player can perform actions on the Cargo Holds (removing, redistributing, adding cargos)
 */
public class CargoStation extends AbandonedStationState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final AbandonedStation card;
    private final List<Color> availableCargos;

    public CargoStation(Game game, AbandonedStation card, List<Color> availableCargos){
        super(game);
        this.card = card;
        this.availableCargos = availableCargos;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void ready(Player player) {
        if(!allowedToChoose(player, getLandingPlayer()))
            throw new IllegalStateException("Not your turn!");
        setLandingPlayer(-1);
        game.stepBack(player, card.getLostDays());
        card.nextState();
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        if(!allowedToChoose(player, getLandingPlayer()))
            throw new IllegalStateException("Not your turn!");

        if (color.equals(Color.RED) && !cargoHold.getSpecial()) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargoHold");
        }
        if (cargoHold.getCargo().size() == cargoHold.getSize()) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select an available cargoHold");
        }
        if (!availableCargos.contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct color");
        }
        cargoHold.addCargo(color);
        availableCargos.remove(color);
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        if(!allowedToChoose(player, getLandingPlayer())) {
            throw new IllegalStateException("Not your turn!");
        }
        if (!cargoHold.getCargo().contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + "The CargoHold that you selected don't contains that cargo");
        }
        cargoHold.removeCargo(color);
        availableCargos.add(color);
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public String stateToString(){
        return "Cargo Station";
    }

    @Override
    public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
        if (card != null) {
            org.example.Network.DTO.AdventureCardData cardData = org.example.Network.DTO.AdventureCardDataFactory.createAdventureCardData(card);
            snapshot.setAbandonedStationCard(cardData);
        }
    }

    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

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
