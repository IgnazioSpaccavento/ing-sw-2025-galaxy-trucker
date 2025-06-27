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
 * Data Transfer Object (DTO) that represents a complete snapshot of the game state.
 * This class is used to transfer game state information between server and client
 * over the network. It contains all necessary information to reconstruct the current
 * state of the game on the client side.
 * 
 * <p>This class implements Serializable to allow network transmission and includes
 * comprehensive game state information such as player data, ship configurations,
 * adventure cards, game mechanics state, and various game-specific counters and flags.</p>
 * 
 */
public class GameStateSnapshot implements Serializable {

    /**
     * Constructs a new GameStateSnapshot with default values.
     * Initializes all collections and sets default values for all fields.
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
    }
    
    /** Serialization version identifier */
    private static final long serialVersionUID = 1L;
    
    /** The current game level/difficulty */
    private int level;
    
    /** The total number of players in the game */
    private int numPlayers;
    
    /** The name of the current game state */
    private String stateName;
    
    /** The nickname of the current player */
    private String playerNickname;
    
    /** Data representing the current player's ship */
    private PlayerShipData playerShip;
    
    /** Map of other players' ship data, keyed by player nickname */
    private Map<String, PlayerShipData> otherPlayersShips;
    
    /** Map containing all players' ship data, keyed by player nickname */
    private Map<String, PlayerShipData> allPlayersData;
    
    /** Timestamp when this snapshot was created */
    private long timestamp;
    
    /** Total count of components in the game */
    private int componentsCount;
    
    /** List of component IDs that are currently booked/reserved */
    private List<Integer> bookedComponents;
    
    /** Component data for the component that was just taken by a player */
    private ComponentData tookComponent;
    
    /** List of component data for components that are currently uncovered/visible */
    private List<ComponentData> uncoveredComponents;
    
    /** Total count of decks in the game */
    private int decksCount;
    
    /** List indicating which players have chosen ship parts */
    private List<Boolean> listChooseShipPart;
    
    /** List of ship part coordinates for all players */
    private List<List<List<Point>>> shipPartList;

    /** Snapshot of the ship building state */
    private ShipBuildingStateSnapshot shipBuildingStateSnapshot;
    
    /** Snapshot of the ship population state */
    private PopulateShipStateSnapshot populateShipStateSnapshot;

    /** Flag indicating if this snapshot should force a UI update */
    private boolean forceUpdate;
    
    /** Description of the last action performed */
    private String lastAction;
    
    /** Nickname of the player who performed the last action */
    private String lastActionPlayer;
    
    /** Data for the abandoned ship adventure card */
    private AdventureCardData abandonedShipCard;
    
    /** Data for the abandoned station adventure card */
    private AdventureCardData abandonedStationCard;
    
    /** Data for the combat zone adventure card */
    private AdventureCardData combatZoneCard;
    
    /** Data for the meteor swarm adventure card */
    private AdventureCardData meteorSwarmCard;
    
    /** Data for the pirates adventure card */
    private AdventureCardData piratesCard;
    
    /** Data for the slavers adventure card */
    private AdventureCardData slaversCard;
    
    /** Data for the smugglers adventure card */
    private AdventureCardData smugglersCard;
    
    /** Data for the planets adventure card */
    private AdventureCardData planetsCard;
    
    /** Data for the open space adventure card */
    private AdventureCardData openSpaceCard;
    
    /** Data for the epidemic adventure card */
    private AdventureCardData epidemicCard;
    
    /** Data for the star dust adventure card */
    private AdventureCardData starDustCard;

    /** Current cannon power value */
    private Double cannonPower;
    
    /** Reference to the current player */
    private Player currentPlayer;
    
    /** List of player rankings with their scores */
    private List<MutablePair<Player, Integer>> ranking;
    
    /** Player who made the last choice */
    private Player playerWhoChose;
    
    /** List of players who have passed their turn */
    private List<Player> playersWhoPassed = new ArrayList<>();
    
    /** Number of astronauts that have been removed */
    private int removedAstros;
    
    /** Map of player engine powers */
    private Map<Player, Integer> enginePowerMap;
    
    /** List of eliminated players */
    private List<String> eliminatedPlayers;
    
    /** Map of engine powers by player name */
    private Map<String, Integer> enginePowerByName;

    /** List of players with sufficient astronauts */
    private List<String> enoughAstroPlayers;
    
    /** Index of the player who is landing */
    private int landingPlayer;
    
    /** List of available cargo colors */
    private List<Color> availableCargos;

    /** Index of the current player */
    private int currentPlayerIndex;

    /** Number of days lost */
    private int lostDays;
    
    /** Current credit amount */
    private int credit;
    
    /** Number of astronauts lost */
    private int lostAstronauts;
    
    /** Number of astronauts removed */
    private int removedAstronauts;

    /** List of defeated players */
    private List<String> defeatedPlayers;

    /** Current zone number */
    private int currentZone;
    
    /** List of players who are ready */
    private List<String> readyPlayers;
    
    /** Map of player cannon powers */
    private Map<String, Double> playerCannonPowers;

    /** Player with the weakest position */
    private String weakPlayer;
    
    /** Number of dice to roll */
    private int dices;
    
    /** Flag indicating if ship part selection is required */
    private Boolean chooseShipPart;
    
    /** List of ship part coordinates */
    private List<List<Point>> shipParts;
    
    /** Current cannon fire direction */
    private int currentCannonFireDirection;
    
    /** Current cannon fire dimension */
    private int currentCannonFireDimension;
    
    /** List of players who can use shield */
    private List<Integer> canUseShield;
    
    /** Flag indicating if dice throw is needed */
    private boolean needsDiceThrow;
    
    /** Flag indicating if it's the player's turn */
    private boolean isPlayerTurn;

    /** Number of batteries needed */
    private int neededBatteries;
    
    /** Map of battery components with their quantities */
    private List<MutablePair<BatteryComponent, Integer>> batteryMap;

    /** Map of player engine powers by player name */
    private Map<String, Double> playerEnginePowers;
    
    /** Map of selected engines by player name */
    private Map<String, List<String>> playerSelectedEngines;
    
    /** Map of selected batteries by player name */
    private Map<String, Map<String, Integer>> playerSelectedBatteries;

    /** Map of selected cannons by player name */
    private Map<String, List<String>> playerSelectedCannons;
    
    /** Map of selected cannon batteries by player name */
    private Map<String, Map<String, Integer>> playerSelectedCannonBatteries;

    /** Player with the weakest astronaut position */
    private String astronautWeakPlayer;
    
    /** Number of astronauts to remove */
    private Integer astronautsToRemove;
    
    /** Number of astronauts already removed */
    private Integer astronautsRemoved;
    
    /** Temporary astronaut selections by player */
    private Map<String, Map<String, Integer>> tempAstronautSelections;
    
    /** Flag indicating if astronaut removal can be finished */
    private Boolean canFinishAstronautRemoval;

    /** Player with minimum astronauts */
    private String minAstronautPlayer;
    
    /** Type of current zone */
    private String zoneType;

    /** List of player names */
    private List<String> playerNames;
    
    /** List of player choices */
    private List<Integer> listChoices;

    /**
     * Gets the current cannon power.
     * @return the cannon power value
     */
    public Double getCannonPower(){
        return cannonPower;
    }
    
    /**
     * Sets the current cannon power.
     * @param cannonPower the cannon power value to set
     */
    public void setCannonPower(Double cannonPower){this.cannonPower = cannonPower;}

    /**
     * Gets the current player.
     * @return the current player
     */
    public Player getCurrentPlayer(){
        return currentPlayer;
    }
    
    /**
     * Sets the current player.
     * @param currentPlayer the current player to set
     */
    public void setCurrentPlayer(Player currentPlayer){this.currentPlayer = currentPlayer;}

    /**
     * Gets the player rankings.
     * @return list of player rankings with scores
     */
    public List<MutablePair<Player, Integer>> getRanking(){
        return ranking;
    }
    
    /**
     * Sets the player rankings.
     * @param ranking the rankings to set
     */
    public void setRanking(List<MutablePair<Player, Integer>> ranking){this.ranking = ranking;}

    /**
     * Gets the current player index.
     * @return the current player index
     */
    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    
    /**
     * Sets the current player index.
     * @param currentPlayerIndex the current player index to set
     */
    public void setCurrentPlayerIndex(int currentPlayerIndex) { this.currentPlayerIndex = currentPlayerIndex; }

    /**
     * Gets the number of lost days.
     * @return the number of lost days
     */
    public int getLostDays() { return lostDays; }
    
    /**
     * Sets the number of lost days.
     * @param lostDays the number of lost days to set
     */
    public void setLostDays(int lostDays) { this.lostDays = lostDays; }

    /**
     * Gets the current credit amount.
     * @return the credit amount
     */
    public int getCredit() { return credit; }
    
    /**
     * Sets the current credit amount.
     * @param credit the credit amount to set
     */
    public void setCredit(int credit) { this.credit = credit; }

    /**
     * Gets the number of lost astronauts.
     * @return the number of lost astronauts
     */
    public int getLostAstronauts() { return lostAstronauts; }
    
    /**
     * Sets the number of lost astronauts.
     * @param lostAstronauts the number of lost astronauts to set
     */
    public void setLostAstronauts(int lostAstronauts) { this.lostAstronauts = lostAstronauts; }

    /**
     * Gets the number of removed astronauts.
     * @return the number of removed astronauts
     */
    public int getRemovedAstronauts() { return removedAstronauts; }
    
    /**
     * Sets the number of removed astronauts.
     * @param removedAstronauts the number of removed astronauts to set
     */
    public void setRemovedAstronauts(int removedAstronauts) { this.removedAstronauts = removedAstronauts; }

    /**
     * Gets the list of defeated players.
     * @return the list of defeated players
     */
    public List<String> getDefeatedPlayers() { return defeatedPlayers; }
    
    /**
     * Sets the list of defeated players.
     * @param defeatedPlayers the list of defeated players to set
     */
    public void setDefeatedPlayers(List<String> defeatedPlayers) { this.defeatedPlayers = defeatedPlayers; }

    /**
     * Gets the current zone number.
     * @return the current zone number
     */
    public int getCurrentZone() { return currentZone; }
    
    /**
     * Sets the current zone number.
     * @param currentZone the current zone number to set
     */
    public void setCurrentZone(int currentZone) { this.currentZone = currentZone; }

    /**
     * Gets the list of ready players.
     * @return the list of ready players
     */
    public List<String> getReadyPlayers() { return readyPlayers; }
    
    /**
     * Sets the list of ready players.
     * @param readyPlayers the list of ready players to set
     */
    public void setReadyPlayers(List<String> readyPlayers) { this.readyPlayers = readyPlayers; }

    /**
     * Gets the map of player cannon powers.
     * @return the map of player cannon powers
     */
    public java.util.Map<String, Double> getPlayerCannonPowers() { return playerCannonPowers; }
    
    /**
     * Sets the map of player cannon powers.
     * @param playerCannonPowers the map of player cannon powers to set
     */
    public void setPlayerCannonPowers(java.util.Map<String, Double> playerCannonPowers) { this.playerCannonPowers = playerCannonPowers; }

    /**
     * Gets the map of player engine powers.
     * @return the map of player engine powers
     */
    public Map<String, Double> getPlayerEnginePowers() { return playerEnginePowers; }
    
    /**
     * Sets the map of player engine powers.
     * @param playerEnginePowers the map of player engine powers to set
     */
    public void setPlayerEnginePowers(Map<String, Double> playerEnginePowers) { this.playerEnginePowers = playerEnginePowers; }

    /**
     * Gets the map of selected engines by player.
     * @return the map of selected engines by player
     */
    public Map<String, List<String>> getPlayerSelectedEngines() { return playerSelectedEngines; }
    
    /**
     * Sets the map of selected engines by player.
     * @param playerSelectedEngines the map of selected engines by player to set
     */
    public void setPlayerSelectedEngines(Map<String, List<String>> playerSelectedEngines) { this.playerSelectedEngines = playerSelectedEngines; }

    /**
     * Gets the map of selected batteries by player.
     * @return the map of selected batteries by player
     */
    public Map<String, Map<String, Integer>> getPlayerSelectedBatteries() { return playerSelectedBatteries; }
    
    /**
     * Sets the map of selected batteries by player.
     * @param playerSelectedBatteries the map of selected batteries by player to set
     */
    public void setPlayerSelectedBatteries(Map<String, Map<String, Integer>> playerSelectedBatteries) { this.playerSelectedBatteries = playerSelectedBatteries; }

    /**
     * Gets the map of selected cannons by player.
     * @return the map of selected cannons by player
     */
    public Map<String, List<String>> getPlayerSelectedCannons() { return playerSelectedCannons; }
    
    /**
     * Sets the map of selected cannons by player.
     * @param playerSelectedCannons the map of selected cannons by player to set
     */
    public void setPlayerSelectedCannons(Map<String, List<String>> playerSelectedCannons) { this.playerSelectedCannons = playerSelectedCannons; }

    /**
     * Gets the map of selected cannon batteries by player.
     * @return the map of selected cannon batteries by player
     */
    public Map<String, Map<String, Integer>> getPlayerSelectedCannonBatteries() { return playerSelectedCannonBatteries; }
    
    /**
     * Sets the map of selected cannon batteries by player.
     * @param playerSelectedCannonBatteries the map of selected cannon batteries by player to set
     */
    public void setPlayerSelectedCannonBatteries(Map<String, Map<String, Integer>> playerSelectedCannonBatteries) { this.playerSelectedCannonBatteries = playerSelectedCannonBatteries; }

    /**
     * Gets the astronaut weak player.
     * @return the astronaut weak player
     */
    public String getAstronautWeakPlayer() { return astronautWeakPlayer; }
    
    /**
     * Sets the astronaut weak player.
     * @param astronautWeakPlayer the astronaut weak player to set
     */
    public void setAstronautWeakPlayer(String astronautWeakPlayer) { this.astronautWeakPlayer = astronautWeakPlayer; }

    /**
     * Gets the number of astronauts to remove.
     * @return the number of astronauts to remove
     */
    public Integer getAstronautsToRemove() { return astronautsToRemove; }
    
    /**
     * Sets the number of astronauts to remove.
     * @param astronautsToRemove the number of astronauts to remove
     */
    public void setAstronautsToRemove(Integer astronautsToRemove) { this.astronautsToRemove = astronautsToRemove; }

    /**
     * Gets the number of astronauts removed.
     * @return the number of astronauts removed
     */
    public Integer getAstronautsRemoved() { return astronautsRemoved; }
    
    /**
     * Sets the number of astronauts removed.
     * @param astronautsRemoved the number of astronauts removed
     */
    public void setAstronautsRemoved(Integer astronautsRemoved) { this.astronautsRemoved = astronautsRemoved; }

    /**
     * Gets the temporary astronaut selections.
     * @return the temporary astronaut selections
     */
    public Map<String, Map<String, Integer>> getTempAstronautSelections() { return tempAstronautSelections; }
    
    /**
     * Sets the temporary astronaut selections.
     * @param tempAstronautSelections the temporary astronaut selections to set
     */
    public void setTempAstronautSelections(Map<String, Map<String, Integer>> tempAstronautSelections) { this.tempAstronautSelections = tempAstronautSelections; }

    /**
     * Gets the flag indicating if astronaut removal can be finished.
     * @return true if astronaut removal can be finished, false otherwise
     */
    public Boolean getCanFinishAstronautRemoval() { return canFinishAstronautRemoval; }
    
    /**
     * Sets the flag indicating if astronaut removal can be finished.
     * @param canFinishAstronautRemoval the flag to set
     */
    public void setCanFinishAstronautRemoval(Boolean canFinishAstronautRemoval) { this.canFinishAstronautRemoval = canFinishAstronautRemoval; }

    /**
     * Gets the current game level.
     * @return the game level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Sets the current game level.
     * @param level the game level to set
     */
    public void setLevel(int level) {
        this.level = level;
    }

    /**
     * Gets the number of players in the game.
     * @return the number of players
     */
    public int getNumPlayers() {
        return numPlayers;
    }

    /**
     * Sets the number of players in the game.
     * @param numPlayers the number of players to set
     */
    public void setNumPlayers(int numPlayers) {
        this.numPlayers = numPlayers;
    }

    /**
     * Gets the current state name.
     * @return the state name
     */
    public String getStateName() {
        return stateName;
    }

    /**
     * Sets the current state name.
     * @param stateName the state name to set
     */
    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    /**
     * Gets the player nickname.
     * @return the player nickname
     */
    public String getPlayerNickname() {
        return playerNickname;
    }

    /**
     * Sets the player nickname.
     * @param playerNickname the player nickname to set
     */
    public void setPlayerNickname(String playerNickname) {
        this.playerNickname = playerNickname;
    }

    /**
     * Gets the player ship data.
     * @return the player ship data
     */
    public PlayerShipData getPlayerShip() {
        return playerShip;
    }

    /**
     * Sets the player ship data.
     * @param playerShip the player ship data to set
     */
    public void setPlayerShip(PlayerShipData playerShip) {
        this.playerShip = playerShip;
    }

    /**
     * Gets the other players' ships data.
     * @return map of other players' ships data
     */
    public Map<String, PlayerShipData> getOtherPlayersShips() {
        return otherPlayersShips;
    }

    /**
     * Sets the other players' ships data.
     * @param otherPlayersShips the other players' ships data to set
     */
    public void setOtherPlayersShips(Map<String, PlayerShipData> otherPlayersShips) {
        this.otherPlayersShips = otherPlayersShips != null ? otherPlayersShips : new HashMap<>();
    }

    /**
     * Gets all players' data.
     * @return map of all players' data
     */
    public Map<String, PlayerShipData> getAllPlayersData() {
        return allPlayersData;
    }

    /**
     * Sets all players' data.
     * @param allPlayersData the all players' data to set
     */
    public void setAllPlayersData(Map<String, PlayerShipData> allPlayersData) {
        this.allPlayersData = allPlayersData != null ? allPlayersData : new HashMap<>();
    }

    /**
     * Gets the timestamp when this snapshot was created.
     * @return the timestamp
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the timestamp when this snapshot was created.
     * @param timestamp the timestamp to set
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Gets the components count.
     * @return the components count
     */
    public int getComponentsCount() {
        return componentsCount;
    }

    /**
     * Sets the components count.
     * @param componentsCount the components count to set
     */
    public void setComponentsCount(int componentsCount) {
        this.componentsCount = componentsCount;
    }

    /**
     * Gets the booked components list.
     * @return the list of booked components
     */
    public List<Integer> getBookedComponents() {
        return bookedComponents;
    }

    /**
     * Sets the booked components list.
     * @param bookedComponents the list of booked components to set
     */
    public void setBookedComponents(List<Integer> bookedComponents) {
        this.bookedComponents = bookedComponents != null ? bookedComponents : new ArrayList<>();
    }

    /**
     * Gets the component that was taken.
     * @return the taken component data
     */
    public ComponentData getTookComponent() {
        return tookComponent;
    }

    /**
     * Sets the component that was taken.
     * @param tookComponent the taken component data to set
     */
    public void setTookComponent(ComponentData tookComponent) {
        this.tookComponent = tookComponent;
    }

    /**
     * Gets the uncovered components list.
     * @return the list of uncovered components
     */
    public List<ComponentData> getUncoveredComponents() {
        return uncoveredComponents;
    }

    /**
     * Sets the uncovered components list.
     * @param uncoveredComponents the list of uncovered components to set
     */
    public void setUncoveredComponents(List<ComponentData> uncoveredComponents) {
        this.uncoveredComponents = uncoveredComponents != null ? uncoveredComponents : new ArrayList<>();
    }

    /**
     * Gets the decks count.
     * @return the decks count
     */
    public int getDecksCount() {
        return decksCount;
    }

    /**
     * Sets the decks count.
     * @param decksCount the decks count to set
     */
    public void setDecksCount(int decksCount) {
        this.decksCount = decksCount;
    }

    /**
     * Gets the ship building state snapshot.
     * @return the ship building state snapshot
     */
    public ShipBuildingStateSnapshot getShipBuildingStateSnapshot() {
        return shipBuildingStateSnapshot;
    }

    /**
     * Sets the ship building state snapshot.
     * @param shipBuildingStateSnapshot the ship building state snapshot to set
     */
    public void setShipBuildingStateSnapshot(ShipBuildingStateSnapshot shipBuildingStateSnapshot) {
        this.shipBuildingStateSnapshot = shipBuildingStateSnapshot;
    }

    /**
     * Gets the populate ship state snapshot.
     * @return the populate ship state snapshot
     */
    public PopulateShipStateSnapshot getPopulateShipStateSnapshot() {
        return populateShipStateSnapshot;
    }

    /**
     * Sets the populate ship state snapshot.
     * @param populateShipStateSnapshot the populate ship state snapshot to set
     */
    public void setPopulateShipStateSnapshot(PopulateShipStateSnapshot populateShipStateSnapshot) {
        this.populateShipStateSnapshot = populateShipStateSnapshot;
    }

    /**
     * Checks if this snapshot should force an update.
     * @return true if force update is enabled, false otherwise
     */
    public boolean isForceUpdate() {
        return forceUpdate;
    }

    /**
     * Sets the force update flag.
     * @param forceUpdate the force update flag to set
     */
    public void setForceUpdate(boolean forceUpdate) {
        this.forceUpdate = forceUpdate;
    }

    /**
     * Gets the last action description.
     * @return the last action description
     */
    public String getLastAction() {
        return lastAction;
    }

    /**
     * Sets the last action description.
     * @param lastAction the last action description to set
     */
    public void setLastAction(String lastAction) {
        this.lastAction = lastAction;
    }

    /**
     * Gets the last action player.
     * @return the last action player
     */
    public String getLastActionPlayer() {
        return lastActionPlayer;
    }

    /**
     * Sets the last action player.
     * @param lastActionPlayer the last action player to set
     */
    public void setLastActionPlayer(String lastActionPlayer) {
        this.lastActionPlayer = lastActionPlayer;
    }

    /**
     * Gets the abandoned ship card data.
     * @return the abandoned ship card data
     */
    public AdventureCardData getAbandonedShipCard() {
        return abandonedShipCard;
    }

    /**
     * Sets the abandoned ship card data.
     * @param abandonedShipCard the abandoned ship card data to set
     */
    public void setAbandonedShipCard(AdventureCardData abandonedShipCard) {
        this.abandonedShipCard = abandonedShipCard;
    }

    /**
     * Gets the abandoned station card data.
     * @return the abandoned station card data
     */
    public AdventureCardData getAbandonedStationCard() {
        return abandonedStationCard;
    }

    /**
     * Sets the abandoned station card data.
     * @param abandonedStationCard the abandoned station card data to set
     */
    public void setAbandonedStationCard(AdventureCardData abandonedStationCard) {
        this.abandonedStationCard = abandonedStationCard;
    }

    /**
     * Gets the combat zone card data.
     * @return the combat zone card data
     */
    public AdventureCardData getCombatZoneCard() {
        return combatZoneCard;
    }

    /**
     * Sets the combat zone card data.
     * @param combatZoneCard the combat zone card data to set
     */
    public void setCombatZoneCard(AdventureCardData combatZoneCard) {
        this.combatZoneCard = combatZoneCard;
    }

    /**
     * Gets the meteor swarm card data.
     * @return the meteor swarm card data
     */
    public AdventureCardData getMeteorSwarmCard() {
        return meteorSwarmCard;
    }

    /**
     * Sets the meteor swarm card data.
     * @param meteorSwarmCard the meteor swarm card data to set
     */
    public void setMeteorSwarmCard(AdventureCardData meteorSwarmCard) {
        this.meteorSwarmCard = meteorSwarmCard;
    }

    /**
     * Gets the pirates card data.
     * @return the pirates card data
     */
    public AdventureCardData getPiratesCard() {
        return piratesCard;
    }

    /**
     * Sets the pirates card data.
     * @param piratesCard the pirates card data to set
     */
    public void setPiratesCard(AdventureCardData piratesCard) {
        this.piratesCard = piratesCard;
    }

    /**
     * Gets the slavers card data.
     * @return the slavers card data
     */
    public AdventureCardData getSlaversCard() {
        return slaversCard;
    }

    /**
     * Sets the slavers card data.
     * @param slaversCard the slavers card data to set
     */
    public void setSlaversCard(AdventureCardData slaversCard) {
        this.slaversCard = slaversCard;
    }

    /**
     * Gets the smugglers card data.
     * @return the smugglers card data
     */
    public AdventureCardData getSmugglersCard() {
        return smugglersCard;
    }

    /**
     * Sets the smugglers card data.
     * @param card the smugglers card data to set
     */
    public void setSmugglersCard(AdventureCardData card) {
        this.smugglersCard = card;
    }

    /**
     * Gets the planets card data.
     * @return the planets card data
     */
    public AdventureCardData getPlanetsCard() {
        return planetsCard;
    }

    /**
     * Sets the planets card data.
     * @param planetsCard the planets card data to set
     */
    public void setPlanetsCard(AdventureCardData planetsCard) {
        this.planetsCard = planetsCard;
    }

    /**
     * Gets the open space card data.
     * @return the open space card data
     */
    public AdventureCardData getOpenSpaceCard() {
        return openSpaceCard;
    }

    /**
     * Sets the open space card data.
     * @param openSpaceCard the open space card data to set
     */
    public void setOpenSpaceCard(AdventureCardData openSpaceCard) {
        this.openSpaceCard = openSpaceCard;
    }

    /**
     * Gets the epidemic card data.
     * @return the epidemic card data
     */
    public AdventureCardData getEpidemicCard() {
        return epidemicCard;
    }

    /**
     * Sets the epidemic card data.
     * @param epidemicCard the epidemic card data to set
     */
    public void setEpidemicCard(AdventureCardData epidemicCard) {
        this.epidemicCard = epidemicCard;
    }

    /**
     * Gets the star dust card data.
     * @return the star dust card data
     */
    public AdventureCardData getStarDustCard() {
        return starDustCard;
    }

    /**
     * Sets the star dust card data.
     * @param starDustCard the star dust card data to set
     */
    public void setStarDustCard(AdventureCardData starDustCard) {
        this.starDustCard = starDustCard;
    }

    /**
     * Marks this snapshot for update with the specified player and action.
     * Sets the force update flag, updates the last action information, and refreshes the timestamp.
     * 
     * @param playerNick the nickname of the player who performed the action
     * @param action the description of the action performed
     */
    public void markForUpdate(String playerNick, String action) {
        this.forceUpdate = true;
        this.lastAction = action;
        this.lastActionPlayer = playerNick;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Gets the player data for the specified nickname.
     * @param nickname the player nickname to look up
     * @return the player ship data for the specified nickname, or null if not found
     */
    public PlayerShipData getPlayerData(String nickname) {
        return allPlayersData.get(nickname);
    }

    /**
     * Adds player data for the specified nickname.
     * @param nickname the player nickname
     * @param data the player ship data to add
     */
    public void addPlayerData(String nickname, PlayerShipData data) {
        if (allPlayersData == null) {
            allPlayersData = new HashMap<>();
        }
        allPlayersData.put(nickname, data);
    }

    /**
     * Checks if this snapshot is valid.
     * A valid snapshot must have a non-null, non-empty state name, and positive level and player count.
     * 
     * @return true if the snapshot is valid, false otherwise
     */
    public boolean isValid() {
        return stateName != null && !stateName.trim().isEmpty() &&
                level > 0 && numPlayers > 0;
    }

    /**
     * Checks if this snapshot is consistent.
     * A consistent snapshot must have a valid player ship and consistent component data.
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
     * Sets the player who made the last choice.
     * @param playerWhoChose the player who made the choice
     */
    public void setPlayerWhoChose(Player playerWhoChose){
        this.playerWhoChose = playerWhoChose;
    }

    /**
     * Gets the player who made the last choice.
     * @return the player who made the choice
     */
    public Player getPlayerWhoChose(){
        return playerWhoChose;
    }

    /**
     * Sets the list of players who have passed their turn.
     * @param playersWhoPassed the list of players who passed
     */
    public void setPassedPlayers(List<Player> playersWhoPassed){
        this.playersWhoPassed = playersWhoPassed;
    }

    /**
     * Gets the list of players who have passed their turn.
     * @return the list of players who passed
     */
    public List<Player> getPlayersWhoPassed(){
        return playersWhoPassed;
    }

    /**
     * Gets the list of players who have passed their turn.
     * @return the list of players who passed
     */
    public List<Player> getPassedPlayers(){
        return playersWhoPassed;
    }

    /**
     * Sets the number of removed astronauts.
     * @param removedAstros the number of removed astronauts
     */
    public void setRemovedAstros(int removedAstros){
        this.removedAstros = removedAstros;
    }

    /**
     * Gets the number of removed astronauts.
     * @return the number of removed astronauts
     */
    public int getRemovedAstros(){
        return removedAstros;
    }

    /**
     * Gets the list of players with enough astronauts.
     * @return the list of players with enough astronauts
     */
    public List<String> getEnoughAstroPlayers() {
        return enoughAstroPlayers;
    }
    
    /**
     * Sets the list of players with enough astronauts.
     * @param enoughAstroPlayers the list of players with enough astronauts
     */
    public void setEnoughAstroPlayers(List<String> enoughAstroPlayers) {
        this.enoughAstroPlayers = enoughAstroPlayers;
    }
    
    /**
     * Gets the landing player index.
     * @return the landing player index
     */
    public int getLandingPlayer() {
        return landingPlayer;
    }

    /**
     * Sets the landing player index.
     * @param landingPlayer the landing player index to set
     */
    public void setLandingPlayer(int landingPlayer) {
        this.landingPlayer = landingPlayer;
    }

    /**
     * Gets the list of available cargo colors.
     * @return the list of available cargo colors
     */
    public List<Color> getAvailableCargos() {
        return availableCargos;
    }

    /**
     * Sets the list of available cargo colors.
     * @param availableCargos the list of available cargo colors to set
     */
    public void setAvailableCargos(List<Color> availableCargos) {
        this.availableCargos = availableCargos != null ? availableCargos : new ArrayList<>();
    }

    /**
     * Sets the engine power map and creates a corresponding name-based map.
     * @param enginePowerMap the engine power map to set
     */
    public void setEnginePowerMap(Map<Player, Integer> enginePowerMap){
        this.enginePowerMap = enginePowerMap;

        if (enginePowerMap != null) {
            this.enginePowerByName = new HashMap<>();
            for (Map.Entry<Player, Integer> entry : enginePowerMap.entrySet()) {
                this.enginePowerByName.put(entry.getKey().getNickname(), entry.getValue());
            }
        }
    }

    /**
     * Gets the engine power map.
     * @return the engine power map
     */
    public Map<Player, Integer> getEnginePowerMap(){
        return enginePowerMap;
    }

    /**
     * Gets the engine power map by player name.
     * @return the engine power map by player name
     */
    public Map<String, Integer> getEnginePowerByName() {
        return enginePowerByName;
    }

    /**
     * Sets the engine power map by player name.
     * @param enginePowerByName the engine power map by player name to set
     */
    public void setEnginePowerByName(Map<String, Integer> enginePowerByName) {
        this.enginePowerByName = enginePowerByName;
    }

    /**
     * Gets the list of eliminated players.
     * @return the list of eliminated players
     */
    public List<String> getEliminatedPlayers() {
        return eliminatedPlayers;
    }

    /**
     * Sets the list of eliminated players.
     * @param eliminatedPlayers the list of eliminated players to set
     */
    public void setEliminatedPlayers(List<String> eliminatedPlayers) {
        this.eliminatedPlayers = eliminatedPlayers;
    }

    /** The enemy power value */
    private int enemyPower;
    
    /**
     * Sets the enemy power value.
     * @param enemyPower the enemy power value to set
     */
    public void setEnemyPower(int enemyPower){
        this.enemyPower = enemyPower;
    }
    
    /**
     * Gets the enemy power value.
     * @return the enemy power value
     */
    public int getEnemyPower(){return this.enemyPower;}

    /**
     * Returns a string representation of this GameStateSnapshot.
     * @return a string representation of the snapshot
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

    /** Map of player choices */
    private Map<Player, Integer> choices;
    
    /** List of planet cargo maps */
    private List<Map<Color, Integer>> planetCargo;

    /**
     * Sets the number of batteries needed.
     * @param neededBatteries the number of batteries needed
     */
    public void setNeededBatteries(int neededBatteries){this.neededBatteries = neededBatteries;}
    
    /**
     * Gets the number of batteries needed.
     * @return the number of batteries needed
     */
    public int getNeededBatteries(){return neededBatteries;}
    
    /**
     * Sets the battery map.
     * @param batteryMap the battery map to set
     */
    public void setBatteryMap(List<MutablePair<BatteryComponent, Integer>> batteryMap){this.batteryMap = batteryMap;}
    
    /**
     * Gets the battery map.
     * @return the battery map
     */
    public List<MutablePair<BatteryComponent, Integer>> getBatteryMap(){return batteryMap;}
    
    /**
     * Gets the weak player.
     * @return the weak player
     */
    public String getWeakPlayer() { return weakPlayer; }
    
    /**
     * Sets the weak player.
     * @param weakPlayer the weak player to set
     */
    public void setWeakPlayer(String weakPlayer) { this.weakPlayer = weakPlayer; }
    
    /**
     * Gets the number of dice.
     * @return the number of dice
     */
    public int getDices() { return dices; }
    
    /**
     * Sets the number of dice.
     * @param dices the number of dice to set
     */
    public void setDices(Integer dices) { this.dices = dices; }
    
    /**
     * Gets the choose ship part flag.
     * @return the choose ship part flag
     */
    public Boolean getChooseShipPart() { return chooseShipPart; }
    
    /**
     * Sets the choose ship part flag.
     * @param chooseShipPart the choose ship part flag to set
     */
    public void setChooseShipPart(Boolean chooseShipPart) { this.chooseShipPart = chooseShipPart; }
    
    /**
     * Gets the ship parts list.
     * @return the ship parts list
     */
    public List<List<Point>> getShipParts() { return shipParts; }
    
    /**
     * Sets the ship parts list.
     * @param shipParts the ship parts list to set
     */
    public void setShipParts(List<List<Point>> shipParts) { this.shipParts = shipParts; }
    
    /**
     * Gets the current cannon fire direction.
     * @return the current cannon fire direction
     */
    public int getCurrentCannonFireDirection() { return currentCannonFireDirection; }
    
    /**
     * Sets the current cannon fire direction.
     * @param dir the cannon fire direction to set
     */
    public void setCurrentCannonFireDirection(int dir) { this.currentCannonFireDirection = dir; }
    
    /**
     * Gets the current cannon fire dimension.
     * @return the current cannon fire dimension
     */
    public int getCurrentCannonFireDimension() { return currentCannonFireDimension; }
    
    /**
     * Sets the current cannon fire dimension.
     * @param dim the cannon fire dimension to set
     */
    public void setCurrentCannonFireDimension(int dim) { this.currentCannonFireDimension = dim; }
    
    /**
     * Gets the list of players who can use shield.
     * @return the list of players who can use shield
     */
    public List<Integer> getCanUseShield() { return canUseShield; }
    
    /**
     * Sets the list of players who can use shield.
     * @param canUseShield the list of players who can use shield to set
     */
    public void setCanUseShield(List<Integer> canUseShield) { this.canUseShield = canUseShield; }
    
    /**
     * Gets the needs dice throw flag.
     * @return true if dice throw is needed, false otherwise
     */
    public boolean getNeedsDiceThrow() { return needsDiceThrow; }
    
    /**
     * Sets the needs dice throw flag.
     * @param needsDiceThrow the needs dice throw flag to set
     */
    public void setNeedsDiceThrow(boolean needsDiceThrow) { this.needsDiceThrow = needsDiceThrow; }
    
    /**
     * Gets the is player turn flag.
     * @return true if it's the player's turn, false otherwise
     */
    public boolean getIsPlayerTurn() { return isPlayerTurn; }
    
    /**
     * Sets the is player turn flag.
     * @param isPlayerTurn the is player turn flag to set
     */
    public void setIsPlayerTurn(boolean isPlayerTurn) { this.isPlayerTurn = isPlayerTurn; }
    
    /**
     * Sets the player choices map.
     * @param choices the player choices map to set
     */
    public void setChoices(Map<Player, Integer> choices){this.choices = choices;}
    
    /**
     * Gets the player choices map.
     * @return the player choices map
     */
    public Map<Player, Integer> getChoices(){return choices;}
    
    /**
     * Gets the planet cargo list.
     * @return the planet cargo list
     */
    public List<Map<Color, Integer>> getCargoPlanet(){return planetCargo;}
    
    /**
     * Sets the planet cargo list.
     * @param planetCargo the planet cargo list to set
     */
    public void setPlanetCargo(List<Map<Color, Integer>> planetCargo){this.planetCargo = planetCargo;}
    
    /** Map of cabin to astronaut count */
    private HashMap<Cabine, Integer> astroCabine;
    
    /**
     * Sets the astronaut cabin map.
     * @param astroCabine the astronaut cabin map to set
     */
    public void setAStroCabine(HashMap<Cabine, Integer> astroCabine){this.astroCabine = astroCabine;}
    
    /**
     * Gets the astronaut cabin map.
     * @return the astronaut cabin map
     */
    public HashMap<Cabine, Integer> getAstroCabine(){return astroCabine;}

    /** Current player ship data */
    private PlayerShipData playerShipData;
    
    /**
     * Sets the current player ship data.
     * @param playerShipData the current player ship data to set
     */
    public void setCurrentPlayerShipData(PlayerShipData playerShipData){
        this.playerShipData = playerShipData;
    }
    
    /**
     * Gets the current player ship data.
     * @return the current player ship data
     */
    public PlayerShipData getPlayerShipData(){return this.playerShipData;}

    /** Number of removed batteries */
    private int removedBatteries;
    
    /** Number of batteries to remove */
    private int batteriesToRemove;
    
    /** List of removed cargo colors */
    private List<Color> removedCargos;
    
    /** List of cargo colors to remove */
    private List<Color> cargoToRemove;

    /**
     * Gets the number of removed batteries.
     * @return the number of removed batteries
     */
    public int getRemovedBatteries() { return removedBatteries; }
    
    /**
     * Sets the number of removed batteries.
     * @param removedBatteries the number of removed batteries to set
     */
    public void setRemovedBatteries(int removedBatteries) { this.removedBatteries = removedBatteries; }

    /**
     * Gets the number of batteries to remove.
     * @return the number of batteries to remove
     */
    public int getBatteriesToRemove() { return batteriesToRemove; }
    
    /**
     * Sets the number of batteries to remove.
     * @param batteriesToRemove the number of batteries to remove to set
     */
    public void setBatteriesToRemove(int batteriesToRemove) { this.batteriesToRemove = batteriesToRemove; }

    /**
     * Gets the list of removed cargo colors.
     * @return the list of removed cargo colors
     */
    public List<Color> getRemovedCargos() { return removedCargos; }
    
    /**
     * Sets the list of removed cargo colors.
     * @param removedCargos the list of removed cargo colors to set
     */
    public void setRemovedCargos(List<Color> removedCargos) { this.removedCargos = removedCargos != null ? removedCargos : new ArrayList<>(); }

    /**
     * Gets the list of cargo colors to remove.
     * @return the list of cargo colors to remove
     */
    public List<Color> getCargoToRemove() { return cargoToRemove; }
    
    /**
     * Sets the list of cargo colors to remove.
     * @param cargoToRemove the list of cargo colors to remove to set
     */
    public void setCargoToRemove(List<Color> cargoToRemove) { this.cargoToRemove = cargoToRemove != null ? cargoToRemove : new ArrayList<>(); }

    /** List of cargo colors to add */
    private List<Color> cargoToAdd;
    
    /**
     * Gets the list of cargo colors to add.
     * @return the list of cargo colors to add
     */
    public List<Color> getCargoToAdd() { return cargoToAdd; }
    
    /**
     * Sets the list of cargo colors to add.
     * @param cargoToAdd the list of cargo colors to add to set
     */
    public void setCargoToAdd(List<Color> cargoToAdd) { this.cargoToAdd = cargoToAdd != null ? cargoToAdd : new ArrayList<>(); }

    /** List of final player rankings */
    private List<String> finalRankings;
    
    /** List of final player scores */
    private List<Integer> finalScores;
    
    /** List of players with beautiful ships */
    private List<String> beautifulShipPlayers;

    /**
     * Gets the list of final player rankings.
     * @return the list of final player rankings
     */
    public List<String> getFinalRankings() { return finalRankings; }
    
    /**
     * Sets the list of final player rankings.
     * @param finalRankings the list of final player rankings to set
     */
    public void setFinalRankings(List<String> finalRankings) { this.finalRankings = finalRankings != null ? finalRankings : new ArrayList<>(); }

    /**
     * Gets the list of final player scores.
     * @return the list of final player scores
     */
    public List<Integer> getFinalScores() { return finalScores; }
    
    /**
     * Sets the list of final player scores.
     * @param finalScores the list of final player scores to set
     */
    public void setFinalScores(List<Integer> finalScores) { this.finalScores = finalScores != null ? finalScores : new ArrayList<>(); }

    /**
     * Gets the list of players with beautiful ships.
     * @return the list of players with beautiful ships
     */
    public List<String> getBeautifulShipPlayers() { return beautifulShipPlayers; }
    
    /**
     * Sets the list of players with beautiful ships.
     * @param beautifulShipPlayers the list of players with beautiful ships to set
     */
    public void setBeautifulShipPlayers(List<String> beautifulShipPlayers) { this.beautifulShipPlayers = beautifulShipPlayers != null ? beautifulShipPlayers : new ArrayList<>(); }

    /**
     * Sets the list of choose ship part flags.
     * @param listChooseShipPart the list of choose ship part flags to set
     */
    public void setChooseShipPartList(List<Boolean> listChooseShipPart){
        this.listChooseShipPart = listChooseShipPart;
    }
    
    /**
     * Gets the list of choose ship part flags.
     * @return the list of choose ship part flags
     */
    public List<Boolean> getListChooseShipPart(){return this.listChooseShipPart;}
    
    /**
     * Sets the ship parts list.
     * @param shipPartList the ship parts list to set
     */
    public void setShipPartsList(List<List<List<Point>>> shipPartList){this.shipPartList = shipPartList;}
    
    /**
     * Sets the is player turn flag.
     * @param isPlayerTurn the is player turn flag to set
     */
    public void setIsPlayerTurn(Boolean isPlayerTurn) { this.isPlayerTurn = isPlayerTurn; }

    /**
     * Gets the minimum astronaut player.
     * @return the minimum astronaut player
     */
    public String getMinAstronautPlayer() {
        return minAstronautPlayer;
    }

    /**
     * Sets the minimum astronaut player.
     * @param minAstronautPlayer the minimum astronaut player to set
     */
    public void setMinAstronautPlayer(String minAstronautPlayer) {
        this.minAstronautPlayer = minAstronautPlayer;
    }

    /**
     * Gets the zone type.
     * @return the zone type
     */
    public String getZoneType() {
        return zoneType;
    }

    /**
     * Sets the zone type.
     * @param zoneType the zone type to set
     */
    public void setZoneType(String zoneType) {
        this.zoneType = zoneType;
    }

    /**
     * Gets the list of player names.
     * @return the list of player names
     */
    public List<String> getPlayerNames() {
        return playerNames;
    }

    /**
     * Sets the list of player names.
     * @param playerNames the list of player names to set
     */
    public void setPlayerNames(List<String> playerNames) {
        this.playerNames = playerNames;
    }

    /**
     * Sets the list of choices.
     * @param listChoices the list of choices to set
     */
    public void setListChoices(List<Integer> listChoices) {
        this.listChoices = listChoices;
    }

    /**
     * Gets the list of choices.
     * @return the list of choices
     */
    public List<Integer> getListChoices() {
        return this.listChoices;
    }
}
