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
 * State representing the initial decision phase in a Smugglers encounter.
 * 
 * <p>In this state, players must decide whether to attack the smugglers or flee from them.
 * The choice phase involves:
 * <ul>
 *   <li>Sequential decision-making by each player in turn order</li>
 *   <li>Risk-reward evaluation for combat vs. flight</li>
 *   <li>Immediate consequences based on player choice</li>
 *   <li>State progression based on collective decisions</li>
 * </ul>
 * 
 * <p>The decision mechanism works as follows:
 * <ol>
 *   <li>Players take turns in ranking order to make their choice</li>
 *   <li>Each player can either attack (ready) or flee (pass)</li>
 *   <li>Attacking advances the encounter to combat phase</li>
 *   <li>Fleeing ends the encounter immediately for that player</li>
 *   <li>If any player attacks, all players participate in combat</li>
 * </ol>
 * 
 * <p>This state represents the strategic decision point where players must
 * evaluate whether the potential rewards of combat outweigh the risks
 * of time loss and potential defeat. Unlike other encounter types,
 * smuggler encounters can have both victory and defeat consequences.
 * 
 */
public class ChooseToAttackState extends SmugglersState {
    /** Property change support for notifying listeners of state changes */
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    /** Reference to the Smugglers card that created this state */
    private final Smugglers card;
    /** Index of the current player making their decision */
    private final int currentPlayer;

    /**
     * Constructs a new ChooseToAttackState for the given game and parameters.
     * Initializes the state with decision parameters and property change support.
     * 
     * @param game the game instance this state belongs to
     * @param card the Smugglers card that created this state
     * @param currentPlayer the index of the current player making the decision
     * @throws IllegalArgumentException if any parameter is null or invalid
     */
    public ChooseToAttackState(Game game, Smugglers card, int currentPlayer) {
        super(game);
        this.card = card;
        this.currentPlayer = currentPlayer;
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
     * Allows the current player to flee from the smugglers.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     * </ul>
     * 
     * <p>When a player flees:
     * <ul>
     *   <li>No rewards or penalties are applied</li>
     *   <li>The encounter ends immediately for this player</li>
     *   <li>The card is marked as completed</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * <p>Fleeing represents the safe option that avoids all risks
     * but provides no rewards.
     * 
     * @param player the player choosing to flee
     * @throws IllegalStateException if it's not the player's turn
     */
    @Override
    public void pass(Player player) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        game.processPlayerAction(player.getNickname(), "fleeFromSmugglers", () -> {
            game.fireTuiMessage(player.getNickname() + " has decided to flee from the smugglers!");
            game.notifyAllViews("playerAction", player.getNickname(), "fleeFromSmugglers", player.getNickname() + " fled from the smugglers");
        });
        game.forceSnapshotUpdate(player.getNickname(), "fleeFromSmugglers");

        card.endCard();
        support.firePropertyChange("playerPass", null, player);
    }

    /**
     * Allows the current player to attack the smugglers.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     * </ul>
     * 
     * <p>When a player attacks:
     * <ul>
     *   <li>The encounter advances to the combat phase</li>
     *   <li>All players will participate in the combat</li>
     *   <li>The card's choice phase is marked as complete</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * <p>Attacking represents the risky option that initiates combat
     * and may lead to victory rewards or defeat penalties.
     * 
     * @param player the player choosing to attack
     * @throws IllegalStateException if it's not the player's turn
     */
    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] ChooseToAttackState.ready called for " + player.getNickname());
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        game.processPlayerAction(player.getNickname(), "attackSmugglers", () -> {
            card.setFinishChoose(1);

            game.fireTuiMessage(player.getNickname() + " has decided to attack the smugglers!");
            game.notifyAllViews("playerAction", player.getNickname(), "attackSmugglers",
                    player.getNickname() + " chose to attack the smugglers");
        });
        game.forceSnapshotUpdate(player.getNickname(), "attackSmugglers");
        System.out.println("[SERVER] Calling card.nextState() in ChooseToAttackState");
        card.nextState();
        System.out.println("[SERVER] card.nextState() called, new state: " + game.getCurrState().stateToString());

        support.firePropertyChange("ready", null, player);
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Choose To Attack Smugglers";
    }

    /**
     * Populates the game state snapshot with current state information.
     * 
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Smugglers card information</li>
     *   <li>Current player making their decision</li>
     *   <li>Game level and player index</li>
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
            snapshot.setLevel(game.getLevel());
            System.out.println("[SERVER] Populating ChooseToAttackState snapshot, game level: " + game.getLevel());
            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setSmugglersCard(cardData);
                snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            }
            
            Player currentPlayerObj = getCurrentPlayerObject();
            if (currentPlayerObj != null) {
                snapshot.setCurrentPlayer(currentPlayerObj);
            }
            snapshot.setCurrentPlayerIndex(currentPlayer);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);
        } catch (Exception e) {
            System.err.println("Errore nel popolare ChooseToAttackState snapshot: " + e.getMessage());
        }
    }

    /**
     * Gets the Player object for the current player making their decision.
     * 
     * @return the current player object, or null if index is invalid
     */
    public Player getCurrentPlayerObject() {
        if (currentPlayer >= 0 && currentPlayer < game.getRanking().size()) {
            return game.getRanking().get(currentPlayer).getKey();
        }
        return null;
    }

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
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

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
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

}
