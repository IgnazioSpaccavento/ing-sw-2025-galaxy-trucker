package org.example.States;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.VitalSupport;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.Component.VitalSupportData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.DTO.PopulateShipStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;

/**
 * Represents the state where players configure their ships by managing astronauts
 * and aliens in their cabins. This state allows players to convert astronauts to
 * aliens or vice versa based on their ship's vital support systems.
 * 
 * <p>In this state, players can:</p>
 * <ul>
 *   <li>Convert astronauts to aliens (Brown or Purple) in compatible cabins</li>
 *   <li>Convert aliens back to astronauts</li>
 *   <li>Switch between alien types if they have the appropriate vital support</li>
 *   <li>Confirm they are ready to proceed to the next phase</li>
 * </ul>
 * 
 * <p>The state manages:</p>
 * <ul>
 *   <li>Alien type tracking per player (maximum one per color)</li>
 *   <li>Cabin modification validation based on vital support connections</li>
 *   <li>Pending cabin changes for UI preview</li>
 *   <li>Recent cabin change history for display</li>
 *   <li>Transition to DrawCardState when all players are ready</li>
 * </ul>
 */
public class PopulateShipState extends GameState {
    
    /** List of players who have confirmed they are ready to proceed */
    List<Player> playersReady = new ArrayList<>();
    
    /** Recent cabin changes for display in the UI */
    private final List<String> recentCabinChanges = new ArrayList<>();
    
    /** Tracks which players have Brown aliens (maximum one per player) */
    private final Map<String, Boolean> playerHasBrownAlien = new HashMap<>();
    
    /** Tracks which players have Purple aliens (maximum one per player) */
    private final Map<String, Boolean> playerHasPurpleAlien = new HashMap<>();
    
    /** Pending cabin changes for UI preview before confirmation */
    private final Map<String, Map<Point, CabineData>> pendingCabinChanges = new HashMap<>();

    /**
     * Constructs a new PopulateShipState for the specified game.
     * Initializes alien tracking for all connected players and logs
     * the state creation for debugging purposes.
     * 
     * @param game the game instance this state belongs to
     */
    public PopulateShipState(Game game){
        super(game);
        System.out.println("[SERVER] PopulateShipState constructor called - creating new PopulateShipState");
        for (Player player : game.getConnectedPlayersList()) {
            initializePlayerAlienState(player);
        }
        System.out.println("[SERVER] PopulateShipState initialization completed");
    }
    
    /**
     * Initializes the alien state tracking for a specific player.
     * Scans all cabins in the player's ship to determine which alien types
     * they currently have, ensuring proper tracking for the one-alien-per-color limit.
     * 
     * @param player the player whose alien state should be initialized
     */
    private void initializePlayerAlienState(Player player) {
        String playerName = player.getNickname();
        boolean hasBrown = false;
        boolean hasPurple = false;
        
        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        for (MutablePair<Component, Point> pair : cabins) {
            Cabine cabin = (Cabine) pair.getKey();
            if (cabin.hasBrownAlien()) {
                hasBrown = true;
            }
            if (cabin.hasPurpleAlien()) {
                hasPurple = true;
            }
        }
        
        playerHasBrownAlien.put(playerName, hasBrown);
        playerHasPurpleAlien.put(playerName, hasPurple);
    }

    /**
     * Allows a player to modify a cabin by converting astronauts to aliens or vice versa.
     * The modification is only allowed if the cabin has the appropriate vital support
     * system connected and the player doesn't already have the maximum number of aliens.
     * 
     * <p>The method handles:</p>
     * <ul>
     *   <li>Validation of cabin position and vital support connections</li>
     *   <li>Conversion of 2+ astronauts to aliens (if vital support available)</li>
     *   <li>Conversion of aliens back to 2 astronauts</li>
     *   <li>Switching between alien types if appropriate vital support is available</li>
     *   <li>Enforcement of one-alien-per-color limit per player</li>
     *   <li>UI preview of changes before confirmation</li>
     * </ul>
     * 
     * @param player the player modifying the cabin
     * @param cabin the cabin to be modified
     * @throws IllegalArgumentException if the cabin cannot be modified or alien limits are exceeded
     */
    @Override
    public void chooseCabine(Player player, Cabine cabin) {
        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        Point cabinPosition = null;
        for(MutablePair<Component, Point> pair : cabins){
            if(pair.getKey().equals(cabin)) {
                cabinPosition = pair.getValue();
                break;
            }
        }

        if(cabinPosition == null) throw new IllegalArgumentException("Cabin not found!");

        int x = cabinPosition.x;
        int y = cabinPosition.y;

        if ((!hasBrownVitalSupport(player, x, y) && !hasPurpleVitalSupport(player, x, y)) || cabin.getIsCentral()) {
            throw new IllegalArgumentException("You can't change the astronauts in this cabin");
        }

        int astronautsBefore = cabin.getNumAstronauts();
        boolean hadBrownAlienBefore = cabin.hasBrownAlien();
        boolean hadPurpleAlienBefore = cabin.hasPurpleAlien();

        String playerName = player.getNickname();
        boolean currentHasBrown = playerHasBrownAlien.getOrDefault(playerName, false);
        boolean currentHasPurple = playerHasPurpleAlien.getOrDefault(playerName, false);
        
        CabineData previewCabin = createCabinPreview(cabin, x, y, player, currentHasBrown, currentHasPurple);
        
        if (!pendingCabinChanges.containsKey(playerName)) {
            pendingCabinChanges.put(playerName, new HashMap<>());
        }
        pendingCabinChanges.get(playerName).put(new Point(x, y), previewCabin);
        
        game.forceSnapshotUpdate(player.getNickname(), "chooseCabinePending");

        game.processPlayerAction(player.getNickname(), "chooseCabine", () -> {
            try {
                if (cabin.getNumAstronauts() > 1){
                    if(hasBrownVitalSupport(player, x, y) && !currentHasBrown) {
                        cabin.addAlien(Color.BLACK);
                        playerHasBrownAlien.put(playerName, true);
                    }else if (hasPurpleVitalSupport(player, x, y) && !currentHasPurple){
                        cabin.addAlien(Color.PINK);
                        playerHasPurpleAlien.put(playerName, true);
                    } else {
                        if (hasBrownVitalSupport(player, x, y) && currentHasBrown) {
                            throw new IllegalArgumentException("You already have a Brown alien in your ship. Maximum one alien per color allowed.");
                        } else if (hasPurpleVitalSupport(player, x, y) && currentHasPurple) {
                            throw new IllegalArgumentException("You already have a Purple alien in your ship. Maximum one alien per color allowed.");
                        }
                    }
                } else {
                    if (cabin.hasBrownAlien() && hasPurpleVitalSupport(player, x, y) && !currentHasPurple) {
                        cabin.removeAlien();
                        cabin.addAlien(Color.PINK);
                        playerHasPurpleAlien.put(playerName, true);
                        playerHasBrownAlien.put(playerName, false);
                    }else {
                        if (cabin.hasBrownAlien()) {
                            playerHasBrownAlien.put(playerName, false);
                        }
                        if (cabin.hasPurpleAlien()) {
                            playerHasPurpleAlien.put(playerName, false);
                        }
                        cabin.removeAlien();
                        cabin.setNumAstronauts(2);
                    }
                }

                System.out.println("SERVER:  -a" + cabin.getNumAstronauts() + "    -b" + cabin.hasBrownAlien() + "    -p" + cabin.hasPurpleAlien());

                String changeMessage = createCabinChangeMessage(player.getNickname(), x, y, astronautsBefore, hadBrownAlienBefore, hadPurpleAlienBefore, cabin);
                game.fireTuiMessage(changeMessage);

                String timestampedMessage = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date()) + " - " + changeMessage;
                recentCabinChanges.add(timestampedMessage);
                if (recentCabinChanges.size() > 10) {
                    recentCabinChanges.removeFirst();
                }

            } catch (Exception e) {
                throw e;
            }

        });
        
        game.notifyAllViews("playerAction", player.getNickname(), "chooseCabine", "Cabin at (" + x + "," + y + ") modified");
        game.notifyAllViews("shipUpdated", player.getNickname());
        game.forceSnapshotUpdate(player.getNickname(), "chooseCabine");
    }
    
    /**
     * Creates a descriptive message for a cabin change action.
     * Formats the message to show the transformation that occurred
     * (e.g., "2 astronauts → Brown alien" or "Brown alien → 2 astronauts").
     * 
     * @param playerName the name of the player making the change
     * @param x the x coordinate of the cabin
     * @param y the y coordinate of the cabin
     * @param astronautsBefore the number of astronauts before the change
     * @param hadBrownAlienBefore whether the cabin had a Brown alien before
     * @param hadPurpleAlienBefore whether the cabin had a Purple alien before
     * @param cabin the cabin after the change
     * @return a formatted string describing the cabin change
     */
    private String createCabinChangeMessage(String playerName, int x, int y, int astronautsBefore, boolean hadBrownAlienBefore, boolean hadPurpleAlienBefore, Cabine cabin) {
        StringBuilder message = new StringBuilder();
        message.append(playerName).append(" modified cabin at (").append(x).append(",").append(y).append("): ");
        
        if (astronautsBefore > 1) {
            if (cabin.hasBrownAlien()) {
                message.append("👥").append(astronautsBefore).append(" astronauts → 👽 Brown alien");
            } else if (cabin.hasPurpleAlien()) {
                message.append("👥").append(astronautsBefore).append(" astronauts → 👽 Purple alien");
            }
        }else if (cabin.getNumAstronauts() > 1) {
            if (hadBrownAlienBefore) {
                message.append("👽 Brown alien → 👥").append(cabin.getNumAstronauts()).append(" astronauts");
            } else if (hadPurpleAlienBefore) {
                message.append("👽 Purple alien → 👥").append(cabin.getNumAstronauts()).append(" astronauts");
            }
        } else {
            if (hadBrownAlienBefore && cabin.hasPurpleAlien()) {
                message.append("👽 Brown alien → 👽 Purple alien");
            } else if (hadPurpleAlienBefore && cabin.hasBrownAlien()) {
                message.append("👽 Purple alien → 👽 Brown alien");
            }
        }
        
        return message.toString();
    }

    /**
     * Creates a preview of a cabin change without applying it.
     * Used to show players what will happen before they confirm the change.
     * 
     * @param cabin the cabin to create a preview for
     * @param x the x coordinate of the cabin
     * @param y the y coordinate of the cabin
     * @param player the player making the change
     * @param currentHasBrown whether the player currently has a Brown alien
     * @param currentHasPurple whether the player currently has a Purple alien
     * @return a CabineData object representing the preview state
     */
    private CabineData createCabinPreview(Cabine cabin, int x, int y, Player player, boolean currentHasBrown, boolean currentHasPurple) {
        boolean isCentral = cabin.getIsCentral();
        int numAstronauts = cabin.getNumAstronauts();
        boolean hasBrownAlien = cabin.hasBrownAlien();
        boolean hasPurpleAlien = cabin.hasPurpleAlien();
        
        if (numAstronauts > 1) {
            if (hasBrownVitalSupport(player, x, y) && !currentHasBrown) {
                numAstronauts = 1;
                hasBrownAlien = true;
                hasPurpleAlien = false;
            } else if (hasPurpleVitalSupport(player, x, y) && !currentHasPurple) {
                numAstronauts = 1;
                hasBrownAlien = false;
                hasPurpleAlien = true;
            }
        } else {
            if (hasBrownAlien && hasPurpleVitalSupport(player, x, y) && !currentHasPurple) {
                numAstronauts = 1;
                hasBrownAlien = false;
                hasPurpleAlien = true;
            } else {
                numAstronauts = 2;
                hasBrownAlien = false;
                hasPurpleAlien = false;
            }
        }
        
        boolean canBeModified = !isCentral && (hasBrownVitalSupport(player, x, y) || hasPurpleVitalSupport(player, x, y));
        
        return new CabineData(cabin.getId(), "Cabine", cabin.getCovered(), isCentral, numAstronauts, hasPurpleAlien, hasBrownAlien, canBeModified, x, y);
    }

    /**
     * Checks if a cabin has Brown alien vital support connected.
     * A cabin can support Brown aliens if it has a Black vital support system
     * connected to it with compatible connections.
     * 
     * @param player the player whose ship to check
     * @param x the x coordinate of the cabin
     * @param y the y coordinate of the cabin
     * @return true if the cabin has Brown alien vital support, false otherwise
     */
    private boolean hasBrownVitalSupport(Player player, int x, int y) {
        List<MutablePair<Component, Point>> list = player.getShip().getComponentType(VitalSupport.class);
        for (MutablePair<Component, Point> pair : list) {
            VitalSupport vitalSupport = (VitalSupport) pair.getKey();
            if (vitalSupport.getAlienColor().equals(java.awt.Color.BLACK)) {
                Point pos = pair.getValue();
                if (pos.x == x - 1 && pos.y == y && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x + 1 && pos.y == y && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x && pos.y == y - 1 && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x && pos.y == y + 1 && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
            }
        }
        return false;
    }

    /**
     * Checks if a cabin has Purple alien vital support connected.
     * A cabin can support Purple aliens if it has a Pink vital support system
     * connected to it with compatible connections.
     * 
     * @param player the player whose ship to check
     * @param x the x coordinate of the cabin
     * @param y the y coordinate of the cabin
     * @return true if the cabin has Purple alien vital support, false otherwise
     */
    private boolean hasPurpleVitalSupport(Player player, int x, int y) {
        List<MutablePair<Component, Point>> list = player.getShip().getComponentType(VitalSupport.class);
        for (MutablePair<Component, Point> pair : list) {
            VitalSupport vitalSupport = (VitalSupport) pair.getKey();
            if (vitalSupport.getAlienColor().equals(java.awt.Color.PINK)) {
                Point pos = pair.getValue();
                if (pos.x == x - 1 && pos.y == y && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x + 1 && pos.y == y && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x && pos.y == y - 1 && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x && pos.y == y + 1 && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
            }
        }
        return false;
    }

    /**
     * Checks if two components have compatible connections between them.
     * Validates that the connection types match between adjacent components.
     * 
     * @param ship the ship containing the components
     * @param x1 the x coordinate of the first component
     * @param y1 the y coordinate of the first component
     * @param x2 the x coordinate of the second component
     * @param y2 the y coordinate of the second component
     * @return true if the components have compatible connections, false otherwise
     */
    private boolean areConnectionsCompatible(Ship ship, int x1, int y1, int x2, int y2) {
        Component c1 = ship.getComponent(x1, y1);
        Component c2 = ship.getComponent(x2, y2);
        if (c1 == null || c2 == null) return false;
        if (x1 == x2 - 1 && y1 == y2) {
            return c1.getBack().checkCompatibility(c2.getFront());
        } else if (x1 == x2 + 1 && y1 == y2) {
            return c1.getFront().checkCompatibility(c2.getBack());
        } else if (x1 == x2 && y1 == y2 - 1) {
            return c1.getRight().checkCompatibility(c2.getLeft());
        } else if (x1 == x2 && y1 == y2 + 1) {
            return c1.getLeft().checkCompatibility(c2.getRight());
        }
        return false;
    }

    /**
     * Allows a player to confirm they are ready to proceed to the next phase.
     * Players can only ready once, and the state transitions to DrawCardState
     * when all players have confirmed they are ready.
     * 
     * <p>The method:</p>
     * <ul>
     *   <li>Validates the player hasn't already confirmed ready</li>
     *   <li>Adds the player to the ready list</li>
     *   <li>Clears any pending cabin changes for the player</li>
     *   <li>Notifies all players of the action</li>
     *   <li>Transitions to DrawCardState when all players are ready</li>
     * </ul>
     * 
     * @param player the player confirming they are ready to proceed
     * @throws IllegalArgumentException if the player has already confirmed ready
     */
    @Override
    public void ready(Player player) {
        if (playersReady.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + " you are already ready");
        }
        game.processPlayerAction(player.getNickname(), "ready", () -> {
            playersReady.add(player);
            pendingCabinChanges.remove(player.getNickname());
            game.fireTuiMessage(player.getNickname() + " is ready! (" + playersReady.size() + "/" + game.getNumPlayers() + ")");
        });
        game.notifyAllViews("playerAction", player.getNickname(), "ready", "Player ready (" + playersReady.size() + "/" + game.getNumPlayers() + ")");
        game.forceSnapshotUpdate(player.getNickname(), "ready");

        if (playersReady.size() == game.getNumPlayers()) {
            try{
                pendingCabinChanges.clear();
                game.fireTuiMessage("All players ready! Transitioning to Draw Card State...");
                game.setNewGameState(new DrawCardState(game));
            } catch (Exception e){
                game.fireTuiMessage("Error transitioning to next state: " + e.getMessage());

            }
        }
    }

    /**
     * Returns a string representation of this game state.
     * 
     * @return "Populate Ship" representing the current state
     */
    @Override
    public String stateToString() {
        String stateName = "Populate Ship";
        System.out.println("[SERVER] PopulateShipState.stateToString() called - returning: \"" + stateName + "\"");
        return stateName;
    }

    /**
     * Populates the game state snapshot with comprehensive populate ship state information.
     * Includes ready players, cabin data, vital support data, recent changes,
     * pending changes, and all players' ship data for network synchronization and UI updates.
     * 
     * @param snapshot the GameStateSnapshot to populate with current state data
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setStateName(stateToString());
            snapshot.setTimestamp(startTime);

            PopulateShipStateSnapshot populateSnapshot = new PopulateShipStateSnapshot();

            List<String> readyPlayerNames = new ArrayList<>();
            for (Player player : playersReady) {
                readyPlayerNames.add(player.getNickname());
            }

            populateSnapshot.setPlayersReady(readyPlayerNames);
            populateSnapshot.setNumPlayersReady(playersReady.size());
            populateSnapshot.setTotalPlayers(game.getNumPlayers());
            populateSnapshot.setPhaseCompleted(playersReady.size() == game.getNumPlayers());

            Map<String, List<CabineData>> playerCabinsData = new HashMap<>();
            Map<String, List<VitalSupportData>> playerVitalSupportsData = new HashMap<>();

            for (Player player : game.getConnectedPlayersList()) {
                String playerNickname = player.getNickname();

                List<CabineData> cabinDataList = new ArrayList<>();
                List<MutablePair<Component, Point>> playerCabins = player.getShip().getComponentType(Cabine.class);

                for (MutablePair<Component, Point> pair : playerCabins) {
                    Cabine cabin = (Cabine) pair.getKey();
                    Point position = pair.getValue();

                    boolean canBeModified = !cabin.getIsCentral() &&
                            (hasBrownVitalSupport(player, position.x, position.y) ||
                                    hasPurpleVitalSupport(player, position.x, position.y));

                    CabineData cabinData = new CabineData(cabin.getId(), "Cabine", cabin.getCovered(), cabin.getIsCentral(), cabin.getNumAstronauts(), cabin.hasPurpleAlien(), cabin.hasBrownAlien(), canBeModified, position.x, position.y);
                    cabinDataList.add(cabinData);
                }

                playerCabinsData.put(playerNickname, cabinDataList);

                List<VitalSupportData> vitalSupportDataList = new ArrayList<>();
                List<MutablePair<Component, Point>> playerVitalSupports = player.getShip().getComponentType(VitalSupport.class);

                for (MutablePair<Component, Point> pair : playerVitalSupports) {
                    VitalSupport vitalSupport = (VitalSupport) pair.getKey();
                    Point position = pair.getValue();

                    String alienColorStr = "UNKNOWN";
                    if (vitalSupport.getAlienColor().equals(Color.BLACK)) {
                        alienColorStr = "BLACK";
                    } else if (vitalSupport.getAlienColor().equals(Color.PINK)) {
                        alienColorStr = "PINK";
                    }

                    VitalSupportData vitalSupportData = new VitalSupportData(vitalSupport.getId(), "VitalSupport", vitalSupport.getCovered(), alienColorStr, position.x, position.y);
                    vitalSupportDataList.add(vitalSupportData);
                }

                playerVitalSupportsData.put(playerNickname, vitalSupportDataList);
            }

            populateSnapshot.setPlayerCabins(playerCabinsData);
            populateSnapshot.setPlayerVitalSupports(playerVitalSupportsData);
            
            populateSnapshot.setRecentCabinChanges(new ArrayList<>(recentCabinChanges));
            
            Map<String, List<CabineData>> pendingChanges = new HashMap<>();
            for (Map.Entry<String, Map<Point, CabineData>> entry : pendingCabinChanges.entrySet()) {
                String playerName = entry.getKey();
                List<CabineData> changes = new ArrayList<>(entry.getValue().values());
                pendingChanges.put(playerName, changes);
            }
            populateSnapshot.setPendingCabinChanges(pendingChanges);

            snapshot.setPopulateShipStateSnapshot(populateSnapshot);
            
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: PopulateShipState snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare PopulateShipStateSnapshot: " + e.getMessage());
        }
    }

    /**
     * Gets a copy of the list of players who are ready.
     * 
     * @return a new ArrayList containing all ready players
     */
    public List<Player> getPlayersReady() {
        return new ArrayList<>(playersReady);
    }

    // ========== DISALLOWED ACTIONS ==========
    // All other actions are not allowed in PopulateShipState

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param playerName the target player name
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to activate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param cabin the cabin to add astronaut to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param color the cargo color
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param engineComponent the double engine to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param indexOfPlanet the planet index to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param choice the ship part choice
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param cannon the double cannon to declare
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param position the position to finish ship at
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param deckIndex the deck index to pick
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to remove astronaut from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param battery the battery component to remove
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param color the cargo color
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param index the index of the booked component
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeBookedComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in PopulateShipState.
     * 
     * @param player the player attempting the action
     * @param index the index of the uncovered component
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public String takeUncoveredComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}
}
