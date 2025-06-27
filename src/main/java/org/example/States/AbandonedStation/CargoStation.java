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
 * Represents the state where a player can manage cargo at an abandoned station.
 * This state allows the player who landed on the station to add and remove cargo
 * from their ship's cargo holds, with specific validation rules for different cargo types.
 */
public class CargoStation extends AbandonedStationState {
    private final AbandonedStation card;
    private final List<Color> availableCargos;

    /**
     * Constructs a new CargoStation state with the specified game, abandoned station card, and available cargo.
     * 
     * @param game the current game instance
     * @param card the abandoned station adventure card
     * @param availableCargos the list of cargo colors available at this station
     */
    public CargoStation(Game game, AbandonedStation card, List<Color> availableCargos){
        super(game);
        this.card = card;
        this.availableCargos = availableCargos;
    }

    /**
     * Handles a player's confirmation that they have finished cargo management.
     * Applies the time penalty and transitions to the next state.
     * 
     * @param player the player confirming cargo management completion
     * @throws IllegalStateException if it's not the player's turn
     */
    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] CargoStation.ready() called by " + player.getNickname());
        if(!allowedToChoose(player, card.getCurrentLandingPlayer()))
            throw new IllegalStateException("Not your turn!");

        System.out.println("[SERVER] CargoStation.ready() - player " + player.getNickname() + " is finishing cargo management");

        game.processPlayerAction(player.getNickname(), "finishCargoManagement", () -> {
            game.stepBack(player, card.getLostDays());

            game.fireTuiMessage(player.getNickname() + " finished cargo management and lost " + card.getLostDays() + " day(s)!");
            game.notifyAllViews("playerAction", player.getNickname(), "finishCargoManagement",
                    player.getNickname() + " finished cargo management, lost " + card.getLostDays() + " days");


            propertyChangeSupport.firePropertyChange("stateChanged", null, "finishCargoManagement");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "finishCargoManagement");
    }

    /**
     * Handles a player's action to add cargo to a cargo hold.
     * Validates the cargo hold type, capacity, and cargo availability.
     * 
     * @param player the player adding cargo
     * @param color the color of cargo to add
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if the cargo hold is invalid, full, or the cargo color is not available
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        System.out.println("[SERVER] CargoStation.addCargo() called by " + player.getNickname() + " for color " + getColorName(color));

        if(!allowedToChoose(player, card.getCurrentLandingPlayer()))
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


            propertyChangeSupport.firePropertyChange("cargoAdded", null, color);
        });

        game.forceSnapshotUpdate(player.getNickname(), "addCargo");
    }

    /**
     * Handles a player's action to remove cargo from a cargo hold.
     * Validates that the cargo exists in the specified cargo hold.
     * 
     * @param player the player removing cargo
     * @param color the color of cargo to remove
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if the cargo hold doesn't contain the specified cargo
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        System.out.println("[SERVER] CargoStation.removeCargo() called by " + player.getNickname() + " for color " + getColorName(color));
        if(!allowedToChoose(player, card.getCurrentLandingPlayer())) {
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

            propertyChangeSupport.firePropertyChange("cargoRemoved", null, color);
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeCargo");
    }

    /**
     * Populates the game state snapshot with current state information.
     * Includes ranking, timestamp, card data, landing player, available cargo, and all players' ship data.
     * 
     * @param snapshot the game state snapshot to populate
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setAbandonedStationCard(cardData);
                snapshot.setLandingPlayer(card.getCurrentLandingPlayer());
            }
            snapshot.setAvailableCargos(availableCargos);
            Player currentPlayerObj = getCurrentPlayerObject();
            if (currentPlayerObj != null) {
                snapshot.setCurrentPlayer(currentPlayerObj);
            }

            if (availableCargos != null) {
                snapshot.setAvailableCargos(new java.util.ArrayList<>(availableCargos));
            }

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);
            System.out.println("SERVER: CargoStation snapshot populated");
        } catch (Exception e) {
            System.err.println("Error populating CargoStation snapshot: " + e.getMessage());
        }
    }

    /**
     * Gets the current player object who landed on the station.
     * 
     * @return the current player object, or null if no valid current player
     */
    public Player getCurrentPlayerObject() {
        int currentPlayer = card.getCurrentLandingPlayer();
        if (currentPlayer >= 0 && currentPlayer < game.getRanking().size()) {
            return game.getRanking().get(currentPlayer).getKey();
        }
        return null;
    }

    /**
     * Checks if it's the specified player's turn to manage cargo.
     * 
     * @param player the player to check
     * @return true if it's the player's turn, false otherwise
     */
    public boolean isPlayerTurn(Player player) {
        return allowedToChoose(player, card.getCurrentLandingPlayer());
    }

    /**
     * Gets the abandoned station card associated with this state.
     * 
     * @return the abandoned station card
     */
    public AbandonedStation getCard() {
        return card;
    }

    /**
     * Gets the list of available cargo colors at this station.
     * 
     * @return the list of available cargo colors
     */
    public List<Color> getAvailableCargos() {
        return availableCargos;
    }

    /**
     * Checks if there are any available cargo items at this station.
     * 
     * @return true if there are available cargo items, false otherwise
     */
    public boolean hasAvailableCargos() {
        return availableCargos != null && !availableCargos.isEmpty();
    }

    /**
     * Gets the count of available cargo items at this station.
     * 
     * @return the number of available cargo items
     */
    public int getAvailableCargoCount() {
        return availableCargos != null ? availableCargos.size() : 0;
    }

    /**
     * Converts a color to its string representation for display purposes.
     * 
     * @param color the color to convert
     * @return the string name of the color
     */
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

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param playerName the name of the player to view
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Cargo Station";
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param choice the choice made
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to remove an astronaut from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param battery the battery component to remove
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to activate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param cabin the cabin to add an astronaut to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param engineComponent the double engine to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param indexOfPlanet the index of the planet to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param position the position to finish the ship at
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param cannon the double cannon to declare
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param deckIndex the index of the deck to pick from
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param index the index of the booked component to take
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param index the index of the uncovered component to take
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }
}
