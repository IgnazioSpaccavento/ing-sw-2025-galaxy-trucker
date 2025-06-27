package org.example.States.Pirates;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Pirates;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

/**
 * State representing the cannon power declaration phase in a Pirates encounter.
 * 
 * <p>In this state, the current player must build up their cannon power to defeat
 * the pirates in combat. The cannon power declaration involves:
 * <ul>
 *   <li>Selecting Double Cannon components to increase attack power</li>
 *   <li>Choosing Battery components to power the selected cannons</li>
 *   <li>Balancing the number of batteries with the number of double cannons</li>
 *   <li>Calculating final cannon power including single cannon strength and purple alien bonuses</li>
 *   <li>Comparing power against the enemy pirates to determine victory or defeat</li>
 * </ul>
 * 
 * <p>The cannon power mechanism works as follows:
 * <ol>
 *   <li>Players start with their ship's base single cannon strength</li>
 *   <li>Players can add/remove Double Cannon components (+1 or +2 power each depending on function status)</li>
 *   <li>For each Double Cannon, players must select exactly one Battery component</li>
 *   <li>Players with purple aliens get additional power if their total power > 0</li>
 *   <li>Final power is compared against enemy power to determine combat outcome</li>
 *   <li>Victory advances the encounter, defeat adds player to defeated list, tie passes to next player</li>
 * </ol>
 * 
 * <p>This state represents the combat preparation phase where players must strategically
 * allocate their resources to maximize their chances of defeating the pirates.
 * 
 * 
 */
public class DeclareCannonPowerState extends PiratesState{
    /** Reference to the Pirates card that created this state */
    private final Pirates card;
    /** The calculated cannon power for the current player */
    private double cannonPower;
    /** The enemy pirates' cannon power to defeat */
    private final int cannonPowerEnemy;
    /** The index of the current player declaring cannon power */
    private final int currentPlayer;
    /** List of selected batteries and their usage count */
    private final List<MutablePair<BatteryComponent, Integer>> batteries = new ArrayList<>();
    /** List of selected double cannon components */
    private final List<DoubleCannon> cannons = new ArrayList<>();

    /**
     * Constructs a new DeclareCannonPowerState for the given game, card, current player,
     * and enemy cannon power.
     * 
     * @param game the game instance this state belongs to
     * @param card the Pirates card that created this state
     * @param currentPlayer the index of the current player declaring cannon power
     * @param cannonPowerEnemy the enemy pirates' cannon power to defeat
     * @throws IllegalArgumentException if any parameter is null or invalid
     */
    public DeclareCannonPowerState(Game game, Pirates card, int currentPlayer, int cannonPowerEnemy) {
        super(game);
        this.card = card;
        this.cannonPowerEnemy = cannonPowerEnemy;
        this.currentPlayer = currentPlayer;
    }

    /**
     * Allows the current player to select a Battery component to power their cannons.
     * 
     * <p>This action is only available to the current player. Each battery can be
     * selected multiple times to power multiple cannons. The battery selection tracks
     * usage count, allowing players to use the same battery component multiple times.
     * 
     * <p>Battery selection is validated to ensure:
     * <ul>
     *   <li>The battery has availability > 0</li>
     *   <li>The battery belongs to the player's ship</li>
     * </ul>
     * 
     * @param player the player selecting the battery
     * @param battery the battery component to select
     * @throws IllegalStateException if it is not the player's turn
     * @throws IllegalArgumentException if the battery is invalid or unavailable
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent battery) {
        if (!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        if (battery.getAvailability() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }

        boolean flag = false;
        List<MutablePair<Component, Point>> playerBattery = player.getShip().getComponentType(BatteryComponent.class);
        for (MutablePair<Component, Point> p : playerBattery) {
            BatteryComponent b = (BatteryComponent) p.getKey();
            if (b.equals(battery)) {
                flag = true;
                break;
            }
        }
        if (!flag) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this battery");
        }

        game.processPlayerAction(player.getNickname(), "chooseBattery", () -> {
            boolean found = false;
            for (MutablePair<BatteryComponent, Integer> b : batteries) {
                if (b.getKey().equals(battery)) {
                    if (b.getValue() == b.getKey().getAvailability()) {
                        b.setValue(0);
                    } else {
                        b.setValue(b.getValue() + 1);
                    }
                    found = true;
                    break;
                }
            }
            if (!found) {
                batteries.add(new MutablePair<>(battery, 1));
            }

            game.fireTuiMessage(player.getNickname() + " selected battery for cannon power against pirates");
            game.notifyAllViews("playerAction", player.getNickname(), "chooseBattery", "Battery selection updated");
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseBattery");
    }

    /**
     * Allows the current player to select or deselect a Double Cannon component.
     * 
     * <p>This action is only available to the current player. Double Cannons provide
     * different power based on their function status:
     * <ul>
     *   <li>Function cannons: +2 power each</li>
     *   <li>Non-function cannons: +1 power each</li>
     * </ul>
     * 
     * <p>If the cannon is already selected, it will be removed (toggle behavior).
     * If the cannon is not selected, it will be added to the player's selection.
     * 
     * <p>Cannon selection is validated to ensure it belongs to the player's ship.
     * 
     * @param player the player selecting the double cannon
     * @param cannonComponent the double cannon component to select/deselect
     * @throws IllegalStateException if it is not the player's turn
     * @throws IllegalArgumentException if the cannon is invalid
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannonComponent) {
        if (!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        boolean flag = false;
        List<MutablePair<Component, Point>> playerCannon = player.getShip().getComponentType(DoubleCannon.class);
        for (MutablePair<Component, Point> p : playerCannon) {
            DoubleCannon c = (DoubleCannon) p.getKey();
            if (c.equals(cannonComponent)) {
                flag = true;
                break;
            }
        }
        if (!flag) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this cannon");
        }

        game.processPlayerAction(player.getNickname(), "declareDoubleCannon", () -> {
            boolean found = false;
            for (DoubleCannon d : cannons) {
                if (cannonComponent.equals(d)) {
                    found = true;
                    if (cannonComponent.getFront() == ConnectionType.FUNCTION) {
                        cannonPower -= 2;
                    } else {
                        cannonPower--;
                    }
                    cannons.remove(d);
                    break;
                }
            }
            if (!found) {
                if (cannonComponent.getFront() == ConnectionType.FUNCTION) {
                    cannonPower += 2;
                } else {
                    cannonPower++;
                }
                cannons.add(cannonComponent);
            }

            game.fireTuiMessage(player.getNickname() + " declared double cannon for battle against pirates");
            game.notifyAllViews("playerAction", player.getNickname(), "declareDoubleCannon", "Cannon selection updated");
        });

        game.forceSnapshotUpdate(player.getNickname(), "declareDoubleCannon");
    }

    /**
     * Confirms the cannon power declaration and resolves the combat outcome.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>The number of selected batteries equals the number of selected double cannons</li>
     * </ul>
     * 
     * <p>When confirmed, the final cannon power is calculated including:
     * <ul>
     *   <li>Base single cannon strength</li>
     *   <li>Selected double cannon power</li>
     *   <li>Purple alien bonus (if total power > 0)</li>
     * </ul>
     * 
     * <p>The combat outcome is determined by comparing player power vs enemy power:
     * <ul>
     *   <li><strong>Victory:</strong> Player power > enemy power - encounter advances</li>
     *   <li><strong>Defeat:</strong> Player power < enemy power - player added to defeated list</li>
     *   <li><strong>Tie:</strong> Player power = enemy power - next player decides</li>
     * </ul>
     * 
     * @param player the player confirming their cannon power
     * @throws IllegalStateException if it is not the player's turn or battery/cannon count mismatch
     */
    @Override
    public void ready(Player player) {
        if (!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        int numBatteries = 0;
        for (MutablePair<BatteryComponent, Integer> b : batteries) {
            numBatteries += b.getValue();
        }
        if (numBatteries != cannons.size()) {
            throw new IllegalStateException(player.getNickname() + ", you don't have selected the same number of batteries and Double cannons");
        }

        game.processPlayerAction(player.getNickname(), "confirmCannonPower", () -> {
            for (MutablePair<BatteryComponent, Integer> b : batteries) {
                b.getKey().setAvailable(b.getKey().getAvailability() - b.getValue());
            }

            cannonPower += player.getShip().getSingleCannonStrength();
            if (cannonPower > 0) {
                cannonPower += player.getShip().getPurpleAlien();
            }

            if (cannonPower > cannonPowerEnemy) {
                game.fireTuiMessage(player.getNickname() + " defeated the pirates with cannon power " + cannonPower + "!");
                card.nextState();
            } else if (cannonPower < cannonPowerEnemy) {
                game.fireTuiMessage(player.getNickname() + " was defeated by the pirates (power " + cannonPower + " vs " + cannonPowerEnemy + ")");
                card.addDefeatPlayer(player);
                card.nextPlayer();
            } else {
                game.fireTuiMessage("Tie! Next player will decide the battle outcome.");
                card.nextPlayer();
            }

            game.notifyAllViews("playerAction", player.getNickname(), "confirmCannonPower",
                    player.getNickname() + " declared final cannon power: " + cannonPower);
        });

        game.forceSnapshotUpdate(player.getNickname(), "confirmCannonPower");
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString() {
        return "Declare Cannon Power Pirates";
    }

    /**
     * Populates the game state snapshot with current state information.
     * 
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Pirates card information with current cannon power</li>
     *   <li>Current player and enemy power</li>
     *   <li>Battery and cannon selections</li>
     *   <li>Defeated players list</li>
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
                cardData.getCardSpecificData().put("currentCannonPower", this.cannonPower);
                snapshot.setPiratesCard(cardData);
            }
            snapshot.setDefeatedPlayers(card.getDefeatPlayersNicknames());
            snapshot.setCannonPower(cannonPower);
            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            snapshot.setNeededBatteries(cannons.size());
            snapshot.setBatteryMap(batteries);
            snapshot.setCurrentPlayerIndex(currentPlayer);
            snapshot.setEnemyPower(cannonPowerEnemy);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating DeclareCannonPowerState snapshot: " + e.getMessage());
        }
    }

    /**
     * Gets the index of the current player declaring cannon power.
     * 
     * @return the current player index
     */
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Gets the Player object for the current player declaring cannon power.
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
     * Checks if it is a specific player's turn to declare cannon power.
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
     * Gets a copy of the list of selected batteries and their usage counts.
     * 
     * @return a new ArrayList containing the battery selections
     */
    public List<MutablePair<BatteryComponent, Integer>> getBatteries() {
        return new ArrayList<>(batteries);
    }

    /**
     * Gets a copy of the list of selected double cannons.
     * 
     * @return a new ArrayList containing the cannon selections
     */
    public List<DoubleCannon> getCannons() {
        return new ArrayList<>(cannons);
    }

    /**
     * Gets the current calculated cannon power.
     * 
     * @return the cannon power value
     */
    public double getCannonPower() {
        return cannonPower;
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