package org.example.Network.DTO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Network.DTO.Component.ComponentData;

/**
 * DTO (Data Transfer Object) class that represents the ship building state snapshot.
 * This class contains all the information necessary to manage the ship building phase,
 * including components, timers, rankings and player states.
 * 
 * <p>The class implements Serializable to allow object transmission through the network
 * and includes methods to manage timers, player positions, card decks and ship views.</p>
 * 
 * <p>This class is used to maintain state synchronization during the ship building phase,
 * ensuring that all clients have a consistent view of the progress of this game phase.</p>
 * 
 * @version 1.0
 * @since 1.0
 * @see ComponentData
 * @see AdventureCardData
 * @see PlayerShipData
 * @see Serializable
 */
public class ShipBuildingStateSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * Number of components available for building.
     */
    private int componentsCount;
    
    /**
     * List of uncovered and available components.
     */
    private List<ComponentData> uncoveredComponents;
    
    /**
     * Initial ranking of players based on building speed.
     */
    private List<Integer> initialRanking; 
    
    /**
     * Number of players who have completed building.
     */
    private int readyPlayersCount; 
    
    /**
     * Map that associates each player with their ranking position.
     */
    private Map<String, Integer> readyPlayersPositions; 
    
    /**
     * Flag indicating if the second timer has finished.
     */
    private boolean secondTimerFinished;
    
    /**
     * Flag indicating if the third timer has started.
     */
    private boolean thirdTimerStarted;
    
    /**
     * Flag indicating if the time limit has expired.
     */
    private boolean timeOut;
    
    /**
     * Current game level.
     */
    private int level;
    
    /**
     * List of the number of small decks for each player.
     */
    private List<Integer> smallDecksCount; 
    
    /**
     * Currently active timer (1, 2, or 3).
     */
    private int currentActiveTimer;
    
    /**
     * Remaining seconds for the first timer.
     */
    private long firstTimerRemainingSeconds;
    
    /**
     * Remaining seconds for the second timer.
     */
    private long secondTimerRemainingSeconds;
    
    /**
     * Remaining seconds for the third timer.
     */
    private long thirdTimerRemainingSeconds;
    
    /**
     * Map that associates each deck with its owner.
     */
    private Map<Integer, String> deckOwners; 
    
    /**
     * Map indicating which deck each player is viewing.
     */
    private Map<String, Integer> playerViewingDeck; 
    
    /**
     * Map containing the deck view for each player.
     */
    private Map<String, List<AdventureCardData>> playerDeckView; 
    
    /**
     * Map indicating which ship each player is viewing.
     */
    private Map<String, String> playerViewingShip; 
    
    /**
     * Map indicating if each player is in the component removal moment.
     */
    private Map<String, Boolean> playerRemoveMoment; 
    
    /**
     * Map indicating if each player must choose a ship part.
     */
    private Map<String, Boolean> playerChooseShipPart; 
    
    /**
     * Map containing ship parts for each player.
     */
    private Map<String, List<List<List<Integer>>>> playerShipParts; 
    
    /**
     * Map containing ship data for each player.
     */
    private Map<String, PlayerShipData> playerShips;
    
    /**
     * Default constructor that initializes all fields with default values.
     * Creates a new instance of ShipBuildingStateSnapshot with empty lists and maps
     * and timers initialized to default values.
     */
    public ShipBuildingStateSnapshot() {
        this.uncoveredComponents = new ArrayList<>();
        this.initialRanking = new ArrayList<>();
        this.readyPlayersPositions = new HashMap<>();
        this.smallDecksCount = new ArrayList<>();
        this.deckOwners = new HashMap<>();
        this.playerViewingDeck = new HashMap<>();
        this.playerDeckView = new HashMap<>();
        this.playerViewingShip = new HashMap<>();
        this.playerRemoveMoment = new HashMap<>();
        this.playerChooseShipPart = new HashMap<>();
        this.playerShipParts = new HashMap<>();
        this.playerShips = new HashMap<>();
        
        // Timer initialization
        this.currentActiveTimer = 1;
        this.firstTimerRemainingSeconds = 0;
        this.secondTimerRemainingSeconds = 0;
        this.thirdTimerRemainingSeconds = 0;
    }
    
    /**
     * Returns the number of available components.
     * 
     * @return the number of components
     */
    public int getComponentsCount() {
        return componentsCount;
    }
    
    /**
     * Sets the number of available components.
     * 
     * @param componentsCount the number of components
     */
    public void setComponentsCount(int componentsCount) {
        this.componentsCount = componentsCount;
    }
    
    /**
     * Returns the list of uncovered components.
     * 
     * @return the list of uncovered components
     */
    public List<ComponentData> getUncoveredComponents() {
        return uncoveredComponents;
    }
    
    /**
     * Sets the list of uncovered components.
     * If the parameter is null, an empty list is created.
     * 
     * @param uncoveredComponents the list of uncovered components
     */
    public void setUncoveredComponents(List<ComponentData> uncoveredComponents) {
        this.uncoveredComponents = uncoveredComponents != null ? uncoveredComponents : new ArrayList<>();
    }
    
    /**
     * Returns the initial ranking of players.
     * 
     * @return the list of player IDs in ranking order
     */
    public List<Integer> getInitialRanking() {
        return initialRanking;
    }
    
    /**
     * Sets the initial ranking of players.
     * If the parameter is null, an empty list is created.
     * 
     * @param initialRanking the list of player IDs in ranking order
     */
    public void setInitialRanking(List<Integer> initialRanking) {
        this.initialRanking = initialRanking != null ? initialRanking : new ArrayList<>();
    }
    
    /**
     * Returns the number of players who have completed building.
     * 
     * @return the number of ready players
     */
    public int getReadyPlayersCount() {
        return readyPlayersCount;
    }
    
    /**
     * Sets the number of players who have completed building.
     * 
     * @param readyPlayersCount the number of ready players
     */
    public void setReadyPlayersCount(int readyPlayersCount) {
        this.readyPlayersCount = readyPlayersCount;
    }
    
    /**
     * Returns the map of ready player positions.
     * 
     * @return the nickname-position map
     */
    public Map<String, Integer> getReadyPlayersPositions() {
        return readyPlayersPositions != null ? readyPlayersPositions : new HashMap<>();
    }
    
    /**
     * Sets the map of ready player positions.
     * 
     * @param readyPlayersPositions the nickname-position map
     */
    public void setReadyPlayersPositions(Map<String, Integer> readyPlayersPositions) {
        this.readyPlayersPositions = readyPlayersPositions;
    }
    
    /**
     * Checks if the second timer has finished.
     * 
     * @return true if the second timer has finished, false otherwise
     */
    public boolean isSecondTimerFinished() {
        return secondTimerFinished;
    }
    
    /**
     * Sets if the second timer has finished.
     * 
     * @param secondTimerFinished true if the second timer has finished, false otherwise
     */
    public void setSecondTimerFinished(boolean secondTimerFinished) {
        this.secondTimerFinished = secondTimerFinished;
    }
    
    /**
     * Checks if the third timer has started.
     * 
     * @return true if the third timer has started, false otherwise
     */
    public boolean isThirdTimerStarted() {
        return thirdTimerStarted;
    }
    
    /**
     * Sets if the third timer has started.
     * 
     * @param thirdTimerStarted true if the third timer has started, false otherwise
     */
    public void setThirdTimerStarted(boolean thirdTimerStarted) {
        this.thirdTimerStarted = thirdTimerStarted;
    }
    
    /**
     * Checks if the time limit has expired.
     * 
     * @return true if the time limit has expired, false otherwise
     */
    public boolean isTimeOut() {
        return timeOut;
    }
    
    /**
     * Sets if the time limit has expired.
     * 
     * @param timeOut true if the time limit has expired, false otherwise
     */
    public void setTimeOut(boolean timeOut) {
        this.timeOut = timeOut;
    }
    
    /**
     * Returns the current game level.
     * 
     * @return the game level
     */
    public int getLevel() {
        return level;
    }
    
    /**
     * Sets the current game level.
     * 
     * @param level the game level
     */
    public void setLevel(int level) {
        this.level = level;
    }
    
    /**
     * Returns the list of small deck counts per player.
     * 
     * @return the list of small deck counts
     */
    public List<Integer> getSmallDecksCount() {
        return smallDecksCount;
    }
    
    /**
     * Sets the list of small deck counts per player.
     * If the parameter is null, an empty list is created.
     * 
     * @param smallDecksCount the list of small deck counts
     */
    public void setSmallDecksCount(List<Integer> smallDecksCount) {
        this.smallDecksCount = smallDecksCount != null ? smallDecksCount : new ArrayList<>();
    }
    
    /**
     * Returns the map of deck owners.
     * 
     * @return the deck ID-owner nickname map
     */
    public Map<Integer, String> getDeckOwners() {
        return deckOwners;
    }
    
    /**
     * Sets the map of deck owners.
     * If the parameter is null, an empty map is created.
     * 
     * @param deckOwners the deck ID-owner nickname map
     */
    public void setDeckOwners(Map<Integer, String> deckOwners) {
        this.deckOwners = deckOwners != null ? deckOwners : new HashMap<>();
    }
    
    /**
     * Returns the map of decks viewed by players.
     * 
     * @return the nickname-viewed deck ID map
     */
    public Map<String, Integer> getPlayerViewingDeck() {
        return playerViewingDeck;
    }
    
    /**
     * Sets the map of decks viewed by players.
     * If the parameter is null, an empty map is created.
     * 
     * @param playerViewingDeck the nickname-viewed deck ID map
     */
    public void setPlayerViewingDeck(Map<String, Integer> playerViewingDeck) {
        this.playerViewingDeck = playerViewingDeck != null ? playerViewingDeck : new HashMap<>();
    }
    
    /**
     * Returns the map of deck views per player.
     * 
     * @return the nickname-deck card list map
     */
    public Map<String, List<AdventureCardData>> getPlayerDeckView() {
        return playerDeckView;
    }
    
    /**
     * Sets the map of deck views per player.
     * If the parameter is null, an empty map is created.
     * 
     * @param playerDeckView the nickname-deck card list map
     */
    public void setPlayerDeckView(Map<String, List<AdventureCardData>> playerDeckView) {
        this.playerDeckView = playerDeckView != null ? playerDeckView : new HashMap<>();
    }
    
    /**
     * Returns the map of ships viewed by players.
     * 
     * @return the nickname-viewed ship nickname map
     */
    public Map<String, String> getPlayerViewingShip() {
        return playerViewingShip;
    }
    
    /**
     * Sets the map of ships viewed by players.
     * If the parameter is null, an empty map is created.
     * 
     * @param playerViewingShip the nickname-viewed ship nickname map
     */
    public void setPlayerViewingShip(Map<String, String> playerViewingShip) {
        this.playerViewingShip = playerViewingShip != null ? playerViewingShip : new HashMap<>();
    }
    
    /**
     * Returns the map of removal moments per player.
     * 
     * @return the nickname-removal moment boolean map
     */
    public Map<String, Boolean> getPlayerRemoveMoment() {
        return playerRemoveMoment;
    }
    
    /**
     * Sets the map of removal moments per player.
     * 
     * @param playerRemoveMoment the nickname-removal moment boolean map
     */
    public void setPlayerRemoveMoment(Map<String, Boolean> playerRemoveMoment) {
        this.playerRemoveMoment = playerRemoveMoment;
    }
    
    /**
     * Returns the map of player ships.
     * 
     * @return the nickname-ship data map
     */
    public Map<String, PlayerShipData> getPlayerShips() {
        return playerShips;
    }

    /**
     * Sets the map of player ships.
     * If the parameter is null, an empty map is created.
     * 
     * @param playerShips the nickname-ship data map
     */
    public void setPlayerShips(Map<String, PlayerShipData> playerShips) {
        this.playerShips = playerShips != null ? playerShips : new HashMap<>();
    }

    /**
     * Returns the ship data for a specific player.
     * 
     * @param nickname the player's nickname
     * @return the player's ship data, or null if not found
     */
    public PlayerShipData getPlayerShipData(String nickname) {
        if (playerShips == null) return null;
        return playerShips.get(nickname);
    }
    
    /**
     * Returns the currently active timer.
     * 
     * @return the active timer number (1, 2, or 3)
     */
    public int getCurrentActiveTimer() {
        return currentActiveTimer;
    }
    
    /**
     * Sets the currently active timer.
     * 
     * @param currentActiveTimer the active timer number (1, 2, or 3)
     */
    public void setCurrentActiveTimer(int currentActiveTimer) {
        this.currentActiveTimer = currentActiveTimer;
    }
    
    /**
     * Returns the remaining seconds for the first timer.
     * 
     * @return the remaining seconds for the first timer
     */
    public long getFirstTimerRemainingSeconds() {
        return firstTimerRemainingSeconds;
    }
    
    /**
     * Sets the remaining seconds for the first timer.
     * 
     * @param firstTimerRemainingSeconds the remaining seconds for the first timer
     */
    public void setFirstTimerRemainingSeconds(long firstTimerRemainingSeconds) {
        this.firstTimerRemainingSeconds = firstTimerRemainingSeconds;
    }
    
    /**
     * Returns the remaining seconds for the second timer.
     * 
     * @return the remaining seconds for the second timer
     */
    public long getSecondTimerRemainingSeconds() {
        return secondTimerRemainingSeconds;
    }
    
    /**
     * Sets the remaining seconds for the second timer.
     * 
     * @param secondTimerRemainingSeconds the remaining seconds for the second timer
     */
    public void setSecondTimerRemainingSeconds(long secondTimerRemainingSeconds) {
        this.secondTimerRemainingSeconds = secondTimerRemainingSeconds;
    }
    
    /**
     * Returns the remaining seconds for the third timer.
     * 
     * @return the remaining seconds for the third timer
     */
    public long getThirdTimerRemainingSeconds() {
        return thirdTimerRemainingSeconds;
    }
    
    /**
     * Sets the remaining seconds for the third timer.
     * 
     * @param thirdTimerRemainingSeconds the remaining seconds for the third timer
     */
    public void setThirdTimerRemainingSeconds(long thirdTimerRemainingSeconds) {
        this.thirdTimerRemainingSeconds = thirdTimerRemainingSeconds;
    }
    
    /**
     * Returns the map of ship part choices per player.
     * 
     * @return the nickname-ship part choice boolean map
     */
    public Map<String, Boolean> getPlayerChooseShipPart() {
        return playerChooseShipPart;
    }

    /**
     * Sets the map of ship part choices per player.
     * 
     * @param playerChooseShipPart the nickname-ship part choice boolean map
     */
    public void setPlayerChooseShipPart(Map<String, Boolean> playerChooseShipPart) {
        this.playerChooseShipPart = playerChooseShipPart;
    }

    /**
     * Returns the map of ship parts per player.
     * 
     * @return the nickname-ship parts list map
     */
    public Map<String, List<List<List<Integer>>>> getPlayerShipParts() {
        return playerShipParts;
    }

    /**
     * Sets the map of ship parts per player.
     * 
     * @param playerShipParts the nickname-ship parts list map
     */
    public void setPlayerShipParts(Map<String, List<List<List<Integer>>>> playerShipParts) {
        this.playerShipParts = playerShipParts;
    }
    
    /**
     * Returns a string representation of the ShipBuildingStateSnapshot object.
     * 
     * @return a string representing the object
     */
    @Override
    public String toString() {
        return "ShipBuildingStateSnapshot{" +
                "componentsCount=" + componentsCount +
                ", uncoveredComponents=" + uncoveredComponents.size() +
                ", initialRanking=" + initialRanking +
                ", readyPlayersCount=" + readyPlayersCount +
                ", secondTimerFinished=" + secondTimerFinished +
                ", thirdTimerStarted=" + thirdTimerStarted +
                ", timeOut=" + timeOut +
                ", level=" + level +
                ", currentActiveTimer=" + currentActiveTimer +
                ", firstTimerRemainingSeconds=" + firstTimerRemainingSeconds +
                ", secondTimerRemainingSeconds=" + secondTimerRemainingSeconds +
                ", thirdTimerRemainingSeconds=" + thirdTimerRemainingSeconds +
                ", smallDecksCount=" + smallDecksCount +
                ", deckOwners=" + deckOwners +
                ", playerViewingDeck=" + playerViewingDeck +
                ", playerDeckView=" + playerDeckView.keySet() +
                ", playerViewingShip=" + playerViewingShip +
                ", playerRemoveMoment=" + playerRemoveMoment +
                ", playerShips=" + playerShips +
                '}';
    }
} 