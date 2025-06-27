package org.example.States.Slavers;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Slavers;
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
 * State representing the initial decision phase in a Slavers encounter.
 * 
 * <p>In this state, players must decide whether to attack the slavers or flee from them.
 * The choice phase involves:
 * <ul>
 *   <li>Sequential decision-making by each player in turn order</li>
 *   <li>Risk-reward evaluation for combat vs. flight</li>
 *   <li>Immediate consequences based on player choice</li>
 *   <li>State termination after all decisions are made</li>
 * </ul>
 * 
 * <p>The decision mechanism works as follows:
 * <ol>
 *   <li>Players take turns in ranking order to make their choice</li>
 *   <li>Each player can either attack (ready) or flee (pass)</li>
 *   <li>Attacking provides credits but costs time (lost days)</li>
 *   <li>Fleeing avoids all consequences but provides no rewards</li>
 *   <li>The encounter ends immediately after each player's decision</li>
 * </ol>
 * 
 * <p>This state represents the strategic decision point where players must
 * evaluate whether the potential rewards of combat outweigh the risks
 * of time loss and potential defeat.
 * 
 * @author Game Development Team
 * @version 1.0
 * @since 2025
 */
public class ChooseToAttackState extends SlaversState {
    /** Reference to the Slavers card that created this state */
    private final Slavers card;
    /** Index of the current player making their decision */
    private final int currentPlayer;
    /** Number of days lost if player chooses to attack */
    private final int lostDays;
    /** Number of credits gained if player chooses to attack */
    private final int credit;

    /**
     * Constructs a new ChooseToAttackState for the given game and parameters.
     * Initializes the state with decision parameters and notifies listeners.
     * 
     * @param game the game instance this state belongs to
     * @param card the Slavers card that created this state
     * @param currentPlayer the index of the current player making the decision
     * @param lostDays the number of days lost if attacking
     * @param credit the number of credits gained if attacking
     * @throws IllegalArgumentException if any parameter is null or invalid
     */
    public ChooseToAttackState(Game game, Slavers card, int currentPlayer, int lostDays, int credit) {
        super(game);
        this.card = card;
        this.currentPlayer = currentPlayer;
        this.lostDays = lostDays;
        this.credit = credit;

        support.firePropertyChange("gameState", null, this);
    }

    /**
     * Allows the current player to flee from the slavers.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     * </ul>
     * 
     * <p>When a player flees:
     * <ul>
     *   <li>No rewards or penalties are applied</li>
     *   <li>The encounter ends immediately</li>
     *   <li>The card is marked as completed</li>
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

        support.firePropertyChange("gameState", null, this);

        game.processPlayerAction(player.getNickname(), "fleeSlavers", () -> {
            game.fireTuiMessage(player.getNickname() + " chose to flee from the slavers - avoiding the fight!");
            game.notifyAllViews("playerAction", player.getNickname(), "fleeSlavers", player.getNickname() + " fled from the slavers");

            card.endCard();
        });

        game.forceSnapshotUpdate(player.getNickname(), "fleeSlavers");
    }

    /**
     * Allows the current player to attack the slavers.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     * </ul>
     * 
     * <p>When a player attacks:
     * <ul>
     *   <li>The player gains the specified number of credits</li>
     *   <li>The player loses the specified number of days</li>
     *   <li>The encounter ends immediately</li>
     *   <li>The card is marked as completed</li>
     * </ul>
     * 
     * <p>Attacking represents the risky option that provides immediate
     * rewards but costs time and may lead to further consequences.
     * 
     * @param player the player choosing to attack
     * @throws IllegalStateException if it's not the player's turn
     */
    @Override
    public void ready(Player player) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        support.firePropertyChange("gameState", null, this);

        game.processPlayerAction(player.getNickname(), "attackSlavers", () -> {
            player.setCredit(player.getCredit() + credit);

            game.stepBack(player, lostDays);

            game.fireTuiMessage(player.getNickname() + " chose to attack the slavers! Gained " + credit + " credit(s), lost " + lostDays + " day(s)");
            game.notifyAllViews("playerAction", player.getNickname(), "attackSlavers", player.getNickname() + " attacked slavers: +" + credit + " credits, -" + lostDays + " days");

            card.endCard();
        });

        game.forceSnapshotUpdate(player.getNickname(), "attackSlavers");
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Choose To Attack Slavers";
    }

    /**
     * Populates the game state snapshot with current state information.
     * 
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Slavers card information</li>
     *   <li>Current player making their decision</li>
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
                snapshot.setSlaversCard(cardData);
                snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());

            }
            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating ChooseToAttackState snapshot: " + e.getMessage());
        }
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
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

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
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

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
