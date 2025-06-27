package org.example.States.Pirates;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

/**
 * State representing the small cannon fire phase in a Pirates encounter.
 *
 * <p>In this state, defeated players must face the consequences of their failed
 * pirate battle by taking small cannon fire damage. Unlike big cannon fire, small
 * cannon fire can be blocked by shield components. The small cannon fire phase involves:
 * <ul>
 *   <li>Dice rolling by the first defeated player to determine impact location</li>
 *   <li>Shield activation using battery power to block cannon fire</li>
 *   <li>Component destruction for players without shields or who choose not to use them</li>
 *   <li>Ship part selection for players whose components are destroyed</li>
 *   <li>Confirmation of damage by all defeated players</li>
 * </ul>
 *
 * <p>The small cannon fire mechanism works as follows:
 * <ol>
 *   <li>Only the first defeated player can throw dice to determine impact location</li>
 *   <li>Players with shields can activate them using battery power to block damage</li>
 *   <li>Players without shields or who choose not to use them take component damage</li>
 *   <li>If a component is hit, it is destroyed and player must choose a ship part to keep</li>
 *   <li>All defeated players must confirm they have taken their damage</li>
 *   <li>Once all confirmations are received, the pirate encounter ends</li>
 * </ol>
 *
 * <p>This state represents the consequence phase of a pirate encounter where players
 * who failed to defeat the pirates must suffer damage, but have the option to use
 * shields for protection.
 *
 *
 */
public class SmallCannonFireState extends PiratesState{
    /** Reference to the Pirates card that created this state */
    private final Pirates card;
    /** The index of the current player (unused in this state) */
    private final int currentPlayer;
    /** The small cannon fire attack that will be executed */
    private final CannonFire cannonFire;
    /** List of all cannon fires from the original card */
    private final List<CannonFire> allCannonFires;
    /** List of ship parts that can be chosen when a component is destroyed */
    private List<List<Point>> shipPart;
    /** Flag indicating if a player needs to choose a ship part */
    private boolean chooseShipPart = false;
    /** List of players who have confirmed taking cannon fire damage */
    private final List<Player> readyPlayers = new ArrayList<>();
    /** Map tracking which players have activated their shields */
    private HashMap<Player, Boolean> hasShield;

    /** The result of the dice roll for cannon fire targeting */
    int diceResult;
    /** Flag indicating if dice still need to be thrown */
    boolean needsThrown = true;

    /**
     * Constructs a new SmallCannonFireState for the given game, card, current player, and cannon fire.
     *
     * @param game the game instance this state belongs to
     * @param card the Pirates card that created this state
     * @param currentPlayer the index of the current player (unused in this state)
     * @param cannonFire the small cannon fire attack to be executed
     * @throws IllegalArgumentException if any parameter is null
     */
    public SmallCannonFireState(Game game, Pirates card, int currentPlayer, CannonFire cannonFire) {
        super(game);
        this.game = game;
        this.card = card;
        this.currentPlayer = currentPlayer;
        this.cannonFire = cannonFire;
        this.allCannonFires = card.getAllCannonFires();
        hasShield = new HashMap<>();
    }

    /**
     * Allows the first defeated player to throw dice to determine cannon fire impact location.
     *
     * <p>This action is only available to the first defeated player and can only
     * be performed once per cannon fire phase.
     *
     * @param player the player throwing the dice
     * @throws IllegalStateException if player is not the first defeated player, dice already thrown,
     *         or player needs to choose a ship part
     */
    @Override
    public void throwDices(Player player){
        if (!player.equals(card.getDefeatedPlayers().getFirst())) {
            throw new IllegalStateException("It's not your turn to throw dice!");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (!needsThrown) {
            throw new IllegalStateException("Dice already thrown!");
        }

        game.processPlayerAction(player.getNickname(), "throwDices", () -> {
            diceResult = player.throwDices();
            card.setDices(diceResult);
            needsThrown = false;

            game.fireTuiMessage(player.getNickname() + " rolled: " + diceResult);
            game.notifyAllViews("playerAction", player.getNickname(), "throwDices",
                    "Dice thrown: " + diceResult);
        });
    }

    /**
     * Allows a defeated player to accept cannon fire damage without using a shield.
     *
     * <p>This action is only available to defeated players who:
     * <ul>
     *   <li>Are in the defeated players list</li>
     *   <li>Are not choosing a ship part</li>
     *   <li>Have dice thrown</li>
     * </ul>
     *
     * <p>When a player passes, they accept the cannon fire damage and are marked as ready.
     *
     * @param player the player accepting cannon fire damage
     * @throws IllegalStateException if player is not defeated, needs to choose a ship part,
     *         or dice haven't been thrown
     */
    @Override
    public void pass(Player player){
        if (!card.getDefeatedPlayers().contains(player)) {
            throw new IllegalStateException("You are not in the defeated players!");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (needsThrown) {
            throw new IllegalStateException("Dice must be thrown first!");
        }

        game.processPlayerAction(player.getNickname(), "pass", () -> {
            readyPlayers.add(player);
            game.fireTuiMessage(player.getNickname() + " accepted the cannon fire damage!");
            game.notifyAllViews("playerAction", player.getNickname(), "pass", "Accepted cannon fire damage");
        });
    }

    /**
     * Allows a defeated player to activate a shield using battery power to block cannon fire.
     *
     * <p>This action is only available to defeated players who:
     * <ul>
     *   <li>Are in the defeated players list</li>
     *   <li>Are not choosing a ship part</li>
     *   <li>Have dice thrown</li>
     *   <li>Have a shield component facing the cannon fire direction</li>
     *   <li>Have a battery with availability > 0</li>
     * </ul>
     *
     * <p>When activated, the battery is consumed and the player is protected from cannon fire damage.
     *
     * @param player the player activating the shield
     * @param battery the battery component to use for shield activation
     * @throws IllegalStateException if player is not defeated, needs to choose a ship part,
     *         or dice haven't been thrown
     * @throws IllegalArgumentException if battery is empty or player doesn't have a shield
     *         in the right direction
     */
    @Override
    public void activate(Player player, BatteryComponent battery) {
        if (!card.getDefeatedPlayers().contains(player)) {
            throw new IllegalStateException("You are not in the defeated players!");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (needsThrown) {
            throw new IllegalStateException("Dice must be thrown first!");
        }

        if(battery.getAvailability() == 0){
            throw new IllegalArgumentException("Battery is empty!");
        }

        List<MutablePair<Component, Point>> listShield = player.getShip().getComponentType(Shield.class);
        for(MutablePair<Component, Point> pair : listShield){
            Shield shield = (Shield) pair.getKey();
            if (shield.getDir1() == cannonFire.getDirection().getDirection() || shield.getDir2() == cannonFire.getDirection().getDirection()) {
                hasShield.put(player, true);
                break;
            }
        }
        if (!hasShield.get(player)) {
            throw new IllegalArgumentException(player.getNickname() + "You don't have a shield in the right direction");
        }

        game.processPlayerAction(player.getNickname(), "activateShield", () -> {
            battery.removeBattery();
            game.fireTuiMessage(player.getNickname() + " activated shield to deflect the cannon fire!");
            game.notifyAllViews("playerAction", player.getNickname(), "activateShield", "Shield activated - cannon fire deflected");
        });
    }

    /**
     * Allows a player to choose which ship part to keep when a component is destroyed.
     *
     * <p>This action is only available when:
     * <ul>
     *   <li>The player needs to choose a ship part</li>
     *   <li>The choice index is valid</li>
     * </ul>
     *
     * <p>The chosen ship part is permanently removed from the player's ship.
     *
     * @param player the player choosing the ship part
     * @param choice the index of the ship part to keep
     * @throws IllegalStateException if player doesn't need to choose a ship part
     * @throws IllegalArgumentException if the choice index is invalid
     */
    @Override
    public void choosePartShip(Player player, int choice) {
        if (!chooseShipPart) {
            throw new IllegalStateException("You don't have to choose a part of the ship now!");
        }
        if (shipPart == null || choice < 0 || choice >= shipPart.size()) {
            throw new IllegalArgumentException("index of the choice invalid");
        }
        game.processPlayerAction(player.getNickname(), "choosePartShip", () -> {
            player.getShip().choosePart(shipPart.get(choice));
            chooseShipPart = false;

            game.fireTuiMessage(player.getNickname() + " chose ship part " + choice + " successfully!");
            game.notifyAllViews("playerAction", player.getNickname(), "choosePartShip", "Ship part " + choice + " chosen");
        });
    }

    /**
     * Marks a defeated player as ready, confirming they have taken their cannon fire damage.
     *
     * <p>This action is only available to defeated players who:
     * <ul>
     *   <li>Are in the defeated players list</li>
     *   <li>Are not already ready</li>
     *   <li>Are not choosing a ship part</li>
     * </ul>
     *
     * <p>If all defeated players become ready, the cannon fire attack is executed
     * against players without shields and the pirate encounter ends.
     *
     * @param player the player confirming they have taken damage
     * @throws IllegalStateException if player is not defeated, already ready,
     *         or needs to choose a ship part
     */
    @Override
    public void ready(Player player) {
        if (!card.getDefeatedPlayers().contains(player)) {
            throw new IllegalStateException("You are not in the defeated players!");
        }

        if (readyPlayers.contains(player)) {
            throw new IllegalStateException("You're already ready!");
        }

        if (needsThrown) {
            throw new IllegalStateException("Dice must be thrown first!");
        }

        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship first!");
        }

        game.processPlayerAction(player.getNickname(), "ready", () -> {
            readyPlayers.add(player);

            game.fireTuiMessage("✅ " + player.getNickname() + " confirmed cannon fire damage!");
            game.notifyAllViews("playerAction", player.getNickname(), "ready",
                    player.getNickname() + " confirmed damage");

            if (readyPlayers.size() == card.getDefeatedPlayers().size()) {
                for (Player defeatedPlayer : card.getDefeatedPlayers()) {
                    if (!hasShield.containsKey(defeatedPlayer)) {
                        performCannonAttack(defeatedPlayer);
                    }
                }
                game.fireTuiMessage("🎯 All players have confirmed the cannon fire damage. Pirates attack completed!");
                card.nextState();
            }
        });
    }

    /**
     * Returns a string representation of this state.
     *
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Small Cannon Fire";
    }

    /**
     * Populates the game state snapshot with current state information.
     *
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Pirates card information</li>
     *   <li>Current player and cannon fire details</li>
     *   <li>Dice results and ship part choices</li>
     *   <li>Ready player status</li>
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
                Pirates fullCard = new Pirates(
                    card.getCannonStrength(),
                    card.getCredit(),
                    allCannonFires,
                    card.getLostDays(),
                    card.getId(),
                    card.getLevel()
                );
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(fullCard);
                snapshot.setPiratesCard(cardData);
            }

            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            snapshot.setNeedsDiceThrow(needsThrown);
            snapshot.setDices(diceResult);
            snapshot.setChooseShipPart(chooseShipPart);
            snapshot.setCurrentCannonFireDimension(cannonFire.getDimension().getDim());
            snapshot.setCurrentCannonFireDirection(cannonFire.getDirection().getDirection());

            List<String> readyPlayerNames = new ArrayList<>();
            for (Player player : readyPlayers) {
                readyPlayerNames.add(player.getNickname());
            }
            snapshot.setReadyPlayers(readyPlayerNames);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = new PlayerShipData();
                playerData.setPlayerNickname(player.getNickname());
                playerData.setPlayerColor(getColorString(player.getColor()));
                playerData.setCredit(player.getCredit());
                if (player.getShip() != null) {
                    playerData.setNumAstronaut(player.getShip().getNumAstronaut());
                    playerData.setExposedConnectors(player.getShip().getExposedConnectors());
                }
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating SmallCannonFireState snapshot: " + e.getMessage());
        }
    }

    /**
     * Handles the destruction of a component and ship part selection.
     *
     * <p>This method:
     * <ol>
     *   <li>Destroys the component at the specified location</li>
     *   <li>If the component destruction affects ship parts, requires player choice</li>
     *   <li>Notifies the player of the destruction and next required action</li>
     * </ol>
     *
     * @param player the player whose component was destroyed
     * @param line the x-coordinate of the destroyed component
     * @param column the y-coordinate of the destroyed component
     */
    private void handleComponentDestruction(Player player, int line, int column) {
        shipPart = player.getShip().loseComponent(line, column);
        if (shipPart != null) {
            chooseShipPart = true;
            game.fireTuiMessage(player.getNickname() + " - Component destroyed at (" + line + "," + column +
                    ")! Choose a ship part to keep!");
        } else {
            game.fireTuiMessage(player.getNickname() + " - Component at (" + line + "," + column +
                    ") was destroyed!");
        }
    }

    /**
     * Performs a small cannon attack against a specific player.
     *
     * <p>This method:
     * <ol>
     *   <li>Finds the vulnerable component at the dice result location</li>
     *   <li>Destroys the component if found</li>
     *   <li>Requires the player to choose a ship part if component is destroyed</li>
     * </ol>
     *
     * <p>Small cannon fire is less destructive than big cannon fire but can still
     * cause component destruction and ship part loss.
     *
     * @param player the player to attack
     */
    private void performCannonAttack(Player player) {
        Point vulnerablePoint = player.getShip().getVulnerableComponent(diceResult, cannonFire.getDirection());

        if (vulnerablePoint != null) {
            handleComponentDestruction(player, vulnerablePoint.x, vulnerablePoint.y);
        } else {
            game.fireTuiMessage("Small cannon fire missed! No component hit at position " + diceResult +
                    " from " + cannonFire.getDirection());
        }
    }

    /**
     * Gets a copy of the list of ready players.
     *
     * @return a new ArrayList containing all ready players
     */
    public List<Player> getReadyPlayers() {
        return new ArrayList<>(readyPlayers);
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
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

}
