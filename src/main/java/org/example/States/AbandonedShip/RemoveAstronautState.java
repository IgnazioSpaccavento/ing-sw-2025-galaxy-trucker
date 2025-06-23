package org.example.States.AbandonedShip;

import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.List;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;

public class RemoveAstronautState extends AbandonedShipState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private int astronautRemoved;
    private final HashMap<Cabine, Integer> tempAstronauts;

    public RemoveAstronautState(Game game, AbandonedShip card) {
        super(game);
        this.card = card;
        astronautRemoved = 0;
        tempAstronauts = new HashMap<>();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public String stateToString(){
        return "Remove Astronaut";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setAbandonedShipCard(cardData);
            }

            long endTime = System.currentTimeMillis();
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void ready(Player player) {
        if(!allowedToChoose(player, playerWhoChoose)){
            throw new IllegalArgumentException(player.getNickname() + " hasn't landed.");
        }

        if(astronautRemoved != card.getNumNeededAstronaut()) {
            throw new IllegalStateException(player.getNickname() + " hasn't removed enough astronauts.");
        }

        game.processPlayerAction(player.getNickname(), "confirmAstronautRemoval", () -> {
            for(Cabine c : tempAstronauts.keySet()) {
                c.removeAstronaut(tempAstronauts.get(c));
            }
            card.giveCredit(player);
            game.stepBack(player, card.getLostDays());

            game.fireTuiMessage(player.getNickname() + " has successfully completed the abandoned ship mission!");
            game.notifyAllViews("playerAction", player.getNickname(), "completedAbandonedShip",
                    player.getNickname() + " completed the abandoned ship mission");
        });

        game.forceSnapshotUpdate(player.getNickname(), "confirmAstronautRemoval");

        card.nextState();
        support.firePropertyChange("missionCompleted", null, player);
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine){
        if(!allowedToChoose(player, playerWhoChoose)){
            throw new IllegalArgumentException(player.getNickname() + " hasn't landed.");
        }
        game.processPlayerAction(player.getNickname(), "chooseCabine", () -> {
            if (!tempAstronauts.containsKey(cabine)) {
                tempAstronauts.put(cabine, 0);
            }

            if(cabine.getNumAstronauts() == tempAstronauts.get(cabine)) {
                astronautRemoved -= tempAstronauts.get(cabine);
                tempAstronauts.put(cabine, 0);
                game.fireTuiMessage(player.getNickname() + " reset astronaut removal from cabin");
            } else {
                astronautRemoved++;
                tempAstronauts.put(cabine, tempAstronauts.get(cabine) + 1);
                game.fireTuiMessage(player.getNickname() + " selected astronaut for removal from cabin");
            }
            game.notifyAllViews("playerAction", player.getNickname(), "chooseCabine", "Astronaut selection updated");
        });
        game.forceSnapshotUpdate(player.getNickname(), "chooseCabine");
        support.firePropertyChange("cabineChosen", null, cabine);
    }

    public int getAstronautRemoved() {
        return astronautRemoved;
    }

    public int getAstronautNeeded() {
        return card != null ? card.getNumNeededAstronaut() : 0;
    }

    public HashMap<Cabine, Integer> getTempAstronauts() {
        return new HashMap<>(tempAstronauts);
    }

    public boolean isRemovalComplete() {
        return card != null && astronautRemoved == card.getNumNeededAstronaut();
    }

    public Player getPlayerWhoChose() {
        if (playerWhoChoose >= 0 && playerWhoChoose < game.getRanking().size()) {
            return game.getRanking().get(playerWhoChoose).getKey();
        }
        return null;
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
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent)  {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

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
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }
}
