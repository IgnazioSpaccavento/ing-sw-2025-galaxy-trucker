package org.example.States.OpenSpace;

import java.awt.Color;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.OpenSpace;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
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
 * State representing the engine activation phase in an Open Space encounter.
 * 
 * <p>In this state, players must coordinate to activate their ship engines for group movement.
 * The engine activation process involves:
 * <ul>
 *   <li>Selecting Double Engine components to increase movement power</li>
 *   <li>Choosing Battery components to power the selected engines</li>
 *   <li>Balancing the number of batteries with the number of double engines</li>
 *   <li>Calculating final movement power including single engine strength and brown alien bonuses</li>
 *   <li>Coordinating readiness among all players for synchronized movement</li>
 * </ul>
 * 
 * <p>The engine activation mechanism works as follows:
 * <ol>
 *   <li>Players start with their ship's base single engine strength</li>
 *   <li>Players can add/remove Double Engine components (+2 power each)</li>
 *   <li>For each Double Engine, players must select exactly one Battery component</li>
 *   <li>Players with brown aliens get additional power if their total power > 0</li>
 *   <li>Players with zero or negative power are eliminated from the encounter</li>
 *   <li>All players must signal readiness before group movement occurs</li>
 * </ol>
 * 
 * <p>This state is part of the Open Space adventure card sequence and represents
 * the coordination phase where players must work together to ensure successful
 * space navigation while managing their resources efficiently.
 */
public class ActivateEngineState extends OpenSpaceState{
    /** Reference to the OpenSpace card that created this state */
    private final OpenSpace card;
    /** Map tracking each player's selected batteries and their usage count */
    private final HashMap<Player, List<MutablePair<BatteryComponent, Integer>>> battery;
    /** Map tracking each player's selected double engine components */
    private final HashMap<Player, List<DoubleEngine>> engine;
    /** Map tracking each player's calculated movement power */
    private final HashMap<Player, Integer> power;
    /** List of players who have signaled readiness */
    private final List<Player> ready;
    /** Property change support for notifying listeners of state changes */
    private final PropertyChangeSupport propertyChangeSupport;

    /**
     * Constructs a new ActivateEngineState for the given game and card.
     * Initializes the state with player tracking maps and sets up initial power values.
     * 
     * @param game the game instance this state belongs to
     * @param card the OpenSpace card that created this state
     * @throws IllegalArgumentException if any parameter is null
     */
    public ActivateEngineState(Game game, OpenSpace card){
        super(game);
        this.card = card;
        this.propertyChangeSupport = new PropertyChangeSupport(this);
        ready = new ArrayList<>();
        engine = new HashMap<>();
        power = new HashMap<>();
        battery = new HashMap<>();
        for(int i = 0; i < game.getRanking().size(); i++) {
            Player player = game.getRanking().get(i).getKey();
            power.put(player, player.getShip().getSingleEngineStrength());
            engine.put(player, new ArrayList<>());
            battery.put(player, new ArrayList<>());
        }
    }

    /**
     * Allows a player to select or deselect a Double Engine component.
     * 
     * <p>This action is only available when the player is not ready. Double Engines
     * provide +2 movement power each and require a corresponding battery selection.
     * 
     * <p>If the engine is already selected, it will be removed (toggle behavior).
     * If the engine is not selected, it will be added to the player's selection.
     * 
     * @param player the player selecting the double engine
     * @param engineComponent the double engine component to select/deselect
     * @throws IllegalStateException if the player is already ready
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add Double Engine when you are ready");
        }

        game.processPlayerAction(player.getNickname(), "chooseDoubleEngine", () -> {
            boolean found = false;
            List<DoubleEngine> engines = engine.get(player);
            for (DoubleEngine d : engines) {
                if (engineComponent.equals(d)) {
                    found = true;
                    power.put(player, power.get(player) - 2);
                    engines.remove(d);
                    break;
                }
            }
            if (!found) {
                power.put(player, power.get(player) + 2);
                engines.add(engineComponent);
            }
            game.fireTuiMessage(player.getNickname() + " modified double engine selection - Power: " + power.get(player));
            game.notifyAllViews("playerAction", player.getNickname(), "chooseDoubleEngine", "Engine selection updated");
            propertyChangeSupport.firePropertyChange("engineSelection", null, player.getNickname());
        });
        game.forceSnapshotUpdate(player.getNickname(), "chooseDoubleEngine");
    }

    /**
     * Allows a player to select a Battery component to power their engines.
     * 
     * <p>This action is only available when the player is not ready. Each battery
     * can be selected multiple times to power multiple engines.
     * 
     * <p>The battery selection tracks usage count, allowing players to use the same
     * battery component multiple times if needed.
     * 
     * @param player the player selecting the battery
     * @param batteryComponent the battery component to select
     * @throws IllegalStateException if the player is already ready
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add battery when you are ready");
        }

        game.processPlayerAction(player.getNickname(), "chooseBattery", () -> {
            boolean flag = false;
            List<MutablePair<BatteryComponent, Integer>> batterys = battery.get(player);
            for(MutablePair<BatteryComponent, Integer> b: batterys){
                if(b.getKey().equals(batteryComponent)){
                    if(b.getValue() == b.getKey().getAvailability()){
                        b.setValue(0);
                        game.fireTuiMessage(player.getNickname() + " removed all batteries from " + batteryComponent.getClass().getSimpleName());
                    }else{
                        b.setValue(b.getValue() + 1);
                        game.fireTuiMessage(player.getNickname() + " added battery to " + batteryComponent.getClass().getSimpleName());
                    }
                    flag = true;
                    break;
                }
            }
            if(!flag){
                batterys.add(new MutablePair<>(batteryComponent, 1));
                game.fireTuiMessage(player.getNickname() + " selected " + batteryComponent.getClass().getSimpleName() + " for engine power");
            }
            game.notifyAllViews("playerAction", player.getNickname(), "chooseBattery",
                    player.getNickname() + " selected battery for engine");
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseBattery");
    }

    /**
     * Marks a player as ready for engine activation and calculates final movement power.
     * 
     * <p>When a player calls ready:
     * <ul>
     *   <li>Player cannot already be ready</li>
     *   <li>The number of selected batteries must equal the number of selected double engines</li>
     *   <li>Final power is calculated including brown alien bonuses</li>
     *   <li>Players with zero or negative power are eliminated</li>
     * </ul>
     * 
     * <p>If all players become ready, the group movement is executed and the state advances.
     * 
     * @param player the player marking themselves as ready
     * @throws IllegalStateException if player is already ready or battery/engine count mismatch
     */
    @Override
    public void ready(Player player) {
        if(ready.contains(player))
            throw new IllegalStateException("Already ready!");
        int numBatteries = 0;
        for(MutablePair<BatteryComponent, Integer> b: battery.get(player)){
            numBatteries += b.getValue();
        }
        if(numBatteries != engine.get(player).size()){
            throw new IllegalStateException(player.getNickname() + ", you don't have selected the same number of batteries and Double cannons");
        }
        for(MutablePair<BatteryComponent, Integer> b: battery.get(player)){
            for(int i = 0; i < b.getValue(); i++) {
                b.getKey().removeBattery();
            }
        }

        game.processPlayerAction(player.getNickname(), "readyEngineActivation", () -> {
            if (power.get(player) > 0) {
                power.put(player, power.get(player) + player.getShip().getBrownAlien());
            } else {
                card.addEliminatedPlayer(player);
            }
            ready.add(player);

            game.fireTuiMessage(player.getNickname() + " is ready with engine power: " + power.get(player));

            game.notifyAllViews("playerAction", player.getNickname(), "readyEngineActivation", player.getNickname() + " ready with power " + power.get(player));
            propertyChangeSupport.firePropertyChange("playerReady", null, player.getNickname());

            if (ready.size() == game.getRanking().size()) {
                finishEngineActivation();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "readyEngineActivation");
    }

    /**
     * Completes the engine activation phase by executing group movement.
     * 
     * <p>This method is called when all players are ready. It:
     * <ol>
     *   <li>Collects the movement power from all players</li>
     *   <li>Executes group movement using the calculated power values</li>
     *   <li>Advances to the next state in the Open Space encounter</li>
     * </ol>
     * 
     * <p>Players who were eliminated (zero or negative power) do not contribute
     * to the group movement but the encounter continues.
     */
    private void finishEngineActivation() {
        List<Integer> steps = new ArrayList<>();
        for (int i = 0; i < game.getRanking().size(); i++) {
            steps.add(power.get(game.getRanking().get(i).getKey()));
        }

        game.stepForwardGroup(steps);
        game.fireTuiMessage("All players ready! Moving forward with engine power!");
        card.nextState();
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString() {
        return "Activate Engine";
    }

    /**
     * Populates the game state snapshot with current state information.
     * 
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Open Space card information</li>
     *   <li>Engine power calculations for each player</li>
     *   <li>Ready player status</li>
     *   <li>Eliminated players list</li>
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
                snapshot.setOpenSpaceCard(cardData);
            }

            snapshot.setEnginePowerMap(power);

            List<String> readyPlayerNames = new ArrayList<>();
            for (Player player : ready) {
                readyPlayerNames.add(player.getNickname());
            }
            snapshot.setReadyPlayers(readyPlayerNames);

            HashMap<String, Integer> enginePowerByName = new HashMap<>();
            for (Map.Entry<Player, Integer> entry : power.entrySet()) {
                enginePowerByName.put(entry.getKey().getNickname(), entry.getValue());
            }
            snapshot.setEnginePowerByName(enginePowerByName);

            List<String> eliminated = new ArrayList<>();
            assert card != null;
            for(Player p : card.getEliminatedPlayers()){
                eliminated.add(p.getNickname());
            }
            snapshot.setEliminatedPlayers(eliminated);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating ActivateEngineState snapshot: " + e.getMessage());
        }
    }

    /**
     * Gets a copy of the list of ready players.
     * 
     * @return a new ArrayList containing all ready players
     */
    public List<Player> getReady() {
        return new ArrayList<>(ready);
    }

    /**
     * Gets a copy of the power map for all players.
     * 
     * @return a new HashMap containing player power values
     */
    public HashMap<Player, Integer> getPower() {
        return new HashMap<>(power);
    }

    /**
     * Gets a copy of the engine selection map for all players.
     * 
     * @return a new HashMap containing player engine selections
     */
    public HashMap<Player, List<DoubleEngine>> getEngine() {
        return new HashMap<>(engine);
    }

    /**
     * Gets a copy of the battery selection map for all players.
     * 
     * @return a new HashMap containing player battery selections
     */
    public HashMap<Player, List<MutablePair<BatteryComponent, Integer>>> getBattery() {
        return new HashMap<>(battery);
    }

    /**
     * Gets the OpenSpace card associated with this state.
     * 
     * @return the OpenSpace card
     */
    public OpenSpace getCard() {
        return card;
    }

    /**
     * Checks if a specific player is ready.
     * 
     * @param player the player to check
     * @return true if the player is ready, false otherwise
     */
    public boolean isPlayerReady(Player player) {
        return ready.contains(player);
    }

    /**
     * Gets the current power value for a specific player.
     * 
     * @param player the player to get power for
     * @return the player's power value, or 0 if not found
     */
    public int getPlayerPower(Player player) {
        return power.getOrDefault(player, 0);
    }

    /**
     * Gets a copy of the double engine selections for a specific player.
     * 
     * @param player the player to get engines for
     * @return a new ArrayList containing the player's selected engines
     */
    public List<DoubleEngine> getPlayerEngines(Player player) {
        return new ArrayList<>(engine.getOrDefault(player, new ArrayList<>()));
    }

    /**
     * Gets a copy of the battery selections for a specific player.
     * 
     * @param player the player to get batteries for
     * @return a new ArrayList containing the player's selected batteries
     */
    public List<MutablePair<BatteryComponent, Integer>> getPlayerBatteries(Player player) {
        return new ArrayList<>(battery.getOrDefault(player, new ArrayList<>()));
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
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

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