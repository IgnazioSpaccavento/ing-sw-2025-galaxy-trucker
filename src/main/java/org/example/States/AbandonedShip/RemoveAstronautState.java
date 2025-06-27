package org.example.States.AbandonedShip;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

/**
 * Represents the state where a player must remove astronauts from their ship
 * as part of the abandoned ship adventure. The player must remove a specific
 * number of astronauts before they can complete the mission.
 */
public class RemoveAstronautState extends AbandonedShipState {
    private int astronautRemoved;
    private final HashMap<Cabine, Integer> tempAstronauts;

    /**
     * Constructs a new RemoveAstronautState with the specified game and abandoned ship card.
     * Initializes the state for astronaut removal from the player's ship.
     * 
     * @param game the current game instance
     * @param card the abandoned ship adventure card
     */
    public RemoveAstronautState(Game game, AbandonedShip card) {
        super(game);
        this.card = card;
        astronautRemoved = 0;
        tempAstronauts = new HashMap<>();
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Remove Astronaut";
    }

    /**
     * Populates the game state snapshot with current state information.
     * Includes ranking, state name, timestamp, card data, player choices, and all players' ship data.
     * 
     * @param snapshot the game state snapshot to populate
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
                snapshot.setAbandonedShipCard(cardData);
            }
            snapshot.setPlayerWhoChose(game.getRanking().get(playerWhoChoose).getKey());
            snapshot.setAStroCabine(tempAstronauts);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);
        } catch (Exception e) {
            System.err.println("Error populating RemoveAstronautState snapshot: " + e.getMessage());
        }
    }

    /**
     * Handles a player's confirmation that they have removed enough astronauts.
     * Applies the astronaut removal, gives credit reward, and applies time penalty.
     * 
     * @param player the player confirming astronaut removal
     * @throws IllegalArgumentException if the player hasn't landed on the ship
     * @throws IllegalStateException if the player hasn't removed enough astronauts
     */
    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] RemoveAstronautState.ready() called by " + player.getNickname());
        if(!allowedToChoose(player, playerWhoChoose)){
            throw new IllegalArgumentException(player.getNickname() + " hasn't landed.");
        }
        if(astronautRemoved != card.getNumNeededAstronaut()) {
            throw new IllegalStateException(player.getNickname() + " hasn't removed enough astronauts.");
        }
        System.out.println("[SERVER] RemoveAstronautState.ready() - player " + player.getNickname() + " is confirming astronaut removal");
        game.processPlayerAction(player.getNickname(), "confirmAstronautRemoval", () -> {
            for(Cabine c : tempAstronauts.keySet()) {
                c.removeAstronaut(tempAstronauts.get(c));
            }
            card.giveCredit(player);
            game.stepBack(player, card.getLostDays());

            game.fireTuiMessage(player.getNickname() + " has successfully completed the abandoned ship mission!");
            game.notifyAllViews("playerAction", player.getNickname(), "completedAbandonedShip",
                    player.getNickname() + " completed the abandoned ship mission");
        });

        game.forceSnapshotUpdate(player.getNickname(), "confirmAstronautRemoval");

        if (propertyChangeSupport != null) {
            propertyChangeSupport.firePropertyChange("playerAction", null,
                new Object[]{player.getNickname(), "confirmAstronautRemoval", player.getNickname() + " completed the abandoned ship mission"});
        }

        card.nextState();
    }

    /**
     * Handles a player's choice of cabin for astronaut removal.
     * Toggles astronaut selection for the specified cabin and updates the removal count.
     * 
     * @param player the player making the choice
     * @param cabine the cabin to select/deselect for astronaut removal
     * @throws IllegalArgumentException if the player hasn't landed on the ship
     */
    @Override
    public void chooseCabine(Player player, Cabine cabine){
        System.out.println("[SERVER] RemoveAstronautState.chooseCabine() called by " + player.getNickname() + " for cabin at position");
        if(!allowedToChoose(player, playerWhoChoose)){
            throw new IllegalArgumentException(player.getNickname() + " hasn't landed.");
        }

        System.out.println("[SERVER] RemoveAstronautState.chooseCabine() - player " + player.getNickname() + " is selecting astronaut from cabin");


        game.processPlayerAction(player.getNickname(), "chooseCabine", () -> {
            if (!tempAstronauts.containsKey(cabine)) {
                tempAstronauts.put(cabine, 0);
            }

            if(cabine.getNumAstronauts() == tempAstronauts.get(cabine)) {
                astronautRemoved -= tempAstronauts.get(cabine);
                tempAstronauts.put(cabine, 0);
                game.fireTuiMessage(player.getNickname() + " reset astronaut removal from cabin");
            } else {
                astronautRemoved++;
                tempAstronauts.put(cabine, tempAstronauts.get(cabine) + 1);
                game.fireTuiMessage(player.getNickname() + " selected astronaut for removal from cabin");
            }
            game.notifyAllViews("playerAction", player.getNickname(), "chooseCabine", "Astronaut selection updated");
        });
        game.forceSnapshotUpdate(player.getNickname(), "chooseCabine");

        if (propertyChangeSupport != null) {
            propertyChangeSupport.firePropertyChange("playerAction", null,
                new Object[]{player.getNickname(), "chooseCabine", "Astronaut selection updated"});
        }
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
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
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param choice the choice made
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to remove an astronaut from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to activate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param cabin the cabin to add an astronaut to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent)  {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param color the color of cargo to add
     * @param cargoHold the cargo hold to add cargo to
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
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
     * Throws an IllegalStateException as this action is not allowed in the current state.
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
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param cannon the double cannon to declare
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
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
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param position the position to finish the ship at
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param deckIndex the index of the deck to pick from
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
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
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param battery the battery component to remove
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param color the color of cargo to remove
     * @param cargoHold the cargo hold to remove cargo from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void shiftClockWise90(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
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
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwDices(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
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
}
