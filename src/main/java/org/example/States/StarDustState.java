package org.example.States;

import java.awt.Color;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.StarDust;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

/**
 * Represents the state where players encounter a StarDust event and must
 * confirm they are ready to continue their journey. This state occurs when
 * a StarDust adventure card is drawn, providing players with an opportunity
 * to assess their situation before proceeding.
 * 
 * <p>In this state, players can:</p>
 * <ul>
 *   <li>Confirm they are ready to continue the journey</li>
 *   <li>Assess their current ship status and resources</li>
 * </ul>
 * 
 * <p>The state manages:</p>
 * <ul>
 *   <li>Tracking which players have confirmed they are ready</li>
 *   <li>Preventing duplicate ready confirmations</li>
 *   <li>Property change notifications for UI updates</li>
 *   <li>Transitioning to the next state when all players are ready</li>
 *   <li>Ranking updates and notifications</li>
 * </ul>
 * 
 * <p>This state provides a brief pause in the adventure where players can
 * prepare for the next phase of their journey through space.</p>
 */
public class StarDustState extends GameState {
    
    /** List of players who have confirmed they are ready to continue */
    List<Player> readyPlayers;
    
    /** The StarDust card that triggered this state */
    private final StarDust card;
    
    /** Property change support for UI notifications and updates */
    protected PropertyChangeSupport support = new PropertyChangeSupport(this);

    /**
     * Constructs a new StarDustState for the specified game and StarDust card.
     * Initializes the ready players list and triggers property change notifications
     * for UI updates. Forces snapshot updates for all players to ensure proper
     * ranking synchronization.
     * 
     * @param game the game instance this state belongs to
     * @param card the StarDust card that triggered this state
     */
    public StarDustState(Game game, StarDust card) {
        super(game);
        this.card = card;
        readyPlayers = new ArrayList<>();

        support.firePropertyChange("gameState", null, this);

        for (Player player : game.getPlayers()) {
            game.forceSnapshotUpdate(player.getNickname(), "rankingUpdated");
        }
    }

    /**
     * Gets the property change support for UI notifications.
     * 
     * @return the PropertyChangeSupport instance
     */
    public PropertyChangeSupport getSupport() {
        return support;
    }

    /**
     * Returns a string representation of this game state.
     * 
     * @return "StarDust" representing the current state
     */
    @Override
    public String stateToString() {
        return "StarDust";
    }

    /**
     * Allows a player to confirm they are ready to continue the journey.
     * Players can only ready once, and the state transitions to the next phase
     * when all players in the ranking have confirmed they are ready.
     * 
     * <p>The method:</p>
     * <ul>
     *   <li>Validates the player hasn't already confirmed ready</li>
     *   <li>Adds the player to the ready list</li>
     *   <li>Notifies all players of the action</li>
     *   <li>Transitions to the next state when all players are ready</li>
     *   <li>Triggers property change notifications for UI updates</li>
     * </ul>
     * 
     * @param player the player confirming they are ready to continue
     * @throws IllegalStateException if the player has already confirmed ready
     */
    @Override
    public void ready(Player player) {
        if (readyPlayers.contains(player)) {
            throw new IllegalStateException("You're already ready!");
        }

        System.out.println("DEBUG: StarDustState.ready() called by " + player.getNickname());
        support.firePropertyChange("gameState", null, this);


        game.processPlayerAction(player.getNickname(), "ready", () -> {
            readyPlayers.add(player);

            game.fireTuiMessage(player.getNickname() + " is ready to continue the journey!");
            game.notifyAllViews("playerAction", player.getNickname(), "ready",
                    player.getNickname() + " is ready");

            if (readyPlayers.size() == game.getRanking().size()) {
                game.fireTuiMessage("All players are ready! Continuing journey...");
                card.nextState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "ready");
    }

    /**
     * Populates the game state snapshot with current StarDust state information.
     * Includes the StarDust card data, ready players list, ranking, and all
     * players' ship data for network synchronization and UI updates.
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

            if (card != null) {
                snapshot.setStarDustCard(AdventureCardDataFactory.createAdventureCardData(card));
            }

            List<String> readyPlayerNames = new ArrayList<>();
            for (Player player : readyPlayers) {
                readyPlayerNames.add(player.getNickname());
            }
            snapshot.setReadyPlayers(readyPlayerNames);
            snapshot.setRanking(game.getRanking());


            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: StarDustState snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare StarDustState snapshot: " + e.getMessage());
        }
    }

    // ========== DISALLOWED ACTIONS ==========
    // All other actions are not allowed in StarDustState

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to activate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param cabin the cabin to add astronaut to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param color the cargo color
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param doubleEngine the double engine to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param indexOfPlanet the planet index to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param choice the ship part choice
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param cannon the double cannon to declare
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param position the position to finish ship at
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param deckIndex the deck index to pick
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to remove astronaut from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param battery the battery component to remove
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param color the cargo color
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param index the index of the booked component
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeBookedComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param index the index of the uncovered component
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public String takeUncoveredComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @param playerName the target player name
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void viewShip(Player player, String playerName) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in StarDustState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void hideEnemyShip(Player player) {throw new IllegalStateException("Wrong State");}
}
