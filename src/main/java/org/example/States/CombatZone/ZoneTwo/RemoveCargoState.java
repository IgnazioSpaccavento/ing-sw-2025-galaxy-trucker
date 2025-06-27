package org.example.States.CombatZone.ZoneTwo;

import java.awt.Color;
import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

/**
 * Represents the state where the second weakest player in Combat Zone 2 must remove cargo and batteries as a penalty.
 * This state handles the cargo and battery removal process where players must first remove all specified cargo,
 * then remove batteries to make up the difference. The player must remove exactly the number of items specified
 * by the combat zone card.
 * 
 * <p>In this state, the following actions are allowed:
 * <ul>
 *   <li>Remove cargo from cargo holds (only the second weakest player)</li>
 *   <li>Add cargo back to cargo holds (only the second weakest player)</li>
 *   <li>Remove batteries from battery components (only after all cargo is removed)</li>
 *   <li>Ready to confirm removal (only the second weakest player)</li>
 * </ul>
 * 
 * <p>All other actions are disallowed and will throw IllegalStateException.
 *  
 */
public class RemoveCargoState extends CombatZoneState {
    /** Map of cargo colors to the number that need to be removed */
    private HashMap<Color, Integer> cargoToRemove;
    /** The player with the second weakest ship who must remove cargo and batteries */
    private final Player playerWeak;
    /** Map of cargo colors to the number that have been removed */
    public HashMap<Color, Integer> cargoRemoved;
    /** Map of battery components to the number of batteries removed from each */
    private final HashMap<BatteryComponent, Integer> batteryRemoved;
    /** The number of batteries that need to be removed after cargo removal */
    private int batteryToRemove;
    /** Flag indicating if all cargo has been removed */
    public boolean cargoAllRemoved;

    /**
     * Constructs a new RemoveCargoState for the given game and combat zone card.
     * Initializes the state with the second weakest player and sets up cargo and battery tracking.
     * 
     * @param game the game instance this state belongs to
     * @param card the combat zone card that triggered this state
     * @throws IllegalArgumentException if the game or card is null
     */
    public RemoveCargoState(Game game, CombatZone card) {
        super(game, card);
        setCargoHashMap();
        playerWeak = card.getPlayerTwo();
        cargoAllRemoved = checkIfCargoIsPresent();
        batteryRemoved = new HashMap<>();
        cargoRemoved = new HashMap<>();
        batteryToRemove = card.getNumZoneTwo();
        for(Color c : cargoToRemove.keySet()){
            batteryToRemove -= cargoToRemove.get(c);
        }
    }

    /**
     * Checks if the player has any cargo present in their cargo holds.
     * 
     * @return true if no cargo is present, false if cargo exists
     */
    private boolean checkIfCargoIsPresent() {
        boolean cargoFound = true;
        List<MutablePair<Component, Point>> cargoComponents = playerWeak.getShip().getComponentType(CargoHold.class);
        for(MutablePair<Component, Point> cargoComponent : cargoComponents) {
            CargoHold c = (CargoHold) cargoComponent.getKey();
            if(!c.getCargo().isEmpty()){
                cargoFound = false;
            }
        }
        return cargoFound;
    }

    /**
     * Initializes the cargo removal map based on the combat zone card requirements.
     */
    private void setCargoHashMap() {
        cargoToRemove = new HashMap<>();
        List<Color> cargo = card.getCargoToRemove();
        for (Color c : cargo) {
            cargoToRemove.put(c, cargoToRemove.getOrDefault(c, 0) + 1);
        }
    }

    /**
     * Allows the second weakest player to add cargo back to a cargo hold.
     * This can only be done if the cargo was previously removed.
     * 
     * @param player the player adding cargo back
     * @param color the color of cargo to add back
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalArgumentException if the player is not the second weakest player or the cargo color is invalid
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + " aren't able to add cargo");
        }
        if(!cargoRemoved.containsKey(color)){
            throw new IllegalArgumentException(color + " aren't able to remove this color of cargo");
        }

        game.processPlayerAction(player.getNickname(), "addCargoBack", () -> {
            cargoRemoved.put(color, cargoRemoved.get(color) - 1);
            cargoHold.addCargo(color);
            cargoAllRemoved = false;
            for(BatteryComponent b : batteryRemoved.keySet()){
                b.addBattery(batteryRemoved.get(b));
            }
            batteryRemoved.clear();

            String colorName = getColorName(color);
            game.fireTuiMessage(player.getNickname() + " added " + colorName + " cargo back to cargo hold!");
            game.notifyAllViews("playerAction", player.getNickname(), "addCargoBack",
                    player.getNickname() + " added " + colorName + " cargo back");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addCargoBack");
    }

    /**
     * Allows the second weakest player to remove cargo from a cargo hold.
     * This can only be done before all cargo is removed.
     * 
     * @param player the player removing cargo
     * @param color the color of cargo to remove
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalArgumentException if the player is not the second weakest player, all cargo is removed,
     *         or the cargo color is not available in the specified cargo hold
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + " aren't able to remove cargo");
        }
        if(cargoAllRemoved) {
            throw new IllegalArgumentException(player.getNickname() + ", you have to remove batteries");
        }
        if(!cargoHold.getCargo().contains(color)) {
            throw new IllegalArgumentException(color + " aren't able to remove this color of cargo from this Cargo Hold");
        }

        game.processPlayerAction(player.getNickname(), "removeCargo", () -> {
            cargoRemoved.put(color, cargoRemoved.getOrDefault(color, 0) + 1);
            cargoHold.removeCargo(color);
            cargoAllRemoved = checkIfCargoIsPresent();

            String colorName = getColorName(color);
            game.fireTuiMessage(player.getNickname() + " removed " + colorName + " cargo as penalty!");
            game.notifyAllViews("playerAction", player.getNickname(), "removeCargo",
                    player.getNickname() + " removed " + colorName + " cargo");

            if (cargoAllRemoved) {
                game.fireTuiMessage(player.getNickname() + " has removed all cargo! Now must remove batteries.");
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeCargo");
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
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Allows the second weakest player to remove batteries from battery components.
     * This can only be done after all cargo has been removed.
     * 
     * @param player the player removing batteries
     * @param battery the battery component to remove batteries from
     * @throws IllegalArgumentException if the player is not the second weakest player, cargo hasn't been fully removed,
     *         or the battery component is not valid
     */
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + " aren't able to remove battery");
        }

        if(!cargoAllRemoved) {
            throw new IllegalArgumentException(player.getNickname() + ", you have to remove all cargo before");
        }

        boolean flag = false;

        List<MutablePair<Component, Point>> playerBattery = player.getShip().getComponentType(BatteryComponent.class);
        for(MutablePair<Component, Point> p : playerBattery){
            BatteryComponent b = (BatteryComponent) p.getKey();
            if(b.equals(battery)){
                flag = true;
            }
        }
        if(!flag){
            throw new IllegalArgumentException(player.getNickname() + ", you can't remove this battery");
        }

        game.processPlayerAction(player.getNickname(), "removeBattery", () -> {
            boolean found = false;

            for(BatteryComponent b: batteryRemoved.keySet()){
                if(b.equals(battery)){
                    if(batteryRemoved.get(b) == b.getAvailability()){
                        batteryRemoved.put(b, 0);
                        game.fireTuiMessage(player.getNickname() + " reset battery removal for " + battery.getClass().getSimpleName());
                    }else{
                        batteryRemoved.put(b, batteryRemoved.get(b) + 1);
                        game.fireTuiMessage(player.getNickname() + " selected another battery from " + battery.getClass().getSimpleName() + " for removal");
                    }
                    found = true;
                    break;
                }
            }
            if(!found){
                batteryRemoved.put(battery, 1);
                game.fireTuiMessage(player.getNickname() + " selected " + battery.getClass().getSimpleName() + " for battery removal");
            }

            game.notifyAllViews("playerAction", player.getNickname(), "removeBattery",
                    player.getNickname() + " selected battery for removal");
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeBattery");
    }

    /**
     * Allows the second weakest player to confirm their cargo and battery removal.
     * The player must have removed exactly the required number of cargo and batteries.
     * 
     * @param player the player confirming removal
     * @throws IllegalArgumentException if the player is not the second weakest player or hasn't removed the correct amounts
     */
    @Override
    public void ready(Player player) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't click ready now.");
        }
        for(Color c : cargoToRemove.keySet()) {
            if(!cargoRemoved.get(c).equals(cargoToRemove.get(c))) {
                throw new IllegalArgumentException(player.getNickname() + ", you haven't selected the exact number of " + c + " cargo.");
            }
        }
        int lessBattery = 0;
        for(BatteryComponent b : batteryRemoved.keySet()){
            lessBattery += batteryRemoved.get(b);
        }
        if(lessBattery != batteryToRemove) {
            throw new IllegalArgumentException(player.getNickname() + ", you haven't selected the exact number of batteries to remove.");
        }

        game.processPlayerAction(player.getNickname(), "finishCargoRemoval", () -> {
            for(BatteryComponent b : batteryRemoved.keySet()){
                b.setAvailable(b.getAvailability() - batteryRemoved.get(b));
            }

            game.fireTuiMessage(player.getNickname() + " finished cargo and battery removal as zone 2 penalty!");
            game.notifyAllViews("playerAction", player.getNickname(), "finishCargoRemoval",
                    player.getNickname() + " completed zone 2 penalty");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "finishCargoRemoval");
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Remove Cargo";
    }

    /**
     * Populates the game state snapshot with current state information.
     * This includes player data, cargo removal information, and battery removal status.
     * 
     * @param snapshot the GameStateSnapshot to populate with current state data
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setStateName(stateToString());
        try {
            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setCombatZoneCard(cardData);
            }

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            if (playerWeak != null) {
                snapshot.setWeakPlayer(playerWeak.getNickname());
            }
            snapshot.setBatteriesToRemove(batteryToRemove);
        } catch (Exception e) {
            System.err.println("Error populating RemoveCargoState snapshot: " + e.getMessage());
        }
    }

    /**
     * Gets the combat zone card associated with this state.
     * 
     * @return the combat zone card
     */
    public CombatZone getCard(){
        return card;
    }

    /**
     * Gets the second weakest player who must remove cargo and batteries.
     * 
     * @return the player who must remove cargo and batteries
     */
    public Player getPlayerWeak() {
        return playerWeak;
    }

    /**
     * Checks if it is the specified player's turn to act.
     * 
     * @param player the player to check
     * @return true if it is the player's turn, false otherwise
     */
    public boolean isPlayerTurn(Player player) {
        return player.equals(playerWeak);
    }

    /**
     * Gets a copy of the cargo removal requirements map.
     * 
     * @return a copy of the cargo removal requirements
     */
    public HashMap<Color, Integer> getCargoToRemove() {
        return new HashMap<>(cargoToRemove);
    }

    /**
     * Gets a copy of the cargo removal progress map.
     * 
     * @return a copy of the cargo removal progress
     */
    public HashMap<Color, Integer> getCargoRemoved() {
        return new HashMap<>(cargoRemoved);
    }

    /**
     * Gets a copy of the battery removal progress map.
     * 
     * @return a copy of the battery removal progress
     */
    public HashMap<BatteryComponent, Integer> getBatteryRemoved() {
        return new HashMap<>(batteryRemoved);
    }

    /**
     * Gets the number of batteries that need to be removed.
     * 
     * @return the number of batteries to remove
     */
    public int getBatteryToRemove() {
        return batteryToRemove;
    }

    /**
     * Checks if all cargo has been removed.
     * 
     * @return true if all cargo is removed, false otherwise
     */
    public boolean isCargoAllRemoved() {
        return cargoAllRemoved;
    }

    /**
     * Gets the total number of cargo items that need to be removed.
     * 
     * @return the total number of cargo items to remove
     */
    public int getTotalCargoToRemove() {
        return cargoToRemove.values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Gets the total number of cargo items that have been removed.
     * 
     * @return the total number of cargo items removed
     */
    public int getTotalCargoRemoved() {
        return cargoRemoved.values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Gets the total number of batteries that need to be removed.
     * 
     * @return the total number of batteries to remove
     */
    public int getTotalBatteryToRemove() {
        return batteryToRemove;
    }

    /**
     * Gets the total number of batteries that have been removed.
     * 
     * @return the total number of batteries removed
     */
    public int getTotalBatteryRemoved() {
        return batteryRemoved.values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Checks if the player can still remove cargo.
     * 
     * @return true if cargo can still be removed, false if all cargo is removed
     */
    public boolean canRemoveCargo() {
        return !cargoAllRemoved;
    }

    /**
     * Checks if the player can remove batteries.
     * 
     * @return true if batteries can be removed (all cargo removed), false otherwise
     */
    public boolean canRemoveBattery() {
        return cargoAllRemoved;
    }

    /**
     * Converts a Color object to a human-readable string name.
     * 
     * @param color the color to convert
     * @return the string representation of the color
     */
    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.YELLOW)) return "Yellow";
        if (color.equals(Color.MAGENTA)) return "Purple";
        if (color.equals(Color.CYAN)) return "Cyan";
        if (color.equals(Color.ORANGE)) return "Orange";
        if (color.equals(Color.PINK)) return "Pink";
        return "Unknown";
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
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param choice the choice of ship part
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param battery the battery component to activate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param cabin the cabin to add astronaut to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param doubleEngine the double engine to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param indexOfPlanet the index of the planet to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param cannon the double cannon to declare
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param position the position to finish ship at
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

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
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param deckIndex the index of the deck to pick from
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to remove astronaut from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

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
     * @param index the index of the booked component to take
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param index the index of the uncovered component to take
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }
}
