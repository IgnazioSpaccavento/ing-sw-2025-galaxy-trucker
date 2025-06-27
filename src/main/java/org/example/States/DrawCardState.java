package org.example.States;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

/**
 * Represents the state where players draw adventure cards from the deck.
 * This is the main gameplay state where players encounter various space events,
 * challenges, and opportunities. Only the player at the top of the ranking
 * can draw cards, and the game progresses through different adventure card encounters.
 * 
 * <p>In this state, players can:</p>
 * <ul>
 *   <li>Draw adventure cards (only the ranking leader)</li>
 *   <li>Pass their turn (removes them from the game)</li>
 * </ul>
 * 
 * <p>The state handles special cases such as:</p>
 * <ul>
 *   <li>Preventing CombatZone cards when only one player remains</li>
 *   <li>Managing player elimination when they pass</li>
 *   <li>Transitioning to EndGameState when no players remain</li>
 * </ul>
 */
public class DrawCardState extends GameState {
    
    /**
     * Constructs a new DrawCardState for the specified game.
     * 
     * @param game the game instance this state belongs to
     */
    public DrawCardState(Game game) {
        super(game);
    }

    /**
     * Allows the ranking leader to draw an adventure card from the deck.
     * Only the player at the top of the ranking can draw cards. The drawn card
     * is immediately played, triggering its specific game mechanics and state transitions.
     * 
     * <p>Special handling includes:</p>
     * <ul>
     *   <li>Validation that only the ranking leader can draw</li>
     *   <li>Automatic replay of CombatZone cards when only one player remains</li>
     *   <li>Immediate card execution via playCard() method</li>
     * </ul>
     * 
     * @param player the player attempting to draw a card
     * @return the drawn AdventureCard, or null if the deck is empty
     * @throws IllegalStateException if the player is not the ranking leader
     */
    @Override
    public AdventureCard drawCard(Player player) {
        if(!allowedToChoose(player, 0)) {
            throw new IllegalStateException("Only " + game.getRanking().getFirst().getKey().getNickname() + " can draw the card!");
        }
        game.checkPlayers();
        if(!game.getDeck().isEmpty()){
            AdventureCard card = game.getDeck().pop();
            if (game.getRanking().size() == 1 && card.getClass().equals(CombatZone.class)) {
                return drawCard(player);
            }
            card.playCard(game);
            return card;
        }
        return null;
    }

    /**
     * Allows a player to pass their turn, effectively removing them from the game.
     * The player is marked as lost and removed from the ranking. If no players remain,
     * the game transitions to the EndGameState.
     * 
     * @param player the player choosing to pass
     */
    @Override
    public void pass(Player player) {
        game.lostPlayer(player);
        List<MutablePair<Player, Integer>> newRanking = game.getRanking();
        newRanking.remove(game.getPlayerIndex(player));
        game.setRanking(newRanking);
        if (game.getRanking().isEmpty()) {
            game.setNewGameState(new EndGameState(game));
        }
    }

    /**
     * Returns a string representation of this game state.
     * 
     * @return "Draw Card" representing the current state
     */
    @Override
    public String stateToString() {
        return "Draw Card";
    }

    /**
     * Populates the game state snapshot with current state information.
     * Includes ranking data, state name, timestamp, and all players' ship data
     * for network synchronization and UI updates.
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

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating DrawCardState snapshot: " + e.getMessage());
        }
    }

    // ========== DISALLOWED ACTIONS ==========
    // All other actions are not allowed in DrawCardState

    /**
     * Disallowed action in DrawCardState.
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
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param battery the battery component to activate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param cabin the cabin to add astronaut to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param color the cargo color
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param position the position to finish ship at
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void ready(Player player){throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to remove astronaut from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param battery the battery component to remove
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param index the index of the booked component
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeBookedComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param deckIndex the deck index to pick
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param cannon the double cannon to declare
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param engineComponent the double engine to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param color the cargo color
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param indexOfPlanet the planet index to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet){throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param choice the ship part choice
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in DrawCardState.
     * 
     * @param player the player attempting the action
     * @param index the index of the uncovered component
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public String takeUncoveredComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}
}
