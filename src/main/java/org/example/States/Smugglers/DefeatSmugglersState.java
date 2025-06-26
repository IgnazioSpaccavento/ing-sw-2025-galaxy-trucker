package org.example.States.Smugglers;

import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Smugglers;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

public class DefeatSmugglersState extends SmugglersState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Smugglers card;
    private int removedBatteries;
    private int batteriesToRemove;
    private final List<Color> removedCargos;
    private final List<Color> cargoToRemove;
    private final int currentPlayer;
    private int lostDays;
    private int credit;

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

        game.processPlayerAction(player.getNickname(), "removeCargo", () -> {
            cargoHold.removeCargo(color);
            removedCargos.add(color);
            cargoToRemove.remove(color);

            game.fireTuiMessage(player.getNickname() + " removed " + getColorName(color) + " cargo as victory spoils");
            game.notifyAllViews("playerAction", player.getNickname(), "removeCargo",
                    "Cargo " + getColorName(color) + " removed from hold");
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeCargo");
        support.firePropertyChange("cargoRemoved", null, color);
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

        game.processPlayerAction(player.getNickname(), "addCargo", () -> {
            cargoHold.addCargo(color);
            removedCargos.remove(color);
            cargoToRemove.add(color);

            game.fireTuiMessage(player.getNickname() + " added back " + getColorName(color) + " cargo");
            game.notifyAllViews("playerAction", player.getNickname(), "addCargo",
                    "Cargo " + getColorName(color) + " added back to hold");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addCargo");
        support.firePropertyChange("cargoAdded", null, color);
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

        game.processPlayerAction(player.getNickname(), "removeBattery", () -> {
            battery.removeBattery();
            removedBatteries++;
            batteriesToRemove--;

            game.fireTuiMessage(player.getNickname() + " removed battery unit as victory spoils");
            game.notifyAllViews("playerAction", player.getNickname(), "removeBattery", "Battery unit removed");
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeBattery");
        support.firePropertyChange("batteryRemoved", null, battery);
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

        game.processPlayerAction(player.getNickname(), "addBattery", () -> {
            battery.setAvailable(battery.getAvailability() + 1);
            removedBatteries--;
            batteriesToRemove++;

            game.fireTuiMessage(player.getNickname() + " restored battery unit");
            game.notifyAllViews("playerAction", player.getNickname(), "addBattery", "Battery unit restored");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addBattery");
        support.firePropertyChange("batteryAdded", null, battery);
    }

    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] DefeatSmugglersState.ready called for " + player.getNickname());
        try {
            if(!allowedToChoose(player, currentPlayer))
                throw new IllegalStateException("Not your turn!");
            if (batteriesToRemove != 0 || !cargoToRemove.isEmpty()) {
                throw new IllegalStateException(player.getNickname() + ", you didn't removed all required cargo and batteries");
            }

            game.processPlayerAction(player.getNickname(), "confirmSpoils", () -> {
                game.fireTuiMessage(player.getNickname() + " confirmed victory spoils distribution");
                System.out.println("[SERVER] Calling card.nextState() in DefeatSmugglersState");
                card.nextPlayer();
                System.out.println("[SERVER] card.nextState() called, new state: " + game.getCurrState().stateToString());
            });

            game.forceSnapshotUpdate(player.getNickname(), "confirmSpoils");
            support.firePropertyChange("spoilsConfirmed", null, player);
        } catch (Exception e) {
            System.out.println("[SERVER] Exception in DefeatSmugglersState.ready: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public String stateToString(){
        return "Defeat Smugglers";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        snapshot.setStateName(stateToString());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);
            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setSmugglersCard(cardData);
            }
            snapshot.setLostDays(getLostDays());
            snapshot.setCredit(getCredit());
            
            // Aggiungo i dati del giocatore corrente e ranking
            Player currentPlayerObj = getCurrentPlayerObject();
            if (currentPlayerObj != null) {
                snapshot.setCurrentPlayer(currentPlayerObj);
            }
            snapshot.setCurrentPlayerIndex(currentPlayer);
            snapshot.setRanking(game.getRanking());
            
            // Aggiungo i dati specifici per la gestione dei bottini
            snapshot.setCargoToRemove(cargoToRemove);
            snapshot.setRemovedCargos(removedCargos);
            snapshot.setBatteriesToRemove(batteriesToRemove);
            snapshot.setRemovedBatteries(removedBatteries);

            // Aggiungo i dati di tutti i giocatori per la vista TUI
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: DefeatSmugglersState snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare DefeatSmugglersState snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public Player getCurrentPlayerObject() {
        if (currentPlayer >= 0 && currentPlayer < game.getRanking().size()) {
            return game.getRanking().get(currentPlayer).getKey();
        }
        return null;
    }

    public boolean isPlayerTurn(Player player) {
        return allowedToChoose(player, currentPlayer);
    }

    public Smugglers getCard() {
        return card;
    }

    public int getRemovedBatteries() {
        return removedBatteries;
    }

    public int getBatteriesToRemove() {
        return batteriesToRemove;
    }

    public List<Color> getRemovedCargos() {
        return new ArrayList<>(removedCargos);
    }

    public List<Color> getCargoToRemove() {
        return new ArrayList<>(cargoToRemove);
    }

    // Helper per ottenere il nome del colore
    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.YELLOW)) return "Yellow";
        if (color.equals(Color.WHITE)) return "White";
        if (color.equals(Color.BLACK)) return "Black";
        return "Unknown";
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
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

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

    public int getLostDays() { return lostDays; }
    public int getCredit() { return credit; }
}
