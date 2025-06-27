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
 * State representing the astronaut loss management phase after a Slavers defeat.
 * 
 * <p>In this state, players who were defeated by slavers must manage the consequences
 * of their defeat by losing astronauts. The defeat consequences phase involves:
 * <ul>
 *   <li>Mandatory astronaut removal from ship cabins</li>
 *   <li>Strategic selection of which astronauts to lose</li>
 *   <li>Optional astronaut restoration if players change their mind</li>
 *   <li>Confirmation of final astronaut losses</li>
 * </ul>
 * 
 * <p>The astronaut loss mechanism works as follows:
 * <ol>
 *   <li>Players must remove exactly the specified number of astronauts</li>
 *   <li>Astronauts can be removed from any cabin with available astronauts</li>
 *   <li>Players can restore astronauts back to cabins if they change their selection</li>
 *   <li>Final confirmation locks in the astronaut losses</li>
 *   <li>The encounter advances to the next phase</li>
 * </ol>
 * 
 * <p>This state represents the penalty phase where players must strategically
 * choose which crew members to lose, balancing the impact on their ship's
 * capabilities against the requirement to complete the penalty.
 * 
 * @author Game Development Team
 * @version 1.0
 * @since 2025
 */
public class DefeatSlaversState extends SlaversState{
    /** Number of astronauts that must be lost due to defeat */
    private final int lostAstronauts;
    /** Reference to the Slavers card that created this state */
    private final Slavers card;
    /** Number of astronauts currently removed from cabins */
    private int removedAstronauts = 0;
    /** Index of the current player managing their losses */
    private final int currentPlayer;

    /**
     * Constructs a new DefeatSlaversState for the given game and parameters.
     * Initializes the state with defeat consequences and validates astronaut count.
     * 
     * @param game the game instance this state belongs to
     * @param card the Slavers card that created this state
     * @param currentPlayer the index of the current player managing losses
     * @param lostAstronauts the number of astronauts that must be lost
     * @throws IllegalArgumentException if any parameter is null or invalid
     */
    public DefeatSlaversState(Game game, Slavers card, int currentPlayer, int lostAstronauts) {
        super(game);
        this.card = card;
        this.currentPlayer = currentPlayer;
        int numAstronautPlayer = game.getRanking().get(currentPlayer).getKey().getShip().getNumAstronaut();
        if (lostAstronauts <= numAstronautPlayer) {
            this.lostAstronauts = lostAstronauts;
        } else {
            this.lostAstronauts = numAstronautPlayer;
        }

        support.firePropertyChange("gameState", null, this);
    }

    /**
     * Allows the current player to remove an astronaut from a cabin.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>The cabin contains at least one astronaut</li>
     * </ul>
     * 
     * <p>Astronaut removal works as follows:
     * <ul>
     *   <li>One astronaut is removed from the specified cabin</li>
     *   <li>The removed astronaut count is incremented</li>
     *   <li>Players can remove from any cabin with available astronauts</li>
     *   <li>Removed astronauts can be restored later if needed</li>
     * </ul>
     * 
     * @param player the player removing the astronaut
     * @param cabin the cabin to remove the astronaut from
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if the cabin has no astronauts
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabin) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if(cabin.getNumAstronauts() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct Cabin");
        }

        support.firePropertyChange("gameState", null, this);

        game.processPlayerAction(player.getNickname(), "removeAstronaut", () -> {
            cabin.removeAstronaut(1);
            removedAstronauts++;

            game.fireTuiMessage(player.getNickname() + " removed astronaut captured by slavers (removed: " + removedAstronauts + "/" + lostAstronauts + ")");
            game.notifyAllViews("playerAction", player.getNickname(), "removeAstronaut", "Astronaut removed from cabin");
        });
        game.forceSnapshotUpdate(player.getNickname(), "removeAstronaut");
    }

    /**
     * Allows the current player to restore an astronaut to a cabin.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>The cabin has space for an additional astronaut</li>
     *   <li>At least one astronaut has been removed</li>
     * </ul>
     * 
     * <p>Astronaut restoration works as follows:
     * <ul>
     *   <li>One astronaut is added back to the specified cabin</li>
     *   <li>The removed astronaut count is decremented</li>
     *   <li>Players can restore to any cabin with available space</li>
     *   <li>This allows strategic repositioning of crew members</li>
     * </ul>
     * 
     * @param player the player restoring the astronaut
     * @param cabin the cabin to restore the astronaut to
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if cabin is full or no astronauts have been removed
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if(cabin.getNumAstronauts() == 2) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct Cabin");
        }
        if (removedAstronauts == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't retake astronauts that you didn't removed");
        }
        support.firePropertyChange("gameState", null, this);
        
        game.processPlayerAction(player.getNickname(), "addAstronaut", () -> {
            cabin.setNumAstronauts(cabin.getNumAstronauts() + 1);
            removedAstronauts--;

            game.fireTuiMessage(player.getNickname() + " restored astronaut to cabin (removed: " + removedAstronauts + "/" + lostAstronauts + ")");
            game.notifyAllViews("playerAction", player.getNickname(), "addAstronaut", "Astronaut added back to cabin");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addAstronaut");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Confirms the current player's astronaut losses and advances the encounter.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>Exactly the required number of astronauts have been removed</li>
     * </ul>
     * 
     * <p>Confirmation works as follows:
     * <ul>
     *   <li>Validates that the correct number of astronauts have been removed</li>
     *   <li>Locks in the astronaut losses permanently</li>
     *   <li>Advances the encounter to the next phase</li>
     *   <li>Moves to the next player if applicable</li>
     * </ul>
     * 
     * @param player the player confirming their astronaut losses
     * @throws IllegalStateException if it's not the player's turn or wrong number of astronauts removed
     */
    @Override
    public void ready(Player player) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if ((removedAstronauts != lostAstronauts)) {
            throw new IllegalStateException(player.getNickname() + ", you must remove exactly " + lostAstronauts + " astronauts (currently removed: " + removedAstronauts + ")");
        }

        support.firePropertyChange("gameState", null, this);

        game.processPlayerAction(player.getNickname(), "confirmAstronautLosses", () -> {
            game.fireTuiMessage(player.getNickname() + " confirmed astronaut losses to slavers: " + lostAstronauts + " astronauts captured");
            game.notifyAllViews("playerAction", player.getNickname(), "confirmAstronautLosses", player.getNickname() + " completed slavers defeat consequences");
            card.nextPlayer();
        });

        game.forceSnapshotUpdate(player.getNickname(), "confirmAstronautLosses");
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Defeat Slavers";
    }

    /**
     * Populates the game state snapshot with current state information.
     * 
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Slavers card information</li>
     *   <li>Current player managing their losses</li>
     *   <li>Astronaut loss tracking and requirements</li>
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
                snapshot.setSlaversCard(cardData);
            }
            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            snapshot.setCurrentPlayerIndex(currentPlayer);
            snapshot.setLostAstronauts(lostAstronauts);
            snapshot.setRemovedAstronauts(removedAstronauts);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating DefeatSlaversState snapshot: " + e.getMessage());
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
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {throw new IllegalStateException("Wrong State");}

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
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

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
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

}
