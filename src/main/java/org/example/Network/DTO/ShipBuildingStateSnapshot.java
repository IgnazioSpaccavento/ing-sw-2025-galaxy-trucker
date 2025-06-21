package org.example.Network.DTO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO specifico per ShipBuildingState contenente tutti gli attributi necessari per la TUI
 */
public class ShipBuildingStateSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int componentsCount;
    private List<ComponentData> uncoveredComponents;
    private List<Integer> initialRanking; // Posizioni dei giocatori pronti
    private boolean secondTimerFinished;
    private boolean thirdTimerStarted;
    private boolean timeOut;
    private int level;
    private List<Integer> smallDecksCount; // Numero di carte in ogni small deck
    
    public ShipBuildingStateSnapshot() {
        this.uncoveredComponents = new ArrayList<>();
        this.initialRanking = new ArrayList<>();
        this.smallDecksCount = new ArrayList<>();
        this.componentsCount = 0;
        this.secondTimerFinished = false;
        this.thirdTimerStarted = false;
        this.timeOut = false;
        this.level = 1;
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
    
    @Override
    public String toString() {
        return "ShipBuildingStateSnapshot{" +
                "componentsCount=" + componentsCount +
                ", uncoveredComponents=" + uncoveredComponents.size() +
                ", initialRanking=" + initialRanking +
                ", secondTimerFinished=" + secondTimerFinished +
                ", thirdTimerStarted=" + thirdTimerStarted +
                ", timeOut=" + timeOut +
                ", level=" + level +
                ", smallDecksCount=" + smallDecksCount +
                '}';
    }
} 