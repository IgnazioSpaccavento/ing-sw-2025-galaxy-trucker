package org.example.Network.DTO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.Component.VitalSupportData;


public class PopulateShipStateSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<String> playersReady;
    private Map<String, List<CabineData>> playerCabins;
    private Map<String, List<VitalSupportData>> playerVitalSupports;
    private int numPlayersReady;
    private int totalPlayers;
    private boolean phaseCompleted;
    
    // Campo per tracciare i cambiamenti recenti delle cabine
    private List<String> recentCabinChanges;
    
    // Campo per tracciare i cambiamenti pendenti (non ancora applicati alla ship)
    private Map<String, List<CabineData>> pendingCabinChanges;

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

    public List<String> getPlayersReady() {
        return playersReady;
    }

    public void setPlayersReady(List<String> playersReady) {
        this.playersReady = playersReady != null ? playersReady : new ArrayList<>();
    }

    public Map<String, List<CabineData>> getPlayerCabins() {
        return playerCabins;
    }

    public void setPlayerCabins(Map<String, List<CabineData>> playerCabins) {
        this.playerCabins = playerCabins != null ? playerCabins : new HashMap<>();
    }

    public Map<String, List<VitalSupportData>> getPlayerVitalSupports() {
        return playerVitalSupports;
    }

    public void setPlayerVitalSupports(Map<String, List<VitalSupportData>> playerVitalSupports) {
        this.playerVitalSupports = playerVitalSupports != null ? playerVitalSupports : new HashMap<>();
    }

    public int getNumPlayersReady() {
        return numPlayersReady;
    }

    public void setNumPlayersReady(int numPlayersReady) {
        this.numPlayersReady = numPlayersReady;
    }

    public int getTotalPlayers() {
        return totalPlayers;
    }

    public void setTotalPlayers(int totalPlayers) {
        this.totalPlayers = totalPlayers;
    }

    public boolean isPhaseCompleted() {
        return phaseCompleted;
    }

    public void setPhaseCompleted(boolean phaseCompleted) {
        this.phaseCompleted = phaseCompleted;
    }
    
    public List<String> getRecentCabinChanges() {
        return recentCabinChanges;
    }

    public void setRecentCabinChanges(List<String> recentCabinChanges) {
        this.recentCabinChanges = recentCabinChanges != null ? recentCabinChanges : new ArrayList<>();
    }
    
    public void addCabinChange(String change) {
        if (this.recentCabinChanges == null) {
            this.recentCabinChanges = new ArrayList<>();
        }
        
        // Aggiungi timestamp e formattazione migliorata
        String timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        String formattedChange = String.format("[%s] %s", timestamp, change);
        
        this.recentCabinChanges.add(formattedChange);
        
        // Mantieni solo gli ultimi 10 cambiamenti per avere più cronologia
        if (this.recentCabinChanges.size() > 10) {
            this.recentCabinChanges.remove(0);
        }
    }
    
    /**
     * Aggiunge un cambiamento formattato con informazioni dettagliate
     */
    public void addDetailedCabinChange(String playerName, int x, int y, String changeType, String oldValue, String newValue) {
        String detailedChange = String.format("%s changed cabin (%d,%d): %s %s → %s", 
            playerName, x, y, changeType, oldValue, newValue);
        addCabinChange(detailedChange);
    }

    public Map<String, List<CabineData>> getPendingCabinChanges() {
        return pendingCabinChanges;
    }

    public void setPendingCabinChanges(Map<String, List<CabineData>> pendingCabinChanges) {
        this.pendingCabinChanges = pendingCabinChanges != null ? pendingCabinChanges : new HashMap<>();
    }
    
    public void addPendingCabinChange(String playerName, CabineData cabinData) {
        if (this.pendingCabinChanges == null) {
            this.pendingCabinChanges = new HashMap<>();
        }
        if (!this.pendingCabinChanges.containsKey(playerName)) {
            this.pendingCabinChanges.put(playerName, new ArrayList<>());
        }
        this.pendingCabinChanges.get(playerName).add(cabinData);
    }
    
    public void clearPendingCabinChanges(String playerName) {
        if (this.pendingCabinChanges != null) {
            this.pendingCabinChanges.remove(playerName);
        }
    }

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