package org.example.States.CombatZone.ZoneTwo;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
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
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

/**
 * Represents the state where all players in Combat Zone 2 must declare their engine power.
 * This state handles the engine power calculation phase where players can select double engines
 * and batteries to increase their power, then declare themselves ready. The player with the
 * lowest engine power becomes the second weakest player and must face penalties.
 * 
 * <p>In this state, the following actions are allowed:
 * <ul>
 *   <li>Choose battery components to power engines</li>
 *   <li>Select/deselect double engines for power bonus</li>
 *   <li>Ready to declare final engine power</li>
 * </ul>
 * 
 * <p>All other actions are disallowed and will throw IllegalStateException.
 */
public class DeclareEnginePowerState extends CombatZoneState {
    /** Map of players to their selected batteries and quantities */
    public final HashMap<Player, List<MutablePair<BatteryComponent, Integer>>> battery;
    /** Map of players to their selected double engines */
    public final HashMap<Player, List<DoubleEngine>> engine;
    /** Map of players to their calculated engine power */
    public final HashMap<Player, Integer> power;
    /** List of players who have declared themselves ready */
    public final List<Player> ready;

    /**
     * Constructs a new DeclareEnginePowerState for the given game and combat zone card.
     * Initializes the state with all players and their initial engine power calculations.
     * Players without double engines are automatically marked as ready.
     * 
     * @param game the game instance this state belongs to
     * @param card the combat zone card that triggered this state
     * @throws IllegalArgumentException if the game or card is null
     */
    public DeclareEnginePowerState(Game game, CombatZone card) {
        super(game, card);
        ready = new ArrayList<>();
        engine = new HashMap<>();
        power = new HashMap<>();
        battery = new HashMap<>();
        for(int i = 0; i<game.getRanking().size(); i++) {
            Player player = game.getRanking().get(i).getKey();
            power.put(player, player.getShip().getSingleEngineStrength());
            engine.put(player, new ArrayList<>());
            battery.put(player, new ArrayList<>());
            if(player.getShip().getComponentType(DoubleEngine.class).isEmpty()){
                if (power.get(player) > 0) {
                    power.put(player, power.get(player) + player.getShip().getBrownAlien());
                }
                ready.add(player);
            }
        }
        if (ready.size() == game.getRanking().size()) {
            card.setPlayerTwo(getLessEnginePower());
            card.nextState();
        }
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Declare Engine Power";
    }

    /**
     * Populates the game state snapshot with current state information.
     * This includes player data, engine power information, selected components, and ready status.
     * 
     * @param snapshot the GameStateSnapshot to populate with current state data
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        try {
            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setCombatZoneCard(cardData);
            }
            snapshot.setCurrentZone(2);

            List<String> readyPlayersList = new ArrayList<>();
            for (Player p : ready) {
                readyPlayersList.add(p.getNickname());
            }
            snapshot.setReadyPlayers(readyPlayersList);

            Map<String, Double> enginePowerMap = new HashMap<>();
            Map<String, List<String>> selectedEnginesMap = new HashMap<>();
            Map<String, Map<String, Integer>> selectedBatteriesMap = new HashMap<>();

            for (Player p : game.getPlayers()) {
                Integer powerValue = power.get(p);
                if (powerValue != null) {
                    enginePowerMap.put(p.getNickname(), powerValue.doubleValue());
                }

                List<DoubleEngine> playerEngines = engine.get(p);
                if (playerEngines != null) {
                    List<String> engineNames = new ArrayList<>();
                    for (DoubleEngine de : playerEngines) {
                        engineNames.add(de.getClass().getSimpleName());
                    }
                    selectedEnginesMap.put(p.getNickname(), engineNames);
                }

                List<MutablePair<BatteryComponent, Integer>> playerBatteries = battery.get(p);
                if (playerBatteries != null) {
                    Map<String, Integer> batteryInfo = new HashMap<>();
                    for (MutablePair<BatteryComponent, Integer> pair : playerBatteries) {
                        batteryInfo.put(pair.getKey().getClass().getSimpleName(), pair.getValue());
                    }
                    selectedBatteriesMap.put(p.getNickname(), batteryInfo);
                }
            }
            
            snapshot.setPlayerEnginePowers(enginePowerMap);
            snapshot.setPlayerSelectedEngines(selectedEnginesMap);
            snapshot.setPlayerSelectedBatteries(selectedBatteriesMap);

        } catch (Exception e) {
            System.err.println("SERVER: Error populating DeclareEnginePowerState snapshot: " + e.getMessage());
        }
    }

    /**
     * Allows a player to select or deselect a battery component for engine power.
     * Players cannot modify their selections once they are ready.
     * 
     * @param player the player making the selection
     * @param batteryComponent the battery component to select/deselect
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
     * Allows a player to select or deselect a double engine for power bonus.
     * Players cannot modify their selections once they are ready.
     * 
     * @param player the player making the selection
     * @param engineComponent the double engine to select/deselect
     * @throws IllegalStateException if the player is already ready
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add Double Engine when you are ready");
        }

        game.processPlayerAction(player.getNickname(), "chooseDoubleEngine", () -> {
            boolean flag = false;
            List<DoubleEngine> engines = engine.get(player);
            for(DoubleEngine d: engines){
                if(engineComponent.equals(d)){
                    flag = true;
                    power.put(player, power.get(player) - 2);
                    engines.remove(d);
                    game.fireTuiMessage(player.getNickname() + " deselected double engine (-2 power)");
                    break;
                }
            }
            if(!flag){
                power.put(player, power.get(player) + 2);
                engines.add(engineComponent);
                game.fireTuiMessage(player.getNickname() + " selected double engine (+2 power)");
            }
            game.notifyAllViews("playerAction", player.getNickname(), "chooseDoubleEngine",
                    player.getNickname() + " toggled double engine");
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseDoubleEngine");
    }

    /**
     * Allows a player to declare themselves ready with their final engine power.
     * The player must have selected the same number of batteries as double engines.
     * When all players are ready, the player with the lowest power becomes the second weakest.
     * 
     * @param player the player declaring ready
     * @throws IllegalStateException if the player is already ready or has mismatched batteries/engines
     */
    @Override
    public void ready(Player player) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you are already ready");
        }
        int numBatteries = 0;
        for(MutablePair<BatteryComponent, Integer> b: battery.get(player)){
            numBatteries += b.getValue();
        }
        if(numBatteries != engine.get(player).size()){
            throw new IllegalStateException(player.getNickname() + ", you don't have selected the same number of batteries and Double engines");
        }

        game.processPlayerAction(player.getNickname(), "readyForSpeed", () -> {
            for(MutablePair<BatteryComponent, Integer> b: battery.get(player)){
                b.getKey().setAvailable(b.getKey().getAvailability() - b.getValue());
            }

            if (power.get(player) > 0) {
                power.put(player, power.get(player) + player.getShip().getBrownAlien());
            }
            ready.add(player);

            int finalPower = power.get(player);
            game.fireTuiMessage(player.getNickname() + " is ready for speed phase with " + finalPower + " engine power!");
            game.notifyAllViews("playerAction", player.getNickname(), "readyForSpeed",
                    player.getNickname() + " ready for speed: " + finalPower + " power");

            if(ready.size() == game.getRanking().size()){
                Player slowestPlayer = getLessEnginePower();
                card.setPlayerTwo(slowestPlayer);
                game.fireTuiMessage("All players ready! " + slowestPlayer.getNickname() + " has lowest speed and goes to zone 2!");
                card.nextState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "readyForSpeed");
    }

    /**
     * Determines the player with the lowest engine power among all players.
     * 
     * @return the player with the lowest engine power
     */
    private Player getLessEnginePower() {
        int min = Integer.MAX_VALUE;
        Player result = null;

        for(int i = 0; i < game.getRanking().size(); i++){
            Player player = game.getRanking().get(i).getKey();
            int currentPower = power.get(player);
            if(currentPower < min){
                min = currentPower;
                result = player;
            }
        }
        return result;
    }

    /**
     * Gets the combat zone card associated with this state.
     * 
     * @return the combat zone card
     */
    public CombatZone getCard() {
        return card;
    }

    /**
     * Checks if a player has declared themselves ready.
     * 
     * @param player the player to check
     * @return true if the player is ready, false otherwise
     */
    public boolean isPlayerReady(Player player) {
        return ready.contains(player);
    }

    /**
     * Gets a copy of the list of ready players.
     * 
     * @return a copy of the ready players list
     */
    public List<Player> getReadyPlayers() {
        return new ArrayList<>(ready);
    }

    /**
     * Gets the engine power for a specific player.
     * 
     * @param player the player to get power for
     * @return the player's engine power, or 0 if not found
     */
    public int getPlayerPower(Player player) {
        return power.getOrDefault(player, 0);
    }

    /**
     * Gets the selected double engines for a specific player.
     * 
     * @param player the player to get engines for
     * @return the list of selected double engines, or empty list if none
     */
    public List<DoubleEngine> getPlayerEngines(Player player) {
        return engine.getOrDefault(player, new ArrayList<>());
    }

    /**
     * Gets the selected batteries for a specific player.
     * 
     * @param player the player to get batteries for
     * @return the list of selected batteries and quantities, or empty list if none
     */
    public List<MutablePair<BatteryComponent, Integer>> getPlayerBatteries(Player player) {
        return battery.getOrDefault(player, new ArrayList<>());
    }

    /**
     * Checks if a player can still perform actions (not ready yet).
     * 
     * @param player the player to check
     * @return true if the player can act, false if they are ready
     */
    public boolean canPlayerAct(Player player) {
        return !ready.contains(player);
    }

    /**
     * Gets the total number of players who are ready.
     * 
     * @return the number of ready players
     */
    public int getTotalPlayersReady() {
        return ready.size();
    }

    /**
     * Gets the total number of players in the game.
     * 
     * @return the total number of players
     */
    public int getTotalPlayers() {
        return game.getRanking().size();
    }

    /**
     * Checks if all players have declared themselves ready.
     * 
     * @return true if all players are ready, false otherwise
     */
    public boolean allPlayersReady() {
        return ready.size() == game.getRanking().size();
    }

    /**
     * Checks if a player has double engines on their ship.
     * 
     * @param player the player to check
     * @return true if the player has double engines, false otherwise
     */
    public boolean hasDoubleEngines(Player player) {
        return !player.getShip().getComponentType(DoubleEngine.class).isEmpty();
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param playerName the name of the player to view
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param choice the choice of ship part
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param color the color of cargo to add
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param battery the battery component to activate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param cabin the cabin to add astronaut to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param indexOfPlanet the index of the planet to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param cannon the double cannon to declare
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param position the position to finish ship at
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param deckIndex the index of the deck to pick from
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to remove astronaut from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param battery the battery to remove
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param color the color of cargo to remove
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param index the index of the booked component to take
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param index the index of the uncovered component to take
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Gets a list of nicknames of players who are ready.
     * 
     * @return a list of player nicknames who are ready
     */
    public List<String> getReadyPlayersNicknames() {
        List<String> nicks = new ArrayList<>();
        for (Player p : ready) nicks.add(p.getNickname());
        return nicks;
    }
}
