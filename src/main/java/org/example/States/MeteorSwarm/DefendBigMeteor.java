package org.example.States.MeteorSwarm;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.AdventureCard.MeteorSwarm;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.Ship.Ship;

/**
 * State representing the defense phase against big meteors in a Meteor Swarm encounter.
 *
 * <p>In this state, players must defend against larger, more dangerous meteors that can only be
 * blocked by active cannon fire. Unlike small meteors, big meteors cannot be blocked by:
 * <ul>
 *   <li>Ship components with smooth connections</li>
 *   <li>Shield components</li>
 *   <li>Empty spaces</li>
 * </ul>
 *
 * <p>The defense mechanism works as follows:
 * <ol>
 *   <li>Dice are thrown to determine meteor impact location</li>
 *   <li>Each player's ship is checked for cannon defense (function connections)</li>
 *   <li>Players with cannons facing the meteor direction are automatically defended</li>
 *   <li>Players with batteries can choose to activate additional defense</li>
 *   <li>Undefended players must take damage and choose ship parts to lose</li>
 *   <li>All players must signal readiness before proceeding</li>
 * </ol>
 *
 * <p>This state is part of the Meteor Swarm adventure card sequence and represents
 * the second phase of meteor defense, focusing on larger, more destructive threats
 * that require active weapon systems to defeat.
 *
 */
public class DefendBigMeteor extends MeteorSwarmState{
    /** The direction from which the meteor is approaching */
    private final Direction direction;
    /** Reference to the MeteorSwarm card that created this state */
    private final MeteorSwarm card;
    /** The dice result used for meteor impact calculation */
    private int diceResult;
    /** Variable coordinate for meteor impact location */
    private int variable;
    /** The list of all meteors in the encounter */
    private final List<Meteor> allMeteors;

    /**
     * Constructs a new DefendBigMeteor state for the given game, direction, and card.
     * Initializes the state with the meteor direction and sets up ship part tracking.
     *
     * @param game the game instance this state belongs to
     * @param direction the direction from which the meteor is approaching
     * @param card the MeteorSwarm card that created this state
     * @throws IllegalArgumentException if any parameter is null
     */
    public DefendBigMeteor(Game game, Direction direction, MeteorSwarm card){
        super(game);
        this.direction = direction;
        this.card = card;
        this.allMeteors = card != null ? card.getAllMeteors() : new ArrayList<>();
        for(int i = 0; i < game.getNumPlayers(); i++){
            shipPart.add(i, null);
            chooseShipPart.add(false);
        }
    }

    /**
     * Marks a player as ready for the big meteor defense phase.
     *
     * <p>When a player calls ready:
     * <ul>
     *   <li>Dice must have been thrown first</li>
     *   <li>Player cannot already be ready</li>
     *   <li>Player cannot be in the middle of choosing a ship part</li>
     * </ul>
     *
     * <p>If all players become ready, the meteor impact is resolved and damage is applied
     * to undefended players, potentially requiring them to choose ship parts to lose.
     *
     * @param player the player marking themselves as ready
     * @throws IllegalStateException if dice haven't been thrown, player is already ready,
     *         or player needs to choose a ship part
     */
    @Override
    public void ready(Player player) {
        int playerIndex = game.getPlayerIndex(player);
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if (getReady().get(playerIndex) == 1)
            throw new IllegalStateException("Already ready");
        if (chooseShipPart.get(playerIndex)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }

        game.processPlayerAction(player.getNickname(), "readyBigMeteorDefense", () -> {
            setReady(playerIndex);
            if (allReady()) {
                boolean flag = true;
                for (int i = 0; i < getReadySize(); i++) {
                    Player currentPlayer = game.getRanking().get(i).getKey();
                    if (getDefended(i) == 0 || getDefended(i) == 2) {
                        if (direction.getDirection() % 2 == 0) {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(variable, diceResult);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.set(i, true);
                                flag = false;
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        } else {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(variable, diceResult);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.set(i, true);
                                flag = false;
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        }
                    }
                }
                if(flag && card != null)
                    card.nextState();
            }

            game.fireTuiMessage(player.getNickname() + " is ready for big meteor defense!");
            game.notifyAllViews("playerAction", player.getNickname(), "readyBigMeteorDefense",
                    player.getNickname() + " ready for meteor defense");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });
        game.forceSnapshotUpdate(player.getNickname(), "readyBigMeteorDefense");
    }

    /**
     * Allows a player to decline using their battery and take meteor damage instead.
     *
     * <p>This action is only available to players who:
     * <ul>
     *   <li>Have dice thrown</li>
     *   <li>Are not already ready</li>
     *   <li>Are not choosing a ship part</li>
     *   <li>Have a defense status of 2 (can defend with battery)</li>
     *   <li>Have used a battery component</li>
     * </ul>
     *
     * <p>When a player passes, their used battery component is restored and they
     * take meteor damage, potentially requiring them to choose ship parts to lose.
     *
     * @param player the player choosing to take damage instead of using battery
     * @throws IllegalStateException if dice haven't been thrown, player is already ready,
     *         player needs to choose a ship part, or player cannot pass
     */
    @Override
    public void pass(Player player){
        int playerIndex = game.getPlayerIndex(player);
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if (getDefended(playerIndex) != 2 || getUsedComponent(player) == null)
            throw new IllegalStateException("You don't have to pass!");
        if (chooseShipPart.get(playerIndex))
            throw new IllegalStateException("You have to choose a part of the ship now!");

        game.processPlayerAction(player.getNickname(), "passBatteryUse", () -> {
            BatteryComponent usedComponent = getUsedComponent(player);
            int oldAvailability = usedComponent.getAvailability();
            usedComponent.setAvailable(oldAvailability + 1);
            getListUsedComponent().remove(playerIndex);

            setDefended(playerIndex, 2);

            setReady(playerIndex);
            if (allReady()) {
                boolean flag = true;
                for (int i = 0; i < getReadySize(); i++) {
                    Player currentPlayer = game.getRanking().get(i).getKey();
                    if (getDefended(i) == 0 || getDefended(i) == 2) {
                        if (direction.getDirection() % 2 == 0) {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(variable, diceResult);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.set(i, true);
                                flag = false;
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        } else {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(variable, diceResult);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.set(i, true);
                                flag = false;
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        }
                    }
                }
                if(flag && card != null)
                    card.nextState();
            }
            game.fireTuiMessage(player.getNickname() + " decided not to use the battery for meteor defense");
            game.notifyAllViews("playerAction", player.getNickname(), "passBatteryUse", "Battery use declined");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "passBatteryUse");
    }

    /**
     * Activates a battery component for additional meteor defense.
     *
     * <p>This action is only available when:
     * <ul>
     *   <li>Dice have been thrown</li>
     *   <li>Player has a defense status of 2 (can defend with battery)</li>
     *   <li>Battery component has availability > 0</li>
     *   <li>Player is not choosing a ship part</li>
     * </ul>
     *
     * <p>When activated, the battery is consumed and recorded for potential restoration
     * if the player later chooses to pass.
     *
     * @param player the player activating the battery
     * @param batteryComponent the battery component to use for defense
     * @throws IllegalStateException if dice haven't been thrown, player cannot defend,
     *         battery is unavailable, or player needs to choose a ship part
     */
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        int playerIndex = game.getPlayerIndex(player);
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if (getDefended(playerIndex) != 2)
            throw new IllegalStateException("Not your time to choose");
        if (!(batteryComponent.getAvailability() > 0))
            throw new IllegalStateException("Not enough batteries");
        if (chooseShipPart.get(playerIndex)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }

        game.processPlayerAction(player.getNickname(), "activateBatteryDefense", () -> {
            setUsedComponent(player, batteryComponent);
            batteryComponent.removeBattery();

            game.fireTuiMessage(player.getNickname() + " activated battery for meteor defense!");
            game.notifyAllViews("playerAction", player.getNickname(), "activateBatteryDefense", "Battery activated for defense");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "activateBatteryDefense");
    }

    /**
     * Initializes the big meteor defense phase by calculating dice results and determining
     * each player's defense status.
     *
     * <p>This method:
     * <ol>
     *   <li>Initializes defense tracking lists</li>
     *   <li>Calculates dice results for meteor impact</li>
     *   <li>Checks each player's ship for cannon defense (function connections)</li>
     *   <li>Determines if players can use battery defense</li>
     *   <li>Marks undefended players for damage</li>
     * </ol>
     *
     * <p>The defense calculation varies based on the meteor direction and checks for:
     * <ul>
     *   <li>Single cannons with function connections facing the meteor</li>
     *   <li>Double cannons with function connections facing the meteor</li>
     *   <li>Level 2 game rules that allow adjacent cannon positions</li>
     *   <li>Empty spaces that provide no defense</li>
     * </ul>
     */
    public void start(){
        initDefended();
        initReady();
        initUsedComponent();

        Point diceResultPoint = getDiceResult();
        diceResult = diceResultPoint.x + diceResultPoint.y;

        for(int i = 0; i < game.getRanking().size(); i++){
            Player currentPlayer = game.getRanking().get(i).getKey();
            Ship ship = currentPlayer.getShip();
            List<MutablePair<Component, Point>> listSingleCannon = ship.getComponentType(SingleCannon.class);
            List<MutablePair<Component, Point>> listDoubleCannon = ship.getComponentType(DoubleCannon.class);

            boolean defended = false;
            switch(direction.getDirection()){
                case 0:
                    for (MutablePair<Component, Point> componentPointMutablePair : listSingleCannon) {
                        Point coordinates = componentPointMutablePair.getValue();
                        SingleCannon cannon = (SingleCannon) componentPointMutablePair.getKey();
                        if (cannon.getFront() == FUNCTION && coordinates.y == diceResult) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                    }
                    if(!defended){
                        for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                            Point coordinates = componentPointMutablePair.getValue();
                            DoubleCannon doubleCannon = (DoubleCannon) componentPointMutablePair.getKey();
                            if (doubleCannon.getFront() == FUNCTION && coordinates.y == diceResult) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    int emptyCount = 0;
                    if(!defended)
                        for(int j = 4; j < 11; j++)
                            if (ship.getComponent(j, diceResult).getId() == -1 && ship.getComponent(j, diceResult).getId() == -2)
                                emptyCount++;

                    if(emptyCount != 7 && !defended){
                        setDefended(i, 0);
                        List<List<Point>> broken = ship.loseComponent(variable, diceResult);
                        shipPart.set(i, broken);
                        if (broken != null) {
                            chooseShipPart.set(i, true);
                            game.fireTuiMessage("You have to choose a part of the ship!");
                        }
                    }
                    break;

                case 1:
                    for (MutablePair<Component, Point> componentPointMutablePair : listSingleCannon) {
                        Point coordinates = componentPointMutablePair.getValue();
                        SingleCannon cannon = (SingleCannon) componentPointMutablePair.getKey();
                        if (cannon.getRight() == FUNCTION && coordinates.x == diceResult) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                        if (game.getLevel() == 2 && cannon.getRight() == FUNCTION && (coordinates.x == diceResult - 1 || coordinates.x == diceResult + 1)) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                    }
                    if(!defended){
                        for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                            Point coordinates = componentPointMutablePair.getValue();
                            DoubleCannon doubleCannon = (DoubleCannon) componentPointMutablePair.getKey();
                            if (doubleCannon.getRight() == FUNCTION && coordinates.x == diceResult) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                            if (game.getLevel() == 2 && doubleCannon.getRight() == FUNCTION && (coordinates.x == diceResult - 1 || coordinates.x == diceResult + 1)) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    emptyCount = 0;
                    if(!defended)
                        for(int j = 10; j > 4; j--)
                            if (ship.getComponent(diceResult, j).getId() == -1 && ship.getComponent(diceResult, j).getId() == -2)
                                emptyCount++;

                    if(emptyCount != 5 && !defended){
                        setDefended(i, 0);
                        List<List<Point>> broken = ship.loseComponent(diceResult, variable);
                        shipPart.set(i, broken);
                        if (broken != null) {
                            chooseShipPart.set(i, true);
                            game.fireTuiMessage("You have to choose a part of the ship!");
                        }
                    }
                    break;
                case 2:
                    for (MutablePair<Component, Point> componentPointMutablePair : listSingleCannon) {
                        Point coordinates = componentPointMutablePair.getValue();
                        SingleCannon cannon = (SingleCannon) componentPointMutablePair.getKey();
                        if (cannon.getBack() == FUNCTION && coordinates.y == diceResult) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                    }
                    if(!defended) {
                        for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                            Point coordinates = componentPointMutablePair.getValue();
                            DoubleCannon doubleCannon = (DoubleCannon) componentPointMutablePair.getKey();
                            if (doubleCannon.getBack() == FUNCTION && coordinates.y == diceResult) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    emptyCount = 0;
                    if(!defended)
                        for(int j = 10; j > 4; j--)
                            if (ship.getComponent(j, diceResult).getId() == -1 && ship.getComponent(j, diceResult).getId()== -2)
                                emptyCount++;
                    if(emptyCount != 5 && !defended){
                        setDefended(i, 0);
                        List<List<Point>> broken = ship.loseComponent(variable, diceResult);
                        shipPart.set(i, broken);
                        if (broken != null) {
                            chooseShipPart.set(i, true);
                            game.fireTuiMessage("You have to choose a part of the ship!");
                        }
                    }
                    break;

                case 3:
                    for (MutablePair<Component, Point> componentPointMutablePair : listSingleCannon) {
                        Point coordinates = componentPointMutablePair.getValue();
                        SingleCannon cannon = (SingleCannon) componentPointMutablePair.getKey();
                        if (cannon.getLeft() == FUNCTION && coordinates.x == diceResult) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                        if (game.getLevel() == 2 && cannon.getLeft() == FUNCTION && (coordinates.x == diceResult - 1 || coordinates.x == diceResult + 1)) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                    }
                    if(!defended) {
                        for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                            Point coordinates = componentPointMutablePair.getValue();
                            DoubleCannon doubleCannon = (DoubleCannon) componentPointMutablePair.getKey();
                            if (doubleCannon.getLeft() == FUNCTION && coordinates.x == diceResult) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                            if (game.getLevel() == 2 && doubleCannon.getLeft() == FUNCTION && (coordinates.x == diceResult - 1 || coordinates.x == diceResult + 1)) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    emptyCount = 0;
                    if(!defended)
                        for(int j = 4; j < 10; j++)
                            if (ship.getComponent(diceResult, j).getId() == -1 && ship.getComponent(diceResult, j).getId() == -2)
                                emptyCount++;
                    if(emptyCount != 5 && !defended){
                        setDefended(i, 0);
                        List<List<Point>> broken = ship.loseComponent(diceResult, variable);
                        shipPart.set(i, broken);
                        if (broken != null) {
                            chooseShipPart.set(i, true);
                            game.fireTuiMessage("You have to choose a part of the ship!");
                        }
                    }
                    break;
            }
        }
    }

    /**
     * Allows a player to choose which ship part to sacrifice when taking meteor damage.
     *
     * <p>This action is only available when:
     * <ul>
     *   <li>The player needs to choose a ship part</li>
     *   <li>The choice index is valid</li>
     * </ul>
     *
     * <p>The chosen ship part is permanently removed from the player's ship.
     * If all players have finished choosing parts and are ready, the state advances.
     *
     * @param player the player choosing the ship part
     * @param choice the index of the ship part to sacrifice
     * @throws IllegalStateException if player doesn't need to choose a ship part
     * @throws IllegalArgumentException if the choice index is invalid
     */
    @Override
    public void choosePartShip(Player player, int choice) {
        int playerIndex = game.getPlayerIndex(player);
        if (!chooseShipPart.get(playerIndex))
            throw new IllegalStateException("You don't have to choose a part of the ship now!");
        if (choice < 0 || choice >= shipPart.size())
            throw new IllegalArgumentException("Index of the choice invalid");

        game.processPlayerAction(player.getNickname(), "choosePartShip", () -> {
            player.getShip().choosePart(shipPart.get(playerIndex).get(choice));
            chooseShipPart.set(playerIndex, false);

            boolean flag = true;
            for(Boolean b : chooseShipPart)
                if (b) {
                    flag = false;
                    break;
                }

            if(allReady() && flag && card != null)
                card.nextState();
            game.fireTuiMessage("Part of the ship choose successfully!");

            game.notifyAllViews("playerAction", player.getNickname(), "choosePartShip",
                    "Ship part " + choice + " chosen");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "choosePartShip");
    }

    /**
     * Allows the first player to throw dice to determine meteor impact location.
     *
     * <p>This action is only available to the first player in the ranking and can only
     * be performed once per meteor encounter.
     *
     * @param player the player throwing the dice
     * @throws IllegalStateException if player is not the first player or dice have already been thrown
     */
    @Override
    public void throwDices(Player player) {
        String firstPlayer = game.getRanking().getFirst().getKey().getNickname();
        if(!allowedToChoose(player, 0))
            throw new IllegalStateException("Only " + firstPlayer + " can throw the dices");
        if(dicesThrown)
            throw new IllegalStateException("Dices already thrown!");

        game.processPlayerAction(player.getNickname(), "dicesThrown", () -> {
            setDiceResult();
            dicesThrown = true;
            start();
            game.fireTuiMessage(player.getNickname() + " threw the dices");
            game.notifyAllViews("playerAction", player.getNickname(), "dicesThrown",
                    player.getNickname() + " threw the dices");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });
    }

    /**
     * Returns a string representation of this state.
     *
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Defend Big Meteor";
    }

    /**
     * Populates the game state snapshot with current state information.
     *
     * <p>This method captures all relevant state data including:
     * <ul>
     *   <li>Player rankings and ship data</li>
     *   <li>Meteor swarm card information</li>
     *   <li>Dice results and defense status</li>
     *   <li>Ship part choices and ready status</li>
     *   <li>Current cannon fire direction</li>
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
                MeteorSwarm fullCard = new MeteorSwarm(new java.util.ArrayDeque<>(allMeteors), card.getId(), card.getLevel());
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(fullCard);
                snapshot.setMeteorSwarmCard(cardData);
            }

            snapshot.setDices(diceResult);
            snapshot.setChooseShipPartList(chooseShipPart);
            snapshot.setShipPartsList(shipPart);
            snapshot.setCanUseShield(getDefended());
            snapshot.setNeedsDiceThrow(!dicesThrown);
            snapshot.setCurrentCannonFireDirection(direction.getDirection());

            List<String> readyPlayerNames = new ArrayList<>();
            for(Integer i : getReady()){
                readyPlayerNames.add(game.getRanking().get(i).getKey().getNickname());
            }
            snapshot.setReadyPlayers(readyPlayerNames);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating DefendBigMeteor snapshot: " + e.getMessage());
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
    public void leaveComponent(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void takeBookedComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}
}
