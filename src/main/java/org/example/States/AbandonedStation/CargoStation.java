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
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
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
        if(!allowedToChoose(player, card.getCurrentLandingPlayer()))
            throw new IllegalStateException("Not your turn!");

        game.processPlayerAction(player.getNickname(), "finishCargoManagement", () -> {
            setLandingPlayer(-1);
            game.stepBack(player, card.getLostDays());

            game.fireTuiMessage(player.getNickname() + " finished cargo management and lost " + card.getLostDays() + " day(s)!");
            game.notifyAllViews("playerAction", player.getNickname(), "finishCargoManagement",
                    player.getNickname() + " finished cargo management, lost " + card.getLostDays() + " days");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "finishCargoManagement");
        support.firePropertyChange("cargoManagementFinished", null, player);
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

        game.processPlayerAction(player.getNickname(), "addCargo", () -> {
            cargoHold.addCargo(color);
            availableCargos.remove(color);

            String colorName = getColorName(color);
            game.fireTuiMessage(player.getNickname() + " added " + colorName + " cargo to cargo hold!");
            game.notifyAllViews("playerAction", player.getNickname(), "addCargo",
                    player.getNickname() + " added " + colorName + " cargo");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addCargo");
        support.firePropertyChange("cargoAdded", color, cargoHold);

    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        if(!allowedToChoose(player, getLandingPlayer())) {
            throw new IllegalStateException("Not your turn!");
        }
        if (!cargoHold.getCargo().contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + "The CargoHold that you selected don't contains that cargo");
        }

        game.processPlayerAction(player.getNickname(), "removeCargo", () -> {
            cargoHold.removeCargo(color);
            availableCargos.add(color);

            String colorName = getColorName(color);
            game.fireTuiMessage(player.getNickname() + " removed " + colorName + " cargo from cargo hold!");
            game.notifyAllViews("playerAction", player.getNickname(), "removeCargo",
                    player.getNickname() + " removed " + colorName + " cargo");
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeCargo");
        support.firePropertyChange("cargoRemoved", color, cargoHold);
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setAbandonedStationCard(cardData);
            }
            snapshot.setLandingPlayer(getCurrentPlayer());
            snapshot.setAvailableCargos(availableCargos);
            snapshot.setRanking(game.getRanking());
            Player currentPlayerObj = getCurrentPlayerObject();
            if (currentPlayerObj != null) {
                snapshot.setCurrentPlayer(currentPlayerObj);
            }

            if (availableCargos != null) {
                snapshot.setAvailableCargos(new java.util.ArrayList<>(availableCargos));
            }

        } catch (Exception e) {
            System.err.println("Errore nel popolare CargoStation snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Metodi pubblici per permettere alla View di ottenere informazioni sullo stato
    public int getCurrentPlayer() {
        return getLandingPlayer();
    }

    public Player getCurrentPlayerObject() {
        int currentPlayer = getCurrentPlayer();
        if (currentPlayer >= 0 && currentPlayer < game.getRanking().size()) {
            return game.getRanking().get(currentPlayer).getKey();
        }
        return null;
    }

    public boolean isPlayerTurn(Player player) {
        return allowedToChoose(player, getLandingPlayer());
    }

    public AbandonedStation getCard() {
        return card;
    }

    public List<Color> getAvailableCargos() {
        return availableCargos;
    }

    public boolean hasAvailableCargos() {
        return availableCargos != null && !availableCargos.isEmpty();
    }

    public int getAvailableCargoCount() {
        return availableCargos != null ? availableCargos.size() : 0;
    }

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.YELLOW)) return "Yellow";
        if (color.equals(Color.MAGENTA)) return "Purple";
        if (color.equals(Color.CYAN)) return "Cyan";
        if (color.equals(Color.ORANGE)) return "Orange";
        if (color.equals(Color.PINK)) return "Pink";
        return "Unknown";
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
