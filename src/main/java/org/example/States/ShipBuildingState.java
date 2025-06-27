package org.example.States;

import java.awt.Color;
import java.awt.Point;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.Component.ComponentDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.json.simple.parser.ParseException;

/**
 * Represents the ship building phase where players construct their spaceships
 * by placing components on a grid. This is a complex state that manages component
 * placement, ship validation, timing (for level 2), deck viewing, and ship part
 * selection when ships become disconnected.
 *
 * <p>In this state, players can:</p>
 * <ul>
 *   <li>Take components from the shared component stack</li>
 *   <li>Place components on their ship grid</li>
 *   <li>Rotate components before placement</li>
 *   <li>Book components for later use</li>
 *   <li>Leave components uncovered for other players</li>
 *   <li>Throw booked components away</li>
 *   <li>View small adventure card decks</li>
 *   <li>View other players' ships</li>
 *   <li>Remove components (level 1 error correction)</li>
 *   <li>Choose ship parts when ships become disconnected</li>
 *   <li>Finish ship construction and claim positions (level 2)</li>
 *   <li>Confirm readiness to proceed (level 1)</li>
 * </ul>
 *
 * <p>The state manages:</p>
 * <ul>
 *   <li>Component placement validation and connection checking</li>
 *   <li>Ship error detection and correction</li>
 *   <li>Timer management for level 2 gameplay</li>
 *   <li>Deck viewing permissions and ownership</li>
 *   <li>Ship part selection when ships become disconnected</li>
 *   <li>Player ranking based on ship completion order</li>
 *   <li>Transition to PopulateShipState when all players are ready</li>
 * </ul>
 */
public class ShipBuildingState extends GameState {

    /** Stack containing all available components for ship building */
    private final Stack<Component> allTheComponents;

    /** Small adventure card decks for players to view */
    private final List<List<AdventureCard>> smallDecks;

    /** Components that have been left uncovered by players */
    private final List<Component> uncoveredComponents;

    /** Initial ranking based on ship completion order (level 2) */
    private final List<MutablePair<Player, Integer>> initialRanking;

    /** Scheduler for managing timers in level 2 */
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    /** Flag indicating if the second timer has finished */
    private boolean secondTimerFinished = false;

    /** Flag indicating if the third timer has started */
    private boolean thirdTimerStarted = false;

    /** Flag indicating if ready has been called (for timer management) */
    private boolean readyCalled = false;

    /** Flag indicating if the game has timed out */
    private boolean timeOut = false;

    /** Flag indicating if a component is booked */
    private boolean book = false;

    /** List tracking which players are in removal mode (level 1) */
    private final List<Boolean> removeMoment;

    /** Counter for ready players */
    private int readyPlayer;

    /** Maps deck indices to the players currently viewing them */
    private final Map<Integer, String> deckOwners = new HashMap<>();

    /** Maps player names to the deck index they are currently viewing */
    private final Map<String, Integer> playerViewingDeck = new HashMap<>();

    /** Maps player names to their current deck view */
    private final Map<String, List<AdventureCard>> playerDeckView = new HashMap<>();

    /** Maps player names to the player whose ship they are viewing */
    private final Map<String, String> playerViewingShip = new HashMap<>();

    /** Start time of the first timer */
    private long firstTimerStartTime = 0;

    /** Start time of the second timer */
    private long secondTimerStartTime = 0;

    /** Start time of the third timer */
    private long thirdTimerStartTime = 0;

    /** Duration of each timer in seconds */
    private static final long TIMER_DURATION_SECONDS = 90;

    /** Maps player names to their ship parts when ships become disconnected */
    private final Map<String, List<List<Point>>> playerShipParts = new HashMap<>();

    /** Maps player names to whether they need to choose a ship part */
    private final Map<String, Boolean> playerChooseShipPart = new HashMap<>();

    /**
     * Constructs a new ShipBuildingState for the specified game.
     * Initializes all component stacks, rankings, and timers (for level 2).
     *
     * @param game the game instance this state belongs to
     * @throws IOException if there's an error loading game data
     * @throws ParseException if there's an error parsing game data
     */
    public ShipBuildingState(Game game) throws IOException, ParseException {
        super(game);

        this.allTheComponents = game.getAllComponents();
        this.smallDecks = game.getSmallDecks();

        uncoveredComponents = new ArrayList<>();
        initialRanking = new ArrayList<>(game.getNumPlayers());
        for (int i = 0; i < game.getNumPlayers(); i++) {
            initialRanking.add(null);
        }

        removeMoment = new ArrayList<>(Collections.nCopies(game.getNumPlayers(), false));

        if (game.getLevel() == 2) {
            startTimers();
        }

        readyPlayer = 0;
    }

    /**
     * Starts the timer system for level 2 gameplay.
     * Manages three sequential timers with periodic updates and state transitions.
     */
    private void startTimers() {
        firstTimerStartTime = System.currentTimeMillis();

        scheduler.scheduleAtFixedRate(() -> {
            if (game.getLevel() == 2) {
                game.forceSnapshotUpdate("timer", "periodic_update");
            }
        }, 1, 1, TimeUnit.SECONDS);

        scheduler.schedule(() -> {
            game.fireTuiMessage("First hourglass finished");
            game.fireTuiMessage("Second hourglass started");
            secondTimerStartTime = System.currentTimeMillis();

            scheduler.schedule(() -> {
                game.fireTuiMessage("Second hourglass finished");
                secondTimerFinished = true;
                tryStartThirdTimer();
            }, 90, TimeUnit.SECONDS);
        }, 90, TimeUnit.SECONDS);
    }

    /**
     * Attempts to start the third timer when conditions are met.
     * The third timer starts when ready has been called, the second timer
     * has finished, and the third timer hasn't started yet.
     */
    public void tryStartThirdTimer() {
        if (readyCalled && secondTimerFinished && !thirdTimerStarted) {
            game.fireTuiMessage("Third hourglass started");
            thirdTimerStarted = true;
            thirdTimerStartTime = System.currentTimeMillis();

            scheduler.schedule(() -> {
                game.fireTuiMessage("Third hourglass finished : TIMEOUT");
                timeOut = true;
            }, 90, TimeUnit.SECONDS);
        }
    }

    /**
     * Sets the second timer finished flag.
     *
     * @param bool the value to set for secondTimerFinished
     */
    public void setSecondTimerFinished(boolean bool) {
        this.secondTimerFinished = bool;
    }

    /**
     * Gets whether the third timer has finished.
     *
     * @return true if the third timer has started, false otherwise
     */
    public boolean getThirdTimerFinished() {
        return thirdTimerStarted;
    }

    /**
     * Calculates the remaining time for the first timer (level 2 only).
     *
     * @return the remaining seconds for the first timer, or 0 if not applicable
     */
    public long getFirstTimerRemainingSeconds() {
        if (game.getLevel() != 2 || firstTimerStartTime == 0) {
            return 0;
        }

        long elapsedTime = (System.currentTimeMillis() - firstTimerStartTime) / 1000;
        long remaining = TIMER_DURATION_SECONDS - elapsedTime;

        return Math.max(0, remaining);
    }

    /**
     * Calculates the remaining time for the second timer (level 2 only).
     *
     * @return the remaining seconds for the second timer, or 0 if not applicable
     */
    public long getSecondTimerRemainingSeconds() {
        if (game.getLevel() != 2 || secondTimerStartTime == 0 || secondTimerFinished) {
            return 0;
        }

        long elapsedTime = (System.currentTimeMillis() - secondTimerStartTime) / 1000;
        long remaining = TIMER_DURATION_SECONDS - elapsedTime;

        return Math.max(0, remaining);
    }

    /**
     * Calculates the remaining time for the third timer (level 2 only).
     *
     * @return the remaining seconds for the third timer, or 0 if not applicable
     */
    public long getThirdTimerRemainingSeconds() {
        if (game.getLevel() != 2 || thirdTimerStartTime == 0 || !thirdTimerStarted) {
            return 0;
        }

        long elapsedTime = (System.currentTimeMillis() - thirdTimerStartTime) / 1000;
        long remaining = TIMER_DURATION_SECONDS - elapsedTime;

        return Math.max(0, remaining);
    }

    /**
     * Gets the currently active timer (1, 2, or 3) or 0 if none are active.
     *
     * @return the active timer number, or 0 if no timer is active
     */
    public int getCurrentActiveTimer() {
        if (game.getLevel() != 2) {
            return 0;
        }

        int activeTimer = 0;

        if (thirdTimerStarted && !timeOut) {
            activeTimer = 3;
        } else if (secondTimerStartTime > 0 && !secondTimerFinished) {
            activeTimer = 2;
        } else if (firstTimerStartTime > 0 && secondTimerStartTime == 0) {
            activeTimer = 1;
        }

        return activeTimer;
    }

    /**
     * Manages ship errors by detecting connection problems and handling
     * ship disconnection scenarios. In level 1, throws an exception requiring
     * immediate correction. In level 2, allows players to choose which ship
     * part to keep when ships become disconnected.
     *
     * @param player the player whose ship to check for errors
     */
    public void manageShipError(Player player) {

        Ship ship = player.getShip();
        Component[][] matrix = ship.getShipMatrix();
        List<Point> toRemove = new ArrayList<>();

        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                Component component = matrix[i][j];
                if (component != null && !component.getClass().getSimpleName().equals("NotPlaceble") &&
                        !component.getClass().getSimpleName().equals("Cabine") &&
                        !component.getClass().getSimpleName().equals("Empty")) {
                    if (!isComponentProperlyConnected(ship, i, j)) {
                        toRemove.add(new Point(i, j));
                    }
                }
            }
        }

        if (!toRemove.isEmpty()) {
            if (game.getLevel() == 1) {
                throw new IllegalArgumentException("Ship has connection errors that must be fixed!");
            }

            Point firstProblematic = toRemove.getFirst();

            List<List<Point>> problematicShipParts = ship.loseComponent(firstProblematic.x, firstProblematic.y);

            if (problematicShipParts != null && problematicShipParts.size() > 1) {
                playerShipParts.put(player.getNickname(), problematicShipParts);

                playerChooseShipPart.put(player.getNickname(), true);

                String message = String.format("Your ship has been divided into %d parts. Choose which one to keep!",
                        problematicShipParts.size());
                game.fireTuiMessage(player.getNickname() + ": " + message);

                game.forceSnapshotUpdate(player.getNickname(), "shipDivision");

            }
        }

    }

    /**
     * Checks if a component is properly connected to its adjacent components.
     * Validates that all connection types are compatible between neighboring components.
     *
     * @param ship the ship containing the component
     * @param x the x coordinate of the component
     * @param y the y coordinate of the component
     * @return true if the component is properly connected, false otherwise
     */
    private boolean isComponentProperlyConnected(Ship ship, int x, int y) {
        Component component = ship.getComponent(x, y);

        Component frontComponent = ship.getComponent(x - 1, y);
        if (frontComponent.getId() != -1 && frontComponent.getId() != -2) {
            if (!component.getFront().checkCompatibility(frontComponent.getBack())) {
                return false;
            }
        }

        Component rightComponent = ship.getComponent(x, y + 1);
        if (rightComponent.getId() != -1 && rightComponent.getId() != -2) {
            if (!component.getRight().checkCompatibility(rightComponent.getLeft())) {
                return false;
            }
        }

        Component backComponent = ship.getComponent(x + 1, y);
        if (backComponent.getId() != -1 && backComponent.getId() != -2) {
            if (!component.getBack().checkCompatibility(backComponent.getFront())) {
                return false;
            }
        }

        Component leftComponent = ship.getComponent(x, y - 1);
        if (leftComponent.getId() != -1 && leftComponent.getId() != -2) {
            return component.getLeft().checkCompatibility(leftComponent.getRight());
        }

        return true;
    }

    /**
     * Corrects the ranking by shifting players up when positions become available.
     * Ensures proper ranking order is maintained when players are removed or repositioned.
     *
     * @param i the index to start correction from
     */
    public void correctRanking(int i) {
        if (i >= initialRanking.size() - 1) {
            return;
        }

        if (i + 1 < initialRanking.size() && initialRanking.get(i + 1) != null) {
            Player player = initialRanking.get(i + 1).getKey();
            if (i == 0) {
                initialRanking.set(i, new MutablePair<>(player, 5));
            } else {
                initialRanking.set(i, new MutablePair<>(player, 4 - i));
            }
            initialRanking.set(i + 1, null);
            correctRanking(i + 1);
        }
    }

    /**
     * Returns a string representation of this game state.
     *
     * @return "Ship Building" representing the current state
     */
    @Override
    public String stateToString() {
        return "Ship Building";
    }

    /**
     * Populates the game state snapshot with comprehensive ship building state information.
     * Includes component counts, uncovered components, rankings, timer information,
     * deck viewing data, ship data, and all players' ship information for network
     * synchronization and UI updates.
     *
     * @param snapshot the GameStateSnapshot to populate with current state data
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            ShipBuildingStateSnapshot shipBuildingSnapshot = new ShipBuildingStateSnapshot();

            if (allTheComponents != null) {
                shipBuildingSnapshot.setComponentsCount(allTheComponents.size());
                snapshot.setComponentsCount(allTheComponents.size());
            }

            if (uncoveredComponents != null) {
                List<ComponentData> uncoveredData = new ArrayList<>();
                for (Component component : uncoveredComponents) {
                    if (component != null) {
                        ComponentData componentData =
                                ComponentDataFactory.createComponentData(component);
                        if (componentData != null) {
                            uncoveredData.add(componentData);
                        }
                    }
                }
                shipBuildingSnapshot.setUncoveredComponents(uncoveredData);

                snapshot.setUncoveredComponents(uncoveredData);

            }

            if (initialRanking != null) {
                List<Integer> rankingData = new ArrayList<>();
                List<String> playerNamesInRanking = new ArrayList<>();

                Map<String, Integer> readyPlayersWithPositions = new HashMap<>();

                int readyCount = 0;
                for (MutablePair<Player, Integer> playerPosition : initialRanking) {
                    if (playerPosition != null) {
                        String playerNickname = playerPosition.getKey().getNickname();
                        Integer position = playerPosition.getValue();

                        rankingData.add(position);
                        playerNamesInRanking.add(playerNickname);
                        readyPlayersWithPositions.put(playerNickname, position);
                        readyCount++;
                    }
                }

                shipBuildingSnapshot.setInitialRanking(rankingData);
                shipBuildingSnapshot.setReadyPlayersCount(readyCount);
                shipBuildingSnapshot.setReadyPlayersPositions(readyPlayersWithPositions);
            }

            shipBuildingSnapshot.setSecondTimerFinished(secondTimerFinished);
            shipBuildingSnapshot.setThirdTimerStarted(thirdTimerStarted);
            shipBuildingSnapshot.setTimeOut(timeOut);
            shipBuildingSnapshot.setLevel(game.getLevel());

            if (game.getLevel() == 2) {
                int activeTimer = getCurrentActiveTimer();
                long firstRemaining = getFirstTimerRemainingSeconds();
                long secondRemaining = getSecondTimerRemainingSeconds();
                long thirdRemaining = getThirdTimerRemainingSeconds();

                shipBuildingSnapshot.setCurrentActiveTimer(activeTimer);
                shipBuildingSnapshot.setFirstTimerRemainingSeconds(firstRemaining);
                shipBuildingSnapshot.setSecondTimerRemainingSeconds(secondRemaining);
                shipBuildingSnapshot.setThirdTimerRemainingSeconds(thirdRemaining);

            }

            if (smallDecks != null) {
                List<Integer> decksCount = new ArrayList<>();
                for (List<AdventureCard> deck : smallDecks) {
                    decksCount.add(deck != null ? deck.size() : 0);
                }
                shipBuildingSnapshot.setSmallDecksCount(decksCount);
            }

            Map<Integer, String> deckOwnersSnapshot = new HashMap<>(deckOwners);
            Map<String, Integer> playerViewingDeckSnapshot = new HashMap<>(playerViewingDeck);
            Map<String, List<AdventureCardData>> playerDeckViewSnapshot = new HashMap<>();

            for (Map.Entry<String, List<AdventureCard>> entry : playerDeckView.entrySet()) {

                try {
                    List<AdventureCardData> cardDataList = AdventureCardDataFactory.createAdventureCardDataList(entry.getValue());
                    playerDeckViewSnapshot.put(entry.getKey(), cardDataList);
                } catch (Exception e) {
                    playerDeckViewSnapshot.put(entry.getKey(), new ArrayList<>());
                }
            }

            shipBuildingSnapshot.setDeckOwners(deckOwnersSnapshot);
            shipBuildingSnapshot.setPlayerViewingDeck(playerViewingDeckSnapshot);
            shipBuildingSnapshot.setPlayerDeckView(playerDeckViewSnapshot);

            Map<String, String> playerViewingShipSnapshot = new HashMap<>(playerViewingShip);
            shipBuildingSnapshot.setPlayerViewingShip(playerViewingShipSnapshot);

            Map<String, Boolean> playerRemoveMomentSnapshot = new HashMap<>();
            List<Player> connectedPlayers = game.getConnectedPlayersList();
            for (int i = 0; i < connectedPlayers.size() && i < removeMoment.size(); i++) {
                String playerNickname = connectedPlayers.get(i).getNickname();
                boolean isInRemoveMoment = removeMoment.get(i);
                playerRemoveMomentSnapshot.put(playerNickname, isInRemoveMoment);
            }
            shipBuildingSnapshot.setPlayerRemoveMoment(playerRemoveMomentSnapshot);

            Map<String, Boolean> playerChooseShipPartSnapshot = new HashMap<>(playerChooseShipPart);
            shipBuildingSnapshot.setPlayerChooseShipPart(playerChooseShipPartSnapshot);

            Map<String, List<List<List<Integer>>>> playerShipPartsSnapshot = new HashMap<>();
            for (Map.Entry<String, List<List<Point>>> entry : playerShipParts.entrySet()) {
                String nickname = entry.getKey();
                List<List<Point>> parts = entry.getValue();

                List<List<List<Integer>>> convertedParts = new ArrayList<>();
                for (List<Point> part : parts) {
                    List<List<Integer>> convertedPart = new ArrayList<>();
                    for (Point point : part) {
                        List<Integer> coordinates = new ArrayList<>();
                        coordinates.add(point.x);
                        coordinates.add(point.y);
                        convertedPart.add(coordinates);
                    }
                    convertedParts.add(convertedPart);
                }
                playerShipPartsSnapshot.put(nickname, convertedParts);
            }
            shipBuildingSnapshot.setPlayerShipParts(playerShipPartsSnapshot);

            Map<String, PlayerShipData> playerShipsData = new HashMap<>();
            for (Player player : game.getConnectedPlayersList()) {
                try {
                    PlayerShipData playerData = convertPlayerToShipData(player);
                    if (playerData != null) {
                        playerShipsData.put(player.getNickname(), playerData);
                    }
                } catch (Exception e) {
                    System.err.println("Errore nella conversione dei dati del giocatore " + player.getNickname() + ": " + e.getMessage());
                }
            }
            shipBuildingSnapshot.setPlayerShips(playerShipsData);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            shipBuildingSnapshot.setPlayerShips(allPlayersData);

            snapshot.setShipBuildingStateSnapshot(shipBuildingSnapshot);

            System.currentTimeMillis();

        } catch (Exception e) {
            System.err.println("Errore nel popolare ShipBuildingStateSnapshot: " + e.getMessage());
        }
    }

    @Override
    public void finishShip(Player player, int position) {
        if (game.getLevel() == 1) {
            throw new IllegalStateException("Wrong State: finishShip not available in Ship Building in level 1");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        if (position < 1 || position > game.getNumPlayers()) {
            throw new IllegalArgumentException("Position invalid");
        }

        if (initialRanking.get(position - 1) != null) {
            throw new IllegalArgumentException("Position already taken");
        }

        if(position == 1){
            initialRanking.set(readyPlayer, new MutablePair<>(player, 7));
        }else if(position == 2){
            initialRanking.set(readyPlayer, new MutablePair<>(player, 4));
        }else{
            initialRanking.set(readyPlayer, new MutablePair<>(player, 5 - position));
        }

        readyPlayer ++;

        readyCalled = true;
        tryStartThirdTimer();

        game.forceSnapshotUpdate(player.getNickname(), "finishShip");

        if (!initialRanking.contains(null)) {
            finishState();
        }
    }

    public void finishState() {
        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null) {
                manageShipError(pair.getKey());
            }
        }

        boolean hasPlayersChoosingShipParts = false;
        for (Boolean choosingShipPart : playerChooseShipPart.values()) {
            if (choosingShipPart != null && choosingShipPart) {
                hasPlayersChoosingShipParts = true;
                break;
            }
        }

        if (hasPlayersChoosingShipParts) {
            return;
        }

        List<MutablePair<Player, Integer>> filteredRanking = new ArrayList<>();
        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null) {
                filteredRanking.add(pair);
            }
        }

        game.setRanking(filteredRanking);
        try {
            for(MutablePair<Player, Integer> pair : game.getRanking()) {
                List<Component> bookedComponent = pair.getKey().getShip().getBookedComponents();
                for (Component c : bookedComponent) {
                    pair.getKey().getShip().addLostComponent(c);
                }
            }
            game.setNewGameState(new PopulateShipState(game));
            game.forceSnapshotUpdate("SYSTEM", "stateTransitionToPopulateShip");
        } catch (Exception e) {
            game.fireTuiMessage("Error transitioning to next state: " + e.getMessage());
        }
    }

    @Override
    public void ready(Player player) {
        if (game.getLevel() == 2) {
            throw new IllegalStateException("Wrong State: ready not available in Ship Building in level 2");
        }
        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        if(readyPlayer == 0){
            initialRanking.set(0, new MutablePair<>(player, 5));
        }else{
            if (readyPlayer >= initialRanking.size()) {
                readyPlayer = initialRanking.size() - 1;
            }
            initialRanking.set(readyPlayer, new MutablePair<>(player, 4 - readyPlayer));
        }
        readyPlayer++;


        setPlayerRemoveMoment(player, false);

        game.notifyAllViews("playerAction", player.getNickname(), "ready", "Player is ready");
        game.notifyAllViews("shipUpdated", player.getNickname());

        game.forceSnapshotUpdate(player.getNickname(), "ready");

        if (!initialRanking.contains(null)) {
            List<Player> playersWithErrors = new ArrayList<>();
            List<Integer> positionsToRemove = new ArrayList<>();

            for (int i = 0; i < initialRanking.size(); i++) {
                if (initialRanking.get(i) != null) {
                    try {
                        manageShipError(initialRanking.get(i).getKey());
                    } catch (IllegalArgumentException _) {
                        Player playerWithError = initialRanking.get(i).getKey();
                        playersWithErrors.add(playerWithError);
                        positionsToRemove.add(i);
                    }
                }
            }

            if (!playersWithErrors.isEmpty()) {
                for (Player playerWithError : playersWithErrors) {
                    setPlayerRemoveMoment(playerWithError, true);
                    game.fireTuiMessage("═══════════════════════════════════════════════════════════");
                    game.fireTuiMessage("🚨 " + playerWithError.getNickname() + " - SHIP CONSTRUCTION ERROR!");
                    game.fireTuiMessage("💡 Your ship has connection errors that must be fixed.");
                    game.fireTuiMessage("🔧 You are now in REMOVAL MODE.");
                    game.fireTuiMessage("   Use 'remove component <row> <col>' to fix the errors.");
                    game.fireTuiMessage("   Check your ship carefully and remove wrong components.");
                    game.fireTuiMessage("═══════════════════════════════════════════════════════════");
                }

                for (int i = positionsToRemove.size() - 1; i >= 0; i--) {
                    int position = positionsToRemove.get(i);
                    initialRanking.set(position, null);
                }

                readyPlayer -= playersWithErrors.size();

                for (int i = 0; i < initialRanking.size(); i++) {
                    correctRanking(i);
                }

                for (Player playerWithError : playersWithErrors) {
                    game.forceSnapshotUpdate(playerWithError.getNickname(), "shipError");
                }
            }

            if (!initialRanking.contains(null)) {
                try {
                    game.setRanking(initialRanking);
                    game.setNewGameState(new DrawCardState(game));
                } catch (Exception e) {
                    game.fireTuiMessage("Error transitioning to next state: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public void takeComponent(Player player) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        game.processPlayerAction(player.getNickname(), "takeComponent", () -> {
            Ship ship = player.getShip();

            if (allTheComponents.isEmpty()) {
                throw new NullPointerException("No components remained!");
            }

            if (ship.getTookComponent() != null) {
                throw new IllegalStateException("You've already taken a component! |^ _ ^|");
            }

            Component component = allTheComponents.pop();
            component.discoverComponent();
            ship.takeComponent(component);
        });

        game.notifyComponentsUpdated();
        game.forceSnapshotUpdate(player.getNickname(), "takeComponent");
    }

    @Override
    public void putComponent(Player player, int x, int y) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        if (x >= 10 || x <= 4 || y >= 11 || y <= 3)
            throw new NullPointerException("That's not even an existing point in the Universe!");

        game.processPlayerAction(player.getNickname(), "putComponent", () -> {
            Ship ship = player.getShip();
            Component tookComponent = ship.getTookComponent();

            if (tookComponent == null) {
                throw new NullPointerException("You haven't taken any component!");
            }

            if (!checkPutable(player, x, y)) {
                throw new IllegalArgumentException("Cannot place component at this position!");
            }

            Component componentToPlace = ship.leaveComponent();
            ship.putComponent(x, y, componentToPlace);
            book = false;
            game.fireTuiMessage("Component placed successfully at (" + x + "," + y + ")");
        });

        game.forceSnapshotUpdate(player.getNickname(), "putComponent");
    }

    @Override
    public void bookComponent(Player player) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        game.processPlayerAction(player.getNickname(), "bookComponent", () -> {
            Ship ship = player.getShip();
            if (ship.getBookableComponent() <= 0) {
                throw new IllegalCallerException("You have already booked 2 components!");
            }

            Component component = ship.getTookComponent();
            if (component == null) {
                throw new NullPointerException("You haven't taken any component!");
            }

            Component componentToBook = ship.leaveComponent();
            ship.bookComponent(componentToBook);
            game.fireTuiMessage("Component booked successfully (ID: " + componentToBook.getId() + ")");
            book = false;
        });

        game.forceSnapshotUpdate(player.getNickname(), "bookComponent");
    }

    @Override
    public void leaveComponent(Player player) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        if (book) {
            throw new IllegalStateException("You cant leave a booked component!");
        }

        game.processPlayerAction(player.getNickname(), "leaveComponent", () -> {
            Ship ship = player.getShip();
            Component tookComponent = ship.getTookComponent();

            if (tookComponent == null) {
                throw new NullPointerException("You haven't taken any component!");
            }

            Component componentToLeave = ship.leaveComponent();
            uncoveredComponents.add(componentToLeave);
            game.fireTuiMessage("Component left successfully (ID: " + componentToLeave.getId() + ")");
        });

        game.notifyComponentsUpdated();
        game.forceSnapshotUpdate(player.getNickname(), "leaveComponent");
    }

    @Override
    public void throwComponent(Player player) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        game.processPlayerAction(player.getNickname(), "throwComponent", () -> {
            Ship ship = player.getShip();
            Component tookComponent = ship.getTookComponent();

            if (tookComponent == null) {
                throw new NullPointerException("You haven't taken any component!");
            }

            if (!book) {
                throw new IllegalStateException("You cant throw a component that is not booked!");
            }

            Component componentToThrow = ship.leaveComponent();
            ship.addLostComponent(componentToThrow);
            game.fireTuiMessage("Component throw successfully (ID: " + componentToThrow.getId() + ")");
        });

        game.notifyComponentsUpdated();
        game.forceSnapshotUpdate(player.getNickname(), "throwComponent");
    }

    @Override
    public void shiftClockWise90(Player player) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        game.processPlayerAction(player.getNickname(), "shiftComponent", () -> {
            Component tookComponent = player.getShip().getTookComponent();
            if (tookComponent == null) {
                throw new NullPointerException("You haven't taken any component!");
            }

            tookComponent.shiftClockWise90();
            game.fireTuiMessage("Component rotated 90° (ID: " + tookComponent.getId() + ")");
        });

        game.notifyComponentsUpdated();
        game.forceSnapshotUpdate(player.getNickname(), "shiftComponent");
    }

    @Override
    public void choosePartShip(Player player, int choice) {
        String playerNickname = player.getNickname();


        if (!playerChooseShipPart.getOrDefault(playerNickname, false)) {
            throw new IllegalStateException("You don't have to choose a part of the ship now!");
        }

        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        List<List<Point>> shipParts = playerShipParts.get(playerNickname);

        if (shipParts == null || choice < 0 || choice >= shipParts.size()) {
            throw new IllegalArgumentException("index of the choice invalid");
        }

        List<Point> chosenPart = shipParts.get(choice);

        game.processPlayerAction(player.getNickname(), "choosePartShip", () -> {
            player.getShip().choosePart(chosenPart);

            playerChooseShipPart.put(playerNickname, false);
            playerShipParts.remove(playerNickname);

            game.fireTuiMessage("Part of the ship choose successfully!");

            if (game.getLevel() == 2) {

                boolean anyPlayerChoosingPart = playerChooseShipPart.values().stream().anyMatch(Boolean::booleanValue);

                if (!anyPlayerChoosingPart) {
                    finishState();
                }
            }
        });
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        if (timeOut)
            throw new IllegalStateException("Time out!");
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (player.getShip().getTookComponent() != null) {
            throw new IllegalStateException("You can't pick a deck while you have a component taken!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        if (playerViewingDeck.containsKey(player.getNickname())) {
            throw new IllegalStateException("You are already viewing a deck! Use 'leave deck' first.");
        }

        if (deckIndex == 0)
            throw new IllegalArgumentException("This is a secret yet!");
        if (deckIndex > 3 || deckIndex < 0)
            throw new IllegalArgumentException("Not valid index of deck!");

        if (deckOwners.containsKey(deckIndex)) {
            String ownerNickname = deckOwners.get(deckIndex);
            throw new IllegalStateException("Deck " + deckIndex + " is currently being viewed by " + ownerNickname);
        }

        deckOwners.put(deckIndex, player.getNickname());
        playerViewingDeck.put(player.getNickname(), deckIndex);

        List<AdventureCard> deckCopy = new ArrayList<>(smallDecks.get(deckIndex));
        playerDeckView.put(player.getNickname(), deckCopy);

        game.notifyAllViews("playerAction", player.getNickname(), "pickDeck", "Deck " + deckIndex + " picked and is now being viewed");

        game.forceSnapshotUpdate(player.getNickname(), "pickDeck");

        return deckCopy;
    }

    @Override
    public void removeComponent(Player player, int x, int y) {
        if (game.getLevel() == 2) {
            throw new IllegalStateException("Wrong State: finishShip not available in Ship Building in level 2");
        }

        if (!isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You can't remove a component now");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        Ship ship = player.getShip();

        if (x >= 10 || x <= 4 || y >= 11 || y <= 3)
            throw new NullPointerException("That's not even an existing point in the Universe!");

        if (ship.getComponent(x, y).getId() == -1 || ship.getComponent(x, y).getId() == -2) {
            throw new IllegalArgumentException("You have not taken a right component");
        }

        game.processPlayerAction(player.getNickname(), "removeComponent", () -> ship.removeComponent(x, y));

        game.fireTuiMessage("═══════════════════════════════════════════════════════════");
        game.fireTuiMessage("✅ " + player.getNickname() + " - Component successfully removed!");
        game.fireTuiMessage("🚀 You are no longer in removal mode.");
        game.fireTuiMessage("🔧 You can now continue building your ship normally.");
        game.fireTuiMessage("   • Use 'take component' to get new components");
        game.fireTuiMessage("   • Use 'put component <row> <col>' to place them");
        game.fireTuiMessage("   • Use 'ready' when your ship is complete");
        game.fireTuiMessage("═══════════════════════════════════════════════════════════");

        game.notifyComponentsUpdated();
        game.notifyAllViews("shipUpdated", player.getNickname());
        game.forceSnapshotUpdate(player.getNickname(), "removeComponent");

        Ship shipAfterRemoval = player.getShip();
        Component[][] matrixAfterRemoval = shipAfterRemoval.getShipMatrix();
        boolean hasErrorsAfterRemoval = false;
        for (int i = 0; i < matrixAfterRemoval.length; i++) {
            for (int j = 0; j < matrixAfterRemoval[i].length; j++) {
                Component componentAfterRemoval = matrixAfterRemoval[i][j];
                if (componentAfterRemoval != null && !componentAfterRemoval.getClass().getSimpleName().equals("NotPlaceble") &&
                        !componentAfterRemoval.getClass().getSimpleName().equals("Cabine") &&
                        !componentAfterRemoval.getClass().getSimpleName().equals("Empty")) {
                    if (!isComponentProperlyConnected(shipAfterRemoval, i, j)) {
                        hasErrorsAfterRemoval = true;
                        break;
                    }
                }
            }
            if (hasErrorsAfterRemoval) break;
        }
        if (!hasErrorsAfterRemoval) {
            setPlayerRemoveMoment(player, false);
            ready(player);
            game.forceSnapshotUpdate(player.getNickname(), "removeComponentFixed");
        }
    }

    /**
     * Metodo per lasciare la visualizzazione del deck corrente
     */
    @Override
    public void leaveDeck(Player player) {
        if (player == null) {
            System.err.println("Player is null in leaveDeck");
            return;
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        String playerNickname = player.getNickname();

        if (!playerViewingDeck.containsKey(playerNickname)) {
            System.out.println("You are not currently viewing any deck.");
            return;
        }

        int deckIndex = playerViewingDeck.get(playerNickname);

        playerViewingDeck.remove(playerNickname);
        playerDeckView.remove(playerNickname);

        deckOwners.remove(deckIndex);

        System.out.println("You have left the deck view.");
    }

    @Override
    public void viewShip(Player player, String targetPlayerName) {
        if (player == null) {
            System.err.println("Player is null in viewShip");
            return;
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        if (targetPlayerName == null || targetPlayerName.trim().isEmpty()) {
            System.out.println("Please specify a valid player name.");
            return;
        }

        String playerNickname = player.getNickname();

        Player targetPlayer = null;
        for (Player p : game.getConnectedPlayersList()) {
            if (p.getNickname().equals(targetPlayerName)) {
                targetPlayer = p;
                break;
            }
        }

        if (targetPlayer == null) {
            System.out.println("Player '" + targetPlayerName + "' not found.");
            return;
        }

        if (targetPlayer.getNickname().equals(playerNickname)) {
            System.out.println("You cannot view your own ship. Use the normal interface.");
            return;
        }

        playerViewingShip.put(playerNickname, targetPlayerName);

        System.out.println("Now viewing " + targetPlayerName + "'s ship. Use 'hide enemy ship' to return to normal view.");
    }

    @Override
    public void hideEnemyShip(Player player) {
        if (player == null) {
            System.err.println("Player is null in hideEnemyShip");
            return;
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        String playerNickname = player.getNickname();

        if (!playerViewingShip.containsKey(playerNickname)) {
            System.out.println("You are not currently viewing any enemy ship.");
            return;
        }

        playerViewingShip.remove(playerNickname);

        System.out.println("Returned to normal view.");
    }

    @Override
    public void takeBookedComponent(Player player, int index) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        Ship ship = player.getShip();
        if (ship.getBookableComponent() == 2)
            throw new NullPointerException("You haven't booked any component yet!");
        if (index < 0 || index > 1)
            throw new IndexOutOfBoundsException("Choose 0 or 1");
        if (ship.getBookedComponent(index) == null)
            throw new NullPointerException("Wrong index");

        Component bookedComponent = ship.getBookedComponent(index);
        ship.useBookedComponent(bookedComponent);
        ship.takeComponent(bookedComponent);
        book = true;

        game.notifyAllViews("playerAction", player.getNickname(), "takeBookedComponent", "Booked component taken (Index: " + index + ", ID: " + bookedComponent.getId() + ")");
        game.notifyAllViews("shipUpdated", player.getNickname());

        game.forceSnapshotUpdate(player.getNickname(), "takeBookedComponent");
    }

    public boolean checkPutable(Player player, int x, int y) {
        Ship ship = player.getShip();
        int frontId = ship.getComponent(x - 1, y).getId();
        int rightId = ship.getComponent(x, y + 1).getId();
        int backId = ship.getComponent(x + 1, y).getId();
        int leftId = ship.getComponent(x, y - 1).getId();

        boolean nearComponent = ship.getComponent(x, y).getId() == -2 &&
                ((frontId != -1 && frontId != -2) ||
                        (rightId != -1 && rightId != -2) ||
                        (backId != -1 && backId != -2) ||
                        (leftId != -1 && leftId != -2));

        return nearComponent && isTookComponentConnectedToAdjacent(player, x, y);
    }

    public boolean checkCompatibility(Player player, int x, int y) {
        Ship ship = player.getShip();
        Component temp = ship.getComponent(x, y);
        if (temp == null) return false;

        ConnectionType front = temp.getFront();
        ConnectionType right = temp.getRight();
        ConnectionType back = temp.getBack();
        ConnectionType left = temp.getLeft();

        Component frontComponent = ship.getComponent(x - 1, y);
        Component rightComponent = ship.getComponent(x, y + 1);
        Component backComponent = ship.getComponent(x + 1, y);
        Component leftComponent = ship.getComponent(x, y - 1);

        int frontId = frontComponent.getId();
        int rightId = rightComponent.getId();
        int backId = backComponent.getId();
        int leftId = leftComponent.getId();

        ConnectionType frontComponentConnection = frontComponent.getBack();
        ConnectionType rightComponentConnection = rightComponent.getLeft();
        ConnectionType backComponentConnection = backComponent.getFront();
        ConnectionType leftComponentConnection = leftComponent.getRight();

        System.out.println(left);
        System.out.println(leftComponentConnection);

        boolean frontCheck = (frontId == -1 || frontId == -2) || front.checkCompatibility(frontComponentConnection);
        boolean rightCheck = (rightId == -1 || rightId == -2) || right.checkCompatibility(rightComponentConnection);
        boolean backCheck = (backId == -1 || backId == -2) || back.checkCompatibility(backComponentConnection);
        boolean leftCheck = (leftId == -1 || leftId == -2) || left.checkCompatibility(leftComponentConnection);

        return frontCheck && rightCheck && backCheck && leftCheck;
    }

    /**
     * Verifica se il componente che il giocatore ha in mano sarebbe correttamente collegato
     * ad almeno un altro componente adiacente se fosse posizionato nella posizione specificata
     */
    public boolean isTookComponentConnectedToAdjacent(Player player, int x, int y) {
        Ship ship = player.getShip();
        Component tookComponent = ship.getTookComponent();

        if (tookComponent == null) {
            return false;
        }

        if (ship.getComponent(x, y).getId() != -2) {
            return false;
        }

        ConnectionType front = tookComponent.getFront();
        ConnectionType right = tookComponent.getRight();
        ConnectionType back = tookComponent.getBack();
        ConnectionType left = tookComponent.getLeft();

        Component frontComponent = ship.getComponent(x - 1, y);
        Component rightComponent = ship.getComponent(x, y + 1);
        Component backComponent = ship.getComponent(x + 1, y);
        Component leftComponent = ship.getComponent(x, y - 1);

        int frontId = frontComponent.getId();
        int rightId = rightComponent.getId();
        int backId = backComponent.getId();
        int leftId = leftComponent.getId();

        boolean hasValidConnection = false;

        if (frontId != -1 && frontId != -2) {
            ConnectionType frontComponentConnection = frontComponent.getBack();
            if (front.checkCompatibility(frontComponentConnection)) {
                hasValidConnection = true;
            }
        }

        if (rightId != -1 && rightId != -2) {
            ConnectionType rightComponentConnection = rightComponent.getLeft();
            if (right.checkCompatibility(rightComponentConnection)) {
                hasValidConnection = true;
            }
        }

        if (backId != -1 && backId != -2) {
            ConnectionType backComponentConnection = backComponent.getFront();
            if (back.checkCompatibility(backComponentConnection)) {
                hasValidConnection = true;
            }
        }

        if (leftId != -1 && leftId != -2) {
            ConnectionType leftComponentConnection = leftComponent.getRight();
            if (left.checkCompatibility(leftComponentConnection)) {
                hasValidConnection = true;
            }
        }

        return hasValidConnection;
    }

    public boolean inFrontOfCannonEngine(Player player, int x, int y) {
        Ship ship = player.getShip();

        ConnectionType frontComponentConnection = ship.getComponent(x - 1, y).getBack();
        ConnectionType rightComponentConnection = ship.getComponent(x, y + 1).getLeft();
        ConnectionType backComponentConnection = ship.getComponent(x + 1, y).getFront();
        ConnectionType leftComponentConnection = ship.getComponent(x, y - 1).getRight();

        return frontComponentConnection == FUNCTION ||
                rightComponentConnection == FUNCTION ||
                backComponentConnection == FUNCTION ||
                leftComponentConnection == FUNCTION;
    }

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }
        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalStateException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        if (uncoveredComponents.isEmpty()) {
            throw new IllegalArgumentException("No uncovered components available!");
        }

        if (index < 0 || index >= uncoveredComponents.size()) {
            throw new IndexOutOfBoundsException("Invalid component index: " + index);
        }

        Ship ship = player.getShip();
        if (ship.getTookComponent() != null) {
            throw new IllegalStateException("You already have a component! Leave it first.");
        }

        Component component = uncoveredComponents.remove(index);
        ship.takeComponent(component);

        game.notifyAllViews("playerAction",
                player.getNickname(),
                "takeUncoveredComponent",
                "Uncovered component taken (Index: " + index + ", ID: " + component.getId() + ")");
        game.notifyAllViews("componentsUpdated");
        game.notifyAllViews("shipUpdated", player.getNickname());

        game.forceSnapshotUpdate(player.getNickname(), "takeUncoveredComponent");

        return "Component taken successfully!";
    }

    public List<Component> getUncoveredComponents() {
        return new ArrayList<>(uncoveredComponents);
    }

    public Stack<Component> getAllComponents() {
        return allTheComponents;
    }

    public List<MutablePair<Player, Integer>> getInitialRanking() {
        return new ArrayList<>(initialRanking);
    }

    public boolean isTimeOut() {
        return timeOut;
    }

    public void cleanup() {
        if (!scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(1, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State: chooseCabine not available in Ship Building");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {
        throw new IllegalStateException("Wrong State: chooseDoubleEngine not available in Ship Building");
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State: activate not available in Ship Building");
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State: addAstronaut not available in Ship Building");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State: addCargo not available in Ship Building");
    }

    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State: pass not available in Ship Building");
    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State: removeAstronaut not available in Ship Building");
    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
        throw new IllegalStateException("Wrong State: removeBattery not available in Ship Building");
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State: removeCargo not available in Ship Building");
    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State: choosePlanet not available in Ship Building");
    }

    @Override
    public AdventureCard drawCard(Player player) {
        throw new IllegalStateException("Wrong State: drawCard not available in Ship Building");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {
        throw new IllegalStateException("Wrong State: declareDoubleCannon not available in Ship Building");
    }

    @Override
    public void throwDices(Player player) {
        throw new IllegalStateException("Wrong State: throwDices not available in Ship Building");
    }

    /**
     * Ottiene l'indice del giocatore nella lista dei giocatori connessi
     */
    private int getPlayerIndex(Player player) {
        List<Player> connectedPlayers = game.getConnectedPlayersList();
        for (int i = 0; i < connectedPlayers.size(); i++) {
            if (connectedPlayers.get(i).getNickname().equals(player.getNickname())) {
                return i;
            }
        }
        throw new IllegalArgumentException("Player not found: " + player.getNickname());
    }

    /**
     * Controlla se il giocatore specifico è in modalità rimozione componenti
     */
    private boolean isPlayerInRemoveMoment(Player player) {
        int playerIndex = getPlayerIndex(player);
        return removeMoment.get(playerIndex);
    }

    /**
     * Imposta la modalità rimozione componenti per un giocatore specifico
     */
    private void setPlayerRemoveMoment(Player player, boolean value) {
        int playerIndex = getPlayerIndex(player);
        removeMoment.set(playerIndex, value);
    }

    /**
     * Ottiene la mappa dei giocatori che devono scegliere una parte della nave
     */
    public Map<String, Boolean> getPlayerChooseShipPart() {
        return new HashMap<>(playerChooseShipPart);
    }

    /**
     * Converte un Player in PlayerShipData includendo tutti i dati necessari per la TUI
     */
    @Override
    protected PlayerShipData convertPlayerToShipData(Player player) {
        PlayerShipData shipData = new PlayerShipData();

        try {
            shipData.setPlayerNickname(player.getNickname());
            shipData.setPlayerColor(getColorString(player.getColor()));
            shipData.setCredit(player.getCredit());

            if (player.getShip() != null) {
                shipData.setNumAstronaut(player.getShip().getNumAstronaut());
                shipData.setExposedConnectors(player.getShip().getExposedConnectors());

                try {
                    List<String> cargoStrings = new ArrayList<>();
                    List<Color> cargoColors = new ArrayList<>();
                    for (Color color : player.getShip().getCargo()) {
                        cargoStrings.add(getColorString(color));
                        cargoColors.add(color);
                    }
                    shipData.setCargoList(cargoStrings);
                    shipData.setCargo(cargoColors);
                } catch (Exception e) {
                    System.err.println("Error converting cargo: " + e.getMessage());
                }

                try {
                    ComponentData[][] grid = convertShipGrid(player.getShip().getShipMatrix());
                    shipData.setShipGrid(grid);
                } catch (Exception e) {
                    System.err.println("Error converting ship grid: " + e.getMessage());
                }

                try {
                    List<ComponentData> lostComponents = new ArrayList<>();
                    for (Component comp : player.getShip().getLostComponents()) {
                        ComponentData convertedComp = ComponentDataFactory.createComponentData(comp);
                        if (convertedComp != null) {
                            lostComponents.add(convertedComp);
                        }
                    }
                    shipData.setLostComponents(lostComponents);
                } catch (Exception e) {
                    System.err.println("Error converting lost components: " + e.getMessage());
                }

                try {
                    Component tookComponent = player.getShip().getTookComponent();
                    if (tookComponent != null) {
                        ComponentData tookComponentData = ComponentDataFactory.createComponentData(tookComponent);
                        shipData.setTookComponent(tookComponentData);
                    } else {
                        shipData.setTookComponent(null);
                    }
                } catch (Exception e) {
                    System.err.println("Error setting took component: " + e.getMessage());
                }

                try {
                    List<Component> bookedComponents = player.getShip().getBookedComponents();
                    List<ComponentData> bookedComponentsData = new ArrayList<>();

                    if (bookedComponents != null) {
                        for (Component component : bookedComponents) {
                            if (component != null) {
                                ComponentData componentData = ComponentDataFactory.createComponentData(component);
                                if (componentData != null) {
                                    bookedComponentsData.add(componentData);
                                }
                            }
                        }
                    }

                    shipData.setBookedComponents(bookedComponentsData);
                    shipData.setBookableComponentsLeft(player.getShip().getBookableComponent());
                } catch (Exception e) {
                    System.err.println("Error setting booked components: " + e.getMessage());
                }

                try {
                    List<Point> incorrectPositions = new ArrayList<>();
                    for (Component comp : player.getShip().getLostComponents()) {
                        Point pos = player.getShip().getComponentPosition(comp);
                        if (pos != null) {
                            incorrectPositions.add(pos);
                        }
                    }
                    shipData.setIncorrectComponentPositions(incorrectPositions);
                } catch (Exception e) {
                    System.err.println("Error setting incorrect component positions: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            System.err.println("Error converting player to ship data: " + e.getMessage());
        }

        return shipData;
    }

    /**
     * Converte la griglia della nave in ComponentData
     */
    private ComponentData[][] convertShipGrid(Component[][] shipMatrix) {
        if (shipMatrix == null) return new ComponentData[12][12];

        ComponentData[][] grid = new ComponentData[12][12];

        int maxRows = Math.min(12, shipMatrix.length);

        for (int i = 0; i < maxRows; i++) {
            if (shipMatrix[i] != null) {
                int maxCols = Math.min(12, shipMatrix[i].length);
                for (int j = 0; j < maxCols; j++) {
                    try {
                        if (shipMatrix[i][j] != null) {
                            ComponentData convertedComponent = ComponentDataFactory.createComponentData(shipMatrix[i][j]);
                            if (convertedComponent != null) {
                                if (convertedComponent instanceof CabineData cabineData) {
                                    cabineData.setX(i);
                                    cabineData.setY(j);
                                }
                                grid[i][j] = convertedComponent;
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Error converting component at [" + i + "," + j + "]: " + e.getMessage());
                    }
                }
            }
        }

        return grid;
    }
}
