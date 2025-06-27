package org.example.States.CombatZone.ZoneThree;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Dimension;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

/**
 * Represents the state where the weakest player in Combat Zone 3 must defend against cannon fire attacks.
 * This state handles the defense mechanism where players can use shields or take damage to ship components.
 * The player must roll dice to determine defense effectiveness and can activate shields to block attacks.
 * 
 * <p>In this state, the following actions are allowed:
 * <ul>
 *   <li>Throw dice for defense (only the weakest player)</li>
 *   <li>Activate shield to block cannon fire (only the weakest player)</li>
 *   <li>Choose which ship part to lose when hit (only the weakest player)</li>
 * </ul>
 * 
 * <p>All other actions are disallowed and will throw IllegalStateException.
 */
public class DefendCannonFireState extends CombatZoneState {
    /** The player with the weakest ship who must defend against cannon fire */
    private final Player playerWeak;
    /** List of cannon fire attacks that need to be defended against */
    private final List<CannonFire> cannonFireList;
    /** The current cannon fire attack being processed */
    private CannonFire current;
    /** The dice roll result for defense (-1 if not rolled yet) */
    public int dices;
    /** List of ship parts that can be chosen for removal when hit */
    private List<List<Point>> shipPart;
    /** Flag indicating if the player needs to choose a ship part to lose */
    private boolean chooseShipPart = false;
    /** List of players who have completed their actions */
    private final List<Player> readyPlayers = new ArrayList<>();

    /**
     * Constructs a new DefendCannonFireState for the given game and combat zone card.
     * Initializes the state with the weakest player and the list of cannon fire attacks.
     * 
     * @param game the game instance this state belongs to
     * @param card the combat zone card that triggered this state
     * @throws IllegalArgumentException if the combat zone card is null or has no cannon fire attacks
     */
    public DefendCannonFireState(Game game, CombatZone card) {
        super(game, card);
        this.playerWeak = card.getPlayerThree();
        cannonFireList = card.getCannonFire();
        current = cannonFireList.getFirst();
        dices = -1;
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Defend Cannon Fire";
    }

    /**
     * Populates the game state snapshot with current state information.
     * This includes player data, cannon fire information, dice results, and ship part choices.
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

            snapshot.setWeakPlayer(playerWeak != null ? playerWeak.getNickname() : null);
            snapshot.setDices(dices);
            snapshot.setChooseShipPart(chooseShipPart);
            snapshot.setShipParts(shipPart);
            if (current != null) {
                snapshot.setCurrentCannonFireDirection(current.getDirection().getDirection());
                snapshot.setCurrentCannonFireDimension(current.getDimension().getDim());
            }
            snapshot.setIsPlayerTurn(false);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating DefendCannonFireState snapshot: " + e.getMessage());
        }
    }

    /**
     * Activates a shield to block the current cannon fire attack.
     * Only the weakest player can activate shields, and only if they have rolled dice and have shields available.
     * 
     * @param player the player attempting to activate the shield
     * @param batteryComponent the battery component used to power the shield
     * @throws IllegalArgumentException if the player is not the weakest player, dice haven't been rolled, 
     *         or the battery component is not available
     * @throws IllegalStateException if the player needs to choose a ship part first
     */
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        if(!playerWeak.equals(player)){
            throw new IllegalArgumentException(player.getNickname() + ", you can't activate your shield now.");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if(dices == -1){
            throw new IllegalArgumentException(player.getNickname() + ", you can't activate your shield now.");
        }
        if(batteryComponent.getAvailability() == 0) {
            throw new IllegalArgumentException(player.getNickname() + " wrong battery component.");
        }

        game.processPlayerAction(player.getNickname(), "activateShield", () -> {
            batteryComponent.removeBattery();
            cannonFireList.removeFirst();

            game.fireTuiMessage(player.getNickname() + " activated shield to block cannon fire!");
            game.notifyAllViews("playerAction", player.getNickname(), "activateShield",
                    player.getNickname() + " blocked cannon fire with shield");

            if(cannonFireList.isEmpty()){
                game.fireTuiMessage("All cannon fires defended! Zone 3 penalty complete.");
                card.nextState();
            } else {
                current = cannonFireList.getFirst();
                game.fireTuiMessage("Next cannon fire incoming...");
            }

            Random rand = new Random();
            dices = rand.nextInt(6) + 1;
        });

        game.forceSnapshotUpdate(player.getNickname(), "activateShield");
    }

    /**
     * Allows the weakest player to throw dice for defense against cannon fire.
     * The dice result determines the effectiveness of the defense.
     * 
     * @param player the player throwing the dice
     * @throws IllegalArgumentException if the player is not the weakest player
     * @throws IllegalStateException if the player needs to choose a ship part first or if no cannon fires remain
     */
    @Override
    public void throwDices(Player player){
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't throw dices now.");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if(cannonFireList.isEmpty()) {
            throw new IllegalStateException("No more cannon fires to defend against.");
        }

        game.processPlayerAction(player.getNickname(), "throwDicesDefense", () -> {
            dices = playerWeak.throwDices();
            game.fireTuiMessage(player.getNickname() + " rolled " + dices + " for cannon fire defense!");
            game.notifyAllViews("playerAction", player.getNickname(), "throwDicesDefense",
                    player.getNickname() + " rolled " + dices + " for defense");

            nextCannonFire();
        });

        game.forceSnapshotUpdate(player.getNickname(), "throwDicesDefense");
    }

    /**
     * Processes the next cannon fire attack based on the current dice roll and shield availability.
     * Determines if the attack hits the ship and if the player needs to choose which part to lose.
     */
    private void nextCannonFire() {
        while(current.getDimension() == Dimension.BIG || !hasShield()){
            Point p = playerWeak.getShip().getVulnerableComponent(dices, current.getDirection());
            if(p != null){
                if(playerWeak.getShip().getComponent(p.x, p.y).getConnectionType(current.getDirection()) != ConnectionType.SMOOTH || current.getDimension() == Dimension.BIG){
                    shipPart = playerWeak.getShip().loseComponent(p.x, p.y);
                    if (shipPart != null) {
                        chooseShipPart = true;
                        game.fireTuiMessage("Cannon fire hit! You must choose which part of the ship to lose!");
                        return;
                    }
                }
            }
            cannonFireList.removeFirst();
            if(cannonFireList.isEmpty()){
                game.fireTuiMessage("All cannon fires defended! Zone 3 penalty complete.");
                card.nextState();
                return;
            } else {
                current = cannonFireList.getFirst();
            }
        }
        dices = -1;
    }

    /**
     * Checks if the weakest player has a shield available to block the current cannon fire direction.
     * 
     * @return true if a shield is available in the cannon fire direction, false otherwise
     */
    private boolean hasShield() {
        boolean res = false;
        List<MutablePair<Component, Point>> listShield = playerWeak.getShip().getComponentType(Shield.class);
        for(MutablePair<Component, Point> pair : listShield){
            Shield shield = (Shield) pair.getKey();
            int cannonFireDir = current.getDirection().getDirection();
            if (shield.getDir1() == cannonFireDir || shield.getDir2() == cannonFireDir) {
                res = true;
                break;
            }
        }
        return res;
    }

    /**
     * Allows the player to choose which part of the ship to lose when hit by cannon fire.
     * Only available when the player needs to make this choice.
     * 
     * @param player the player making the choice
     * @param choice the index of the ship part to lose
     * @throws IllegalStateException if the player doesn't need to choose a ship part
     * @throws IllegalArgumentException if the choice index is invalid
     */
    @Override
    public void choosePartShip(Player player, int choice) {
        if (!chooseShipPart) {
            throw new IllegalStateException("You don't have to choose a part of the ship now!");
        }
        if (choice < 0 || choice >= shipPart.size()) {
            throw new IllegalArgumentException("Index of the choice invalid");
        }

        game.processPlayerAction(player.getNickname(), "chooseShipPart", () -> {
            player.getShip().choosePart(shipPart.get(choice));
            chooseShipPart = false;

            game.fireTuiMessage(player.getNickname() + " lost a ship component to cannon fire!");
            game.notifyAllViews("playerAction", player.getNickname(), "chooseShipPart",
                    player.getNickname() + " lost ship component to cannon fire");

            cannonFireList.removeFirst();
            if(cannonFireList.isEmpty()){
                game.fireTuiMessage("All cannon fires defended! Zone 3 penalty complete.");
                card.nextState();
            } else {
                current = cannonFireList.getFirst();
                dices = -1;
                game.fireTuiMessage("Next cannon fire incoming...");
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseShipPart");
    }

    /**
     * Checks if the player can use a shield to block the current cannon fire.
     * 
     * @return true if the player can use a shield (has rolled dice, has shield, and cannon fire is not big), false otherwise
     */
    public boolean canUseShield() {
        return dices != -1 && hasShield() && current.getDimension() != Dimension.BIG;
    }

    /**
     * Checks if the player needs to throw dice for defense.
     * 
     * @return true if dice need to be thrown (not thrown yet, not choosing ship part, and cannon fires remain), false otherwise
     */
    public boolean needsDiceThrow() {
        return dices == -1 && !chooseShipPart && !cannonFireList.isEmpty();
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
     * @param cabin the cabin to add astronaut to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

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
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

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
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @param indexOfPlanet the index of the planet to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State");
    }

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
    public AdventureCard drawCard(Player player) {
        throw new IllegalStateException("Wrong State");
    }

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
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
    }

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
    public void putComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void ready(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void shiftClockWise90(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Disallowed action in this state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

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
     * @param index the index of the uncovered component to take
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Gets the current zone number for this combat zone state.
     * 
     * @return the current zone number
     */
    public int getCurrentZone() { return card.getCurrentZone(); }
    
    /**
     * Gets a list of nicknames of players who are ready.
     * 
     * @return a list of player nicknames who are ready
     */
    public List<String> getReadyPlayersNicknames() {
        List<String> nicks = new ArrayList<>();
        for (Player p : readyPlayers) nicks.add(p.getNickname());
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

    /**
     * Gets the power value for a specific player.
     * 
     * @param p the player to get power for
     * @return the player's power value (always 0.0 in this implementation)
     */
    private double getPlayerPower(Player p) { return 0.0; }
}
