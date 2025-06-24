package org.example.Network.DTO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Network.DTO.Component.ComponentData;

/**
 * DTO specifico per ShipBuildingState contenente tutti gli attributi necessari per la TUI
 */
public class ShipBuildingStateSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int componentsCount;
    private List<ComponentData> uncoveredComponents;
    private List<Integer> initialRanking; // Posizioni dei giocatori pronti
    private int readyPlayersCount; // Numero di giocatori che sono pronti
    private Map<String, Integer> readyPlayersPositions; // Mappa nickname -> posizione nel ranking
    private boolean secondTimerFinished;
    private boolean thirdTimerStarted;
    private boolean timeOut;
    private int level;
    private List<Integer> smallDecksCount; // Numero di carte in ogni small deck
    
    // Campi per i timer rimanenti (solo per livello 2)
    private int currentActiveTimer;
    private long firstTimerRemainingSeconds;
    private long secondTimerRemainingSeconds;
    private long thirdTimerRemainingSeconds;
    
    // Nuovi campi per gestire i deck visualizzati
    private Map<Integer, String> deckOwners; // Mappa deck index -> nickname giocatore
    private Map<String, Integer> playerViewingDeck; // Mappa nickname -> deck index
    private Map<String, List<AdventureCardData>> playerDeckView; // Mappa nickname -> contenuto deck (DTO)
    
    // Campo per gestire la visualizzazione delle navi nemiche
    private Map<String, String> playerViewingShip; // Mappa nickname -> nickname nave visualizzata
    
    private Map<String, PlayerShipData> playerShips;
    
    public ShipBuildingStateSnapshot() {
        this.uncoveredComponents = new ArrayList<>();
        this.initialRanking = new ArrayList<>();
        this.smallDecksCount = new ArrayList<>();
        this.deckOwners = new HashMap<>();
        this.playerViewingDeck = new HashMap<>();
        this.playerDeckView = new HashMap<>();
        this.playerViewingShip = new HashMap<>();
        this.playerShips = new HashMap<>();
        this.readyPlayersPositions = new HashMap<>();
        this.componentsCount = 0;
        this.readyPlayersCount = 0;
        this.secondTimerFinished = false;
        this.thirdTimerStarted = false;
        this.timeOut = false;
        this.level = 1;
        this.currentActiveTimer = 0;
        this.firstTimerRemainingSeconds = 0;
        this.secondTimerRemainingSeconds = 0;
        this.thirdTimerRemainingSeconds = 0;
    }
    
    // Getters and Setters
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
    
    // Getters e Setters per i nuovi campi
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
    
    // Getters e Setters per i timer rimanenti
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
                ", playerShips=" + playerShips +
                '}';
    }
} 