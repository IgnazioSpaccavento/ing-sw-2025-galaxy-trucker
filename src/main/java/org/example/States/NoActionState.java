package org.example.States;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

/**
 * Represents a transitional state where no specific game actions are available.
 * This state is typically used during game initialization, state transitions,
 * or when the game is waiting for all players to be ready for the next phase.
 * 
 * <p>In this state:</p>
 * <ul>
 *   <li>No player actions are allowed</li>
 *   <li>The game waits for all players to be connected and ready</li>
 *   <li>State snapshots are populated for UI synchronization</li>
 * </ul>
 * 
 * <p>The state provides:</p>
 * <ul>
 *   <li>Basic state information for network synchronization</li>
 *   <li>Player ship data for UI updates</li>
 *   <li>Force update notifications when players connect</li>
 * </ul>
 */
public class NoActionState extends GameState {
    
    /**
     * Constructs a new NoActionState for the specified game.
     * 
     * @param game the game instance this state belongs to
     */
    public NoActionState(Game game) {
        super(game);
    }

    /**
     * Returns a string representation of this game state.
     * 
     * @return "No Action" representing the current state
     */
    @Override
    public String stateToString(){
        return "No Action";
    }

    /**
     * Populates the game state snapshot with basic state information.
     * Includes player count, state name, and all players' ship data
     * for network synchronization and UI updates. Forces updates when
     * players connect to ensure UI synchronization.
     * 
     * @param snapshot the GameStateSnapshot to populate with current state data
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        try {
            List<Player> connectedPlayers = game.getConnectedPlayersList();
            snapshot.setNumPlayers(game.getNumPlayers());

            if (connectedPlayers != null) {
                snapshot.setForceUpdate(true);
            }

            snapshot.setStateName("No Action");

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating NoActionState snapshot: " + e.getMessage());
        }
    }

    // ========== DISALLOWED ACTIONS ==========
    // All game actions are disabled in NoActionState

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param playerName the target player name
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param battery the battery component to activate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param cabin the cabin to add astronaut to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param color the cargo color
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param engineComponent the double engine to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param indexOfPlanet the planet index to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param choice the ship part choice
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param cannon the double cannon to declare
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param position the position to finish ship at
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param deckIndex the deck index to pick
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void ready(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to remove astronaut from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param battery the battery component to remove
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param color the cargo color
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param index the index of the booked component
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in NoActionState.
     * 
     * @param player the player attempting the action
     * @param index the index of the uncovered component
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }
}
