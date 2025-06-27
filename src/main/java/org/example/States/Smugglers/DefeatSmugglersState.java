package org.example.States.Smugglers;

import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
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
 * State representing the defeat consequences phase after losing to Smugglers.
 * 
 * <p>In this state, players who were defeated by smugglers must manage the consequences
 * of their defeat by losing cargo and potentially battery components. The defeat consequences phase involves:
 * <ul>
 *   <li>Mandatory cargo removal from ship cargo holds</li>
 *   <li>Optional battery component removal if cargo is insufficient</li>
 *   <li>Strategic selection of which resources to lose</li>
 *   <li>Optional resource restoration if players change their mind</li>
 *   <li>Confirmation of final losses</li>
 * </ul>
 * 
 * <p>The defeat consequences mechanism works as follows:
 * <ol>
 *   <li>Players must remove a specified number of cargo items</li>
 *   <li>If insufficient cargo, players must also remove battery components</li>
 *   <li>Cargo can be removed from any cargo hold containing the required colors</li>
 *   <li>Batteries can be removed from any battery component with availability</li>
 *   <li>Players can restore resources if they change their selection</li>
 *   <li>Final confirmation locks in the losses</li>
 * </ol>
 * 
 * <p>This state represents the penalty phase where players must strategically
 * choose which resources to lose, balancing the impact on their ship's
 * capabilities against the requirement to complete the penalty.
 * 
 * 
 */
public class DefeatSmugglersState extends SmugglersState {
    /** Property change support for notifying listeners of state changes */
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    /** Reference to the Smugglers card that created this state */
    private final Smugglers card;
    /** Number of battery components currently removed */
    private int removedBatteries;
    /** Number of battery components that must be removed */
    private int batteriesToRemove;
    /** List of cargo colors that have been removed */
    private final List<Color> removedCargos;
    /** List of cargo colors that must still be removed */
    private final List<Color> cargoToRemove;
    /** Index of the current player managing their losses */
    private final int currentPlayer;
    /** Number of days lost due to defeat */
    private int lostDays;
    /** Number of credits lost due to defeat */
    private int credit;

    /**
     * Constructs a new DefeatSmugglersState for the given game and parameters.
     * Initializes the state with defeat consequences and calculates required losses.
     * 
     * @param game the game instance this state belongs to
     * @param card the Smugglers card that created this state
     * @param currentPlayer the index of the current player managing losses
     * @param lostCargo the total number of cargo items that must be lost
     * @throws IllegalArgumentException if any parameter is null or invalid
     */
    public DefeatSmugglersState(Game game, Smugglers card, int currentPlayer, int lostCargo) {
        super(game);
        this.card = card;
        this.currentPlayer = currentPlayer;
        this.removedBatteries = 0;
        this.removedCargos = new ArrayList<>();
        this.cargoToRemove = game.getRanking().get(currentPlayer).getKey().getShip().getCargoToRemove(lostCargo);
        int availableBatteries = game.getRanking().get(currentPlayer).getKey().getShip().getNumBatteries();
        if (lostCargo - cargoToRemove.size() > availableBatteries) {
            this.batteriesToRemove = availableBatteries;
        } else {
            this.batteriesToRemove = lostCargo - cargoToRemove.size();
        }
    }

    /**
     * Adds a property change listener to this state.
     * 
     * @param listener the PropertyChangeListener to add
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * Allows the current player to remove cargo from a cargo hold.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>The cargo color is in the required removal list</li>
     *   <li>The cargo hold contains the specified cargo</li>
     * </ul>
     * 
     * <p>Cargo removal works as follows:
     * <ul>
     *   <li>One cargo item is removed from the specified cargo hold</li>
     *   <li>The cargo is added to the removed cargo list</li>
     *   <li>The cargo is removed from the required removal list</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * @param player the player removing the cargo
     * @param color the color of cargo to remove
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if cargo color is not required or cargo hold doesn't contain it
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (!cargoToRemove.contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargo to remove");
        }
        if(!cargoHold.getCargo().contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargoHold");
        }

        game.processPlayerAction(player.getNickname(), "removeCargo", () -> {
            cargoHold.removeCargo(color);
            removedCargos.add(color);
            cargoToRemove.remove(color);

            game.fireTuiMessage(player.getNickname() + " removed " + getColorName(color) + " cargo as victory spoils");
            game.notifyAllViews("playerAction", player.getNickname(), "removeCargo", "Cargo " + getColorName(color) + " removed from hold");
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeCargo");
        support.firePropertyChange("cargoRemoved", null, color);
    }

    /**
     * Allows the current player to add cargo back to a cargo hold.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>The cargo color has been previously removed</li>
     *   <li>The cargo hold has available space</li>
     * </ul>
     * 
     * <p>Cargo restoration works as follows:
     * <ul>
     *   <li>One cargo item is added back to the specified cargo hold</li>
     *   <li>The cargo is removed from the removed cargo list</li>
     *   <li>The cargo is added back to the required removal list</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * @param player the player adding the cargo
     * @param color the color of cargo to add
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if cargo hasn't been removed or cargo hold is full
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (!removedCargos.contains(color)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargo");
        }
        if(cargoHold.getAvailableSpace() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct cargoHold");
        }

        game.processPlayerAction(player.getNickname(), "addCargo", () -> {
            cargoHold.addCargo(color);
            removedCargos.remove(color);
            cargoToRemove.add(color);

            game.fireTuiMessage(player.getNickname() + " added back " + getColorName(color) + " cargo");
            game.notifyAllViews("playerAction", player.getNickname(), "addCargo", "Cargo " + getColorName(color) + " added back to hold");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addCargo");
        support.firePropertyChange("cargoAdded", null, color);
    }

    /**
     * Allows the current player to remove a battery component.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>Battery removal is still required</li>
     *   <li>The battery has available power</li>
     * </ul>
     * 
     * <p>Battery removal works as follows:
     * <ul>
     *   <li>One battery unit is removed from the specified battery component</li>
     *   <li>The removed battery count is incremented</li>
     *   <li>The required battery count is decremented</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * @param player the player removing the battery
     * @param battery the battery component to remove from
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if no battery removal required or battery has no availability
     */
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (batteriesToRemove == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you don't have to remove a battery");
        }
        if(battery.getAvailability() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }

        game.processPlayerAction(player.getNickname(), "removeBattery", () -> {
            battery.removeBattery();
            removedBatteries++;
            batteriesToRemove--;

            game.fireTuiMessage(player.getNickname() + " removed battery unit as victory spoils");
            game.notifyAllViews("playerAction", player.getNickname(), "removeBattery", "Battery unit removed");
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeBattery");
        support.firePropertyChange("batteryRemoved", null, battery);
    }

    /**
     * Allows the current player to restore a battery component.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>At least one battery has been removed</li>
     *   <li>The battery component has capacity for additional power</li>
     * </ul>
     * 
     * <p>Battery restoration works as follows:
     * <ul>
     *   <li>One battery unit is added back to the specified battery component</li>
     *   <li>The removed battery count is decremented</li>
     *   <li>The required battery count is incremented</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * @param player the player restoring the battery
     * @param battery the battery component to restore to
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if no batteries removed or battery is at full capacity
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent battery) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if(battery.getAvailability() == battery.getCapacity()) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }
        if (removedBatteries == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't retake a battery that isn't been removed");
        }

        game.processPlayerAction(player.getNickname(), "addBattery", () -> {
            battery.setAvailable(battery.getAvailability() + 1);
            removedBatteries--;
            batteriesToRemove++;

            game.fireTuiMessage(player.getNickname() + " restored battery unit");
            game.notifyAllViews("playerAction", player.getNickname(), "addBattery", "Battery unit restored");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addBattery");
        support.firePropertyChange("batteryAdded", null, battery);
    }

    /**
     * Confirms the current player's losses and advances the encounter.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>All required cargo and battery losses have been completed</li>
     * </ul>
     * 
     * <p>Confirmation works as follows:
     * <ul>
     *   <li>Validates that all required losses have been completed</li>
     *   <li>Locks in the losses permanently</li>
     *   <li>Advances the encounter to the next phase</li>
     *   <li>Moves to the next player if applicable</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * @param player the player confirming their losses
     * @throws IllegalStateException if it's not the player's turn or losses are incomplete
     */
    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] DefeatSmugglersState.ready called for " + player.getNickname());
        try {
            if(!allowedToChoose(player, currentPlayer))
                throw new IllegalStateException("Not your turn!");
            if (batteriesToRemove != 0 || !cargoToRemove.isEmpty()) {
                throw new IllegalStateException(player.getNickname() + ", you didn't removed all required cargo and batteries");
            }

            game.processPlayerAction(player.getNickname(), "confirmSpoils", () -> {
                game.fireTuiMessage(player.getNickname() + " confirmed victory spoils distribution");
                System.out.println("[SERVER] Calling card.nextState() in DefeatSmugglersState");
                card.nextPlayer();
                System.out.println("[SERVER] card.nextState() called, new state: " + game.getCurrState().stateToString());
            });

            game.forceSnapshotUpdate(player.getNickname(), "confirmSpoils");
            support.firePropertyChange("spoilsConfirmed", null, player);
        } catch (Exception e) {
            System.out.println("[SERVER] Exception in DefeatSmugglersState.ready: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Defeat Smugglers";
    }

    /**
     * Populates the game state snapshot with current state information.
     * 
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Smugglers card information</li>
     *   <li>Current player managing their losses</li>
     *   <li>Cargo and battery loss tracking</li>
     *   <li>Lost days and credits</li>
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
            snapshot.setCredit(getCredit());

            Player currentPlayerObj = getCurrentPlayerObject();
            if (currentPlayerObj != null) {
                snapshot.setCurrentPlayer(currentPlayerObj);
            }
            snapshot.setCurrentPlayerIndex(currentPlayer);

            snapshot.setCargoToRemove(cargoToRemove);
            snapshot.setRemovedCargos(removedCargos);
            snapshot.setBatteriesToRemove(batteriesToRemove);
            snapshot.setRemovedBatteries(removedBatteries);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating DefeatSmugglersState snapshot: " + e.getMessage());
        }
    }

    /**
     * Gets the Player object for the current player managing their losses.
     * 
     * @return the current player object, or null if index is invalid
     */
    public Player getCurrentPlayerObject() {
        if (currentPlayer >= 0 && currentPlayer < game.getRanking().size()) {
            return game.getRanking().get(currentPlayer).getKey();
        }
        return null;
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
        if (color.equals(Color.WHITE)) return "White";
        if (color.equals(Color.BLACK)) return "Black";
        return "Unknown";
    }

    /**
     * Gets the number of days lost due to defeat.
     * 
     * @return the number of lost days
     */
    public int getLostDays() { return lostDays; }
    
    /**
     * Gets the number of credits lost due to defeat.
     * 
     * @return the number of lost credits
     */
    public int getCredit() { return credit; }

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
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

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
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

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
