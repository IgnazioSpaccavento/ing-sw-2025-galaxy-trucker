package org.example.Network.DTO;

import org.example.Network.DTO.Component.ComponentData;

import java.io.Serializable;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public class GameStateSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;
    private int level;
    private int numPlayers;
    private String stateName;
    private String playerNickname;
    private PlayerShipData playerShip;
    private Map<String, PlayerShipData> otherPlayersShips;
    private Map<String, PlayerShipData> allPlayersData;
    private long timestamp;
    private int componentsCount;
    private List<Integer> bookedComponents;
    private ComponentData tookComponent;
    private List<ComponentData> uncoveredComponents;
    private int decksCount;

    private ShipBuildingStateSnapshot shipBuildingStateSnapshot;
    private PopulateShipStateSnapshot populateShipStateSnapshot;

    private boolean forceUpdate;
    private String lastAction;
    private String lastActionPlayer;
    private AdventureCardData abandonedShipCard;

    public GameStateSnapshot() {
        this.otherPlayersShips = new HashMap<>();
        this.allPlayersData = new HashMap<>();
        this.bookedComponents = new ArrayList<>();
        this.uncoveredComponents = new ArrayList<>();
        this.timestamp = System.currentTimeMillis();
        this.componentsCount = 0;
        this.decksCount = 0;
        this.shipBuildingStateSnapshot = null;
        this.forceUpdate = false;
        this.lastAction = null;
        this.lastActionPlayer = null;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getNumPlayers() {
        return numPlayers;
    }

    public void setNumPlayers(int numPlayers) {
        this.numPlayers = numPlayers;
    }

    public String getStateName() {
        return stateName;
    }

    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    public String getPlayerNickname() {
        return playerNickname;
    }

    public void setPlayerNickname(String playerNickname) {
        this.playerNickname = playerNickname;
    }

    public PlayerShipData getPlayerShip() {
        return playerShip;
    }

    public void setPlayerShip(PlayerShipData playerShip) {
        this.playerShip = playerShip;
    }

    public Map<String, PlayerShipData> getOtherPlayersShips() {
        return otherPlayersShips;
    }

    public void setOtherPlayersShips(Map<String, PlayerShipData> otherPlayersShips) {
        this.otherPlayersShips = otherPlayersShips != null ? otherPlayersShips : new HashMap<>();
    }

    public Map<String, PlayerShipData> getAllPlayersData() {
        return allPlayersData;
    }

    public void setAllPlayersData(Map<String, PlayerShipData> allPlayersData) {
        this.allPlayersData = allPlayersData != null ? allPlayersData : new HashMap<>();
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public int getComponentsCount() {
        return componentsCount;
    }

    public void setComponentsCount(int componentsCount) {
        this.componentsCount = componentsCount;
    }

    public List<Integer> getBookedComponents() {
        return bookedComponents;
    }

    public void setBookedComponents(List<Integer> bookedComponents) {
        this.bookedComponents = bookedComponents != null ? bookedComponents : new ArrayList<>();
    }

    public ComponentData getTookComponent() {
        return tookComponent;
    }

    public void setTookComponent(ComponentData tookComponent) {
        this.tookComponent = tookComponent;
    }

    public List<ComponentData> getUncoveredComponents() {
        return uncoveredComponents;
    }

    public void setUncoveredComponents(List<ComponentData> uncoveredComponents) {
        this.uncoveredComponents = uncoveredComponents != null ? uncoveredComponents : new ArrayList<>();
    }

    public int getDecksCount() {
        return decksCount;
    }

    public void setDecksCount(int decksCount) {
        this.decksCount = decksCount;
    }

    public ShipBuildingStateSnapshot getShipBuildingStateSnapshot() {
        return shipBuildingStateSnapshot;
    }

    public void setShipBuildingStateSnapshot(ShipBuildingStateSnapshot shipBuildingStateSnapshot) {
        this.shipBuildingStateSnapshot = shipBuildingStateSnapshot;
    }

    public PopulateShipStateSnapshot getPopulateShipStateSnapshot() {
        return populateShipStateSnapshot;
    }

    public void setPopulateShipStateSnapshot(PopulateShipStateSnapshot populateShipStateSnapshot) {
        this.populateShipStateSnapshot = populateShipStateSnapshot;
    }

    public boolean isForceUpdate() {
        return forceUpdate;
    }

    public void setForceUpdate(boolean forceUpdate) {
        this.forceUpdate = forceUpdate;
    }

    public String getLastAction() {
        return lastAction;
    }

    public void setLastAction(String lastAction) {
        this.lastAction = lastAction;
    }

    public String getLastActionPlayer() {
        return lastActionPlayer;
    }

    public void setLastActionPlayer(String lastActionPlayer) {
        this.lastActionPlayer = lastActionPlayer;
    }

    public AdventureCardData getAbandonedShipCard() {
        return abandonedShipCard;
    }

    public void setAbandonedShipCard(AdventureCardData abandonedShipCard) {
        this.abandonedShipCard = abandonedShipCard;
    }

    /**
     * Marca lo snapshot per un aggiornamento forzato a causa di un'azione specifica
     */
    public void markForUpdate(String playerNick, String action) {
        this.forceUpdate = true;
        this.lastAction = action;
        this.lastActionPlayer = playerNick;
        this.timestamp = System.currentTimeMillis();
    }

    public PlayerShipData getPlayerData(String nickname) {
        return allPlayersData.get(nickname);
    }

    public void addPlayerData(String nickname, PlayerShipData data) {
        if (allPlayersData == null) {
            allPlayersData = new HashMap<>();
        }
        allPlayersData.put(nickname, data);
    }

    public boolean isValid() {
        return stateName != null && !stateName.trim().isEmpty() &&
                level > 0 && numPlayers > 0;
    }

    public boolean isConsistent() {
        if (playerShip == null) return false;

        if (tookComponent != null && playerShip.getTookComponent() == null)
            return false;

        return true;
    }

    @Override
    public String toString() {
        return "GameStateSnapshot{" +
                "level=" + level +
                ", numPlayers=" + numPlayers +
                ", stateName='" + stateName + '\'' +
                ", playerNickname='" + playerNickname + '\'' +
                ", playersCount=" + (allPlayersData != null ? allPlayersData.size() : 0) +
                ", componentsCount=" + componentsCount +
                ", timestamp=" + timestamp +
                '}';
    }
}



