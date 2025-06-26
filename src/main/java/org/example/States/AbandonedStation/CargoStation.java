package org.example.States.AbandonedStation;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

/**
 * In this State, the player can perform actions on the Cargo Holds (removing, redistributing, adding cargos)
 */
public class CargoStation extends AbandonedStationState {
    private final AbandonedStation card;
    private final List<Color> availableCargos;

    public CargoStation(Game game, AbandonedStation card, List<Color> availableCargos){
        super(game);
        this.card = card;
        this.availableCargos = availableCargos;
        setLandingPlayer(card.getCurrentLandingPlayer());
    }

    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] CargoStation.ready() called by " + player.getNickname());
        
        if(!allowedToChoose(player, card.getCurrentLandingPlayer()))
            throw new IllegalStateException("Not your turn!");

        System.out.println("[SERVER] CargoStation.ready() - player " + player.getNickname() + " is finishing cargo management");

        game.processPlayerAction(player.getNickname(), "finishCargoManagement", () -> {
            setLandingPlayer(-1);
            game.stepBack(player, card.getLostDays());

            game.fireTuiMessage(player.getNickname() + " finished cargo management and lost " + card.getLostDays() + " day(s)!");
            game.notifyAllViews("playerAction", player.getNickname(), "finishCargoManagement",
                    player.getNickname() + " finished cargo management, lost " + card.getLostDays() + " days");

            // Notify GUI listeners
            propertyChangeSupport.firePropertyChange("stateChanged", null, "finishCargoManagement");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "finishCargoManagement");
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        System.out.println("[SERVER] CargoStation.addCargo() called by " + player.getNickname() + " for color " + getColorName(color));
        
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

        System.out.println("[SERVER] CargoStation.addCargo() - player " + player.getNickname() + " is adding " + getColorName(color) + " cargo");

        game.processPlayerAction(player.getNickname(), "addCargo", () -> {
            cargoHold.addCargo(color);
            availableCargos.remove(color);

            String colorName = getColorName(color);
            game.fireTuiMessage(player.getNickname() + " added " + colorName + " cargo to cargo hold!");
            game.notifyAllViews("playerAction", player.getNickname(), "addCargo",
                    player.getNickname() + " added " + colorName + " cargo");

            // Notify GUI listeners
            propertyChangeSupport.firePropertyChange("cargoAdded", null, color);
        });

        game.forceSnapshotUpdate(player.getNickname(), "addCargo");
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        System.out.println("[SERVER] CargoStation.removeCargo() called by " + player.getNickname() + " for color " + getColorName(color));
        
        if(!allowedToChoose(player, getLandingPlayer())) {
            throw new IllegalStateException("Not your turn!");
        }
        if (!cargoHold.getCargo().contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + "The CargoHold that you selected don't contains that cargo");
        }

        System.out.println("[SERVER] CargoStation.removeCargo() - player " + player.getNickname() + " is removing " + getColorName(color) + " cargo");

        game.processPlayerAction(player.getNickname(), "removeCargo", () -> {
            cargoHold.removeCargo(color);
            availableCargos.add(color);

            String colorName = getColorName(color);
            game.fireTuiMessage(player.getNickname() + " removed " + colorName + " cargo from cargo hold!");
            game.notifyAllViews("playerAction", player.getNickname(), "removeCargo",
                    player.getNickname() + " removed " + colorName + " cargo");

            // Notify GUI listeners
            propertyChangeSupport.firePropertyChange("cargoRemoved", null, color);
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeCargo");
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
            snapshot.setLandingPlayer(card.getCurrentLandingPlayer());
            snapshot.setAvailableCargos(availableCargos);
            snapshot.setRanking(game.getRanking());
            Player currentPlayerObj = getCurrentPlayerObject();
            if (currentPlayerObj != null) {
                snapshot.setCurrentPlayer(currentPlayerObj);
            }

            if (availableCargos != null) {
                snapshot.setAvailableCargos(new java.util.ArrayList<>(availableCargos));
            }

            // Aggiungo i dati di tutti i giocatori per la vista TUI
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            // PATCH: stampa SERVER per debug sincronizzazione GUI
            System.out.println("SERVER: CargoStation snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare CargoStation snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public Player getCurrentPlayerObject() {
        int currentPlayer = card.getCurrentLandingPlayer();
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
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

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
