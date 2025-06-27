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
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import static org.example.EnumerationType.ConnectionType.SMOOTH;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.Ship.Ship;

/**
 * State representing the defense phase against small meteors in a Meteor Swarm encounter.
 *
 * <p>In this state, players must defend against smaller meteors that can be blocked by:
 * <ul>
 *   <li>Ship components with smooth connections facing the meteor direction</li>
 *   <li>Shield components that can be activated with battery power</li>
 *   <li>Taking damage and choosing which ship parts to sacrifice</li>
 * </ul>
 *
 * <p>The defense mechanism works as follows:
 * <ol>
 *   <li>Dice are thrown to determine meteor impact location</li>
 *   <li>Each player's ship is checked for automatic defense (smooth connections)</li>
 *   <li>Players with shields and batteries can choose to activate shield defense</li>
 *   <li>Undefended players must take damage and choose ship parts to lose</li>
 *   <li>All players must signal readiness before proceeding</li>
 * </ol>
 *
 * <p>This state is part of the Meteor Swarm adventure card sequence and represents
 * the first phase of meteor defense, focusing on smaller, more manageable threats.
 *
 */
public class DefendSmallMeteor extends MeteorSwarmState {
    /** The direction from which the meteor is approaching */
    private final Direction direction;
    /** The dice result used for meteor impact calculation */
    private int diceResult;
    /** Variable coordinate for meteor impact location */
    private int variable;
    /** Reference to the MeteorSwarm card that created this state */
    private final MeteorSwarm card;
    private final List<Meteor> allMeteors;

    /**
     * Constructs a new DefendSmallMeteor state for the given game, direction, and card.
     * Initializes the state with the meteor direction and sets up ship part tracking.
     *
     * @param game the game instance this state belongs to
     * @param direction the direction from which the meteor is approaching
     * @param card the MeteorSwarm card that created this state
     * @throws IllegalArgumentException if any parameter is null
     */
    public DefendSmallMeteor(Game game, Direction direction, MeteorSwarm card){
        super(game);
        this.direction = direction;
        this.card = card;
        this.allMeteors = card != null ? card.getAllMeteors() : new ArrayList<>();
        initChooseShipPart();
        initShipPart();
    }

    /**
     * Marks a player as ready for the small meteor defense phase.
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
            throw new IllegalStateException("Throw the dices first!");
        if(getReady().get(playerIndex) == 1)
            throw new IllegalStateException("Already ready!");
        if (chooseShipPart.get(playerIndex))
            throw new IllegalStateException("You have to choose a part of the ship now!");

        game.processPlayerAction(player.getNickname(), "readyDefense", () -> {
            setReady(playerIndex);

            game.fireTuiMessage(player.getNickname() + " is ready to face the meteor impact!");
            game.notifyAllViews("playerAction", player.getNickname(), "readyDefense",
                    player.getNickname() + " is ready for meteor defense");

            if(allReady()){
                for(int i = 0; i < getReadySize(); i++){
                    Player currentPlayer = game.getRanking().get(i).getKey();
                    if(getDefended(i) != 1){
                        if(direction.getDirection() % 2 == 0) {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(variable, diceResult);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.add(i, true);
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        }
                        else {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(diceResult, variable);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.add(i, true);
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        }
                    }
                }
                game.fireTuiMessage("All players ready - meteor impact resolved!");
                if (card != null) {
                    card.nextState();
                }
            }
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "readyDefense");
    }

    /**
     * Allows a player to decline using their shield and take meteor damage instead.
     *
     * <p>This action is only available to players who:
     * <ul>
     *   <li>Have dice thrown</li>
     *   <li>Are not already ready</li>
     *   <li>Are not choosing a ship part</li>
     *   <li>Have a defense status of 2 (can defend with shield)</li>
     * </ul>
     *
     * <p>When a player passes, their used battery component is restored and they
     * take meteor damage, potentially requiring them to choose ship parts to lose.
     *
     * @param player the player choosing to take damage instead of using shield
     * @throws IllegalStateException if dice haven't been thrown, player is already ready,
     *         player needs to choose a ship part, or player cannot pass
     */
    @Override
    public void pass(Player player) {
        int playerIndex = game.getPlayerIndex(player);
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if(getReady().get(playerIndex) == 1)
            throw new IllegalStateException("You are already ready!");
        if (chooseShipPart.get(game.getPlayerIndex(player)))
            throw new IllegalStateException("You have to choose a part of the ship now!");
        if(getDefended().get(playerIndex) != 2)
            throw new IllegalStateException("Not your time to choose!");

        game.processPlayerAction(player.getNickname(), "takeMeteorDamage", () -> {
            BatteryComponent usedComponent = getUsedComponent(player);
            if (usedComponent != null) {
                usedComponent.addBattery();
                removeUsedComponent(player);
            }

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
            game.fireTuiMessage(player.getNickname() + " chose to take meteor damage instead of using shield.");
            game.notifyAllViews("playerAction", player.getNickname(), "takeMeteorDamage",
                    player.getNickname() + " took meteor damage");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "takeMeteorDamage");
    }

    /**
     * Allows a player to choose which ship part to sacrifice when taking meteor damage.
     *
     * <p>This action is only available when:
     * <ul>
     *   <li>Dice have been thrown</li>
     *   <li>The player needs to choose a ship part</li>
     * </ul>
     *
     * <p>The chosen ship part is permanently removed from the player's ship.
     *
     * @param player the player choosing the ship part
     * @param choice the index of the ship part to sacrifice
     * @throws IllegalStateException if dice haven't been thrown or player doesn't need to choose
     */
    @Override
    public void choosePartShip(Player player, int choice) {
        int playerIndex = game.getPlayerIndex(player);
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if (!chooseShipPart.get(playerIndex))
            throw new IllegalStateException("Not the time to choose ship part!");

        game.processPlayerAction(player.getNickname(), "chooseShipPart", () -> {
            chooseShipPart.set(playerIndex, false);
            shipPart = null;

            game.fireTuiMessage(player.getNickname() + " chose which part of the ship to sacrifice to the meteor.");
            game.notifyAllViews("playerAction", player.getNickname(), "chooseShipPart",
                    player.getNickname() + " chose ship part for meteor damage");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseShipPart");
    }

    /**
     * Activates a shield component using battery power to defend against the meteor.
     *
     * <p>This action is only available when:
     * <ul>
     *   <li>Player is not already ready</li>
     *   <li>Dice have been thrown</li>
     *   <li>Player is not choosing a ship part</li>
     * </ul>
     *
     * <p>When activated, the battery is consumed and the player is marked as defended.
     *
     * @param player the player activating the shield
     * @param batteryComponent the battery component to use for shield activation
     * @throws IllegalStateException if player is already ready, dice haven't been thrown,
     *         or player needs to choose a ship part
     */
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        int playerIndex = game.getPlayerIndex(player);
        if(getReady().get(playerIndex) == 1)
            throw new IllegalStateException("Not your time to choose!");
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if (chooseShipPart.get(playerIndex))
            throw new IllegalStateException("You have to choose a part of the ship now!");

        game.processPlayerAction(player.getNickname(), "activateShield", () -> {
            setUsedComponent(player, batteryComponent);
            batteryComponent.removeBattery();

            setDefended(playerIndex, 1);

            game.fireTuiMessage(player.getNickname() + " activated shield defense against the meteor!");
            game.notifyAllViews("playerAction", player.getNickname(), "activateShield",
                    player.getNickname() + " activated shield defense");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "activateShield");
    }

    /**
     * Initializes the meteor defense phase by calculating dice results and determining
     * each player's defense status.
     *
     * <p>This method:
     * <ol>
     *   <li>Initializes defense tracking lists</li>
     *   <li>Calculates dice results for meteor impact</li>
     *   <li>Checks each player's ship for automatic defense (smooth connections)</li>
     *   <li>Determines if players can use shield defense</li>
     *   <li>Marks undefended players for damage</li>
     * </ol>
     *
     * <p>The defense calculation varies based on the meteor direction:
     * <ul>
     *   <li>Direction 0 (North): Checks front connections on the dice result row</li>
     *   <li>Direction 1 (East): Checks right connections on the dice result column</li>
     *   <li>Direction 2 (South): Checks back connections on the dice result row</li>
     *   <li>Direction 3 (West): Checks left connections on the dice result column</li>
     * </ul>
     */
    public void start(){
        initDefended();
        initReady();
        initUsedComponent();

        Point diceResultPoint = getDiceResult();
        diceResult = diceResultPoint.x + diceResultPoint.y;

        for(int i = 0; i < game.getRanking().size(); i++){
            Ship ship = game.getRanking().get(i).getKey().getShip();
            List<MutablePair<Component, Point>> listShields = ship.getComponentType(Shield.class);
            int numBatteries = getNumBatteries(ship);
            boolean defended = false;
            boolean hasComponent = false;
            switch(direction.getDirection()){
                case 0:
                    for(int j = 4; j < 11; j++) {
                        if (ship.getComponent(j, diceResult).getId() != -1 && ship.getComponent(j, diceResult).getId() != -2) {
                            hasComponent = true;
                            variable = j;
                            Component component = ship.getComponent(j, diceResult);
                            if (component.getFront().equals(SMOOTH)) {
                                setDefended(i, 1);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended && !hasComponent){
                        setDefended(i, 1);
                        defended = true;
                    }
                    if(!defended && numBatteries > 0){
                        for (MutablePair<Component, Point> listShield : listShields) {
                            Shield shield = (Shield) listShield.getKey();
                            if (shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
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
                    for(int j = 10; j > 3; j--) {
                        if (ship.getComponent(diceResult, j).getId() != -1 && ship.getComponent(diceResult, j).getId() != -2) {
                            hasComponent = true;
                            variable = j;
                            Component component = ship.getComponent(diceResult, j);
                            if (component.getRight().equals(SMOOTH)){
                                setDefended(i, 1);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended && !hasComponent){
                        setDefended(i, 1);
                        defended = true;
                    }
                    if(!defended && numBatteries > 0){
                        for (MutablePair<Component, Point> listShield : listShields) {
                            Shield shield = (Shield) listShield.getKey();
                            if (shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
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
                    for(int j = 10; j > 4; j--) {
                        if (ship.getComponent(j, diceResult).getId() != -1 && ship.getComponent(j, diceResult).getId() != -2) {
                            hasComponent = true;
                            variable = j;
                            Component component = ship.getComponent(j, diceResult);
                            if (component.getBack().equals(SMOOTH)){
                                setDefended(i, 1);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended && !hasComponent){
                        setDefended(i, 1);
                        defended = true;
                    }
                    if(!defended && numBatteries > 0){
                        for (MutablePair<Component, Point> listShield : listShields) {
                            Shield shield = (Shield) listShield.getKey();
                            if (shield.getDir1() == 2 || shield.getDir2() == 2) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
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
                    for(int j = 4; j < 10; j++) {
                        if (ship.getComponent(diceResult, j).getId() != -1 && ship.getComponent(diceResult, j).getId() != -2) {
                            hasComponent = true;
                            variable = j;
                            Component component = ship.getComponent(diceResult, j);
                            if (component.getLeft().equals(SMOOTH)){
                                setDefended(i, 1);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended && !hasComponent){
                        setDefended(i, 1);
                        defended = true;
                    }
                    if(!defended && numBatteries > 0){
                        for (MutablePair<Component, Point> listShield : listShields) {
                            Shield shield = (Shield) listShield.getKey();
                            if (shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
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
     * Allows the first player to throw dice to determine meteor impact location.
     *
     * <p>This action is only available to the first player in the ranking and can only
     * be performed once per meteor encounter.
     *
     * @param player the player throwing the dice
     * @throws IllegalStateException if player is not the first player or dice have already been thrown
     */
    @Override
    public void throwDices(Player player){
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
        return "Defend Small Meteor";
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
     * </ul>
     *
     * @param snapshot the GameStateSnapshot to populate
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        try {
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
            System.err.println("Error populating DefendSmallMeteor snapshot: " + e.getMessage());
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
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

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
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }
}
