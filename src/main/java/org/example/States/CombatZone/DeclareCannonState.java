package org.example.States.CombatZone;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the state where all players must declare their cannon power for Combat Zone encounters.
 * This state handles the cannon power calculation phase where players can select double cannons
 * and batteries to increase their power, then declare themselves ready. The player with the
 * lowest cannon power becomes the weakest player and must face penalties in the specified zone.
 * 
 * <p>In this state, the following actions are allowed:
 * <ul>
 *   <li>Choose battery components to power cannons</li>
 *   <li>Select/deselect double cannons for power bonus</li>
 *   <li>Ready to declare final cannon power</li>
 * </ul>
 * 
 * <p>All other actions are disallowed and will throw IllegalStateException.
 * 
 * <p>This state can be used for both Zone 1 and Zone 3 combat encounters, with the current zone
 * determining which player slot gets assigned the weakest player.
 * 
 */
public class DeclareCannonState extends CombatZoneState {
    /** Map of players to their selected batteries and quantities */
    private final HashMap<Player, List<MutablePair<BatteryComponent, Integer>>> battery;
    /** Map of players to their selected double cannons */
    private final HashMap<Player, List<DoubleCannon>> cannon;
    /** Map of players to their calculated cannon power */
    private final HashMap<Player, Double> power;
    /** List of players who have declared themselves ready */
    public final List<Player> ready;
    /** The current zone number (1 or 3) for this combat encounter */
    private final int currentZone;


    /**
     * Constructs a new DeclareCannonState for the given game, combat zone card, and zone number.
     * Initializes the state with all players and their initial cannon power calculations.
     * Players without double cannons are automatically marked as ready.
     * 
     * @param game the game instance this state belongs to
     * @param card the combat zone card that triggered this state
     * @param currentZone the zone number (1 or 3) for this combat encounter
     * @throws IllegalArgumentException if the game, card, or zone number is invalid
     */
    public DeclareCannonState(Game game, CombatZone card, int currentZone) {
        super(game, card);
        ready = new ArrayList<>();
        cannon = new HashMap<>();
        power = new HashMap<>();
        battery = new HashMap<>();
        this.currentZone = currentZone;

        for(int i = 0; i < game.getRanking().size(); i++) {
            Player player = game.getRanking().get(i).getKey();
            battery.put(player, new ArrayList<>());
            cannon.put(player, new ArrayList<>());
            power.put(player, player.getShip().getSingleCannonStrength());
            if(player.getShip().getComponentType(DoubleCannon.class).isEmpty()){
                ready.add(player);
            }
        }

        if(ready.size() == game.getRanking().size()){
            if(currentZone == 1){
                card.setPlayerOne(getLessCannonPower());
            }else{
                card.setPlayerThree(getLessCannonPower());
            }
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
        return "Declare Cannon";
    }

    /**
     * Populates the game state snapshot with current state information.
     * This includes player data, cannon power information, selected components, and ready status.
     * 
     * @param snapshot the GameStateSnapshot to populate with current state data
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setCombatZoneCard(cardData);
            }

            snapshot.setCurrentZone(getCurrentZone());
            snapshot.setReadyPlayers(getReadyPlayersNicknames());
            snapshot.setPlayerCannonPowers(getPlayerCannonPowersMap());

            Map<String, List<String>> playerCannonsMap = new HashMap<>();
            Map<String, Map<String, Integer>> playerBatteriesMap = new HashMap<>();
            
            for (Player p : game.getPlayers()) {
                List<DoubleCannon> playerCannons = cannon.get(p);
                List<String> cannonNames = new ArrayList<>();
                if (playerCannons != null) {
                    for (DoubleCannon cannon : playerCannons) {
                        cannonNames.add(cannon.getClass().getSimpleName());
                    }
                }
                playerCannonsMap.put(p.getNickname(), cannonNames);

                List<MutablePair<BatteryComponent, Integer>> playerBatteries = battery.get(p);
                Map<String, Integer> batteryMap = new HashMap<>();
                if (playerBatteries != null) {
                    for (MutablePair<BatteryComponent, Integer> batteryPair : playerBatteries) {
                        String batteryName = batteryPair.getKey().getClass().getSimpleName();
                        batteryMap.put(batteryName, batteryPair.getValue());
                    }
                }
                playerBatteriesMap.put(p.getNickname(), batteryMap);
            }
            
            snapshot.setPlayerSelectedCannons(playerCannonsMap);
            snapshot.setPlayerSelectedCannonBatteries(playerBatteriesMap);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);
        } catch (Exception e) {
            System.err.println("Error populating DeclareCannonState snapshot: " + e.getMessage());
        }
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
     * Allows a player to select or deselect a battery component for cannon power.
     * Players cannot modify their selections once they are ready.
     * 
     * @param player the player making the selection
     * @param batteryComponent the battery component to select/deselect
     * @throws IllegalStateException if the player is already ready
     * @throws IllegalArgumentException if the battery component is not valid for the player
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add battery when you are ready");
        }

        boolean flag = false;

        List<MutablePair<Component, Point>> playerBattery = player.getShip().getComponentType(BatteryComponent.class);
        for(MutablePair<Component, Point> p : playerBattery){
            BatteryComponent b = (BatteryComponent) p.getKey();
            if(b.equals(batteryComponent)){
                flag = true;
            }
        }
        if(!flag){
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this battery");
        }

        game.processPlayerAction(player.getNickname(), "chooseBattery", () -> {
            boolean found = false;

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
                    found = true;
                    break;
                }
            }
            if(!found){
                batterys.add(new MutablePair<BatteryComponent, Integer>(batteryComponent, 1));
                game.fireTuiMessage(player.getNickname() + " selected " + batteryComponent.getClass().getSimpleName() + " for cannon power");
            }

            game.notifyAllViews("playerAction", player.getNickname(), "chooseBattery", player.getNickname() + " selected battery for cannon");
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseBattery");
    }

    /**
     * Allows a player to select or deselect a double cannon for power bonus.
     * Players cannot modify their selections once they are ready.
     * 
     * @param player the player making the selection
     * @param cannonComponent the double cannon to select/deselect
     * @throws IllegalArgumentException if the player is already ready or the cannon component is not valid
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannonComponent) {
        if(ready.contains(player)){
            throw new IllegalArgumentException(player.getNickname() + ", you can't add Double Cannon when you are ready");
        }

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
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this cannon");
        }

        game.processPlayerAction(player.getNickname(), "declareDoubleCannon", () -> {
            boolean found = false;
            List<DoubleCannon> cannons = cannon.get(player);
            for(DoubleCannon d: cannons){
                if(cannonComponent.equals(d)){
                    found = true;
                    if(cannonComponent.getFront() == ConnectionType.FUNCTION){
                        power.put(player, power.get(player) - 2);
                        game.fireTuiMessage(player.getNickname() + " deselected functional double cannon (-2 power)");
                    }else{
                        power.put(player, power.get(player) - 1);
                        game.fireTuiMessage(player.getNickname() + " deselected double cannon (-1 power)");
                    }
                    cannons.remove(d);
                    break;
                }
            }
            if(!found){
                if(cannonComponent.getFront() == ConnectionType.FUNCTION){
                    power.put(player, power.get(player) + 2);
                    game.fireTuiMessage(player.getNickname() + " selected functional double cannon (+2 power)");
                }else{
                    power.put(player, power.get(player) + 1);
                    game.fireTuiMessage(player.getNickname() + " selected double cannon (+1 power)");
                }
                cannons.add(cannonComponent);
            }

            game.notifyAllViews("playerAction", player.getNickname(), "declareDoubleCannon", player.getNickname() + " declared double cannon");
        });

        game.forceSnapshotUpdate(player.getNickname(), "declareDoubleCannon");
    }

    /**
     * Allows a player to declare themselves ready with their final cannon power.
     * The player must have selected the same number of batteries as double cannons.
     * When all players are ready, the player with the lowest power becomes the weakest.
     * 
     * @param player the player declaring ready
     * @throws IllegalStateException if the player is already ready or has mismatched batteries/cannons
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
        if(numBatteries != cannon.get(player).size()){
            throw new IllegalStateException(player.getNickname() + ", you don't have selected the same number of batteries and Double cannons");
        }

        game.processPlayerAction(player.getNickname(), "readyForCombat", () -> {
            for(MutablePair<BatteryComponent, Integer> b: battery.get(player)){
                b.getKey().setAvailable(b.getKey().getAvailability() - b.getValue());
            }
            if (power.get(player) > 0) {
                power.put(player, power.get(player) + player.getShip().getPurpleAlien());
            }
            ready.add(player);

            double finalPower = power.get(player);
            game.fireTuiMessage(player.getNickname() + " is ready for combat with " + finalPower + " cannon power!");
            game.notifyAllViews("playerAction", player.getNickname(), "readyForCombat",
                    player.getNickname() + " ready for combat: " + finalPower + " power");

            if(ready.size() == game.getRanking().size()){
                Player weakestPlayer = getLessCannonPower();
                if(currentZone == 1){
                    card.setPlayerOne(weakestPlayer);
                    game.fireTuiMessage("All players ready! " + weakestPlayer.getNickname() + " has lowest power and goes to zone 1!");
                }else{
                    card.setPlayerThree(weakestPlayer);
                    game.fireTuiMessage("All players ready! " + weakestPlayer.getNickname() + " has lowest power and goes to zone 3!");
                }
                card.nextState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "readyForCombat");
    }

    /**
     * Determines the player with the lowest cannon power among all players.
     * 
     * @return the player with the lowest cannon power
     */
    private Player getLessCannonPower() {
        Double min = Double.MAX_VALUE;
        Player result = null;
        for(int i = 0; i<game.getRanking().size(); i++){
            if(min > power.get(game.getRanking().get(i).getKey())){
                min = power.get(game.getRanking().get(i).getKey());
                result = game.getRanking().get(i).getKey();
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
     * Gets the current zone number for this combat encounter.
     * 
     * @return the current zone number (1 or 3)
     */
    public int getCurrentZone() {
        return currentZone;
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
     * Gets the cannon power for a specific player.
     * 
     * @param player the player to get power for
     * @return the player's cannon power, or 0.0 if not found
     */
    public double getPlayerPower(Player player) {
        Double powerValue = power.get(player);
        return powerValue != null ? powerValue.doubleValue() : 0.0;
    }

    /**
     * Gets the selected double cannons for a specific player.
     * 
     * @param player the player to get cannons for
     * @return the list of selected double cannons, or empty list if none
     */
    public List<DoubleCannon> getPlayerCannons(Player player) {
        return cannon.getOrDefault(player, new ArrayList<>());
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
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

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
     * @param doubleEngine the double engine to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {throw new IllegalStateException("Wrong State");}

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
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Returns an empty list of adventure cards.
     * This method is allowed but returns no cards in this state.
     * 
     * @param player the player attempting the action
     * @param deckIndex the index of the deck to pick from
     * @return an empty list of adventure cards
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        return List.of();
    }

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
     * @param idComponent the component ID to rotate
     * @throws IllegalStateException always thrown in this state
     */
    public void shiftClockWise90(Player player, int idComponent) {throw new IllegalStateException("Wrong State");}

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

    /**
     * Gets a map of player nicknames to their cannon powers.
     * 
     * @return a map containing player nicknames and their cannon power values
     */
    public java.util.Map<String, Double> getPlayerCannonPowersMap() {
        java.util.Map<String, Double> map = new java.util.HashMap<>();
        for (Player p : game.getPlayers()) {
            map.put(p.getNickname(), getPlayerPower(p));
        }
        return map;
    }
}
