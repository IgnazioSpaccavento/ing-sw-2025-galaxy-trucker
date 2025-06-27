package org.example.States.Planets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Planets;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

/**
 * State representing the planet landing phase in a Planets encounter.
 * 
 * <p>In this state, players must choose which planet to land on for resource gathering.
 * The planet landing phase involves:
 * <ul>
 *   <li>Sequential planet selection by each player in turn order</li>
 *   <li>Validation of planet availability and player eligibility</li>
 *   <li>Tracking of player choices and passed players</li>
 *   <li>Transition to cargo management phase for players who chose planets</li>
 * </ul>
 * 
 * <p>The planet landing mechanism works as follows:
 * <ol>
 *   <li>Players take turns in ranking order to choose a planet</li>
 *   <li>Each player can either choose a planet or pass (skip their turn)</li>
 *   <li>Only one player can land on each planet</li>
 *   <li>Players who choose a planet proceed to cargo management</li>
 *   <li>Players who pass skip the cargo phase entirely</li>
 *   <li>Once all players have made their decisions, the encounter advances</li>
 * </ol>
 * 
 * <p>This state represents the initial decision phase of a planet encounter where
 * players must strategically choose which planets to visit based on available
 * resources and their current needs.
 * 
 * 
 */
public class LandPlanet extends PlanetsState {
    /** List of players who chose to pass (not land on any planet) */
    private final List<Player> passPlayer;
    /** Index of the current player making their choice */
    private int currentPlayer;

    /**
     * Constructs a new LandPlanet state for the given game and card.
     * Initializes the state with player tracking and choice management.
     * 
     * @param game the game instance this state belongs to
     * @param card the Planets card that created this state
     * @throws IllegalArgumentException if any parameter is null
     */
    public LandPlanet(Game game, Planets card) {
        super(game, card);
        currentPlayer = 0;
        passPlayer = new ArrayList<>();
        choices = new HashMap<>();
    }

    /**
     * Allows the current player to choose a specific planet to land on.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>The player hasn't already chosen a planet</li>
     *   <li>The planet index is valid and available</li>
     * </ul>
     * 
     * <p>Planet selection is validated to ensure:
     * <ul>
     *   <li>Only one player can land on each planet</li>
     *   <li>Planet index is within valid range</li>
     *   <li>Player hasn't already made a choice</li>
     * </ul>
     * 
     * @param player the player choosing the planet
     * @param indexOfPlanet the index of the planet to land on
     * @throws IllegalArgumentException if it's not the player's turn, player already chose,
     *         planet is already occupied, or planet index is invalid
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        if(!allowedToChoose(player, currentPlayer)){
            throw new IllegalArgumentException(player.getNickname() + " is not your turn.");
        }
        if(choices.containsKey(player)) {
            throw new IllegalArgumentException(player.getNickname() + " is already in a planet.");
        }
        if(choices.containsValue(indexOfPlanet)){
            throw new IllegalArgumentException(player.getNickname() + " this planet is already chosen.");
        }
        if(indexOfPlanet < 0 || indexOfPlanet >= card.getCargoPlanet().size()) {
            throw new IllegalArgumentException("Invalid planet index: " + indexOfPlanet);
        }
        game.processPlayerAction(player.getNickname(), "choosePlanet", () -> {
            choices.put(player, indexOfPlanet);

            game.fireTuiMessage(player.getNickname() + " selected Planet " + indexOfPlanet + " for landing");
            game.notifyAllViews("playerAction", player.getNickname(), "choosePlanet", "Planet " + indexOfPlanet + " selected");
        });
        game.forceSnapshotUpdate(player.getNickname(), "choosePlanet");
    }

    /**
     * Confirms the current player's planet choice or marks them as passed.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>The player hasn't already passed</li>
     * </ul>
     * 
     * <p>When a player calls ready:
     * <ul>
     *   <li>If they chose a planet, their choice is confirmed</li>
     *   <li>If they didn't choose a planet, they are marked as passed</li>
     *   <li>The turn advances to the next player</li>
     *   <li>If all players have made decisions, the state advances</li>
     * </ul>
     * 
     * @param player the player confirming their choice
     * @throws IllegalArgumentException if it's not the player's turn or player already passed
     */
    @Override
    public void ready(Player player) {
        if(passPlayer.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + " has already passed.");
        }

        if(!allowedToChoose(player, currentPlayer)){
            throw new IllegalArgumentException(player.getNickname() + " is not your turn.");
        }

        game.processPlayerAction(player.getNickname(), "confirmPlanetChoice", () -> {
            if(!choices.containsKey(player)) {
                passPlayer.add(player);
            } else {
                int chosenPlanet = choices.get(player);

                game.fireTuiMessage(player.getNickname() + " confirmed landing on Planet " + chosenPlanet);
                game.notifyAllViews("playerAction", player.getNickname(), "confirmPlanetChoice",
                        "Confirmed Planet " + chosenPlanet);
            }
            currentPlayer++;

            if(currentPlayer == game.getRanking().size()) {
                setPlanetCargoState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "confirmPlanetChoice");
    }

    /**
     * Sets up the planet cargo state for players who chose to land on planets.
     * 
     * <p>This method is called when all players have made their decisions. It:
     * <ol>
     *   <li>Creates a new PlanetCargo state for cargo management</li>
     *   <li>Transfers player choices to the cargo state</li>
     *   <li>Adds the cargo state to the planet encounter phases</li>
     *   <li>Advances to the next state in the encounter</li>
     * </ol>
     * 
     * <p>Only players who chose to land on planets will participate in the cargo phase.
     */
    private void setPlanetCargoState(){
        if (!choices.isEmpty()) {
            PlanetCargo planetCargo = new PlanetCargo(game, card);
            planetCargo.choices = choices;
            Deque<GameState> phases = card.getPhases();
            phases.addFirst(planetCargo);
            card.setPhases(phases);
        }
        card.nextState();
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Land Planet";
    }

    /**
     * Populates the game state snapshot with current state information.
     * 
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Planets card information</li>
     *   <li>Current player making their choice</li>
     *   <li>Player planet choices and passed players</li>
     * </ul>
     * 
     * @param snapshot the GameStateSnapshot to populate
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setStateName(stateToString());
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setPlanetsCard(cardData);
            }

            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            snapshot.setChoices(choices);

            snapshot.setPassedPlayers(passPlayer);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);
        } catch (Exception e) {
            System.err.println("Error populating LandPlanet snapshot: " + e.getMessage());
        }
    }

    /**
     * Gets the index of the current player making their choice.
     * 
     * @return the current player index
     */
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Gets the Player object for the current player making their choice.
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
     * Checks if it is a specific player's turn to make their choice.
     * 
     * @param player the player to check
     * @return true if it is the player's turn, false otherwise
     */
    public boolean isPlayerTurn(Player player) {
        return allowedToChoose(player, currentPlayer);
    }

    /**
     * Gets the Planets card associated with this state.
     * 
     * @return the Planets card
     */
    public Planets getCard() {
        return card;
    }

    /**
     * Gets a copy of the list of players who chose to pass.
     * 
     * @return a new ArrayList containing all passed players
     */
    public List<Player> getPassedPlayers() {
        return new ArrayList<>(passPlayer);
    }

    /**
     * Checks if a specific player has chosen a planet.
     * 
     * @param player the player to check
     * @return true if the player has chosen a planet, false otherwise
     */
    public boolean hasPlayerChosen(Player player) {
        return choices.containsKey(player);
    }

    /**
     * Gets the planet choice for a specific player.
     * 
     * @param player the player to get the choice for
     * @return the planet index chosen by the player, or -1 if no choice made
     */
    public int getPlayerChoice(Player player) {
        return choices.getOrDefault(player, -1);
    }

    /**
     * Checks if a specific planet is occupied by any player.
     * 
     * @param planetIndex the planet index to check
     * @return true if the planet is occupied, false otherwise
     */
    public boolean isPlanetOccupied(int planetIndex) {
        return choices.containsValue(planetIndex);
    }

    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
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
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong state");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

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
