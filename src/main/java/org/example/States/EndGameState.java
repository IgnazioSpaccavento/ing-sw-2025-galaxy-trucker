package org.example.States;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

/**
 * Represents the final state of the game when all players have either completed
 * their journey or been eliminated. This state calculates final scores, determines
 * winners, and displays the final rankings and beautiful ship awards.
 * 
 * <p>In this state:</p>
 * <ul>
 *   <li>Final game statistics are calculated and displayed</li>
 *   <li>Players are ranked by their final credit scores</li>
 *   <li>Beautiful ship awards are determined and announced</li>
 *   <li>Game completion messages are shown to all players</li>
 * </ul>
 * 
 * <p>The state provides comprehensive end-game information including:</p>
 * <ul>
 *   <li>Final player rankings with scores</li>
 *   <li>Beautiful ship designations</li>
 *   <li>Complete game state snapshot for UI updates</li>
 * </ul>
 */
public class EndGameState extends GameState {
    
    /**
     * Constructs a new EndGameState for the specified game.
     * Immediately triggers the end game sequence, calculating final scores
     * and determining winners.
     * 
     * @param game the game instance this state belongs to
     */
    public EndGameState(Game game) {
        super(game);
        String finalMessage = game.endGame();
    }

    /**
     * Returns a string representation of this game state.
     * 
     * @return "EndGame" representing the final state
     */
    @Override
    public String stateToString() {
        return "EndGame";
    }

    /**
     * Allows players to acknowledge the end game state.
     * This method is intentionally empty as no further actions are required
     * in the end game state - it serves as a placeholder for the ready action.
     * 
     * @param player the player acknowledging the end game
     */
    @Override
    public void ready(Player player) {

    }

    /**
     * Populates the game state snapshot with comprehensive end game information.
     * Includes final rankings, scores, beautiful ship awards, and complete
     * player ship data for final display and network synchronization.
     * 
     * @param snapshot the GameStateSnapshot to populate with end game data
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setStateName(stateToString());
            snapshot.setTimestamp(startTime);
            snapshot.setLevel(game.getLevel());

            List<Player> sortedPlayers = getSortedPlayersByScore();
            List<String> finalRankings = new ArrayList<>();
            List<Integer> finalScores = new ArrayList<>();

            for (Player player : sortedPlayers) {
                finalRankings.add(player.getNickname());
                finalScores.add(player.getCredit());
            }

            snapshot.setFinalRankings(finalRankings);
            snapshot.setFinalScores(finalScores);

            List<Player> beautifulShipPlayers = game.getPlayersBeautifulShip();
            List<String> beautifulShipNames = new ArrayList<>();
            for (Player player : beautifulShipPlayers) {
                beautifulShipNames.add(player.getNickname());
            }
            snapshot.setBeautifulShipPlayers(beautifulShipNames);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);
        } catch (Exception e) {
            System.err.println("Error populating EndGameState snapshot: " + e.getMessage());
        }
    }

    /**
     * Sorts players by their final credit scores in descending order.
     * Used to determine the final rankings for the end game display.
     * 
     * @return a list of players sorted by credit score (highest first)
     */
    private List<Player> getSortedPlayersByScore() {
        List<Player> players = new ArrayList<>(game.getConnectedPlayersList());
        players.sort((p1, p2) -> Integer.compare(p2.getCredit(), p1.getCredit()));
        return players;
    }

    // ========== DISALLOWED ACTIONS ==========
    // All game actions are disabled in EndGameState

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to activate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param cabin the cabin to add astronaut to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param color the cargo color
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param doubleEngine the double engine to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param indexOfPlanet the planet index to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param choice the ship part choice
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param cannon the double cannon to declare
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param position the position to finish ship at
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param deckIndex the deck index to pick
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to remove astronaut from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param battery the battery component to remove
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param color the cargo color
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param index the index of the booked component
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeBookedComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param index the index of the uncovered component
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public String takeUncoveredComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @param playerName the target player name
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void viewShip(Player player, String playerName) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in EndGameState.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void hideEnemyShip(Player player) {throw new IllegalStateException("Wrong State");}
}
