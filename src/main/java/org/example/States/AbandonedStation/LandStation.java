package org.example.States.AbandonedStation;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AbandonedStation;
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
 * Represents the state where players can choose to land on an abandoned station.
 * This state allows players with enough astronauts to either land on the station or pass,
 * with the first player to choose landing proceeding to the cargo management phase.
 */
public class LandStation extends AbandonedStationState {
    private final AbandonedStation card;
    private final Deque<Integer> enoughAstroPlayers;
    private final List<Player> playersWhoPassed;
    private final List<String> enoughAstroNicknames;

    /**
     * Constructs a new LandStation state with the specified game, abandoned station card, and eligible players.
     * 
     * @param game the current game instance
     * @param card the abandoned station adventure card
     * @param enoughAstroPlayers the queue of player indices who have enough astronauts to land
     */
    public LandStation(Game game, AbandonedStation card, Deque<Integer> enoughAstroPlayers){
        super(game);
        this.card = card;
        this.enoughAstroPlayers = enoughAstroPlayers;
        playersWhoPassed = new ArrayList<>();

        enoughAstroNicknames = new ArrayList<>();
        for(Integer i : enoughAstroPlayers){
            enoughAstroNicknames.add(game.getRanking().get(i).getKey().getNickname());
        }
    }

    /**
     * Returns a string representation of this state.
     * 
     * @return the state name as a string
     */
    @Override
    public String stateToString(){
        return "Land Station";
    }

    /**
     * Populates the game state snapshot with current state information.
     * Includes ranking, state name, timestamp, card data, landing player, passed players, and all players' ship data.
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
                snapshot.setAbandonedStationCard(cardData);
                snapshot.setLandingPlayer(card.getCurrentLandingPlayer());
            }

            snapshot.setPassedPlayers(playersWhoPassed);
            if(enoughAstroPlayers.peek() != null){
                int currentPlayer = enoughAstroPlayers.peek();
                snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            }

            snapshot.setEnoughAstroPlayers(enoughAstroNicknames.stream().toList());
            
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);
        } catch (Exception e) {
            System.err.println("Error populating LandStation snapshot: " + e.getMessage());
        }
    }

    /**
     * Handles a player's decision to land on the abandoned station.
     * Records the player's choice and transitions to the cargo management phase.
     * 
     * @param player the player making the decision
     * @throws IllegalStateException if it's not the player's turn
     */
    @Override
    public void ready(Player player){
        System.out.println("[SERVER] LandStation.ready() called by " + player.getNickname());
        if(playersWhoPassed.contains(player))
            throw new IllegalStateException("You decided to pass!");
        if(enoughAstroPlayers.peek() != null && !allowedToChoose(player, enoughAstroPlayers.peek()))
            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
        if(!enoughAstroPlayers.contains(game.getPlayerIndex(player)))
            throw new IllegalStateException(player.getNickname() + " you don't have enough astronauts!");

        System.out.println("[SERVER] LandStation.ready() - player " + player.getNickname() + " is landing at the abandoned station");
        game.processPlayerAction(player.getNickname(), "landAtStation", () -> {
            card.setCurrentLandingPlayer(game.getPlayerIndex(player));

            game.fireTuiMessage(player.getNickname() + " has landed at the abandoned station!");
            game.notifyAllViews("playerAction", player.getNickname(), "landAtStation",
                    player.getNickname() + " landed at the abandoned station");

            propertyChangeSupport.firePropertyChange("stateChanged", null, "landAtStation");
            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "landAtStation");
    }

    /**
     * Handles a player's decision to pass on landing on the abandoned station.
     * Removes the player from the queue and advances to the next player if appropriate.
     * 
     * @param player the player choosing to pass
     * @throws IllegalStateException if it's not the player's turn
     */
    @Override
    public void pass(Player player){
        System.out.println("[SERVER] LandStation.pass() called by " + player.getNickname());
        if(playersWhoPassed.contains(player))
            throw new IllegalStateException("You've already passed!");
        if(enoughAstroPlayers.peek() != null && !allowedToChoose(player, enoughAstroPlayers.peek()))
            throw new IllegalStateException(player.getNickname() + " isn't your turn now");
        System.out.println("[SERVER] LandStation.pass() - player " + player.getNickname() + " is passing on the abandoned station");
        game.processPlayerAction(player.getNickname(), "skipStation", () -> {
            enoughAstroPlayers.pop();
            playersWhoPassed.add(player);
            game.fireTuiMessage(player.getNickname() + " has passed on landing at the station.");
            game.notifyAllViews("playerAction", player.getNickname(), "skipStation",
                    player.getNickname() + " skipped the abandoned station");

            propertyChangeSupport.firePropertyChange("stateChanged", null, "skipStation");

            if(enoughAstroPlayers.isEmpty()){
                game.fireTuiMessage("All players have made their choice. Moving to next phase.");
                card.nextState();
                card.nextState();
            }
        });
        game.forceSnapshotUpdate(player.getNickname(), "skipStation");
    }

    /**
     * Gets the index of the current player in the decision sequence.
     * 
     * @return the current player index, or -1 if no players are waiting
     */
    public int getCurrentPlayerTurn() {
        return enoughAstroPlayers.isEmpty() ? -1 : enoughAstroPlayers.peek();
    }

    /**
     * Gets the current player object in the decision sequence.
     * 
     * @return the current player object, or null if no valid current player
     */
    public Player getCurrentPlayerObject() {
        int currentPlayer = getCurrentPlayerTurn();
        if (currentPlayer >= 0 && currentPlayer < game.getRanking().size()) {
            return game.getRanking().get(currentPlayer).getKey();
        }
        return null;
    }

    /**
     * Checks if it's the specified player's turn to make a decision.
     * 
     * @param player the player to check
     * @return true if it's the player's turn, false otherwise
     */
    public boolean isPlayerTurn(Player player) {
        return allowedToChoose(player, getCurrentPlayerTurn());
    }

    /**
     * Gets the abandoned station card associated with this state.
     * 
     * @return the abandoned station card
     */
    public AbandonedStation getCard() {
        return card;
    }

    /**
     * Gets the queue of players who have enough astronauts to land.
     * 
     * @return the queue of eligible player indices
     */
    public Deque<Integer> getEnoughAstroPlayers() {
        return enoughAstroPlayers;
    }

    /**
     * Checks if there are any players waiting to make a decision.
     * 
     * @return true if there are players waiting, false otherwise
     */
    public boolean hasPlayersWaiting() {
        return !enoughAstroPlayers.isEmpty();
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
     * @param cabine the cabin to remove an astronaut from
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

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
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param batteryComponent the battery component to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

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
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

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
     * @param indexOfPlanet the index of the planet to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param engineComponent the double engine to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param cabine the cabin to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @param x the x coordinate
     * @param y the y coordinate
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    /**
     * Throws an IllegalStateException as this action is not allowed in the current state.
     * 
     * @param player the player attempting the action
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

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
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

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
     * @param index the index of the uncovered component to take
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

}
