package org.example.Network.DTO;

import java.awt.Color;
import java.awt.Point;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.DataStructures.MutablePair;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Player;

/**
 * DTO (Data Transfer Object) class that represents a complete snapshot of the game state.
 * This class contains all the information necessary to synchronize the game state
 * between server and client, including player data, ships, components, adventure cards and various
 * game states.
 * 
 * <p>The class implements Serializable to allow object transmission through the network
 * and includes methods to manage updates, validations and access to player data.</p>
 * 
 * <p>This class is used to maintain game state synchronization between all connected clients,
 * ensuring that each player has a consistent view of the game progress.</p>
 * 
 * @version 1.0
 * @since 1.0
 * @see PlayerShipData
 * @see AdventureCardData
 * @see ComponentData
 * @see Serializable
 */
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
    private AdventureCardData abandonedStationCard;
    private AdventureCardData combatZoneCard;
    private AdventureCardData meteorSwarmCard;
    private AdventureCardData piratesCard;
    private AdventureCardData slaversCard;
    private AdventureCardData smugglersCard;
    private AdventureCardData planetsCard;
    private AdventureCardData openSpaceCard;
    private AdventureCardData epidemicCard;
    private AdventureCardData starDustCard;

    private Double cannonPower;
    private Player currentPlayer;
    private List<MutablePair<Player, Integer>> ranking;
    private Player playerWhoChose;
    private List<Player> playersWhoPassed = new ArrayList<>();
    private int removedAstros;

    
    private List<String> enoughAstroPlayers;
    private int currentPlayerTurn;
    private int landingPlayer;
    private List<Color> availableCargos;

    private int currentPlayerIndex;

    private int lostDays;
    private int credit;
    private int lostAstronauts;
    private int removedAstronauts;

    private List<String> defeatedPlayers;

    private int currentZone;
    private List<String> readyPlayers;
    private Map<String, Double> playerCannonPowers;

    private String weakPlayer;
    private int dices;
    private Boolean chooseShipPart;
    private List<List<Point>> shipParts;
    private int currentCannonFireDirection;
    private int currentCannonFireDimension;
    private List<Integer> canUseShield;
    private boolean needsDiceThrow;
    private boolean isPlayerTurn;

    private int neededBatteries;
    private List<MutablePair<BatteryComponent, Integer>> batteryMap;
    
    private Map<String, Double> playerEnginePowers;
    private Map<String, List<String>> playerSelectedEngines;
    private Map<String, Map<String, Integer>> playerSelectedBatteries;

    
    private Map<String, List<String>> playerSelectedCannons;
    private Map<String, Map<String, Integer>> playerSelectedCannonBatteries;

    
    private String astronautWeakPlayer;
    private Integer astronautsToRemove;
    private Integer astronautsRemoved;
    private Map<String, Map<String, Integer>> tempAstronautSelections; 
    private Boolean canFinishAstronautRemoval;

    private String minAstronautPlayer;
    private String zoneType;

    private List<String> playerNames;
    private List<Integer> listChoices;
    
    private Map<Player, Integer> enginePowerMap;
    private Map<String, Integer> enginePowerByName;
    private List<String> eliminatedPlayers;

    /**
     * Default constructor that initializes all fields with default values.
     * Creates a new instance of GameStateSnapshot with empty maps and lists
     * and current timestamp.
     */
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
        this.playerEnginePowers = new HashMap<>();
        this.playerSelectedEngines = new HashMap<>();
        this.playerSelectedBatteries = new HashMap<>();
        this.playerSelectedCannons = new HashMap<>();
        this.playerSelectedCannonBatteries = new HashMap<>();
        this.tempAstronautSelections = new HashMap<>();
        this.playerNames = new ArrayList<>();
        this.enginePowerMap = new HashMap<>();
        this.enginePowerByName = new HashMap<>();
        this.eliminatedPlayers = new ArrayList<>();
    }

    /**
     * Returns the current game level.
     * 
     * @return the game level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Sets the current game level.
     * 
     * @param level the game level
     */
    public void setLevel(int level) {
        this.level = level;
    }

    /**
     * Returns the number of players in the game.
     * 
     * @return the number of players
     */
    public int getNumPlayers() {
        return numPlayers;
    }

    /**
     * Sets the number of players in the game.
     * 
     * @param numPlayers the number of players
     */
    public void setNumPlayers(int numPlayers) {
        this.numPlayers = numPlayers;
    }

    /**
     * Returns the name of the current game state.
     * 
     * @return the state name
     */
    public String getStateName() {
        return stateName;
    }

    /**
     * Sets the name of the current game state.
     * 
     * @param stateName the state name
     */
    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    /**
     * Returns the nickname of the current player.
     * 
     * @return the player nickname
     */
    public String getPlayerNickname() {
        return playerNickname;
    }

    /**
     * Sets the nickname of the current player.
     * 
     * @param playerNickname the player nickname
     */
    public void setPlayerNickname(String playerNickname) {
        this.playerNickname = playerNickname;
    }

    /**
     * Returns the current player's ship data.
     * 
     * @return the player's ship data
     */
    public PlayerShipData getPlayerShip() {
        return playerShip;
    }

    /**
     * Sets the current player's ship data.
     * 
     * @param playerShip the player's ship data
     */
    public void setPlayerShip(PlayerShipData playerShip) {
        this.playerShip = playerShip;
    }

    /**
     * Returns the map of other players' ships.
     * 
     * @return the nickname-ship data map of other players
     */
    public Map<String, PlayerShipData> getOtherPlayersShips() {
        return otherPlayersShips;
    }

    /**
     * Sets the map of other players' ships.
     * If the parameter is null, an empty map is created.
     * 
     * @param otherPlayersShips the nickname-ship data map of other players
     */
    public void setOtherPlayersShips(Map<String, PlayerShipData> otherPlayersShips) {
        this.otherPlayersShips = otherPlayersShips != null ? otherPlayersShips : new HashMap<>();
    }

    /**
     * Returns the map of all players' ship data.
     * 
     * @return the nickname-ship data map of all players
     */
    public Map<String, PlayerShipData> getAllPlayersData() {
        return allPlayersData;
    }

    /**
     * Sets the map of all players' ship data.
     * If the parameter is null, an empty map is created.
     * 
     * @param allPlayersData the nickname-ship data map of all players
     */
    public void setAllPlayersData(Map<String, PlayerShipData> allPlayersData) {
        this.allPlayersData = allPlayersData != null ? allPlayersData : new HashMap<>();
    }

    /**
     * Returns the timestamp of the last snapshot update.
     * 
     * @return the timestamp in milliseconds
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the timestamp of the last snapshot update.
     * 
     * @param timestamp the timestamp in milliseconds
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Returns the number of available components.
     * 
     * @return the number of components
     */
    public int getComponentsCount() {
        return componentsCount;
    }

    /**
     * Sets the number of available components.
     * 
     * @param componentsCount the number of components
     */
    public void setComponentsCount(int componentsCount) {
        this.componentsCount = componentsCount;
    }

    /**
     * Returns the list of booked component IDs.
     * 
     * @return the list of booked component IDs
     */
    public List<Integer> getBookedComponents() {
        return bookedComponents;
    }

    /**
     * Sets the list of booked component IDs.
     * If the parameter is null, an empty list is created.
     * 
     * @param bookedComponents the list of booked component IDs
     */
    public void setBookedComponents(List<Integer> bookedComponents) {
        this.bookedComponents = bookedComponents != null ? bookedComponents : new ArrayList<>();
    }

    /**
     * Returns the component that has been taken.
     * 
     * @return the taken component, or null if no component has been taken
     */
    public ComponentData getTookComponent() {
        return tookComponent;
    }

    /**
     * Sets the component that has been taken.
     * 
     * @param tookComponent the taken component
     */
    public void setTookComponent(ComponentData tookComponent) {
        this.tookComponent = tookComponent;
    }

    /**
     * Returns the list of uncovered components.
     * 
     * @return the list of uncovered components
     */
    public List<ComponentData> getUncoveredComponents() {
        return uncoveredComponents;
    }

    /**
     * Sets the list of uncovered components.
     * If the parameter is null, an empty list is created.
     * 
     * @param uncoveredComponents the list of uncovered components
     */
    public void setUncoveredComponents(List<ComponentData> uncoveredComponents) {
        this.uncoveredComponents = uncoveredComponents != null ? uncoveredComponents : new ArrayList<>();
    }

    /**
     * Returns the number of available decks.
     * 
     * @return the number of decks
     */
    public int getDecksCount() {
        return decksCount;
    }

    /**
     * Sets the number of available decks.
     * 
     * @param decksCount the number of decks
     */
    public void setDecksCount(int decksCount) {
        this.decksCount = decksCount;
    }

    /**
     * Returns the ship building state snapshot.
     * 
     * @return the ship building state snapshot
     */
    public ShipBuildingStateSnapshot getShipBuildingStateSnapshot() {
        return shipBuildingStateSnapshot;
    }

    /**
     * Sets the ship building state snapshot.
     * 
     * @param shipBuildingStateSnapshot the ship building state snapshot
     */
    public void setShipBuildingStateSnapshot(ShipBuildingStateSnapshot shipBuildingStateSnapshot) {
        this.shipBuildingStateSnapshot = shipBuildingStateSnapshot;
    }

    /**
     * Returns the ship population state snapshot.
     * 
     * @return the ship population state snapshot
     */
    public PopulateShipStateSnapshot getPopulateShipStateSnapshot() {
        return populateShipStateSnapshot;
    }

    /**
     * Sets the ship population state snapshot.
     * 
     * @param populateShipStateSnapshot the ship population state snapshot
     */
    public void setPopulateShipStateSnapshot(PopulateShipStateSnapshot populateShipStateSnapshot) {
        this.populateShipStateSnapshot = populateShipStateSnapshot;
    }

    /**
     * Checks if a forced update is required.
     * 
     * @return true if a forced update is required, false otherwise
     */
    public boolean isForceUpdate() {
        return forceUpdate;
    }

    /**
     * Sets if a forced update is required.
     * 
     * @param forceUpdate true if a forced update is required, false otherwise
     */
    public void setForceUpdate(boolean forceUpdate) {
        this.forceUpdate = forceUpdate;
    }

    /**
     * Returns the last action performed.
     * 
     * @return the last action performed
     */
    public String getLastAction() {
        return lastAction;
    }

    /**
     * Sets the last action performed.
     * 
     * @param lastAction the last action performed
     */
    public void setLastAction(String lastAction) {
        this.lastAction = lastAction;
    }

    /**
     * Returns the nickname of the player who performed the last action.
     * 
     * @return the nickname of the player who performed the last action
     */
    public String getLastActionPlayer() {
        return lastActionPlayer;
    }

    /**
     * Sets the nickname of the player who performed the last action.
     * 
     * @param lastActionPlayer the nickname of the player who performed the last action
     */
    public void setLastActionPlayer(String lastActionPlayer) {
        this.lastActionPlayer = lastActionPlayer;
    }

    /**
     * Returns the current cannon power.
     * 
     * @return the cannon power, can be null
     */
    public Double getCannonPower(){
        return cannonPower;
    }
    
    /**
     * Sets the current cannon power.
     * 
     * @param cannonPower the cannon power
     */
    public void setCannonPower(Double cannonPower){this.cannonPower = cannonPower;}

    /**
     * Returns the current player.
     * 
     * @return the current player
     */
    public Player getCurrentPlayer(){
        return currentPlayer;
    }
    
    /**
     * Sets the current player.
     * 
     * @param currentPlayer the current player
     */
    public void setCurrentPlayer(Player currentPlayer){this.currentPlayer = currentPlayer;}

    /**
     * Returns the player ranking.
     * 
     * @return the list of player-score pairs
     */
    public List<MutablePair<Player, Integer>> getRanking(){
        return ranking;
    }
    
    /**
     * Sets the player ranking.
     * 
     * @param ranking the list of player-score pairs
     */
    public void setRanking(List<MutablePair<Player, Integer>> ranking){this.ranking = ranking;}

    /**
     * Returns the current player index.
     * 
     * @return the current player index
     */
    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    
    /**
     * Sets the current player index.
     * 
     * @param currentPlayerIndex the current player index
     */
    public void setCurrentPlayerIndex(int currentPlayerIndex) { this.currentPlayerIndex = currentPlayerIndex; }

    /**
     * Returns the number of lost days.
     * 
     * @return the number of lost days
     */
    public int getLostDays() { return lostDays; }
    
    /**
     * Sets the number of lost days.
     * 
     * @param lostDays the number of lost days
     */
    public void setLostDays(int lostDays) { this.lostDays = lostDays; }

    /**
     * Returns the number of credits.
     * 
     * @return the number of credits
     */
    public int getCredit() { return credit; }
    
    /**
     * Sets the number of credits.
     * 
     * @param credit the number of credits
     */
    public void setCredit(int credit) { this.credit = credit; }

    /**
     * Returns the number of lost astronauts.
     * 
     * @return the number of lost astronauts
     */
    public int getLostAstronauts() { return lostAstronauts; }
    
    /**
     * Sets the number of lost astronauts.
     * 
     * @param lostAstronauts the number of lost astronauts
     */
    public void setLostAstronauts(int lostAstronauts) { this.lostAstronauts = lostAstronauts; }

    /**
     * Returns the number of removed astronauts.
     * 
     * @return the number of removed astronauts
     */
    public int getRemovedAstronauts() { return removedAstronauts; }
    
    /**
     * Sets the number of removed astronauts.
     * 
     * @param removedAstronauts the number of removed astronauts
     */
    public void setRemovedAstronauts(int removedAstronauts) { this.removedAstronauts = removedAstronauts; }

    /**
     * Returns the list of defeated players.
     * 
     * @return the list of defeated player nicknames
     */
    public List<String> getDefeatedPlayers() { return defeatedPlayers; }
    
    /**
     * Sets the list of defeated players.
     * 
     * @param defeatedPlayers the list of defeated player nicknames
     */
    public void setDefeatedPlayers(List<String> defeatedPlayers) { this.defeatedPlayers = defeatedPlayers; }

    /**
     * Returns the current game zone.
     * 
     * @return the current zone index
     */
    public int getCurrentZone() { return currentZone; }
    
    /**
     * Sets the current game zone.
     * 
     * @param currentZone the current zone index
     */
    public void setCurrentZone(int currentZone) { this.currentZone = currentZone; }

    /**
     * Returns the list of ready players.
     * 
     * @return the list of ready player nicknames
     */
    public List<String> getReadyPlayers() { return readyPlayers; }
    
    /**
     * Sets the list of ready players.
     * 
     * @param readyPlayers the list of ready player nicknames
     */
    public void setReadyPlayers(List<String> readyPlayers) { this.readyPlayers = readyPlayers; }

    /**
     * Returns the map of player cannon powers.
     * 
     * @return the nickname-cannon power map
     */
    public java.util.Map<String, Double> getPlayerCannonPowers() { return playerCannonPowers; }
    
    /**
     * Sets the map of player cannon powers.
     * 
     * @param playerCannonPowers the nickname-cannon power map
     */
    public void setPlayerCannonPowers(java.util.Map<String, Double> playerCannonPowers) { this.playerCannonPowers = playerCannonPowers; }

    /**
     * Returns the map of player engine powers.
     * 
     * @return the player-engine power map
     */
    public Map<Player, Integer> getEnginePowerMap(){
        return enginePowerMap;
    }

    /**
     * Sets the map of player engine powers.
     * 
     * @param enginePowerMap the player-engine power map
     */
    public void setEnginePowerMap(Map<Player, Integer> enginePowerMap) {
        this.enginePowerMap = enginePowerMap;
    }

    /**
     * Returns the map of engine powers by nickname.
     * 
     * @return the nickname-engine power map
     */
    public Map<String, Integer> getEnginePowerByName() {
        return enginePowerByName;
    }

    /**
     * Sets the map of engine powers by nickname.
     * 
     * @param enginePowerByName the nickname-engine power map
     */
    public void setEnginePowerByName(Map<String, Integer> enginePowerByName) {
        this.enginePowerByName = enginePowerByName;
    }

    /**
     * Returns the list of eliminated players.
     * 
     * @return the list of eliminated player nicknames
     */
    public List<String> getEliminatedPlayers() {
        return eliminatedPlayers;
    }

    /**
     * Sets the list of eliminated players.
     * 
     * @param eliminatedPlayers the list of eliminated player nicknames
     */
    public void setEliminatedPlayers(List<String> eliminatedPlayers) {
        this.eliminatedPlayers = eliminatedPlayers;
    }

    /**
     * Sets the enemy power.
     * 
     * @param enemyPower the enemy power
     */
    private int enemyPower;
    public void setEnemyPower(int enemyPower){
        this.enemyPower = enemyPower;
    }
    
    /**
     * Returns the enemy power.
     * 
     * @return the enemy power
     */
    public int getEnemyPower(){return this.enemyPower;}

    /**
     * Returns a string representation of the GameStateSnapshot object.
     * 
     * @return a string representing the object
     */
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

    /**
     * Returns the map of player choices.
     * 
     * @return the player-choice map
     */
    private Map<Player, Integer> choices;
    private List<Map<Color, Integer>> planetCargo;

    /**
     * Sets the number of needed batteries.
     * 
     * @param neededBatteries the number of needed batteries
     */
    public void setNeededBatteries(int neededBatteries){this.neededBatteries = neededBatteries;}
    
    /**
     * Returns the number of needed batteries.
     * 
     * @return the number of needed batteries
     */
    public int getNeededBatteries(){return neededBatteries;}
    
    /**
     * Sets the battery map.
     * 
     * @param batteryMap the list of battery-quantity pairs
     */
    public void setBatteryMap(List<MutablePair<BatteryComponent, Integer>> batteryMap){this.batteryMap = batteryMap;}
    
    /**
     * Returns the battery map.
     * 
     * @return the list of battery-quantity pairs
     */
    public List<MutablePair<BatteryComponent, Integer>> getBatteryMap(){return batteryMap;}
    
    /**
     * Returns the nickname of the weak player.
     * 
     * @return the weak player nickname
     */
    public String getWeakPlayer() { return weakPlayer; }
    
    /**
     * Sets the nickname of the weak player.
     * 
     * @param weakPlayer the weak player nickname
     */
    public void setWeakPlayer(String weakPlayer) { this.weakPlayer = weakPlayer; }
    
    /**
     * Returns the number of dice.
     * 
     * @return the number of dice
     */
    public int getDices() { return dices; }
    
    /**
     * Sets the number of dice.
     * 
     * @param dices the number of dice
     */
    public void setDices(Integer dices) { this.dices = dices; }
    
    /**
     * Checks if it is necessary to choose a ship part.
     * 
     * @return true if it is necessary to choose a ship part, false otherwise
     */
    public Boolean getChooseShipPart() { return chooseShipPart; }
    
    /**
     * Sets if it is necessary to choose a ship part.
     * 
     * @param chooseShipPart true if it is necessary to choose a ship part, false otherwise
     */
    public void setChooseShipPart(Boolean chooseShipPart) { this.chooseShipPart = chooseShipPart; }
    
    /**
     * Returns the list of ship parts.
     * 
     * @return the list of ship parts
     */
    public List<List<Point>> getShipParts() { return shipParts; }
    
    /**
     * Sets the list of ship parts.
     * 
     * @param shipParts the list of ship parts
     */
    public void setShipParts(List<List<Point>> shipParts) { this.shipParts = shipParts; }
    
    /**
     * Returns the current cannon fire direction.
     * 
     * @return the cannon fire direction
     */
    public int getCurrentCannonFireDirection() { return currentCannonFireDirection; }
    
    /**
     * Sets the current cannon fire direction.
     * 
     * @param dir the cannon fire direction
     */
    public void setCurrentCannonFireDirection(int dir) { this.currentCannonFireDirection = dir; }
    
    /**
     * Returns the current cannon fire dimension.
     * 
     * @return the cannon fire dimension
     */
    public int getCurrentCannonFireDimension() { return currentCannonFireDimension; }
    
    /**
     * Sets the current cannon fire dimension.
     * 
     * @param dim the cannon fire dimension
     */
    public void setCurrentCannonFireDimension(int dim) { this.currentCannonFireDimension = dim; }
    
    /**
     * Returns the list of players who can use shield.
     * 
     * @return the list of player IDs who can use shield
     */
    public List<Integer> getCanUseShield() { return canUseShield; }
    
    /**
     * Sets the list of players who can use shield.
     * 
     * @param canUseShield the list of player IDs who can use shield
     */
    public void setCanUseShield(List<Integer> canUseShield) { this.canUseShield = canUseShield; }
    
    /**
     * Checks if dice throw is needed.
     * 
     * @return true if dice throw is needed, false otherwise
     */
    public boolean getNeedsDiceThrow() { return needsDiceThrow; }
    
    /**
     * Sets if dice throw is needed.
     * 
     * @param needsDiceThrow true if dice throw is needed, false otherwise
     */
    public void setNeedsDiceThrow(boolean needsDiceThrow) { this.needsDiceThrow = needsDiceThrow; }
    
    /**
     * Checks if it is the player's turn.
     * 
     * @return true if it is the player's turn, false otherwise
     */
    public boolean getIsPlayerTurn() { return isPlayerTurn; }
    
    /**
     * Sets if it is the player's turn.
     * 
     * @param isPlayerTurn true if it is the player's turn, false otherwise
     */
    public void setIsPlayerTurn(boolean isPlayerTurn) { this.isPlayerTurn = isPlayerTurn; }
    
    /**
     * Sets the map of player choices.
     * 
     * @param choices the player-choice map
     */
    public void setChoices(Map<Player, Integer> choices){this.choices = choices;}
    
    /**
     * Returns the map of player choices.
     * 
     * @return the player-choice map
     */
    public Map<Player, Integer> getChoices(){return choices;}
    
    /**
     * Returns the list of planet cargo.
     * 
     * @return the list of color-quantity maps of planet cargo
     */
    public List<Map<Color, Integer>> getCargoPlanet(){return planetCargo;}
    
    /**
     * Sets the list of planet cargo.
     * 
     * @param planetCargo the list of color-quantity maps of planet cargo
     */
    public void setPlanetCargo(List<Map<Color, Integer>> planetCargo){this.planetCargo = planetCargo;}
    
    /**
     * Returns the map of astronaut cabins.
     * 
     * @return the cabin-astronaut number map
     */
    private HashMap<Cabine, Integer> astroCabine;
    public void setAStroCabine(HashMap<Cabine, Integer> astroCabine){this.astroCabine = astroCabine;}
    public HashMap<Cabine, Integer> getAstroCabine(){return astroCabine;}

    /**
     * Returns the current player's ship data.
     * 
     * @return the current player's ship data
     */
    private PlayerShipData playerShipData;
    public void setCurrentPlayerShipData(PlayerShipData playerShipData){
        this.playerShipData = playerShipData;
    }
    public PlayerShipData getPlayerShipData(){return this.playerShipData;}

    /**
     * Returns the number of removed batteries.
     * 
     * @return the number of removed batteries
     */
    private int removedBatteries;
    private int batteriesToRemove;
    private List<Color> removedCargos;
    private List<Color> cargoToRemove;

    /**
     * Returns the number of removed batteries.
     * 
     * @return the number of removed batteries
     */
    public int getRemovedBatteries() { return removedBatteries; }
    
    /**
     * Sets the number of removed batteries.
     * 
     * @param removedBatteries the number of removed batteries
     */
    public void setRemovedBatteries(int removedBatteries) { this.removedBatteries = removedBatteries; }

    /**
     * Returns the number of batteries to remove.
     * 
     * @return the number of batteries to remove
     */
    public int getBatteriesToRemove() { return batteriesToRemove; }
    
    /**
     * Sets the number of batteries to remove.
     * 
     * @param batteriesToRemove the number of batteries to remove
     */
    public void setBatteriesToRemove(int batteriesToRemove) { this.batteriesToRemove = batteriesToRemove; }

    /**
     * Returns the list of removed cargo.
     * 
     * @return the list of removed cargo colors
     */
    public List<Color> getRemovedCargos() { return removedCargos; }
    
    /**
     * Sets the list of removed cargo.
     * If the parameter is null, an empty list is created.
     * 
     * @param removedCargos the list of removed cargo colors
     */
    public void setRemovedCargos(List<Color> removedCargos) { this.removedCargos = removedCargos != null ? removedCargos : new ArrayList<>(); }

    /**
     * Returns the list of cargo to remove.
     * 
     * @return the list of cargo colors to remove
     */
    public List<Color> getCargoToRemove() { return cargoToRemove; }
    
    /**
     * Sets the list of cargo to remove.
     * If the parameter is null, an empty list is created.
     * 
     * @param cargoToRemove the list of cargo colors to remove
     */
    public void setCargoToRemove(List<Color> cargoToRemove) { this.cargoToRemove = cargoToRemove != null ? cargoToRemove : new ArrayList<>(); }

    /**
     * Returns the list of cargo to add.
     * 
     * @return the list of cargo colors to add
     */
    private List<Color> cargoToAdd;
    public List<Color> getCargoToAdd() { return cargoToAdd; }
    
    /**
     * Sets the list of cargo to add.
     * If the parameter is null, an empty list is created.
     * 
     * @param cargoToAdd the list of cargo colors to add
     */
    public void setCargoToAdd(List<Color> cargoToAdd) { this.cargoToAdd = cargoToAdd != null ? cargoToAdd : new ArrayList<>(); }

    /**
     * Returns the list of final rankings.
     * 
     * @return the list of final ranking nicknames
     */
    private List<String> finalRankings;
    private List<Integer> finalScores;
    private List<String> beautifulShipPlayers;

    /**
     * Returns the list of final rankings.
     * 
     * @return the list of final ranking nicknames
     */
    public List<String> getFinalRankings() { return finalRankings; }
    
    /**
     * Sets the list of final rankings.
     * If the parameter is null, an empty list is created.
     * 
     * @param finalRankings the list of final ranking nicknames
     */
    public void setFinalRankings(List<String> finalRankings) { this.finalRankings = finalRankings != null ? finalRankings : new ArrayList<>(); }

    /**
     * Returns the list of final scores.
     * 
     * @return the list of final scores
     */
    public List<Integer> getFinalScores() { return finalScores; }
    
    /**
     * Sets the list of final scores.
     * If the parameter is null, an empty list is created.
     * 
     * @param finalScores the list of final scores
     */
    public void setFinalScores(List<Integer> finalScores) { this.finalScores = finalScores != null ? finalScores : new ArrayList<>(); }

    /**
     * Returns the list of players with beautiful ships.
     * 
     * @return the list of player nicknames with beautiful ships
     */
    public List<String> getBeautifulShipPlayers() { return beautifulShipPlayers; }
    
    /**
     * Sets the list of players with beautiful ships.
     * If the parameter is null, an empty list is created.
     * 
     * @param beautifulShipPlayers the list of player nicknames with beautiful ships
     */
    public void setBeautifulShipPlayers(List<String> beautifulShipPlayers) { this.beautifulShipPlayers = beautifulShipPlayers != null ? beautifulShipPlayers : new ArrayList<>(); }

    /**
     * Returns the list of ship part choices.
     * 
     * @return the list of ship part choices
     */
    private List<Boolean> listChooseShipPart;
    private List<List<List<Point>>> shipPartList;
    public void setChooseShipPartList(List<Boolean> listChooseShipPart){
        this.listChooseShipPart = listChooseShipPart;
    }
    public List<Boolean> getListChooseShipPart(){return this.listChooseShipPart;}
    public void setShipPartsList(List<List<List<Point>>> shipPartList){this.shipPartList = shipPartList;}
    public List<List<List<Point>>> getShipPartList(){return this.shipPartList;}

    /**
     * Sets the current cannon fire direction.
     * 
     * @param dir the cannon fire direction
     */
    public void setCurrentCannonFireDirection(Integer dir) { this.currentCannonFireDirection = dir; }
    
    /**
     * Sets the current cannon fire dimension.
     * 
     * @param dim the cannon fire dimension
     */
    public void setCurrentCannonFireDimension(Integer dim) { this.currentCannonFireDimension = dim; }
    
    /**
     * Sets if dice throw is needed.
     * 
     * @param needsDiceThrow true if dice throw is needed, false otherwise
     */
    public void setNeedsDiceThrow(Boolean needsDiceThrow) { this.needsDiceThrow = needsDiceThrow; }
    
    /**
     * Sets if it is the player's turn.
     * 
     * @param isPlayerTurn true if it is the player's turn, false otherwise
     */
    public void setIsPlayerTurn(Boolean isPlayerTurn) { this.isPlayerTurn = isPlayerTurn; }

    /**
     * Returns the nickname of the player with minimum astronauts.
     * 
     * @return the nickname of the player with minimum astronauts
     */
    public String getMinAstronautPlayer() {
        return minAstronautPlayer;
    }

    /**
     * Sets the nickname of the player with minimum astronauts.
     * 
     * @param minAstronautPlayer the nickname of the player with minimum astronauts
     */
    public void setMinAstronautPlayer(String minAstronautPlayer) {
        this.minAstronautPlayer = minAstronautPlayer;
    }

    /**
     * Returns the current zone type.
     * 
     * @return the current zone type
     */
    public String getZoneType() {
        return zoneType;
    }

    /**
     * Sets the current zone type.
     * 
     * @param zoneType the current zone type
     */
    public void setZoneType(String zoneType) {
        this.zoneType = zoneType;
    }

    /**
     * Returns the list of player names.
     * 
     * @return the list of player names
     */
    public List<String> getPlayerNames() {
        return playerNames;
    }

    /**
     * Sets the list of player names.
     * 
     * @param playerNames the list of player names
     */
    public void setPlayerNames(List<String> playerNames) {
        this.playerNames = playerNames;
    }

    /**
     * Sets the list of choices.
     * 
     * @param listChoices the list of choices
     */
    public void setListChoices(List<Integer> listChoices) {
        this.listChoices = listChoices;
    }

    /**
     * Returns the list of choices.
     * 
     * @return the list of choices
     */
    public List<Integer> getListChoices() {
        return this.listChoices;
    }

    /**
     * Returns the map of player engine powers.
     * 
     * @return the player-engine power map
     */
    public Map<String, List<String>> getPlayerSelectedEngines() { return playerSelectedEngines; }
    
    /**
     * Sets the map of player engine powers.
     * 
     * @param playerSelectedEngines the nickname-selected engines list map
     */
    public void setPlayerSelectedEngines(Map<String, List<String>> playerSelectedEngines) { this.playerSelectedEngines = playerSelectedEngines; }

    /**
     * Returns the map of selected batteries per player.
     * 
     * @return the nickname-battery-quantity map
     */
    public Map<String, Map<String, Integer>> getPlayerSelectedBatteries() { return playerSelectedBatteries; }
    
    /**
     * Sets the map of selected batteries per player.
     * 
     * @param playerSelectedBatteries the nickname-battery-quantity map
     */
    public void setPlayerSelectedBatteries(Map<String, Map<String, Integer>> playerSelectedBatteries) { this.playerSelectedBatteries = playerSelectedBatteries; }

    /**
     * Returns the map of selected cannons per player.
     * 
     * @return the nickname-selected cannons list map
     */
    public Map<String, List<String>> getPlayerSelectedCannons() { return playerSelectedCannons; }
    
    /**
     * Sets the map of selected cannons per player.
     * 
     * @param playerSelectedCannons the nickname-selected cannons list map
     */
    public void setPlayerSelectedCannons(Map<String, List<String>> playerSelectedCannons) { this.playerSelectedCannons = playerSelectedCannons; }

    /**
     * Returns the map of selected cannon batteries per player.
     * 
     * @return the nickname-cannon battery-quantity map
     */
    public Map<String, Map<String, Integer>> getPlayerSelectedCannonBatteries() { return playerSelectedCannonBatteries; }
    
    /**
     * Sets the map of selected cannon batteries per player.
     * 
     * @param playerSelectedCannonBatteries the nickname-cannon battery-quantity map
     */
    public void setPlayerSelectedCannonBatteries(Map<String, Map<String, Integer>> playerSelectedCannonBatteries) { this.playerSelectedCannonBatteries = playerSelectedCannonBatteries; }

    /**
     * Returns the nickname of the weak player for astronauts.
     * 
     * @return the weak player nickname
     */
    public String getAstronautWeakPlayer() { return astronautWeakPlayer; }
    
    /**
     * Sets the nickname of the weak player for astronauts.
     * 
     * @param astronautWeakPlayer the weak player nickname
     */
    public void setAstronautWeakPlayer(String astronautWeakPlayer) { this.astronautWeakPlayer = astronautWeakPlayer; }

    /**
     * Returns the number of astronauts to remove.
     * 
     * @return the number of astronauts to remove
     */
    public Integer getAstronautsToRemove() { return astronautsToRemove; }
    
    /**
     * Sets the number of astronauts to remove.
     * 
     * @param astronautsToRemove the number of astronauts to remove
     */
    public void setAstronautsToRemove(Integer astronautsToRemove) { this.astronautsToRemove = astronautsToRemove; }

    /**
     * Returns the number of removed astronauts.
     * 
     * @return the number of removed astronauts
     */
    public Integer getAstronautsRemoved() { return astronautsRemoved; }
    
    /**
     * Sets the number of removed astronauts.
     * 
     * @param astronautsRemoved the number of removed astronauts
     */
    public void setAstronautsRemoved(Integer astronautsRemoved) { this.astronautsRemoved = astronautsRemoved; }

    /**
     * Returns the map of temporary astronaut selections.
     * 
     * @return the map of temporary selections
     */
    public Map<String, Map<String, Integer>> getTempAstronautSelections() { return tempAstronautSelections; }
    
    /**
     * Sets the map of temporary astronaut selections.
     * 
     * @param tempAstronautSelections the map of temporary selections
     */
    public void setTempAstronautSelections(Map<String, Map<String, Integer>> tempAstronautSelections) { this.tempAstronautSelections = tempAstronautSelections; }

    /**
     * Checks if it is possible to finish astronaut removal.
     * 
     * @return true if it is possible to finish, false otherwise
     */
    public Boolean getCanFinishAstronautRemoval() { return canFinishAstronautRemoval; }
    
    /**
     * Sets if it is possible to finish astronaut removal.
     * 
     * @param canFinishAstronautRemoval true if it is possible to finish, false otherwise
     */
    public void setCanFinishAstronautRemoval(Boolean canFinishAstronautRemoval) { this.canFinishAstronautRemoval = canFinishAstronautRemoval; }

    /**
     * Marks the snapshot for forced update.
     * This method sets the necessary flags to indicate that the game state
     * has changed and requires immediate synchronization.
     * 
     * @param playerNick the nickname of the player who performed the action
     * @param action the performed action
     */
    public void markForUpdate(String playerNick, String action) {
        this.forceUpdate = true;
        this.lastAction = action;
        this.lastActionPlayer = playerNick;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Returns the ship data of a specific player.
     * 
     * @param nickname the player's nickname
     * @return the player's ship data, or null if not found
     */
    public PlayerShipData getPlayerData(String nickname) {
        return allPlayersData.get(nickname);
    }

    /**
     * Adds a player's ship data to the general map.
     * 
     * @param nickname the player's nickname
     * @param data the player's ship data
     */
    public void addPlayerData(String nickname, PlayerShipData data) {
        if (allPlayersData == null) {
            allPlayersData = new HashMap<>();
        }
        allPlayersData.put(nickname, data);
    }

    /**
     * Checks if the snapshot is valid.
     * A snapshot is considered valid if it has a non-empty state name,
     * a level greater than zero and a number of players greater than zero.
     * 
     * @return true if the snapshot is valid, false otherwise
     */
    public boolean isValid() {
        return stateName != null && !stateName.trim().isEmpty() &&
                level > 0 && numPlayers > 0;
    }

    /**
     * Checks if the snapshot is consistent.
     * A snapshot is considered consistent if the player's ship is not null
     * and there is consistency between the taken component and the one in the ship.
     * 
     * @return true if the snapshot is consistent, false otherwise
     */
    public boolean isConsistent() {
        if (playerShip == null) return false;

        if (tookComponent != null && playerShip.getTookComponent() == null)
            return false;

        return true;
    }

    /**
     * Sets the player who made a choice.
     * 
     * @param playerWhoChose the player who made the choice
     */
    public void setPlayerWhoChose(Player playerWhoChose){
        this.playerWhoChose = playerWhoChose;
    }

    /**
     * Returns the player who made a choice.
     * 
     * @return the player who made the choice
     */
    public Player getPlayerWhoChose(){
        return playerWhoChose;
    }

    /**
     * Sets the list of players who passed their turn.
     * 
     * @param playersWhoPassed the list of players who passed
     */
    public void setPassedPlayers(List<Player> playersWhoPassed){
        this.playersWhoPassed = playersWhoPassed;
    }

    /**
     * Returns the list of players who passed their turn.
     * 
     * @return the list of players who passed
     */
    public List<Player> getPlayersWhoPassed(){
        return playersWhoPassed;
    }

    /**
     * Returns the list of players who passed their turn.
     * 
     * @return the list of players who passed
     */
    public List<Player> getPassedPlayers(){
        return playersWhoPassed;
    }

    /**
     * Sets the number of removed ships.
     * 
     * @param removedAstros the number of removed ships
     */
    public void setRemovedAstros(int removedAstros){
        this.removedAstros = removedAstros;
    }

    /**
     * Returns the number of removed ships.
     * 
     * @return the number of removed ships
     */
    public int getRemovedAstros(){
        return removedAstros;
    }

    /**
     * Returns the list of players with enough astronauts.
     * 
     * @return the list of player nicknames with enough astronauts
     */
    public List<String> getEnoughAstroPlayers() {
        return enoughAstroPlayers;
    }
    
    /**
     * Sets the list of players with enough astronauts.
     * 
     * @param enoughAstroPlayers the list of player nicknames with enough astronauts
     */
    public void setEnoughAstroPlayers(List<String> enoughAstroPlayers) {
        this.enoughAstroPlayers = enoughAstroPlayers;
    }
    
    /**
     * Returns the index of the player who is landing.
     * 
     * @return the index of the player who is landing
     */
    public int getLandingPlayer() {
        return landingPlayer;
    }

    /**
     * Sets the index of the player who is landing.
     * 
     * @param landingPlayer the index of the player who is landing
     */
    public void setLandingPlayer(int landingPlayer) {
        this.landingPlayer = landingPlayer;
    }

    /**
     * Returns the list of available cargo.
     * 
     * @return the list of available cargo colors
     */
    public List<Color> getAvailableCargos() {
        return availableCargos;
    }

    /**
     * Sets the list of available cargo.
     * If the parameter is null, an empty list is created.
     * 
     * @param availableCargos the list of available cargo colors
     */
    public void setAvailableCargos(List<Color> availableCargos) {
        this.availableCargos = availableCargos != null ? availableCargos : new ArrayList<>();
    }
}
