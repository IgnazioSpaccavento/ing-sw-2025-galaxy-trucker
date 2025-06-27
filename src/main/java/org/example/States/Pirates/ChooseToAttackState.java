package org.example.States.Pirates;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Pirates;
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
 * State representing the choice phase in a Pirates encounter where players decide
 * whether to attack or flee from the pirates.
 * 
 * <p>In this state, the current player must make a strategic decision:
 * <ul>
 *   <li><strong>Attack:</strong> Engage in combat with the pirates, gaining credits
 *       but losing time (days)</li>
 *   <li><strong>Flee:</strong> Avoid combat entirely, preserving time but missing
 *       potential rewards</li>
 * </ul>
 * 
 * <p>The choice mechanism works as follows:
 * <ol>
 *   <li>Only the current player can make the decision</li>
 *   <li>If the player chooses to attack, they gain credits and lose days</li>
 *   <li>If the player chooses to flee, they avoid all consequences</li>
 *   <li>The decision immediately advances the pirate encounter to the next phase</li>
 * </ol>
 * 
 * <p>This state represents the initial decision point in a pirate encounter where
 * players must weigh the risks and rewards of engaging in combat versus avoiding
 * the encounter entirely.
 * 
 * @author Game Development Team
 * @version 1.0
 * @since 2025
 */
public class ChooseToAttackState extends PiratesState{
    /** Reference to the Pirates card that created this state */
    private final Pirates card;
    /** The index of the current player making the decision */
    private final int currentPlayer;
    /** The number of days lost if the player chooses to attack */
    private final int lostDays;
    /** The number of credits gained if the player chooses to attack */
    private final int credit;

    /**
     * Constructs a new ChooseToAttackState for the given game, card, current player,
     * lost days, and credit reward.
     * 
     * @param game the game instance this state belongs to
     * @param card the Pirates card that created this state
     * @param currentPlayer the index of the current player making the decision
     * @param lostDays the number of days lost if attacking
     * @param credit the number of credits gained if attacking
     * @throws IllegalArgumentException if any parameter is null or invalid
     */
    public ChooseToAttackState(Game game, Pirates card, int currentPlayer, int lostDays, int credit) {
        super(game);
        this.card = card;
        this.currentPlayer = currentPlayer;
        this.credit = credit;
        this.lostDays = lostDays;
    }

    /**
     * Allows the current player to choose to flee from the pirates.
     * 
     * <p>This action is only available to the current player. When a player flees:
     * <ul>
     *   <li>No credits are gained</li>
     *   <li>No days are lost</li>
     *   <li>The pirate encounter immediately advances to the next phase</li>
     * </ul>
     * 
     * <p>Fleeing is a safe option that avoids all risks and consequences
     * of the pirate encounter.
     * 
     * @param player the player choosing to flee
     * @throws IllegalStateException if it is not the player's turn
     */
    @Override
    public void pass(Player player) {
        if (!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        game.processPlayerAction(player.getNickname(), "fleePirates", () -> {
            game.fireTuiMessage(player.getNickname() + " chose to flee from the pirates - avoiding the fight!");
            game.notifyAllViews("playerAction", player.getNickname(), "fleePirates", player.getNickname() + " fled from the pirates");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "fleePirates");
    }

    /**
     * Allows the current player to choose to attack the pirates.
     * 
     * <p>This action is only available to the current player. When a player attacks:
     * <ul>
     *   <li>They gain the specified number of credits</li>
     *   <li>They lose the specified number of days (move backward on the board)</li>
     *   <li>The pirate encounter advances to the combat phase</li>
     * </ul>
     * 
     * <p>Attacking provides immediate rewards but comes with the cost of lost time
     * and the risk of potential defeat in the subsequent combat phase.
     * 
     * @param player the player choosing to attack
     * @throws IllegalStateException if it is not the player's turn
     */
    @Override
    public void ready(Player player) {
        if (!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        game.processPlayerAction(player.getNickname(), "attackPirates", () -> {
            player.setCredit(player.getCredit() + credit);
            game.stepBack(player, lostDays);

            game.fireTuiMessage(player.getNickname() + " chose to attack the pirates! Gained " + credit + " credit(s), lost " + lostDays + " day(s)");
            game.notifyAllViews("playerAction", player.getNickname(), "attackPirates", player.getNickname() + " attacked pirates: +" + credit + " credits, -" + lostDays + " days");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "attackPirates");
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Choose To Attack Pirates";
    }

    /**
     * Populates the game state snapshot with current state information.
     * 
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Pirates card information</li>
     *   <li>Current player making the decision</li>
     *   <li>Potential rewards and penalties</li>
     * </ul>
     * 
     * @param snapshot the GameStateSnapshot to populate
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setPiratesCard(cardData);
            }
            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());

            snapshot.setLostDays(getLostDays());
            snapshot.setCredit(getCredit());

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

            System.currentTimeMillis();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Gets the index of the current player making the decision.
     * 
     * @return the current player index
     */
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Gets the Player object for the current player making the decision.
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
     * Checks if it is a specific player's turn to make the decision.
     * 
     * @param player the player to check
     * @return true if it is the player's turn, false otherwise
     */
    public boolean isPlayerTurn(Player player) {
        return allowedToChoose(player, currentPlayer);
    }

    /**
     * Gets the Pirates card associated with this state.
     * 
     * @return the Pirates card
     */
    public Pirates getCard() {
        return card;
    }

    /**
     * Gets the number of days lost if the player chooses to attack.
     * 
     * @return the number of lost days
     */
    public int getLostDays() {
        return lostDays;
    }

    /**
     * Gets the number of credits gained if the player chooses to attack.
     * 
     * @return the number of credits gained
     */
    public int getCredit() {
        return credit;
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