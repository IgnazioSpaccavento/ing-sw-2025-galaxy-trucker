package org.example.States.CombatZone.ZoneTwo;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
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
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

/**
 * Represents the state where the second weakest player in Combat Zone 2 must choose astronauts to remove as a penalty.
 * This state handles the astronaut selection process where players can select and deselect astronauts from different cabins
 * before confirming their removal. The player must remove exactly the number of astronauts specified by the combat zone card.
 * 
 * <p>In this state, the following actions are allowed:
 * <ul>
 *   <li>Choose cabin to select/deselect astronauts (only the second weakest player)</li>
 *   <li>Ready to confirm astronaut removal (only the second weakest player)</li>
 * </ul>
 * 
 * <p>All other actions are disallowed and will throw IllegalStateException.
 * 
 * <p>This state uses PropertyChangeSupport to notify listeners of astronaut selection changes.
 */
public class ChooseAstronautState extends CombatZoneState {
    /** Property change support for notifying listeners of state changes */
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    /** The player with the second weakest ship who must remove astronauts */
    private final Player playerWeak;
    /** The number of astronauts that have been selected for removal */
    private Integer astronautRemoved;
    /** Temporary storage of selected astronauts per cabin before confirmation */
    private final HashMap<Cabine, Integer> tempAstronauts;

    /**
     * Constructs a new ChooseAstronautState for the given game and combat zone card.
     * Initializes the state with the second weakest player and sets up astronaut tracking.
     * 
     * @param game the game instance this state belongs to
     * @param card the combat zone card that triggered this state
     * @throws IllegalArgumentException if the combat zone card is null
     */
    public ChooseAstronautState(Game game, CombatZone card) {
        super(game, card);
        playerWeak = card.getPlayerTwo();
        astronautRemoved = 0;
        tempAstronauts = new HashMap<>();
    }

    /**
     * Adds a property change listener to be notified of state changes.
     * 
     * @param listener the PropertyChangeListener to add
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Choose Astronaut";
    }

    /**
     * Populates the game state snapshot with current state information.
     * This includes player data, astronaut selection information, and completion status.
     * 
     * @param snapshot the GameStateSnapshot to populate with current state data
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        try {
            snapshot.setTimestamp(System.currentTimeMillis());

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setCombatZoneCard(cardData);
            }

            if (playerWeak != null) {
                snapshot.setAstronautWeakPlayer(playerWeak.getNickname());
            }

            if (card != null) {
                snapshot.setAstronautsToRemove(card.getNumZoneTwo());
            }

            snapshot.setAstronautsRemoved(astronautRemoved);

            Map<String, Map<String, Integer>> tempSelectionsForClient = new HashMap<>();
            Map<String, Integer> playerSelections = new HashMap<>();
            
            if (playerWeak != null && playerWeak.getShip() != null) {
                List<MutablePair<Component, Point>> cabins =
                    playerWeak.getShip().getComponentType(org.example.Components.Cabine.class);
                
                for (Map.Entry<Cabine, Integer> entry : tempAstronauts.entrySet()) {
                    Cabine cabin = entry.getKey();
                    Integer selections = entry.getValue();

                    String coordinates = null;
                    for (MutablePair<Component, Point> pair : cabins) {
                        if (pair.getKey() == cabin) {
                            Point position = pair.getValue();
                            coordinates = position.x + "," + position.y;
                            break;
                        }
                    }
                    
                    if (coordinates != null) {
                        playerSelections.put(coordinates, selections);
                    } else {
                        String cabinKey = cabin.getClass().getSimpleName() + "@" + System.identityHashCode(cabin);
                        playerSelections.put(cabinKey, selections);
                    }
                }
            }
            
            tempSelectionsForClient.put(playerWeak != null ? playerWeak.getNickname() : "unknown", playerSelections);
            snapshot.setTempAstronautSelections(tempSelectionsForClient);

            boolean canFinish = astronautRemoved != null && card != null && 
                               astronautRemoved.equals(card.getNumZoneTwo());
            snapshot.setCanFinishAstronautRemoval(canFinish);

        } catch (Exception e) {
            System.err.println("Error populating ChooseAstronautState snapshot: " + e.getMessage());
        }
    }

    /**
     * Allows the second weakest player to confirm their astronaut removal selection.
     * The player must have selected exactly the required number of astronauts before they can ready.
     * 
     * @param player the player attempting to ready
     * @throws IllegalArgumentException if the player is not the second weakest player
     * @throws IllegalStateException if the player hasn't selected enough astronauts
     */
    @Override
    public void ready(Player player) {
        if(!playerWeak.equals(player)) {
            throw new IllegalArgumentException(player.getNickname() + " hasn't landed.");
        }
        if(!astronautRemoved.equals(card.getNumZoneTwo())) {
            throw new IllegalStateException(player.getNickname() + " hasn't removed enough astronauts.");
        }

        game.processPlayerAction(player.getNickname(), "finishAstronautRemoval", () -> {
            for(Cabine c : tempAstronauts.keySet()) {
                c.removeAstronaut(tempAstronauts.get(c));
            }

            game.fireTuiMessage(player.getNickname() + " finished removing " + astronautRemoved + " astronaut(s) as zone 2 penalty!");
            game.notifyAllViews("playerAction", player.getNickname(), "finishAstronautRemoval",
                    player.getNickname() + " completed astronaut removal penalty");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "finishAstronautRemoval");
        support.firePropertyChange("astronautRemovalFinished", null, player);

    }

    /**
     * Allows the second weakest player to select or deselect astronauts from a specific cabin.
     * If all astronauts in a cabin are selected, deselecting will remove all selections from that cabin.
     * 
     * @param player the player making the selection
     * @param cabine the cabin to select/deselect astronauts from
     * @throws IllegalArgumentException if the player is not the second weakest player
     */
    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        if(!playerWeak.equals(player)) {
            throw new IllegalArgumentException(player.getNickname() + " hasn't penalties.");
        }

        game.processPlayerAction(player.getNickname(), "selectAstronaut", () -> {
            if (!tempAstronauts.containsKey(cabine)) {
                tempAstronauts.put(cabine, 0);
            }

            if(cabine.getNumAstronauts() == tempAstronauts.get(cabine)) {
                astronautRemoved -= tempAstronauts.get(cabine);
                tempAstronauts.put(cabine, 0);
                game.fireTuiMessage(player.getNickname() + " deselected all astronauts from this cabin");
            } else {
                astronautRemoved++;
                tempAstronauts.put(cabine, tempAstronauts.get(cabine) + 1);
                game.fireTuiMessage(player.getNickname() + " selected astronaut for removal from cabin");
            }

            game.notifyAllViews("playerAction", player.getNickname(), "selectAstronaut",
                    player.getNickname() + " selected astronaut for removal");
        });

        game.forceSnapshotUpdate(player.getNickname(), "selectAstronaut");
        support.firePropertyChange("astronautSelected", cabine, tempAstronauts.get(cabine));
    }

    /**
     * Gets the second weakest player who must remove astronauts.
     * 
     * @return the player who must remove astronauts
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
        return playerWeak.equals(player);
    }

    /**
     * Gets the number of astronauts that need to be removed as specified by the combat zone card.
     * 
     * @return the number of astronauts to remove
     */
    public int getAstronautsToRemove() {
        return card.getNumZoneTwo();
    }

    /**
     * Gets the number of astronauts that have been selected for removal.
     * 
     * @return the number of astronauts selected for removal
     */
    public int getAstronautsRemoved() {
        return astronautRemoved;
    }

    /**
     * Gets a copy of the temporary astronaut selections map.
     * 
     * @return a copy of the temporary astronaut selections
     */
    public HashMap<Cabine, Integer> getTempAstronauts() {
        return new HashMap<>(tempAstronauts);
    }

    /**
     * Gets the number of astronauts selected from a specific cabin.
     * 
     * @param cabin the cabin to check
     * @return the number of astronauts selected from the cabin, or 0 if none selected
     */
    public int getAstronautsSelectedFromCabin(Cabine cabin) {
        return tempAstronauts.getOrDefault(cabin, 0);
    }

    /**
     * Checks if the player can finish the astronaut removal process.
     * 
     * @return true if the required number of astronauts have been selected, false otherwise
     */
    public boolean canFinish() {
        return astronautRemoved.equals(card.getNumZoneTwo());
    }

    /**
     * Gets the number of astronauts that still need to be selected.
     * 
     * @return the number of astronauts remaining to be selected
     */
    public int getRemainingAstronautsToSelect() {
        return card.getNumZoneTwo() - astronautRemoved;
    }

    /**
     * Gets the combat zone card associated with this state.
     * 
     * @return the combat zone card
     */
    public CombatZone getCard() {
        return card;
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
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}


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
     * @param indexOfPlanet the index of the planet to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State");
    }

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
    public AdventureCard drawCard(Player player) {
        throw new IllegalStateException("Wrong State");
    }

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
     * @param battery the battery to remove
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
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
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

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
    public void throwDices(Player player) {
        throw new IllegalStateException("Wrong State");
    }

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
