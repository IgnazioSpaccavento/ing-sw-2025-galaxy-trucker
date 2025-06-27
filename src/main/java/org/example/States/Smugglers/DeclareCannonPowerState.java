package org.example.States.Smugglers;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Smugglers;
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
 * State representing the cannon power declaration phase in a Smugglers encounter.
 * 
 * <p>In this state, players must strategically allocate their ship's resources
 * to maximize cannon power for combat against the smugglers. The cannon power phase involves:
 * <ul>
 *   <li>Battery component selection and allocation</li>
 *   <li>Double cannon declaration and power calculation</li>
 *   <li>Combat power comparison with enemy strength</li>
 *   <li>Victory/defeat determination and state progression</li>
 * </ul>
 * 
 * <p>The cannon power mechanism works as follows:
 * <ol>
 *   <li>Players select batteries to power their cannons</li>
 *   <li>Players declare which double cannons to use in combat</li>
 *   <li>Total cannon power is calculated including ship bonuses</li>
 *   <li>Power is compared against enemy strength to determine outcome</li>
 *   <li>Victory advances to spoils phase, defeat applies penalties</li>
 * </ol>
 * 
 * <p>This state represents the tactical combat phase where players must
 * optimize their ship's offensive capabilities against a known enemy strength.
 * Unlike other encounter types, smuggler combat can result in both victory
 * rewards and defeat penalties.
 * 
 * 
 */
public class DeclareCannonPowerState extends SmugglersState {
    /** Property change support for notifying listeners of state changes */
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    /** Reference to the Smugglers card that created this state */
    private final Smugglers card;
    /** Enemy cannon power that must be exceeded for victory */
    private final int cannonPowerEnemy;
    /** Index of the current player making their declaration */
    private final int currentPlayer;
    /** Current total cannon power calculated from all sources */
    private double cannonPower;
    /** List of selected batteries with their allocated power */
    private final List<MutablePair<BatteryComponent, Integer>> batteries = new ArrayList<>();
    /** List of declared double cannons for combat */
    private final List<DoubleCannon> cannons = new ArrayList<>();

    /**
     * Constructs a new DeclareCannonPowerState for the given game and parameters.
     * Initializes the state with combat parameters and property change support.
     * 
     * @param game the game instance this state belongs to
     * @param card the Smugglers card that created this state
     * @param currentPlayer the index of the current player making the declaration
     * @param cannonPowerEnemy the enemy cannon power that must be exceeded
     * @throws IllegalArgumentException if any parameter is null or invalid
     */
    public DeclareCannonPowerState(Game game, Smugglers card, int currentPlayer, int cannonPowerEnemy) {
        super(game);
        this.card = card;
        this.cannonPowerEnemy = cannonPowerEnemy;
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
     * Allows the current player to select a battery component for cannon power.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>The battery has available power</li>
     *   <li>The battery belongs to the player's ship</li>
     * </ul>
     * 
     * <p>Battery selection works as follows:
     * <ul>
     *   <li>Each battery can be selected multiple times up to its availability</li>
     *   <li>Selecting a battery toggles its allocation (add/remove)</li>
     *   <li>Battery power must match the number of declared cannons</li>
     *   <li>Only batteries from the player's ship can be selected</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * @param player the player selecting the battery
     * @param battery the battery component to select
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if battery has no availability or doesn't belong to player's ship
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent battery) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        if(battery.getAvailability() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }

        boolean flag = false;

        List<MutablePair<Component, Point>> playerBattery = player.getShip().getComponentType(BatteryComponent.class);
        for(MutablePair<Component, Point> p : playerBattery){
            BatteryComponent b = (BatteryComponent) p.getKey();
            if (b.equals(battery)) {
                flag = true;
                break;
            }
        }
        if(!flag){
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this battery");
        }

        game.processPlayerAction(player.getNickname(), "chooseBattery", () -> {
            boolean found = false;
            for(MutablePair<BatteryComponent, Integer> b: batteries){
                if(b.getKey().equals(battery)){
                    if(b.getValue() == b.getKey().getAvailability()){
                        b.setValue(0);
                    }else{
                        b.setValue(b.getValue() + 1);
                    }
                    found = true;
                    break;
                }
            }
            if(!found){
                batteries.add(new MutablePair<>(battery, 1));
            }
            game.fireTuiMessage(player.getNickname() + " selected battery for cannon power");
            game.notifyAllViews("playerAction", player.getNickname(), "chooseBattery", "Battery selection updated");
        });
        game.forceSnapshotUpdate(player.getNickname(), "chooseBattery");
        support.firePropertyChange("batteryChosen", null, battery);
    }

    /**
     * Allows the current player to declare a double cannon for combat.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>The cannon belongs to the player's ship</li>
     * </ul>
     * 
     * <p>Cannon declaration works as follows:
     * <ul>
     *   <li>Each cannon can be toggled on/off for combat</li>
     *   <li>Function-connected cannons provide 2 power, others provide 1</li>
     *   <li>The number of cannons must match the number of battery allocations</li>
     *   <li>Only cannons from the player's ship can be declared</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * @param player the player declaring the cannon
     * @param cannonComponent the double cannon to declare
     * @throws IllegalStateException if it's not the player's turn
     * @throws IllegalArgumentException if cannon doesn't belong to player's ship
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannonComponent) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        boolean flag = false;
        List<MutablePair<Component, Point>> playerCannon = player.getShip().getComponentType(DoubleCannon.class);
        for(MutablePair<Component, Point> p : playerCannon){
            DoubleCannon c = (DoubleCannon) p.getKey();
            if(c.equals(cannonComponent)){
                flag = true;
                break;
            }
        }
        if(!flag){
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this battery");
        }

        game.processPlayerAction(player.getNickname(), "declareDoubleCannon", () -> {
            boolean found = false;
            for(DoubleCannon d: cannons){
                if(cannonComponent.equals(d)){
                    found = true;
                    if(cannonComponent.getFront() == ConnectionType.FUNCTION){
                        cannonPower -= 2;
                    }else{
                        cannonPower--;
                    }
                    cannons.remove(d);
                    break;
                }
            }
            if(!found){
                if(cannonComponent.getFront() == ConnectionType.FUNCTION){
                    cannonPower += 2;
                }else{
                    cannonPower++;
                }
                cannons.add(cannonComponent);
            }

            game.fireTuiMessage(player.getNickname() + " declared double cannon for battle");
            game.notifyAllViews("playerAction", player.getNickname(), "declareDoubleCannon", "Cannon selection updated");
        });

        game.forceSnapshotUpdate(player.getNickname(), "declareDoubleCannon");
        support.firePropertyChange("cannonDeclared", null, cannonComponent);
    }

    /**
     * Confirms the current player's cannon power declaration and resolves combat.
     * 
     * <p>This action is only available to the current player when:
     * <ul>
     *   <li>It is the player's turn</li>
     *   <li>The number of battery allocations matches the number of declared cannons</li>
     * </ul>
     * 
     * <p>Combat resolution works as follows:
     * <ul>
     *   <li>Battery availability is reduced based on allocations</li>
     *   <li>Final cannon power includes ship bonuses (single cannons, purple alien)</li>
     *   <li>Power is compared against enemy strength</li>
     *   <li>Victory advances to spoils phase, defeat applies penalties</li>
     *   <li>Ties allow the next player to decide the outcome</li>
     *   <li>Property change notification is sent</li>
     * </ul>
     * 
     * @param player the player confirming their cannon power
     * @throws IllegalStateException if it's not the player's turn or battery/cannon counts don't match
     */
    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] DeclareCannonPowerState.ready called for " + player.getNickname());
        System.out.println("[SERVER] cannons.size() = " + cannons.size() + ", batteries.size() = " + batteries.size());
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        int numBatteries = 0;
        for(MutablePair<BatteryComponent, Integer> b: batteries){
            numBatteries += b.getValue();
        }
        if(numBatteries != cannons.size()){
            throw new IllegalStateException(player.getNickname() + ", you don't have selected the same number of batteries and Double cannons");
        }
        try {
            game.processPlayerAction(player.getNickname(), "confirmCannonPower", () -> {
                for(MutablePair<BatteryComponent, Integer> b: batteries){
                    b.getKey().setAvailable(b.getKey().getAvailability() - b.getValue());
                }
                cannonPower += player.getShip().getSingleCannonStrength();
                if (cannonPower > 0) {
                    cannonPower += player.getShip().getPurpleAlien();
                }

                if (cannonPower > cannonPowerEnemy) {
                    card.setDefeat(1);
                    game.fireTuiMessage(player.getNickname() + " defeated the smugglers with cannon power " + cannonPower + "!");
                    System.out.println("[SERVER] Calling card.nextState() with defeat=1");
                    card.nextState();
                    System.out.println("[SERVER] card.nextState() called, new state: " + game.getCurrState().stateToString());
                } else if (cannonPower < cannonPowerEnemy) {
                    card.setDefeat(0);
                    game.fireTuiMessage(player.getNickname() + " was defeated by the smugglers (power " + cannonPower + " vs " + cannonPowerEnemy + ")");
                    System.out.println("[SERVER] Calling card.nextState() with defeat=0");
                    card.nextState();
                    System.out.println("[SERVER] card.nextState() called, new state: " + game.getCurrState().stateToString());
                } else {
                    game.fireTuiMessage("Tie! Next player will decide the battle outcome.");
                    System.out.println("[SERVER] Calling card.nextPlayer() for tie");
                    card.nextPlayer();
                    System.out.println("[SERVER] card.nextPlayer() called, new state: " + game.getCurrState().stateToString());
                }

                game.notifyAllViews("playerAction", player.getNickname(), "confirmCannonPower",
                        player.getNickname() + " declared final cannon power: " + cannonPower);
            });
        } catch (Exception e) {
            System.out.println("[SERVER] Exception during processPlayerAction in ready: " + e.getMessage());
            System.out.println("Error populating DeclareCannonPowerState snapshot: " + e.getMessage());
            throw e;
        }
        game.forceSnapshotUpdate(player.getNickname(), "confirmCannonPower");
        support.firePropertyChange("cannonPowerDeclared", null, player);
    }

    /**
     * Gets the current total cannon power.
     * 
     * @return the current cannon power value
     */
    public double getCannonPower() {
        return cannonPower;
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Declare Cannon Power Smugglers";
    }

    /**
     * Populates the game state snapshot with current state information.
     * 
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Smugglers card information with current cannon power</li>
     *   <li>Current player making their declaration</li>
     *   <li>Battery allocations and enemy power</li>
     *   <li>Last action player tracking</li>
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
            Player currentPlayerObj = getCurrentPlayerObject();
            if (currentPlayerObj != null) {
                snapshot.setLastActionPlayer(currentPlayerObj.getNickname());
            }
            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                cardData.getCardSpecificData().put("currentCannonPower", this.cannonPower);
                snapshot.setSmugglersCard(cardData);
            }
            snapshot.setCannonPower(cannonPower);
            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            snapshot.setCurrentPlayerIndex(currentPlayer);
            snapshot.setEnemyPower(cannonPowerEnemy);
            snapshot.setNeededBatteries(cannons.size());
            snapshot.setBatteryMap(batteries);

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
     * Gets the Player object for the current player making their declaration.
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
