package org.example.Network.DTO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.Component.VitalSupportData;

/**
 * DTO (Data Transfer Object) class that represents the ship population state snapshot.
 * This class contains all the information necessary to manage the ship population phase,
 * including player readiness, cabin assignments, vital support systems and phase completion status.
 * 
 * <p>The class implements Serializable to allow object transmission through the network
 * and includes methods to track cabin changes, manage player states and monitor phase progress.</p>
 * 
 * <p>This class is used to maintain state synchronization during the ship population phase,
 * ensuring that all clients have a consistent view of the progress of this game phase.</p>
 * 
 * @version 1.0
 * @since 1.0
 * @see CabineData
 * @see VitalSupportData
 * @see Serializable
 */
public class PopulateShipStateSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * List of players who have marked themselves as ready for the next phase.
     */
    private List<String> playersReady;
    
    /**
     * Map that associates each player with their assigned cabins.
     */
    private Map<String, List<CabineData>> playerCabins;
    
    /**
     * Map that associates each player with their vital support systems.
     */
    private Map<String, List<VitalSupportData>> playerVitalSupports;
    
    /**
     * Number of players who have marked themselves as ready.
     */
    private int numPlayersReady;
    
    /**
     * Total number of players in the game.
     */
    private int totalPlayers;
    
    /**
     * Flag indicating if the population phase has been completed.
     */
    private boolean phaseCompleted;
    
    /**
     * List of recent cabin changes with timestamps.
     */
    private List<String> recentCabinChanges;
    
    /**
     * Map containing pending cabin changes for each player.
     */
    private Map<String, List<CabineData>> pendingCabinChanges;

    /**
     * Default constructor that initializes all fields with default values.
     * Creates a new instance of PopulateShipStateSnapshot with empty lists and maps
     * and counters initialized to zero.
     */
    public PopulateShipStateSnapshot() {
        this.playersReady = new ArrayList<>();
        this.playerCabins = new HashMap<>();
        this.playerVitalSupports = new HashMap<>();
        this.numPlayersReady = 0;
        this.totalPlayers = 0;
        this.phaseCompleted = false;
        this.recentCabinChanges = new ArrayList<>();
        this.pendingCabinChanges = new HashMap<>();
    }

    /**
     * Returns the list of players who are ready.
     * 
     * @return the list of ready player nicknames
     */
    public List<String> getPlayersReady() {
        return playersReady;
    }

    /**
     * Sets the list of players who are ready.
     * If the parameter is null, an empty list is created.
     * 
     * @param playersReady the list of ready player nicknames
     */
    public void setPlayersReady(List<String> playersReady) {
        this.playersReady = playersReady != null ? playersReady : new ArrayList<>();
    }

    /**
     * Returns the map of player cabins.
     * 
     * @return the nickname-cabin list map
     */
    public Map<String, List<CabineData>> getPlayerCabins() {
        return playerCabins;
    }

    /**
     * Sets the map of player cabins.
     * If the parameter is null, an empty map is created.
     * 
     * @param playerCabins the nickname-cabin list map
     */
    public void setPlayerCabins(Map<String, List<CabineData>> playerCabins) {
        this.playerCabins = playerCabins != null ? playerCabins : new HashMap<>();
    }

    /**
     * Returns the map of player vital support systems.
     * 
     * @return the nickname-vital support list map
     */
    public Map<String, List<VitalSupportData>> getPlayerVitalSupports() {
        return playerVitalSupports;
    }

    /**
     * Sets the map of player vital support systems.
     * If the parameter is null, an empty map is created.
     * 
     * @param playerVitalSupports the nickname-vital support list map
     */
    public void setPlayerVitalSupports(Map<String, List<VitalSupportData>> playerVitalSupports) {
        this.playerVitalSupports = playerVitalSupports != null ? playerVitalSupports : new HashMap<>();
    }

    /**
     * Returns the number of players who are ready.
     * 
     * @return the number of ready players
     */
    public int getNumPlayersReady() {
        return numPlayersReady;
    }

    /**
     * Sets the number of players who are ready.
     * 
     * @param numPlayersReady the number of ready players
     */
    public void setNumPlayersReady(int numPlayersReady) {
        this.numPlayersReady = numPlayersReady;
    }

    /**
     * Returns the total number of players.
     * 
     * @return the total number of players
     */
    public int getTotalPlayers() {
        return totalPlayers;
    }

    /**
     * Sets the total number of players.
     * 
     * @param totalPlayers the total number of players
     */
    public void setTotalPlayers(int totalPlayers) {
        this.totalPlayers = totalPlayers;
    }

    /**
     * Checks if the population phase has been completed.
     * 
     * @return true if the phase is completed, false otherwise
     */
    public boolean isPhaseCompleted() {
        return phaseCompleted;
    }

    /**
     * Sets if the population phase has been completed.
     * 
     * @param phaseCompleted true if the phase is completed, false otherwise
     */
    public void setPhaseCompleted(boolean phaseCompleted) {
        this.phaseCompleted = phaseCompleted;
    }
    
    /**
     * Returns the list of recent cabin changes.
     * 
     * @return the list of recent cabin changes with timestamps
     */
    public List<String> getRecentCabinChanges() {
        return recentCabinChanges;
    }

    /**
     * Sets the list of recent cabin changes.
     * If the parameter is null, an empty list is created.
     * 
     * @param recentCabinChanges the list of recent cabin changes
     */
    public void setRecentCabinChanges(List<String> recentCabinChanges) {
        this.recentCabinChanges = recentCabinChanges != null ? recentCabinChanges : new ArrayList<>();
    }
    
    /**
     * Adds a cabin change to the recent changes list with a timestamp.
     * The list is limited to the last 10 changes.
     * 
     * @param change the description of the cabin change
     */
    public void addCabinChange(String change) {
        if (this.recentCabinChanges == null) {
            this.recentCabinChanges = new ArrayList<>();
        }
        
        String timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        String formattedChange = String.format("[%s] %s", timestamp, change);
        
        this.recentCabinChanges.add(formattedChange);
        
        if (this.recentCabinChanges.size() > 10) {
            this.recentCabinChanges.remove(0);
        }
    }
    
    /**
     * Adds a detailed cabin change with specific coordinates and values.
     * 
     * @param playerName the name of the player who made the change
     * @param x the x coordinate of the cabin
     * @param y the y coordinate of the cabin
     * @param changeType the type of change made
     * @param oldValue the previous value
     * @param newValue the new value
     */
    public void addDetailedCabinChange(String playerName, int x, int y, String changeType, String oldValue, String newValue) {
        String detailedChange = String.format("%s changed cabin (%d,%d): %s %s → %s", 
            playerName, x, y, changeType, oldValue, newValue);
        addCabinChange(detailedChange);
    }

    /**
     * Returns the map of pending cabin changes.
     * 
     * @return the nickname-pending cabin list map
     */
    public Map<String, List<CabineData>> getPendingCabinChanges() {
        return pendingCabinChanges;
    }

    /**
     * Sets the map of pending cabin changes.
     * If the parameter is null, an empty map is created.
     * 
     * @param pendingCabinChanges the nickname-pending cabin list map
     */
    public void setPendingCabinChanges(Map<String, List<CabineData>> pendingCabinChanges) {
        this.pendingCabinChanges = pendingCabinChanges != null ? pendingCabinChanges : new HashMap<>();
    }
    
    /**
     * Adds a pending cabin change for a specific player.
     * 
     * @param playerName the name of the player
     * @param cabinData the cabin data to add
     */
    public void addPendingCabinChange(String playerName, CabineData cabinData) {
        if (this.pendingCabinChanges == null) {
            this.pendingCabinChanges = new HashMap<>();
        }
        if (!this.pendingCabinChanges.containsKey(playerName)) {
            this.pendingCabinChanges.put(playerName, new ArrayList<>());
        }
        this.pendingCabinChanges.get(playerName).add(cabinData);
    }
    
    /**
     * Clears all pending cabin changes for a specific player.
     * 
     * @param playerName the name of the player whose pending changes should be cleared
     */
    public void clearPendingCabinChanges(String playerName) {
        if (this.pendingCabinChanges != null) {
            this.pendingCabinChanges.remove(playerName);
        }
    }

    /**
     * Returns a string representation of the PopulateShipStateSnapshot object.
     * 
     * @return a string representing the object
     */
    @Override
    public String toString() {
        return "PopulateShipStateSnapshot{" +
                "playersReady=" + playersReady +
                ", playerCabins=" + playerCabins.keySet() +
                ", playerVitalSupports=" + playerVitalSupports.keySet() +
                ", numPlayersReady=" + numPlayersReady +
                ", totalPlayers=" + totalPlayers +
                ", phaseCompleted=" + phaseCompleted +
                ", recentCabinChanges=" + recentCabinChanges +
                '}';
    }
}