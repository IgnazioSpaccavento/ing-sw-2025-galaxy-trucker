package org.example.States.Planets;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Planets;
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

/**
 * State representing the cargo management phase in a Planets encounter.
 * 
 * <p>In this state, players who chose to land on planets can manage cargo resources.
 * The cargo management phase involves:
 * <ul>
 *   <li>Adding cargo from planets to ship cargo holds</li>
 *   <li>Removing cargo from cargo holds back to planets</li>
 *   <li>Validation of cargo hold capacity and special requirements</li>
 *   <li>Coordination of all players before leaving the planet</li>
 * </ul>
 * 
 * <p>The cargo management mechanism works as follows:
 * <ol>
 *   <li>Players can add cargo from their chosen planet to their cargo holds</li>
 *   <li>Cargo holds have capacity limits and special requirements (e.g., red cargo)</li>
 *   <li>Players can remove cargo back to planets if they change their mind</li>
 *   <li>All players must signal ready before the encounter can advance</li>
 *   <li>Time penalties are applied when leaving the planet</li>
 * </ol>
 * 
 * <p>This state represents the resource gathering phase of a planet encounter where
 * players must strategically manage their cargo space and coordinate with other
 * players for departure timing.
 * 
 * 
 */
public class PlanetCargo extends PlanetsState{
    /** List of players who have signaled they are ready to leave the planet */
    private final List<Player> readyPlayer;

    /**
     * Constructs a new PlanetCargo state for the given game and card.
     * Initializes the state with ready player tracking.
     * 
     * @param game the game instance this state belongs to
     * @param card the Planets card that created this state
     * @throws IllegalArgumentException if any parameter is null
     */
    public PlanetCargo(Game game, Planets card) {
        super(game, card);
        this.readyPlayer = new ArrayList<>();
        this.card = card;
    }

    /**
     * Allows a player to add cargo from their chosen planet to a cargo hold.
     * 
     * <p>This action is validated to ensure:
     * <ul>
     *   <li>The player chose a planet during the landing phase</li>
     *   <li>The cargo hold is present in the player's ship</li>
     *   <li>The cargo hold has available space</li>
     *   <li>The requested cargo color is available on the planet</li>
     *   <li>Special cargo requirements are met (e.g., red cargo needs special hold)</li>
     * </ul>
     * 
     * <p>When cargo is added:
     * <ul>
     *   <li>The cargo is removed from the planet's available resources</li>
     *   <li>The cargo is added to the player's cargo hold</li>
     *   <li>Game state is updated and notifications are sent</li>
     * </ul>
     * 
     * @param player the player adding cargo
     * @param color the color of cargo to add
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalArgumentException if the player didn't choose a planet, cargo hold
     *         is not in ship, cargo hold is full, cargo is not available, or special
     *         requirements are not met
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        List<MutablePair<Component, Point>> cargoInShip = player.getShip().getComponentType(CargoHold.class);
        boolean cargoHoldPresent = cargoInShip.stream().map(MutablePair::getKey).anyMatch(component -> component == cargoHold);

        if (!cargoHoldPresent) {
            throw new IllegalArgumentException(player.getNickname() + ", this cargo hold is not in your ship.");
        }

        if (!choices.containsKey(player)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't choose a planet.");
        }

        Map<Color, Integer> cargo = card.getCargoPlanet().get(choices.get(player));

        if (!cargo.containsKey(color) || cargo.get(color) <= 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you don't have " + color + " cargo available.");
        }

        if (cargoHold.getAvailableSpace() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", this cargo hold is full");
        }

        if(!cargoHold.getSpecial() && color.equals(Color.RED)) {
            throw new IllegalArgumentException(player.getNickname() + ", this cargo hold is not special");
        }

        game.processPlayerAction(player.getNickname(), "addCargo", () -> {
            cargo.put(color, cargo.get(color) - 1);
            cargoHold.addCargo(color);

            game.fireTuiMessage(player.getNickname() + " added " + getColorName(color) + " cargo to cargo hold");
            game.notifyAllViews("playerAction", player.getNickname(), "addCargo", "Added " + getColorName(color) + " cargo");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addCargo");

    }

    /**
     * Allows a player to remove cargo from a cargo hold back to their chosen planet.
     * 
     * <p>This action is validated to ensure:
     * <ul>
     *   <li>The player chose a planet during the landing phase</li>
     *   <li>The cargo hold contains the specified cargo color</li>
     * </ul>
     * 
     * <p>When cargo is removed:
     * <ul>
     *   <li>The cargo is removed from the player's cargo hold</li>
     *   <li>The cargo is returned to the planet's available resources</li>
     *   <li>Game state is updated and notifications are sent</li>
     * </ul>
     * 
     * @param player the player removing cargo
     * @param color the color of cargo to remove
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalArgumentException if the player didn't choose a planet or
     *         the cargo hold doesn't contain the specified cargo
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        if(!cargoHold.getCargo().contains(color)){
            throw new IllegalArgumentException(player.getNickname() + ", you don't have " + color + " cargo in that cargo hold.");
        }
        if (!choices.containsKey(player)) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't choose a planet.");
        }
        game.processPlayerAction(player.getNickname(), "removeCargo", () -> {
            cargoHold.removeCargo(color);
            Map<Color, Integer> cargo = card.getCargoPlanet().get(choices.get(player));
            cargo.put(color, cargo.get(color) + 1);

            game.fireTuiMessage(player.getNickname() + " removed " + getColorName(color) + " cargo from cargo hold");
            game.notifyAllViews("playerAction", player.getNickname(), "removeCargo", "Removed " + getColorName(color) + " cargo");
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeCargo");

    }

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Signals that a player is ready to leave the planet.
     * 
     * <p>This action is only available to players who haven't already signaled ready.
     * When all players signal ready:
     * <ul>
     *   <li>Time penalties are applied to all players based on the planet's lost days</li>
     *   <li>The encounter advances to the next phase</li>
     *   <li>Players move back on the game board according to time lost</li>
     * </ul>
     * 
     * <p>The ready mechanism ensures all players coordinate their departure timing
     * and prevents individual players from holding up the encounter indefinitely.
     * 
     * @param player the player signaling ready
     * @throws IllegalArgumentException if the player has already signaled ready
     */
    @Override
    public void ready(Player player) {
        if(readyPlayer.contains(player)){
            throw new IllegalArgumentException(player.getNickname() + " you have already press ready.");
        }
        game.processPlayerAction(player.getNickname(), "readyPlanetCargo", () -> {
            readyPlayer.add(player);

            game.fireTuiMessage(player.getNickname() + " is ready to leave the planet");
            game.notifyAllViews("playerAction", player.getNickname(), "readyPlanetCargo", player.getNickname() + " is ready");

            if (readyPlayer.size() == game.getRanking().size()) {
                for (int i = readyPlayer.size() - 1; i >= 0; i--) {
                    game.stepBack(readyPlayer.get(i), card.getLostDays());
                }
                game.fireTuiMessage("All players ready! Moving to next phase with " + card.getLostDays() + " days lost");
                card.nextState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "readyPlanetCargo");
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Planet Cargo";
    }

    /**
     * Populates the game state snapshot with current state information.
     * 
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Planets card information</li>
     *   <li>Ready players list</li>
     *   <li>Player planet choices</li>
     *   <li>Planet cargo availability</li>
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
            List<String> readyPlayers = new ArrayList<>();
            for(Player p : readyPlayer)
                readyPlayers.add(p.getNickname());
            snapshot.setReadyPlayers(readyPlayers);
            List<Integer> listChoices = new ArrayList<>();
            for (int i = 0; i < game.getRanking().size(); i++) {
                listChoices.add(choices.get(game.getRanking().get(i).getKey()));
            }
            snapshot.setListChoices(listChoices);
            snapshot.setPlanetCargo(card.getCargoPlanet());
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Gets a copy of the player choices map.
     * 
     * @return a new HashMap containing all player planet choices
     */
    public HashMap<Player, Integer> getChoices() {
        return new HashMap<>(choices);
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
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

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

