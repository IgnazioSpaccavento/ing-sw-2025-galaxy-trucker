package org.example.States.CombatZone;

import java.awt.Color;
import java.util.ArrayList;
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
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

/**
 * Represents the state where the player with the minimum number of astronauts is selected for penalties.
 * This state handles the astronaut count evaluation phase where all players must confirm the selection
 * of the player with the fewest astronauts. The selected player will face penalties in the specified zone.
 * 
 * <p>In this state, the following actions are allowed:
 * <ul>
 *   <li>Ready to confirm the minimum astronaut selection (all players)</li>
 * </ul>
 * 
 * <p>All other actions are disallowed and will throw IllegalStateException.
 * 
 * <p>This state can be used for any zone (1, 2, or 3) depending on the zone type parameter.
 * The selected player is automatically determined based on astronaut count and assigned to the appropriate zone.
 */
public class MinAstronautState extends CombatZoneState {
    /** List of players who have confirmed the minimum astronaut selection */
    private final List<Player> readyPlayers;
    /** The player with the minimum number of astronauts who will face penalties */
    private final Player selectedPlayer;
    /** The type of zone (Zona Uno, Zona Due, or Zona Tre) for this selection */
    private final String zoneType;

    /**
     * Constructs a new MinAstronautState for the given game, combat zone card, and zone type.
     * Initializes the state with the player who has the minimum number of astronauts.
     * 
     * @param game the game instance this state belongs to
     * @param card the combat zone card that triggered this state
     * @param zoneType the type of zone (Zona Uno, Zona Due, or Zona Tre) for this selection
     * @throws IllegalArgumentException if the game, card, or zone type is null
     */
    public MinAstronautState(Game game, CombatZone card, String zoneType) {
        super(game, card);
        this.readyPlayers = new ArrayList<>();
        this.zoneType = zoneType;
        this.selectedPlayer = game.getMinAstronautPlayer();
        card.setPlayerOne(selectedPlayer);
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString() {
        return "Min Astronaut Selection";
    }

    /**
     * Populates the game state snapshot with current state information.
     * This includes player data, minimum astronaut player information, and ready status.
     * 
     * @param snapshot the GameStateSnapshot to populate with current state data
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        snapshot.setStateName("MinAstronautState");
        snapshot.setCurrentZone(card.getCurrentZone());
        snapshot.setMinAstronautPlayer(selectedPlayer.getNickname());
        snapshot.setZoneType(zoneType);

        if (card != null) {
            AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
            snapshot.setCombatZoneCard(cardData);
        }

        List<String> playerNames = new ArrayList<>();
        for (Player player : game.getPlayers()) {
            playerNames.add(player.getNickname());
        }
        snapshot.setPlayerNames(playerNames);

        List<String> readyPlayerNames = new ArrayList<>();
        for (Player player : readyPlayers) {
            readyPlayerNames.add(player.getNickname());
        }
        snapshot.setReadyPlayers(readyPlayerNames);

        Map<String, PlayerShipData> allPlayersData = new HashMap<>();
        for (Player player : game.getPlayers()) {
            PlayerShipData playerData = convertPlayerToShipData(player);
            allPlayersData.put(player.getNickname(), playerData);
        }
        snapshot.setAllPlayersData(allPlayersData);
    }

    /**
     * Allows a player to confirm the minimum astronaut selection.
     * When all players are ready, the selected player is assigned to the appropriate zone.
     * 
     * @param player the player confirming the selection
     * @throws IllegalStateException if the player is already ready
     */
    @Override
    public void ready(Player player) {
        if (readyPlayers.contains(player)) {
            throw new IllegalStateException(player.getNickname() + ", you are already ready!");
        }

        game.processPlayerAction(player.getNickname(), "readyForMinAstronaut", () -> {
            readyPlayers.add(player);

            game.fireTuiMessage(player.getNickname() + " confirmed the minimum astronaut selection!");
            game.notifyAllViews("playerAction", player.getNickname(), "readyForMinAstronaut",
                    player.getNickname() + " ready for min astronaut phase");

            if (readyPlayers.size() == game.getRanking().size()) {
                game.fireTuiMessage("All players confirmed! " + selectedPlayer.getNickname() + 
                    " has the fewest astronauts and will face the penalty.");

                switch (zoneType) {
                    case "Zona Uno":
                        card.setPlayerOne(selectedPlayer);
                        break;
                    case "Zona Due":
                        card.setPlayerTwo(selectedPlayer);
                        break;
                    case "Zona Tre":
                        card.setPlayerThree(selectedPlayer);
                        break;
                }
                
                card.nextState();
            }
        });
        game.forceSnapshotUpdate(player.getNickname(), "readyForMinAstronaut");
    }

    /**
     * Gets a copy of the list of ready players.
     * 
     * @return a copy of the ready players list
     */
    public List<Player> getReadyPlayers() {
        return new ArrayList<>(readyPlayers);
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to activate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param cabin the cabin to add astronaut to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param color the color of cargo to add
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param doubleEngine the double engine to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param planet the planet to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int planet) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public AdventureCard drawCard(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param level the level to finish ship at
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void finishShip(Player player, int level) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param deckIndex the index of the deck to pick from
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void putComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to remove astronaut from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to remove
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeBattery(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param color the color of cargo to remove
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void shiftClockWise90(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwDices(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param playerName the name of the player to view
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param choice the choice of ship part
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePartShip(Player player, int choice) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveDeck(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param id the ID of the booked component to take
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeBookedComponent(Player player, int id) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param doubleCannon the double cannon to declare
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon doubleCannon) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param id the ID of the uncovered component to take
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public String takeUncoveredComponent(Player player, int id) {
        throw new IllegalStateException("Wrong State");
    }
} 