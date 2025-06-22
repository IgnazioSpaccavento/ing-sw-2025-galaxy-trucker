package org.example.Network.DTO;

import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.Component.VitalSupportData;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class PopulateShipStateSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<String> playersReady;
    private Map<String, List<CabineData>> playerCabins;
    private Map<String, List<VitalSupportData>> playerVitalSupports;
    private int numPlayersReady;
    private int totalPlayers;

    private boolean phaseCompleted;

    public PopulateShipStateSnapshot() {
        this.playersReady = new ArrayList<>();
        this.playerCabins = new HashMap<>();
        this.playerVitalSupports = new HashMap<>();
        this.numPlayersReady = 0;
        this.totalPlayers = 0;
        this.phaseCompleted = false;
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

    @Override
    public String toString() {
        return "PopulateShipStateSnapshot{" +
                "playersReady=" + playersReady +
                ", playerCabins=" + playerCabins.keySet() +
                ", playerVitalSupports=" + playerVitalSupports.keySet() +
                ", numPlayersReady=" + numPlayersReady +
                ", totalPlayers=" + totalPlayers +
                ", phaseCompleted=" + phaseCompleted +
                '}';
    }
}