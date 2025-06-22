package org.example.Network.DTO;

import java.awt.Color;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * DTO per trasferire i dati delle AdventureCard attraverso la rete
 */
public class AdventureCardData implements Serializable {
    private static final long serialVersionUID = 1L;

    private String cardType;
    private int id;
    private int level;

    // Dati comuni a tutte le carte
    private Map<String, Object> cardSpecificData;

    public AdventureCardData() {}

    public AdventureCardData(String cardType, int id, int level) {
        this.cardType = cardType;
        this.id = id;
        this.level = level;
    }

    public AdventureCardData(int id, int level, String cardType, Map<String, Object> cardSpecificData) {
        this.id = id;
        this.level = level;
        this.cardType = cardType;
        this.cardSpecificData = cardSpecificData;
    }

    // Getters and Setters
    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public Map<String, Object> getCardSpecificData() {
        return cardSpecificData;
    }

    public void setCardSpecificData(Map<String, Object> cardSpecificData) {
        this.cardSpecificData = cardSpecificData;
    }

    // Metodi helper per accedere ai dati specifici delle carte
    public Object getCardProperty(String propertyName) {
        return cardSpecificData != null ? cardSpecificData.get(propertyName) : null;
    }

    public Integer getIntProperty(String propertyName) {
        Object value = getCardProperty(propertyName);
        return value instanceof Integer ? (Integer) value : null;
    }

    public String getStringProperty(String propertyName) {
        Object value = getCardProperty(propertyName);
        return value instanceof String ? (String) value : null;
    }

    @SuppressWarnings("unchecked")
    public List<Object> getListProperty(String propertyName) {
        Object value = getCardProperty(propertyName);
        return value instanceof List ? (List<Object>) value : null;
    }

    // Metodi specifici per ogni tipo di carta

    // Pirates
    public Integer getCannonStrength() {
        return getIntProperty("cannonStrength");
    }

    public Integer getCredit() {
        return getIntProperty("credit");
    }

    public Integer getLostDays() {
        return getIntProperty("lostDays");
    }

    @SuppressWarnings("unchecked")
    public List<Object> getFire() {
        return getListProperty("fire");
    }

    // Slavers
    public Integer getNumLostAstronauts() {
        return getIntProperty("numLostAstronauts");
    }

    // Smugglers
    public Integer getLostCargo() {
        return getIntProperty("lostCargo");
    }

    @SuppressWarnings("unchecked")
    public List<Color> getCargo() {
        Object cargo = getCardProperty("cargo");
        return cargo instanceof List ? (List<Color>) cargo : null;
    }

    // AbandonedShip
    public Integer getNumNeededAstronaut() {
        return getIntProperty("numNeededAstronaut");
    }

    public Integer getReward() {
        return getIntProperty("reward");
    }

    // AbandonedStation
    public Integer getNeededAstros() {
        return getIntProperty("neededAstros");
    }

    @SuppressWarnings("unchecked")
    public List<Color> getCargos() {
        Object cargos = getCardProperty("cargos");
        return cargos instanceof List ? (List<Color>) cargos : null;
    }

    // Planets
    public Integer getNumPlanets() {
        return getIntProperty("numPlanets");
    }

    @SuppressWarnings("unchecked")
    public List<Map<Color, Integer>> getCargoForPlanet() {
        Object cargoForPlanet = getCardProperty("cargoForPlanet");
        return cargoForPlanet instanceof List ? (List<Map<Color, Integer>>) cargoForPlanet : null;
    }

    @SuppressWarnings("unchecked")
    public List<Map<Color, Integer>> getCargoPlanet() {
        Object cargoPlanet = getCardProperty("cargoPlanet");
        return cargoPlanet instanceof List ? (List<Map<Color, Integer>>) cargoPlanet : null;
    }

    // CombatZone
    @SuppressWarnings("unchecked")
    public List<Object> getEffects() {
        return getListProperty("effects");
    }

    // MeteorSwarm
    public Integer getNumBigMeteor() {
        return getIntProperty("numBigMeteor");
    }

    public Integer getNumSmallMeteor() {
        return getIntProperty("numSmallMeteor");
    }

    // Epidemic
    public Integer getNumAstronautLost() {
        return getIntProperty("numAstronautLost");
    }

    // OpenSpace
    public Integer getEngineStrength() {
        return getIntProperty("engineStrength");
    }

    public Integer getDaysGained() {
        return getIntProperty("daysGained");
    }

    // StarDust
    public Integer getCrewLost() {
        return getIntProperty("crewLost");
    }

    @Override
    public String toString() {
        return "AdventureCardData{" +
                "cardType='" + cardType + '\'' +
                ", id=" + id +
                ", level=" + level +
                ", cardSpecificData=" + cardSpecificData +
                '}';
    }
}
