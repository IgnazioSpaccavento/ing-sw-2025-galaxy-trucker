package org.example.States.Smugglers;

import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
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

public class VictorySmugglersState extends SmugglersState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Smugglers card;
    private final List<Color> cargoToAdd;
    private final int currentPlayer;
    private final int lostDays;

    public VictorySmugglersState(Game game, Smugglers card, int currentPlayer, List<Color> cargoToAdd, int lostDays) {
        super(game);
        this.card = card;
        this.cargoToAdd = cargoToAdd;
        this.currentPlayer = currentPlayer;
        this.lostDays = lostDays;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
        System.out.println("[SERVER] VictorySmugglersState: Listener aggiunto: " + listener);
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        System.out.println("[SERVER] VictorySmugglersState.addCargo called for " + player.getNickname());
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (color.equals(Color.RED) && !cargoHold.getSpecial()) {
            throw new IllegalArgumentException(player.getNickname() + ", red cargo can only be placed in special cargo holds");
        }
        if (cargoHold.getCargo().size() == cargoHold.getSize()) {
            throw new IllegalArgumentException(player.getNickname() + ", cargo hold is full");
        }
        if (!cargoToAdd.contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you don't have that cargo to add");
        }

        game.processPlayerAction(player.getNickname(), "addCargo", () -> {
            cargoHold.addCargo(color);
            cargoToAdd.remove(color);

            System.out.println("[SERVER] VictorySmugglersState: Cargo aggiunto: " + color + ", cargoToAdd rimasti: " + cargoToAdd.size());
            game.fireTuiMessage(player.getNickname() + " added " + getColorName(color) + " cargo from smugglers");
            game.notifyAllViews("playerAction", player.getNickname(), "addCargo",
                    "Smugglers' cargo " + getColorName(color) + " added to hold");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addCargo");
        System.out.println("[SERVER] VictorySmugglersState: firePropertyChange: cargoAdded");
        support.firePropertyChange("cargoAdded", null, color);
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        System.out.println("[SERVER] VictorySmugglersState.removeCargo called for " + player.getNickname());
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (cargoHold.getNumOfCargoByColor(color) == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", the cargo hold doesn't contain that cargo");
        }

        game.processPlayerAction(player.getNickname(), "removeCargo", () -> {
            cargoHold.removeCargo(color);
            cargoToAdd.add(color);

            System.out.println("[SERVER] VictorySmugglersState: Cargo rimosso: " + color + ", cargoToAdd ora: " + cargoToAdd.size());
            game.fireTuiMessage(player.getNickname() + " removed " + getColorName(color) + " cargo back to smugglers' loot");
            game.notifyAllViews("playerAction", player.getNickname(), "removeCargo",
                    "Cargo " + getColorName(color) + " returned to smugglers' loot");
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeCargo");
        System.out.println("[SERVER] VictorySmugglersState: firePropertyChange: cargoRemoved");
        support.firePropertyChange("cargoRemoved", null, color);
    }

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] VictorySmugglersState.ready called for " + player.getNickname());
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        try {
            game.processPlayerAction(player.getNickname(), "finishVictory", () -> {
                // Applica la penalità di giorni persi
                game.stepBack(player, lostDays);

                if (!cargoToAdd.isEmpty()) {
                    String remainingCargo = cargoToAdd.stream()
                            .map(this::getColorName)
                            .reduce((a, b) -> a + ", " + b)
                            .orElse("");
                    System.out.println("[SERVER] VictorySmugglersState: Cargo NON aggiunti: " + remainingCargo);
                    game.fireTuiMessage(player.getNickname() + " forfeited remaining cargo: " + remainingCargo);
                }

                game.fireTuiMessage(player.getNickname() + " completed victory against smugglers! Days lost: " + lostDays);
                game.notifyAllViews("playerAction", player.getNickname(), "finishVictory",
                        player.getNickname() + " completed smugglers victory");

                System.out.println("[SERVER] Calling card.endCard() in VictorySmugglersState (fasi completate)");
                card.endCard();
                System.out.println("[SERVER] card.endCard() called, new state: " + game.getCurrState().stateToString());
                System.out.println("[SERVER] Calling card.nextState() in VictorySmugglersState");
                card.endCard();
                System.out.println("[SERVER] card.nextState() called, new state: " + game.getCurrState().stateToString());
            });

            game.forceSnapshotUpdate(player.getNickname(), "finishVictory");
            System.out.println("[SERVER] VictorySmugglersState: firePropertyChange: victoryCompleted");
            support.firePropertyChange("victoryCompleted", null, player);
        } catch (Exception e) {
            System.out.println("[SERVER] Exception in ready: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public String stateToString(){
        return "Victory Smugglers";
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
            System.out.println("SERVER: VictorySmugglersState snapshot populated");
            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            snapshot.setCurrentPlayerIndex(currentPlayer);
            snapshot.setLostDays(lostDays);
            snapshot.setCargoToAdd(cargoToAdd);

            // Aggiungi dati di tutti i giocatori
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating VictorySmugglersState snapshot: " + e.getMessage());
        }
    }

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.YELLOW)) return "Yellow";
        return "Unknown";
    }

    public int getLostDays() {
        return lostDays;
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
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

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
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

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
