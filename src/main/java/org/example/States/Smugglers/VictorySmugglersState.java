package org.example.States.Smugglers;

import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Smugglers;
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
 * State representing the victory spoils phase after defeating Smugglers.
 * 
 * <p>In this state, players who successfully defeated smugglers can collect
 * victory spoils in the form of cargo from the smugglers' ship. The victory spoils phase involves:
 * <ul>
 *   <li>Strategic cargo selection from available smuggler loot</li>
 *   <li>Cargo placement in ship cargo holds with capacity constraints</li>
 *   <li>Optional cargo removal if players change their selection</li>
 *   <li>Time penalty application for victory</li>
 *   <li>Confirmation of final spoils collection</li>
 * </ul>
 * 
 * <p>The victory spoils mechanism works as follows:
 * <ol>
 *   <li>Players can add cargo from the smugglers' loot to their cargo holds</li>
 *   <li>Cargo holds have capacity limits and special requirements (e.g., red cargo)</li>
 *   <li>Players can remove cargo back to the loot if they change their mind</li>
 *   <li>Time penalties are applied when completing the victory</li>
 *   <li>Unclaimed cargo is forfeited when the encounter ends</li>
 * </ol>
 * 
 * <p>This state represents the reward phase where players must strategically
 * manage their cargo space to maximize the benefits of their victory while
 * considering the time cost of collecting spoils.
 * 
 * 
 */
public class VictorySmugglersState extends SmugglersState {
    /** Property change support for notifying listeners of state changes */
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    /** Reference to the Smugglers card that created this state */
    private final Smugglers card;
    /** List of cargo colors available from smugglers' loot */
    private final List<Color> cargoToAdd;
    /** Index of the current player collecting spoils */
    private final int currentPlayer;
    /** Number of days lost due to victory time penalty */
    private final int lostDays;

    /**
     * Constructs a new VictorySmugglersState for the given game and parameters.
     * Initializes the state with victory rewards and time penalties.
     * 
     * @param game the game instance this state belongs to
     * @param card the Smugglers card that created this state
     * @param currentPlayer the index of the current player collecting spoils
     * @param cargoToAdd the list of cargo colors available as spoils
     * @param lostDays the number of days lost due to victory time penalty
     * @throws IllegalArgumentException if any parameter is null or invalid
     */
    public VictorySmugglersState(Game game, Smugglers card, int currentPlayer, List<Color> cargoToAdd, int lostDays) {
        super(game);
        this.card = card;
        this.cargoToAdd = cargoToAdd;
        this.currentPlayer = currentPlayer;
        this.lostDays = lostDays;
    }

    /**
     * Adds a property change listener to this state.
     * 
     * @param listener the PropertyChangeListener to add
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
        System.out.println("[SERVER] VictorySmugglersState: Listener aggiunto: " + listener);
    }

    /**
     * Allows the current player to add cargo from smugglers' loot to a cargo hold.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>The cargo color is available in the smugglers' loot</li>
     *   <li>The cargo hold has available space</li>
     *   <li>Special cargo requirements are met (e.g., red cargo needs special hold)</li>
     * </ul>
     * 
     * <p>Cargo addition works as follows:
     * <ul>
     *   <li>One cargo item is added to the specified cargo hold</li>
     *   <li>The cargo is removed from the available loot list</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * @param player the player adding the cargo
     * @param color the color of cargo to add
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if cargo is not available, cargo hold is full, or special requirements not met
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        System.out.println("[SERVER] VictorySmugglersState.addCargo called for " + player.getNickname());
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (color.equals(Color.RED) && !cargoHold.getSpecial()) {
            throw new IllegalArgumentException(player.getNickname() + ", red cargo can only be placed in special cargo holds");
        }
        if (cargoHold.getCargo().size() == cargoHold.getSize()) {
            throw new IllegalArgumentException(player.getNickname() + ", cargo hold is full");
        }
        if (!cargoToAdd.contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you don't have that cargo to add");
        }

        game.processPlayerAction(player.getNickname(), "addCargo", () -> {
            cargoHold.addCargo(color);
            cargoToAdd.remove(color);

            System.out.println("[SERVER] VictorySmugglersState: Cargo aggiunto: " + color + ", cargoToAdd rimasti: " + cargoToAdd.size());
            game.fireTuiMessage(player.getNickname() + " added " + getColorName(color) + " cargo from smugglers");
            game.notifyAllViews("playerAction", player.getNickname(), "addCargo", "Smugglers' cargo " + getColorName(color) + " added to hold");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addCargo");
        System.out.println("[SERVER] VictorySmugglersState: firePropertyChange: cargoAdded");
        support.firePropertyChange("cargoAdded", null, color);
    }

    /**
     * Allows the current player to remove cargo from a cargo hold back to smugglers' loot.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>The cargo hold contains the specified cargo</li>
     * </ul>
     * 
     * <p>Cargo removal works as follows:
     * <ul>
     *   <li>One cargo item is removed from the specified cargo hold</li>
     *   <li>The cargo is added back to the available loot list</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * @param player the player removing the cargo
     * @param color the color of cargo to remove
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if the cargo hold doesn't contain the specified cargo
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        System.out.println("[SERVER] VictorySmugglersState.removeCargo called for " + player.getNickname());
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (cargoHold.getNumOfCargoByColor(color) == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", the cargo hold doesn't contain that cargo");
        }

        game.processPlayerAction(player.getNickname(), "removeCargo", () -> {
            cargoHold.removeCargo(color);
            cargoToAdd.add(color);
            System.out.println("[SERVER] VictorySmugglersState: Cargo rimosso: " + color + ", cargoToAdd ora: " + cargoToAdd.size());
            game.fireTuiMessage(player.getNickname() + " removed " + getColorName(color) + " cargo back to smugglers' loot");
            game.notifyAllViews("playerAction", player.getNickname(), "removeCargo", "Cargo " + getColorName(color) + " returned to smugglers' loot");
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeCargo");
        System.out.println("[SERVER] VictorySmugglersState: firePropertyChange: cargoRemoved");
        support.firePropertyChange("cargoRemoved", null, color);
    }

    /**
     * Confirms the current player's victory spoils and completes the encounter.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     * </ul>
     * 
     * <p>Victory completion works as follows:
     * <ul>
     *   <li>Time penalties are applied to the player</li>
     *   <li>Unclaimed cargo is forfeited and reported</li>
     *   <li>The encounter is marked as completed</li>
     *   <li>The card is ended twice to ensure proper cleanup</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * @param player the player completing their victory
     * @throws IllegalStateException if it's not the player's turn
     */
    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] VictorySmugglersState.ready called for " + player.getNickname());
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        try {
            game.processPlayerAction(player.getNickname(), "finishVictory", () -> {
                game.stepBack(player, lostDays);
                if (!cargoToAdd.isEmpty()) {
                    String remainingCargo = cargoToAdd.stream().map(this::getColorName).reduce((a, b) -> a + ", " + b).orElse("");
                    System.out.println("[SERVER] VictorySmugglersState: Cargo NON aggiunti: " + remainingCargo);
                    game.fireTuiMessage(player.getNickname() + " forfeited remaining cargo: " + remainingCargo);
                }

                game.fireTuiMessage(player.getNickname() + " completed victory against smugglers! Days lost: " + lostDays);
                game.notifyAllViews("playerAction", player.getNickname(), "finishVictory", player.getNickname() + " completed smugglers victory");
                System.out.println("[SERVER] Calling card.endCard() in VictorySmugglersState (fasi completate)");
                card.endCard();
                System.out.println("[SERVER] card.endCard() called, new state: " + game.getCurrState().stateToString());
                System.out.println("[SERVER] Calling card.nextState() in VictorySmugglersState");
                System.out.println("[SERVER] card.nextState() called, new state: " + game.getCurrState().stateToString());
            });

            game.forceSnapshotUpdate(player.getNickname(), "finishVictory");
            System.out.println("[SERVER] VictorySmugglersState: firePropertyChange: victoryCompleted");
            support.firePropertyChange("victoryCompleted", null, player);
        } catch (Exception e) {
            System.out.println("[SERVER] Exception in ready: " + e.getMessage());
            System.out.println("Error populating VictorySmugglersState" + e.getMessage());
        }
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Victory Smugglers";
    }

    /**
     * Populates the game state snapshot with current state information.
     * 
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Smugglers card information</li>
     *   <li>Current player collecting spoils</li>
     *   <li>Available cargo from smugglers' loot</li>
     *   <li>Time penalty information</li>
     * </ul>
     * 
     * @param snapshot the GameStateSnapshot to populate
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        snapshot.setStateName(stateToString());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);
            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setSmugglersCard(cardData);
            }
            snapshot.setLostDays(getLostDays());
            System.out.println("SERVER: VictorySmugglersState snapshot populated");
            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            snapshot.setCurrentPlayerIndex(currentPlayer);
            snapshot.setLostDays(lostDays);
            snapshot.setCargoToAdd(cargoToAdd);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating VictorySmugglersState snapshot: " + e.getMessage());
        }
    }

    /**
     * Converts a Color object to its string representation.
     * 
     * @param color the color to convert
     * @return the string name of the color
     */
    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.YELLOW)) return "Yellow";
        return "Unknown";
    }

    /**
     * Gets the number of days lost due to victory time penalty.
     * 
     * @return the number of lost days
     */
    public int getLostDays() {
        return lostDays;
    }

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }
}
