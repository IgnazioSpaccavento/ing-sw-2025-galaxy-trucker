package org.example;

import java.awt.Color;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;

/**
 * Abstract base class representing a state in the game state machine.
 * Defines the interface for all possible actions and transitions that can occur in a game state.
 * Concrete subclasses implement the specific logic for each state.
 */
public abstract class GameState {
    /**
     * The game instance associated with this state.
     */
    public Game game;

    /**
     * Constructs a GameState for the given game.
     *
     * @param game the game instance
     */
    public GameState(Game game) {
        this.game = game;
    }

    /**
     * Returns the game instance associated with this state.
     *
     * @return the game instance
     */
    public Game getGame() {return this.game;}

    /**
     * Returns a string representation of the current state.
     *
     * @return the state name as a string
     */
    public abstract String stateToString();

    /**
     * Converts a Player object to a PlayerShipData DTO for snapshotting.
     *
     * @param player the player to convert
     * @return the PlayerShipData representation of the player
     */
    protected PlayerShipData convertPlayerToShipData(Player player) {
        PlayerShipData shipData = new PlayerShipData();
        try {
            shipData.setPlayerNickname(player.getNickname());
            shipData.setPlayerColor(getColorString(player.getColor()));
            shipData.setCredit(player.getCredit());
            if (player.getShip() != null) {
                shipData.setNumAstronaut(player.getShip().getNumAstronaut());
                shipData.setExposedConnectors(player.getShip().getExposedConnectors());
            }
        } catch (Exception e) {
            System.err.println("Error converting player: " + e.getMessage());
        }
        return shipData;
    }

    /**
     * Returns a string representation of the given color.
     *
     * @param color the Color object
     * @return the color as a string (e.g., "red", "blue")
     */
    protected String getColorString(Color color) {
        if (color == null) return "unknown";
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.BLUE)) return "blue";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.YELLOW)) return "yellow";
        if (color.equals(Color.BLACK)) return "black";
        if (color.equals(Color.WHITE)) return "white";
        return "unknown";
    }

    /**
     * Populates a snapshot of the specific state to allow the TUI to access state attributes.
     *
     * @param snapshot the GameStateSnapshot to populate with state-specific information
     */
    public abstract void populateStateSnapshot(GameStateSnapshot snapshot);

    // Abstract methods for all possible actions in a game state:
    public abstract void activate(Player player, BatteryComponent batteryComponent);
    public abstract void addAstronaut(Player player, Cabine cabin);
    public abstract void addCargo(Player player, Color color, CargoHold cargoHold);
    public abstract void bookComponent(Player player);
    public abstract void chooseBattery(Player player, BatteryComponent batteryComponent);
    public abstract void chooseCabine(Player player, Cabine cabine);
    public abstract void chooseDoubleEngine(Player player, DoubleEngine doubleEngine);
    public abstract void choosePlanet(Player player, int indexOfPlanet);
    public abstract void choosePartShip(Player player, int choice);
    public abstract void declareDoubleCannon(Player player, DoubleCannon cannon);
    public abstract AdventureCard drawCard(Player player);
    public abstract void finishShip(Player player, int position);
    public abstract void hideEnemyShip(Player player);
    public abstract void leaveComponent(Player player);
    public abstract void leaveDeck(Player player);
    public abstract void pass(Player player);
    public abstract List<AdventureCard> pickDeck(Player player, int deckIndex);
    public abstract void putComponent(Player player, int x, int y);
    public abstract void ready(Player player);
    public abstract void removeAstronaut(Player player, Cabine cabine);
    public abstract void removeBattery(Player player, BatteryComponent battery);
    public abstract void removeCargo(Player player, Color color, CargoHold cargoHold);
    public abstract void removeComponent(Player player, int x, int y);
    public abstract void shiftClockWise90(Player player);
    public abstract void takeComponent(Player player);
    public abstract void takeBookedComponent(Player player, int index);
    public abstract String takeUncoveredComponent(Player player, int index);
    public abstract void throwDices(Player player);
    public abstract void throwComponent(Player player);
    public abstract void viewShip(Player player, String playerName);

    /**
     * Checks if the player is allowed to choose based on their index.
     *
     * @param player       the player to check
     * @param allowedIndex the allowed index
     * @return true if the player's index matches the allowed index, false otherwise
     */
    public boolean allowedToChoose(Player player, int allowedIndex){return game.getPlayerIndex(player) == allowedIndex;}
}
