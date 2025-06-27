package org.example.Network.DTO;

import java.awt.Color;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the data structure for an adventure card in a game.
 * This class stores various properties and attributes associated with an adventure card
 * and provides utility methods to access these properties.
 *
 * Implements the Serializable interface to allow objects of this class to be serialized and deserialized.
 */
public class AdventureCardData implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String cardType;
    private int id;
    private int level;
    
    
    private Map<String, Object> cardSpecificData;
    
    /**
     * Default constructor that creates an empty AdventureCardData object.
     */
    public AdventureCardData() {}
    
    /**
     * Constructor that creates an AdventureCardData object with basic properties.
     * 
     * @param cardType the type of the adventure card
     * @param id the unique identifier of the card
     * @param level the level of the card:
     */
    public AdventureCardData(String cardType, int id, int level) {
        this.cardType = cardType;
        this.id = id;
        this.level = level;
    }
    
    /**
     * Constructor that creates an AdventureCardData object with all properties.
     * 
     * @param id the unique identifier of the card
     * @param level the level of the card
     * @param cardType the type of the adventure card
     * @param cardSpecificData the specific data associated with the card
     */
    public AdventureCardData(int id, int level, String cardType, Map<String, Object> cardSpecificData) {
        this.id = id;
        this.level = level;
        this.cardType = cardType;
        this.cardSpecificData = cardSpecificData;
    }
    
    
    /**
     * Returns the type of the adventure card.
     * 
     * @return the card type
     */
    public String getCardType() {
        return cardType;
    }
    
    /**
     * Returns the unique identifier of the card.
     * 
     * @return the card ID
     */
    public int getId() {
        return id;
    }
    
    /**
     * Sets the unique identifier of the card.
     * 
     * @param id the card ID
     */
    public void setId(int id) {
        this.id = id;
    }
    
    /**
     * Returns the level of the card.
     * 
     * @return the card level
     */
    public int getLevel() {
        return level;
    }
    
    /**
     * Sets the level of the card.
     * 
     * @param level the card level
     */
    public void setLevel(int level) {
        this.level = level;
    }
    
    /**
     * Returns the specific data associated with the card.
     * 
     * @return the card-specific data map
     */
    public Map<String, Object> getCardSpecificData() {
        return cardSpecificData;
    }
    
    /**
     * Sets the specific data associated with the card.
     * 
     * @param cardSpecificData the card-specific data map
     */
    public void setCardSpecificData(Map<String, Object> cardSpecificData) {
        this.cardSpecificData = cardSpecificData;
    }
    
    
    /**
     * Retrieves a property value from the card's specific data.
     * 
     * @param propertyName the name of the property to retrieve
     * @return the property value, or null if not found
     */
    public Object getCardProperty(String propertyName) {
        return cardSpecificData != null ? cardSpecificData.get(propertyName) : null;
    }
    
    /**
     * Retrieves an integer property value from the card's specific data.
     * 
     * @param propertyName the name of the property to retrieve
     * @return the integer property value, or null if not found or not an integer
     */
    public Integer getIntProperty(String propertyName) {
        Object value = getCardProperty(propertyName);
        return value instanceof Integer ? (Integer) value : null;
    }
    
    /**
     * Retrieves a string property value from the card's specific data.
     * 
     * @param propertyName the name of the property to retrieve
     * @return the string property value, or null if not found or not a string
     */
    public String getStringProperty(String propertyName) {
        Object value = getCardProperty(propertyName);
        return value instanceof String ? (String) value : null;
    }
    
    /**
     * Retrieves a list property value from the card's specific data.
     * 
     * @param propertyName the name of the property to retrieve
     * @return the list property value, or null if not found or not a list
     */
    @SuppressWarnings("unchecked")
    public List<Object> getListProperty(String propertyName) {
        Object value = getCardProperty(propertyName);
        return value instanceof List ? (List<Object>) value : null;
    }
    
    
    
    
    /**
     * Returns the cannon strength value from the card data.
     * 
     * @return the cannon strength, or null if not available
     */
    public Integer getCannonStrength() {
        return getIntProperty("cannonStrength");
    }
    
    /**
     * Returns the credit value from the card data.
     * 
     * @return the credit amount, or null if not available
     */
    public Integer getCredit() {
        return getIntProperty("credit");
    }
    
    /**
     * Returns the number of lost days from the card data.
     * 
     * @return the number of lost days, or null if not available
     */
    public Integer getLostDays() {
        return getIntProperty("lostDays");
    }
    
    /**
     * Returns the fire data from the card.
     * 
     * @return the fire data as a list, or null if not available
     */
    @SuppressWarnings("unchecked")
    public List<Object> getFire() {
        return getListProperty("fire");
    }
    
    
    /**
     * Returns the number of lost astronauts from the card data.
     * 
     * @return the number of lost astronauts, or null if not available
     */
    public Integer getNumLostAstronauts() {
        return getIntProperty("numLostAstronauts");
    }
    
    
    /**
     * Returns the number of lost cargo from the card data.
     * 
     * @return the number of lost cargo, or null if not available
     */
    public Integer getLostCargo() {
        return getIntProperty("lostCargo");
    }
    
    /**
     * Returns the cargo list as Color objects from the card data.
     * 
     * @return the list of cargo colors, or null if not available
     */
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
    
    
    /**
     * Returns the number of needed astronauts from the card data.
     * 
     * @return the number of needed astronauts, or null if not available
     */
    public Integer getNumNeededAstronaut() {
        return getIntProperty("numNeededAstronaut");
    }
    
    /**
     * Returns the reward value from the card data.
     * 
     * @return the reward amount, or null if not available
     */
    public Integer getReward() {
        return getIntProperty("reward");
    }
    
    
    /**
     * Returns the number of needed astronauts from the card data.
     * 
     * @return the number of needed astronauts, or null if not available
     */
    public Integer getNeededAstros() {
        return getIntProperty("neededAstros");
    }
    
    /**
     * Returns the cargos list as Color objects from the card data.
     * 
     * @return the list of cargo colors, or null if not available
     */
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
     * Converts a string representation of a color to a Color object.
     * Supports both Color object string representations and predefined color names.
     * 
     * @param colorString the string representation of the color
     * @return the Color object, or null if conversion fails
     */
    private Color convertStringToColor(String colorString) {
        if (colorString == null) return null;

        
        if (colorString.startsWith("java.awt.Color")) {
            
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
    
    
    /**
     * Returns the number of planets from the card data.
     * 
     * @return the number of planets, or null if not available
     */
    public Integer getNumPlanets() {
        return getIntProperty("numPlanets");
    }

    /**
     * Returns the cargo data for planets from the card data.
     * 
     * @return the cargo data for planets, or null if not available
     */
    @SuppressWarnings("unchecked")
    public List<Map<Color, Integer>> getCargoForPlanet() {
        Object cargoForPlanet = getCardProperty("cargoForPlanet");
        return cargoForPlanet instanceof List ? (List<Map<Color, Integer>>) cargoForPlanet : null;
    }

    /**
     * Returns the cargo planet data from the card data.
     * Converts string color representations to Color objects.
     * 
     * @return the cargo planet data, or null if not available
     */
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
    
    
    /**
     * Returns the effects data from the card.
     * 
     * @return the effects data as a list, or null if not available
     */
    @SuppressWarnings("unchecked")
    public List<Object> getEffects() {
        return getListProperty("effects");
    }


    /**
     * Returns the zone one data from the card.
     * 
     * @return the zone one data as a map, or null if not available
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getZoneOne() {
        Object zoneOne = getCardProperty("zoneOne");
        return zoneOne instanceof Map ? (Map<String, Object>) zoneOne : null;
    }

    /**
     * Returns the zone two data from the card.
     * 
     * @return the zone two data as a map, or null if not available
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getZoneTwo() {
        Object zoneTwo = getCardProperty("zoneTwo");
        return zoneTwo instanceof Map ? (Map<String, Object>) zoneTwo : null;
    }

    /**
     * Returns the zone three data from the card.
     * 
     * @return the zone three data as a map, or null if not available
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getZoneThree() {
        Object zoneThree = getCardProperty("zoneThree");
        return zoneThree instanceof Map ? (Map<String, Object>) zoneThree : null;
    }

    /**
     * Returns the current zone from the card data.
     * 
     * @return the current zone, or null if not available
     */
    public Integer getCurrentZone() {
        return getIntProperty("currentZone");
    }

    
    /**
     * Returns the number of big meteors from the card data.
     * 
     * @return the number of big meteors, or null if not available
     */
    public Integer getNumBigMeteor() {
        return getIntProperty("numBigMeteor");
    }

    /**
     * Returns the number of small meteors from the card data.
     * 
     * @return the number of small meteors, or null if not available
     */
    public Integer getNumSmallMeteor() {
        return getIntProperty("numSmallMeteor");
    }

    
    /**
     * Returns the number of astronauts lost from the card data.
     * 
     * @return the number of astronauts lost, or null if not available
     */
    public Integer getNumAstronautLost() {
        return getIntProperty("numAstronautLost");
    }

    
    /**
     * Returns the engine strength from the card data.
     * 
     * @return the engine strength, or null if not available
     */
    public Integer getEngineStrength() {
        return getIntProperty("engineStrength");
    }

    /**
     * Returns the number of days gained from the card data.
     * 
     * @return the number of days gained, or null if not available
     */
    public Integer getDaysGained() {
        return getIntProperty("daysGained");
    }

    
    /**
     * Returns the number of crew lost from the card data.
     * 
     * @return the number of crew lost, or null if not available
     */
    public Integer getCrewLost() {
        return getIntProperty("crewLost");
    }

    /**
     * Returns a string representation of the AdventureCardData object.
     * 
     * @return a string representing the object
     */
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
