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
    private List<Boolean> listChooseShipPart;
    private List<List<List<Point>>> shipPartList;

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
    private Map<Player, Integer> enginePowerMap;
    private List<String> eliminatedPlayers;
    private Map<String, Integer> enginePowerByName;


    private List<String> enoughAstroPlayers;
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

    /**
     * List of player nicknames who have the most beautiful ships (for awards).
     */
    private List<String> beautifulShipPlayers;

    /**
     * The enemy power value for the current encounter.
     */
    private int enemyPower;

    public Double getCannonPower(){
        return cannonPower;
    }
    public void setCannonPower(Double cannonPower){this.cannonPower = cannonPower;}

    public Player getCurrentPlayer(){
        return currentPlayer;
    }
    public void setCurrentPlayer(Player currentPlayer){this.currentPlayer = currentPlayer;}

    public List<MutablePair<Player, Integer>> getRanking(){
        return ranking;
    }
    public void setRanking(List<MutablePair<Player, Integer>> ranking){this.ranking = ranking;}

    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    public void setCurrentPlayerIndex(int currentPlayerIndex) { this.currentPlayerIndex = currentPlayerIndex; }

    public int getLostDays() { return lostDays; }
    public void setLostDays(int lostDays) { this.lostDays = lostDays; }

    public int getCredit() { return credit; }
    public void setCredit(int credit) { this.credit = credit; }

    public int getLostAstronauts() { return lostAstronauts; }
    public void setLostAstronauts(int lostAstronauts) { this.lostAstronauts = lostAstronauts; }

    public int getRemovedAstronauts() { return removedAstronauts; }
    public void setRemovedAstronauts(int removedAstronauts) { this.removedAstronauts = removedAstronauts; }

    public List<String> getDefeatedPlayers() { return defeatedPlayers; }
    public void setDefeatedPlayers(List<String> defeatedPlayers) { this.defeatedPlayers = defeatedPlayers; }

    public int getCurrentZone() { return currentZone; }
    public void setCurrentZone(int currentZone) { this.currentZone = currentZone; }

    public List<String> getReadyPlayers() { return readyPlayers; }
    public void setReadyPlayers(List<String> readyPlayers) { this.readyPlayers = readyPlayers; }

    public java.util.Map<String, Double> getPlayerCannonPowers() { return playerCannonPowers; }
    public void setPlayerCannonPowers(java.util.Map<String, Double> playerCannonPowers) { this.playerCannonPowers = playerCannonPowers; }

    public Map<String, Double> getPlayerEnginePowers() { return playerEnginePowers; }
    public void setPlayerEnginePowers(Map<String, Double> playerEnginePowers) { this.playerEnginePowers = playerEnginePowers; }

    public Map<String, List<String>> getPlayerSelectedEngines() { return playerSelectedEngines; }
    public void setPlayerSelectedEngines(Map<String, List<String>> playerSelectedEngines) { this.playerSelectedEngines = playerSelectedEngines; }

    public Map<String, Map<String, Integer>> getPlayerSelectedBatteries() { return playerSelectedBatteries; }
    public void setPlayerSelectedBatteries(Map<String, Map<String, Integer>> playerSelectedBatteries) { this.playerSelectedBatteries = playerSelectedBatteries; }


    public Map<String, List<String>> getPlayerSelectedCannons() { return playerSelectedCannons; }
    public void setPlayerSelectedCannons(Map<String, List<String>> playerSelectedCannons) { this.playerSelectedCannons = playerSelectedCannons; }

    public Map<String, Map<String, Integer>> getPlayerSelectedCannonBatteries() { return playerSelectedCannonBatteries; }
    public void setPlayerSelectedCannonBatteries(Map<String, Map<String, Integer>> playerSelectedCannonBatteries) { this.playerSelectedCannonBatteries = playerSelectedCannonBatteries; }


    public String getAstronautWeakPlayer() { return astronautWeakPlayer; }
    public void setAstronautWeakPlayer(String astronautWeakPlayer) { this.astronautWeakPlayer = astronautWeakPlayer; }

    public Integer getAstronautsToRemove() { return astronautsToRemove; }
    public void setAstronautsToRemove(Integer astronautsToRemove) { this.astronautsToRemove = astronautsToRemove; }

    public Integer getAstronautsRemoved() { return astronautsRemoved; }
    public void setAstronautsRemoved(Integer astronautsRemoved) { this.astronautsRemoved = astronautsRemoved; }

    public Map<String, Map<String, Integer>> getTempAstronautSelections() { return tempAstronautSelections; }
    public void setTempAstronautSelections(Map<String, Map<String, Integer>> tempAstronautSelections) { this.tempAstronautSelections = tempAstronautSelections; }

    public Boolean getCanFinishAstronautRemoval() { return canFinishAstronautRemoval; }
    public void setCanFinishAstronautRemoval(Boolean canFinishAstronautRemoval) { this.canFinishAstronautRemoval = canFinishAstronautRemoval; }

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

    public AdventureCardData getAbandonedStationCard() {
        return abandonedStationCard;
    }

    public void setAbandonedStationCard(AdventureCardData abandonedStationCard) {
        this.abandonedStationCard = abandonedStationCard;
    }

    public AdventureCardData getCombatZoneCard() {
        return combatZoneCard;
    }

    public void setCombatZoneCard(AdventureCardData combatZoneCard) {
        this.combatZoneCard = combatZoneCard;
    }

    public AdventureCardData getMeteorSwarmCard() {
        return meteorSwarmCard;
    }

    public void setMeteorSwarmCard(AdventureCardData meteorSwarmCard) {
        this.meteorSwarmCard = meteorSwarmCard;
    }

    public AdventureCardData getPiratesCard() {
        return piratesCard;
    }

    public void setPiratesCard(AdventureCardData piratesCard) {
        this.piratesCard = piratesCard;
    }

    public AdventureCardData getSlaversCard() {
        return slaversCard;
    }

    public void setSlaversCard(AdventureCardData slaversCard) {
        this.slaversCard = slaversCard;
    }

    public AdventureCardData getSmugglersCard() {
        return smugglersCard;
    }

    public void setSmugglersCard(AdventureCardData card) {
        this.smugglersCard = card;
    }

    public AdventureCardData getPlanetsCard() {
        return planetsCard;
    }

    public void setPlanetsCard(AdventureCardData planetsCard) {
        this.planetsCard = planetsCard;
    }

    public AdventureCardData getOpenSpaceCard() {
        return openSpaceCard;
    }

    public void setOpenSpaceCard(AdventureCardData openSpaceCard) {
        this.openSpaceCard = openSpaceCard;
    }

    public AdventureCardData getEpidemicCard() {
        return epidemicCard;
    }

    public void setEpidemicCard(AdventureCardData epidemicCard) {
        this.epidemicCard = epidemicCard;
    }

    public AdventureCardData getStarDustCard() {
        return starDustCard;
    }

    public void setStarDustCard(AdventureCardData starDustCard) {
        this.starDustCard = starDustCard;
    }

    /**
     * Marks this snapshot for a forced update with the specified player and action.
     * @param playerNick the nickname of the player who performed the action
     * @param action the action that was performed
     */
    public void markForUpdate(String playerNick, String action) {
        this.forceUpdate = true;
        this.lastAction = action;
        this.lastActionPlayer = playerNick;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Gets the ship data for a specific player by nickname.
     * @param nickname the player's nickname
     * @return the player's ship data, or null if not found
     */
    public PlayerShipData getPlayerData(String nickname) {
        return allPlayersData.get(nickname);
    }

    /**
     * Adds or updates ship data for a specific player.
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
     * Checks if this snapshot contains valid basic game state information.
     * @return true if the snapshot is valid, false otherwise
     */
    public boolean isValid() {
        return stateName != null && !stateName.trim().isEmpty() &&
                level > 0 && numPlayers > 0;
    }

    /**
     * Checks if this snapshot's data is internally consistent.
     * @return true if the snapshot is consistent, false otherwise
     */
    public boolean isConsistent() {
        if (playerShip == null) return false;

        if (tookComponent != null && playerShip.getTookComponent() == null)
            return false;

        return true;
    }

    /**
     * Sets the player who made the most recent choice (e.g., in a decision phase).
     * @param playerWhoChose the player who made the choice
     */
    public void setPlayerWhoChose(Player playerWhoChose){
        this.playerWhoChose = playerWhoChose;
    }

    /**
     * Gets the player who made the most recent choice (e.g., in a decision phase).
     * @return the player who made the choice
     */
    public Player getPlayerWhoChose(){
        return playerWhoChose;
    }

    /**
     * Sets the list of players who have passed their turn or chosen to skip an action.
     * @param playersWhoPassed the list of players who passed
     */
    public void setPassedPlayers(List<Player> playersWhoPassed){
        this.playersWhoPassed = playersWhoPassed;
    }

    /**
     * Gets the list of players who have passed their turn or chosen to skip an action.
     * @return the list of players who passed
     */
    public List<Player> getPlayersWhoPassed(){
        return playersWhoPassed;
    }

    /**
     * Gets the list of players who have passed their turn or chosen to skip an action.
     * @return the list of players who passed
     */
    public List<Player> getPassedPlayers(){
        return playersWhoPassed;
    }

    /**
     * Sets the number of astronauts removed in the current phase.
     * @param removedAstros the number of removed astronauts
     */
    public void setRemovedAstros(int removedAstros){
        this.removedAstros = removedAstros;
    }

    /**
     * Gets the number of astronauts removed in the current phase.
     * @return the number of removed astronauts
     */
    public int getRemovedAstros(){
        return removedAstros;
    }

    /**
     * Gets the list of players who have enough astronauts for a given action.
     * @return the list of players with enough astronauts
     */
    public List<String> getEnoughAstroPlayers() {
        return enoughAstroPlayers;
    }

    /**
     * Sets the list of players who have enough astronauts for a given action.
     * @param enoughAstroPlayers the list of players with enough astronauts
     */
    public void setEnoughAstroPlayers(List<String> enoughAstroPlayers) {
        this.enoughAstroPlayers = enoughAstroPlayers;
    }

    /**
     * Gets the index of the player currently landing (for planet or station phases).
     * @return the landing player index
     */
    public int getLandingPlayer() {
        return landingPlayer;
    }

    /**
     * Sets the index of the player currently landing (for planet or station phases).
     * @param landingPlayer the landing player index
     */
    public void setLandingPlayer(int landingPlayer) {
        this.landingPlayer = landingPlayer;
    }

    /**
     * Gets the list of available cargo colors for selection or removal.
     * @return the list of available cargo colors
     */
    public List<Color> getAvailableCargos() {
        return availableCargos;
    }

    /**
     * Sets the list of available cargo colors for selection or removal.
     * @param availableCargos the list of available cargo colors
     */
    public void setAvailableCargos(List<Color> availableCargos) {
        this.availableCargos = availableCargos != null ? availableCargos : new ArrayList<>();
    }

    /**
     * Sets the map of engine power for each player and creates a corresponding name-based map.
     * @param enginePowerMap the map of player to engine power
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
     * Gets the map of engine power for each player.
     * @return the map of player to engine power
     */
    public Map<Player, Integer> getEnginePowerMap(){
        return enginePowerMap;
    }

    /**
     * Gets the map of engine power by player nickname.
     * @return the map of player nickname to engine power
     */
    public Map<String, Integer> getEnginePowerByName() {
        return enginePowerByName;
    }

    /**
     * Sets the map of engine power by player nickname.
     * @param enginePowerByName the map of player nickname to engine power
     */
    public void setEnginePowerByName(Map<String, Integer> enginePowerByName) {
        this.enginePowerByName = enginePowerByName;
    }

    /**
     * Gets the list of eliminated players' nicknames.
     * @return the list of eliminated player nicknames
     */
    public List<String> getEliminatedPlayers() {
        return eliminatedPlayers;
    }

    /**
     * Sets the list of eliminated players' nicknames.
     * @param eliminatedPlayers the list of eliminated player nicknames
     */
    public void setEliminatedPlayers(List<String> eliminatedPlayers) {
        this.eliminatedPlayers = eliminatedPlayers;
    }

    /**
     * Sets the enemy power value for the current encounter.
     * @param enemyPower the enemy power value
     */
    public void setEnemyPower(int enemyPower){
        this.enemyPower = enemyPower;
    }

    /**
     * Gets the enemy power value for the current encounter.
     * @return the enemy power value
     */
    public int getEnemyPower(){return this.enemyPower;}

    /**
     * Returns a string representation of this GameStateSnapshot.
     * @return a string containing key snapshot information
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

    private Map<Player, Integer> choices;
    private List<Map<Color, Integer>> planetCargo;

    public void setNeededBatteries(int neededBatteries){this.neededBatteries = neededBatteries;}
    public int getNeededBatteries(){return neededBatteries;}
    public void setBatteryMap(List<MutablePair<BatteryComponent, Integer>> batteryMap){this.batteryMap = batteryMap;}
    public List<MutablePair<BatteryComponent, Integer>> getBatteryMap(){return batteryMap;}
    public String getWeakPlayer() { return weakPlayer; }
    public void setWeakPlayer(String weakPlayer) { this.weakPlayer = weakPlayer; }
    public int getDices() { return dices; }
    public void setDices(Integer dices) { this.dices = dices; }
    public Boolean getChooseShipPart() { return chooseShipPart; }
    public void setChooseShipPart(Boolean chooseShipPart) { this.chooseShipPart = chooseShipPart; }
    public List<List<Point>> getShipParts() { return shipParts; }
    public void setShipParts(List<List<Point>> shipParts) { this.shipParts = shipParts; }
    public int getCurrentCannonFireDirection() { return currentCannonFireDirection; }
    public void setCurrentCannonFireDirection(int dir) { this.currentCannonFireDirection = dir; }
    public int getCurrentCannonFireDimension() { return currentCannonFireDimension; }
    public void setCurrentCannonFireDimension(int dim) { this.currentCannonFireDimension = dim; }
    public List<Integer> getCanUseShield() { return canUseShield; }
    public void setCanUseShield(List<Integer> canUseShield) { this.canUseShield = canUseShield; }
    public boolean getNeedsDiceThrow() { return needsDiceThrow; }
    public void setNeedsDiceThrow(boolean needsDiceThrow) { this.needsDiceThrow = needsDiceThrow; }
    public boolean getIsPlayerTurn() { return isPlayerTurn; }
    public void setIsPlayerTurn(boolean isPlayerTurn) { this.isPlayerTurn = isPlayerTurn; }
    public void setChoices(Map<Player, Integer> choices){this.choices = choices;}
    public Map<Player, Integer> getChoices(){return choices;}
    public List<Map<Color, Integer>> getCargoPlanet(){return planetCargo;}
    public void setPlanetCargo(List<Map<Color, Integer>> planetCargo){this.planetCargo = planetCargo;}
    private HashMap<Cabine, Integer> astroCabine;
    public void setAStroCabine(HashMap<Cabine, Integer> astroCabine){this.astroCabine = astroCabine;}
    public HashMap<Cabine, Integer> getAstroCabine(){return astroCabine;}

    private PlayerShipData playerShipData;
    public void setCurrentPlayerShipData(PlayerShipData playerShipData){
        this.playerShipData = playerShipData;
    }
    public PlayerShipData getPlayerShipData(){return this.playerShipData;}


    private int removedBatteries;
    private int batteriesToRemove;
    private List<Color> removedCargos;
    private List<Color> cargoToRemove;


    public int getRemovedBatteries() { return removedBatteries; }
    public void setRemovedBatteries(int removedBatteries) { this.removedBatteries = removedBatteries; }

    public int getBatteriesToRemove() { return batteriesToRemove; }
    public void setBatteriesToRemove(int batteriesToRemove) { this.batteriesToRemove = batteriesToRemove; }

    public List<Color> getRemovedCargos() { return removedCargos; }
    public void setRemovedCargos(List<Color> removedCargos) { this.removedCargos = removedCargos != null ? removedCargos : new ArrayList<>(); }

    public List<Color> getCargoToRemove() { return cargoToRemove; }
    public void setCargoToRemove(List<Color> cargoToRemove) { this.cargoToRemove = cargoToRemove != null ? cargoToRemove : new ArrayList<>(); }

    private List<Color> cargoToAdd;
    public List<Color> getCargoToAdd() { return cargoToAdd; }
    public void setCargoToAdd(List<Color> cargoToAdd) { this.cargoToAdd = cargoToAdd != null ? cargoToAdd : new ArrayList<>(); }

    private List<String> finalRankings;
    private List<Integer> finalScores;
    private List<String> beautifulShipPlayers;

    public List<String> getFinalRankings() { return finalRankings; }
    public void setFinalRankings(List<String> finalRankings) { this.finalRankings = finalRankings != null ? finalRankings : new ArrayList<>(); }

    public List<Integer> getFinalScores() { return finalScores; }
    public void setFinalScores(List<Integer> finalScores) { this.finalScores = finalScores != null ? finalScores : new ArrayList<>(); }

    public List<String> getBeautifulShipPlayers() { return beautifulShipPlayers; }
    public void setBeautifulShipPlayers(List<String> beautifulShipPlayers) { this.beautifulShipPlayers = beautifulShipPlayers != null ? beautifulShipPlayers : new ArrayList<>(); }

    public void setChooseShipPartList(List<Boolean> listChooseShipPart){
        this.listChooseShipPart = listChooseShipPart;
    }
    public List<Boolean> getListChooseShipPart(){return this.listChooseShipPart;}
    public void setShipPartsList(List<List<List<Point>>> shipPartList){this.shipPartList = shipPartList;}
    public void setIsPlayerTurn(Boolean isPlayerTurn) { this.isPlayerTurn = isPlayerTurn; }

    public String getMinAstronautPlayer() {
        return minAstronautPlayer;
    }

    public void setMinAstronautPlayer(String minAstronautPlayer) {
        this.minAstronautPlayer = minAstronautPlayer;
    }

    public String getZoneType() {
        return zoneType;
    }

    public void setZoneType(String zoneType) {
        this.zoneType = zoneType;
    }

    public List<String> getPlayerNames() {
        return playerNames;
    }

    public void setPlayerNames(List<String> playerNames) {
        this.playerNames = playerNames;
    }

    public void setListChoices(List<Integer> listChoices) {
        this.listChoices = listChoices;
    }

    public List<Integer> getListChoices() {
        return this.listChoices;
    }
}
