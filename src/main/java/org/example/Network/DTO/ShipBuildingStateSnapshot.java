package org.example.Network.DTO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Network.DTO.Component.ComponentData;

public class ShipBuildingStateSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int componentsCount;
    private List<ComponentData> uncoveredComponents;
    private List<Integer> initialRanking; 
    private int readyPlayersCount; 
    private Map<String, Integer> readyPlayersPositions; 
    private boolean secondTimerFinished;
    private boolean thirdTimerStarted;
    private boolean timeOut;
    private int level;
    private List<Integer> smallDecksCount; 
    
    
    private int currentActiveTimer;
    private long firstTimerRemainingSeconds;
    private long secondTimerRemainingSeconds;
    private long thirdTimerRemainingSeconds;
    
    
    private Map<Integer, String> deckOwners; 
    private Map<String, Integer> playerViewingDeck; 
    private Map<String, List<AdventureCardData>> playerDeckView; 
    
    
    private Map<String, String> playerViewingShip; 
    
    
    private Map<String, Boolean> playerRemoveMoment; 
    
    
    private Map<String, Boolean> playerChooseShipPart; 
    private Map<String, List<List<List<Integer>>>> playerShipParts; 
    
    private Map<String, PlayerShipData> playerShips;
    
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
        
        
        this.currentActiveTimer = 1;
        this.firstTimerRemainingSeconds = 0;
        this.secondTimerRemainingSeconds = 0;
        this.thirdTimerRemainingSeconds = 0;
    }
    
    
    public int getComponentsCount() {
        return componentsCount;
    }
    
    public void setComponentsCount(int componentsCount) {
        this.componentsCount = componentsCount;
    }
    
    public List<ComponentData> getUncoveredComponents() {
        return uncoveredComponents;
    }
    
    public void setUncoveredComponents(List<ComponentData> uncoveredComponents) {
        this.uncoveredComponents = uncoveredComponents != null ? uncoveredComponents : new ArrayList<>();
    }
    
    public List<Integer> getInitialRanking() {
        return initialRanking;
    }
    
    public void setInitialRanking(List<Integer> initialRanking) {
        this.initialRanking = initialRanking != null ? initialRanking : new ArrayList<>();
    }
    
    public int getReadyPlayersCount() {
        return readyPlayersCount;
    }
    
    public void setReadyPlayersCount(int readyPlayersCount) {
        this.readyPlayersCount = readyPlayersCount;
    }
    
    public Map<String, Integer> getReadyPlayersPositions() {
        return readyPlayersPositions != null ? readyPlayersPositions : new HashMap<>();
    }
    
    public void setReadyPlayersPositions(Map<String, Integer> readyPlayersPositions) {
        this.readyPlayersPositions = readyPlayersPositions;
    }
    
    public boolean isSecondTimerFinished() {
        return secondTimerFinished;
    }
    
    public void setSecondTimerFinished(boolean secondTimerFinished) {
        this.secondTimerFinished = secondTimerFinished;
    }
    
    public boolean isThirdTimerStarted() {
        return thirdTimerStarted;
    }
    
    public void setThirdTimerStarted(boolean thirdTimerStarted) {
        this.thirdTimerStarted = thirdTimerStarted;
    }
    
    public boolean isTimeOut() {
        return timeOut;
    }
    
    public void setTimeOut(boolean timeOut) {
        this.timeOut = timeOut;
    }
    
    public int getLevel() {
        return level;
    }
    
    public void setLevel(int level) {
        this.level = level;
    }
    
    public List<Integer> getSmallDecksCount() {
        return smallDecksCount;
    }
    
    public void setSmallDecksCount(List<Integer> smallDecksCount) {
        this.smallDecksCount = smallDecksCount != null ? smallDecksCount : new ArrayList<>();
    }
    
    
    public Map<Integer, String> getDeckOwners() {
        return deckOwners;
    }
    
    public void setDeckOwners(Map<Integer, String> deckOwners) {
        this.deckOwners = deckOwners != null ? deckOwners : new HashMap<>();
    }
    
    public Map<String, Integer> getPlayerViewingDeck() {
        return playerViewingDeck;
    }
    
    public void setPlayerViewingDeck(Map<String, Integer> playerViewingDeck) {
        this.playerViewingDeck = playerViewingDeck != null ? playerViewingDeck : new HashMap<>();
    }
    
    public Map<String, List<AdventureCardData>> getPlayerDeckView() {
        return playerDeckView;
    }
    
    public void setPlayerDeckView(Map<String, List<AdventureCardData>> playerDeckView) {
        this.playerDeckView = playerDeckView != null ? playerDeckView : new HashMap<>();
    }
    
    public Map<String, String> getPlayerViewingShip() {
        return playerViewingShip;
    }
    
    public void setPlayerViewingShip(Map<String, String> playerViewingShip) {
        this.playerViewingShip = playerViewingShip != null ? playerViewingShip : new HashMap<>();
    }
    
    public Map<String, Boolean> getPlayerRemoveMoment() {
        return playerRemoveMoment;
    }
    
    public void setPlayerRemoveMoment(Map<String, Boolean> playerRemoveMoment) {
        this.playerRemoveMoment = playerRemoveMoment;
    }
    
    public Map<String, PlayerShipData> getPlayerShips() {
        return playerShips;
    }

    public void setPlayerShips(Map<String, PlayerShipData> playerShips) {
        this.playerShips = playerShips != null ? playerShips : new HashMap<>();
    }

    public PlayerShipData getPlayerShipData(String nickname) {
        if (playerShips == null) return null;
        return playerShips.get(nickname);
    }
    
    
    public int getCurrentActiveTimer() {
        return currentActiveTimer;
    }
    
    public void setCurrentActiveTimer(int currentActiveTimer) {
        this.currentActiveTimer = currentActiveTimer;
    }
    
    public long getFirstTimerRemainingSeconds() {
        return firstTimerRemainingSeconds;
    }
    
    public void setFirstTimerRemainingSeconds(long firstTimerRemainingSeconds) {
        this.firstTimerRemainingSeconds = firstTimerRemainingSeconds;
    }
    
    public long getSecondTimerRemainingSeconds() {
        return secondTimerRemainingSeconds;
    }
    
    public void setSecondTimerRemainingSeconds(long secondTimerRemainingSeconds) {
        this.secondTimerRemainingSeconds = secondTimerRemainingSeconds;
    }
    
    public long getThirdTimerRemainingSeconds() {
        return thirdTimerRemainingSeconds;
    }
    
    public void setThirdTimerRemainingSeconds(long thirdTimerRemainingSeconds) {
        this.thirdTimerRemainingSeconds = thirdTimerRemainingSeconds;
    }
    
    public Map<String, Boolean> getPlayerChooseShipPart() {
        return playerChooseShipPart;
    }

    public void setPlayerChooseShipPart(Map<String, Boolean> playerChooseShipPart) {
        this.playerChooseShipPart = playerChooseShipPart;
    }

    public Map<String, List<List<List<Integer>>>> getPlayerShipParts() {
        return playerShipParts;
    }

    public void setPlayerShipParts(Map<String, List<List<List<Integer>>>> playerShipParts) {
        this.playerShipParts = playerShipParts;
    }
    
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