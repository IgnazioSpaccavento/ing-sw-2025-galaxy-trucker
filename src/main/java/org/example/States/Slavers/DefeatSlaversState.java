package org.example.States.Slavers;

import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Slavers;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;

public class DefeatSlaversState extends SlaversState{
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final int lostAstronauts;
    private final Slavers card;
    private int removedAstronauts = 0;
    private final int currentPlayer;

    public DefeatSlaversState(Game game, Slavers card, int currentPlayer, int lostAstronauts) {
        super(game);
        this.card = card;
        this.currentPlayer = currentPlayer;
        this.lostAstronauts = lostAstronauts;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void removeAstronaut(Player player, Cabine cabin) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if(cabin.getNumAstronauts() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct Cabin");
        }
        cabin.removeAstronaut(1);
        removedAstronauts++;
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if(cabin.getNumAstronauts() == 2) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct Cabin");
        }
        if (removedAstronauts == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't retake astronauts that you didn't removed");
        }
        cabin.setNumAstronauts(cabin.getNumAstronauts() + 1);
        removedAstronauts--;
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void ready(Player player) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if ((removedAstronauts != lostAstronauts)) {
            throw new IllegalStateException(player.getNickname() + ", you didn't removed all astronauts");
        }
        card.nextPlayer();
        support.firePropertyChange(null, null, null);
    }

    @Override
    public String stateToString(){
        return "Defeat Slavers";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        if (card != null) {
            org.example.Network.DTO.AdventureCardData cardData = org.example.Network.DTO.AdventureCardDataFactory.createAdventureCardData(card);
            snapshot.setSlaversCard(cardData);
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
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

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

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

}
