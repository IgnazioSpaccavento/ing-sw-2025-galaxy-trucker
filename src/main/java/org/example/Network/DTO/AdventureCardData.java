package org.example.Network.DTO;

import java.awt.Color;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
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
        if (cargo instanceof List) {
            List<?> cargoList = (List<?>) cargo;
            List<Color> colorList = new ArrayList<>();
            for (Object item : cargoList) {
                if (item instanceof String) {
                    Color color = convertStringToColor((String) item);
                    if (color != null) {
                        colorList.add(color);
                    }
                } else if (item instanceof Color) {
                    colorList.add((Color) item);
                }
            }
            return colorList;
        }
        return null;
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
        if (cargos instanceof List) {
            List<?> cargoList = (List<?>) cargos;
            List<Color> colorList = new ArrayList<>();
            for (Object item : cargoList) {
                if (item instanceof String) {
                    Color color = convertStringToColor((String) item);
                    if (color != null) {
                        colorList.add(color);
                    }
                } else if (item instanceof Color) {
                    colorList.add((Color) item);
                }
            }
            return colorList;
        }
        return null;
    }

    /**
     * Helper method to convert string representation of colors to Color objects
     */
    private Color convertStringToColor(String colorString) {
        if (colorString == null) return null;

        // Handle both "java.awt.Color[r=255,g=0,b=0]" format and simple "RED" format
        if (colorString.startsWith("java.awt.Color")) {
            // Parse the RGB values from toString() format
            try {
                int rStart = colorString.indexOf("r=") + 2;
                int rEnd = colorString.indexOf(",", rStart);
                int r = Integer.parseInt(colorString.substring(rStart, rEnd));

                int gStart = colorString.indexOf("g=") + 2;
                int gEnd = colorString.indexOf(",", gStart);
                int g = Integer.parseInt(colorString.substring(gStart, gEnd));

                int bStart = colorString.indexOf("b=") + 2;
                int bEnd = colorString.indexOf("]", bStart);
                int b = Integer.parseInt(colorString.substring(bStart, bEnd));

                return new Color(r, g, b);
            } catch (Exception e) {
                System.err.println("Error parsing color string: " + colorString);
                return null;
            }
        } else {
            // Handle simple color names
            return switch (colorString.toUpperCase()) {
                case "RED" -> Color.RED;
                case "GREEN" -> Color.GREEN;
                case "BLUE" -> Color.BLUE;
                case "YELLOW" -> Color.YELLOW;
                case "BLACK" -> Color.BLACK;
                case "WHITE" -> Color.WHITE;
                case "CYAN" -> Color.CYAN;
                case "MAGENTA" -> Color.MAGENTA;
                case "ORANGE" -> Color.ORANGE;
                case "PINK" -> Color.PINK;
                default -> {
                    System.err.println("Unknown color name: " + colorString);
                    yield null;
                }
            };
        }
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
        if (cargoPlanet instanceof List) {
            List<?> planetList = (List<?>) cargoPlanet;
            List<Map<Color, Integer>> convertedPlanets = new ArrayList<>();

            for (Object planetObj : planetList) {
                if (planetObj instanceof Map) {
                    Map<?, ?> planetMap = (Map<?, ?>) planetObj;
                    Map<Color, Integer> convertedPlanet = new HashMap<>();

                    for (Map.Entry<?, ?> entry : planetMap.entrySet()) {
                        if (entry.getKey() instanceof String && entry.getValue() instanceof Integer) {
                            String colorString = (String) entry.getKey();
                            Integer quantity = (Integer) entry.getValue();
                            Color color = convertStringToColor(colorString);
                            if (color != null) {
                                convertedPlanet.put(color, quantity);
                            }
                        }
                    }
                    convertedPlanets.add(convertedPlanet);
                }
            }
            return convertedPlanets;
        }
        return null;
    }
    
    // CombatZone
    @SuppressWarnings("unchecked")
    public List<Object> getEffects() {
        return getListProperty("effects");
    }


    @SuppressWarnings("unchecked")
    public Map<String, Object> getZoneOne() {
        Object zoneOne = getCardProperty("zoneOne");
        return zoneOne instanceof Map ? (Map<String, Object>) zoneOne : null;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getZoneTwo() {
        Object zoneTwo = getCardProperty("zoneTwo");
        return zoneTwo instanceof Map ? (Map<String, Object>) zoneTwo : null;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getZoneThree() {
        Object zoneThree = getCardProperty("zoneThree");
        return zoneThree instanceof Map ? (Map<String, Object>) zoneThree : null;
    }

    public Integer getCurrentZone() {
        return getIntProperty("currentZone");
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
