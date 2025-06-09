package org.example.States.AbandonedShip;


import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Player;

public class LandShip extends AbandonedShipState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    int currentPlayer;
    List<Player> passPlayer;

    public LandShip(Game game, AbandonedShip card) {
        super(game);
        currentPlayer = -1;
        passPlayer = new ArrayList<>();
        this.card = card;
        playerWhoChoose = -1;
        moveToNextPlayer();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public String stateToString(){
        return "Land Ship";
    }

    @Override
    public void ready(Player player) {
        if(passPlayer.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + " has already passed.");
        }

        if(!allowedToChoose(player, currentPlayer)){
            throw new IllegalArgumentException(player.getNickname() + " is not your turn.");
        }

        playerWhoChoose = game.getPlayerIndex(player);

        setNextState();
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void pass(Player player) {
        int playerIndex = game.getPlayerIndex(player);
        if (game.getPlayerIndex(player) == playerWhoChoose) {
            throw new IllegalArgumentException(player.getNickname() + ", you have already chosen.");
        }

        if(playerIndex < currentPlayer) {
            throw new IllegalArgumentException(player.getNickname() + ", you have already choose.");
        }

        if(passPlayer.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + ", you have already passed.");
        }

        passPlayer.add(player);

        if(allowedToChoose(player, currentPlayer)) {
            moveToNextPlayer();
        }

        if (currentPlayer == game.getRanking().size()) {
            setNextState();
        }
        support.firePropertyChange(null, null, null);
    }

    private void moveToNextPlayer() {
       do{
            currentPlayer++;
            if(currentPlayer >= game.getRanking().size()) {
                break;
            }
        } while (passPlayer.contains(game.getRanking().get(currentPlayer).getKey())
                || game.getRanking().get(currentPlayer).getKey().getShip().getNumAstronaut() < card.getNumNeededAstronaut());
    }

    private void setNextState(){
        RemoveAstronautState removeAstronaut = new RemoveAstronautState(game, card);
        if(playerWhoChoose != -1) {
            removeAstronaut.setPlayerWhoChoose(playerWhoChoose);
            Deque<GameState> phases = card.getPhases();
            phases.addFirst(removeAstronaut);
            card.setPhases(phases);
            card.playCard(game);
        }
        card.nextState();
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addBattery(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareCannonPower(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareEnginePower(Player player, List<Point> engine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        throw new IllegalStateException("Wrong state!");
    }

    @Override
    public void putComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void shiftClockWise90(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwDices(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public String printBookedComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public String printTookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public String printUncoveredComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }
}
