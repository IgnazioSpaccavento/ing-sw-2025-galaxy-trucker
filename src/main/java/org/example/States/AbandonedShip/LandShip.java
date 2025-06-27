package org.example.States.AbandonedShip;

import java.awt.Color;
import java.util.ArrayList;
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
 * Represents the state where players can choose to land on an abandoned ship.
 * This state allows players to either land on the ship or pass, with the first
 * player to choose landing proceeding to the next phase of the adventure.
 */
public class LandShip extends AbandonedShipState {
    private int currentPlayer;
    private final List<Player> passPlayer;

    /**
     * Constructs a new LandShip state with the specified game and abandoned ship card.
     * Initializes the state for player decision-making about landing on the abandoned ship.
     * 
     * @param game the current game instance
     * @param card the abandoned ship adventure card
     */
    public LandShip(Game game, AbandonedShip card) {
        super(game);
        this.card = card;
        currentPlayer = 0;
        passPlayer = new ArrayList<>();
        playerWhoChoose = -1;
        if (currentPlayer >= game.getRanking().size()) {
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
        return "Land Ship";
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

            if (playerWhoChoose >= 0 && playerWhoChoose < game.getRanking().size()) {
                snapshot.setPlayerWhoChose(game.getRanking().get(playerWhoChoose).getKey());
            } else {
                snapshot.setPlayerWhoChose(null);
            }
            snapshot.setPassedPlayers(passPlayer);
            if (currentPlayer >= 0 && currentPlayer < game.getRanking().size()) {
                snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            } else {
                snapshot.setCurrentPlayer(null);
            }

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);
        } catch (Exception e) {
            System.err.println("Error populating LandShip snapshot: " + e.getMessage());
        }
    }

    /**
     * Handles a player's decision to land on the abandoned ship.
     * Records the player's choice and transitions to the next state.
     * 
     * @param player the player making the decision
     * @throws IllegalArgumentException if the player has already passed or it's not their turn
     */
    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] LandShip.ready() called by " + player.getNickname());

        if(passPlayer.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + ", you have already passed.");
        }
        if(!allowedToChoose(player, currentPlayer)){
            throw new IllegalArgumentException(player.getNickname() + " is not your turn.");
        }

        System.out.println("[SERVER] LandShip.ready() - player " + player.getNickname() + " is landing on abandoned ship");

        game.processPlayerAction(player.getNickname(), "landShip", () -> {
            playerWhoChoose = game.getPlayerIndex(player);
            game.fireTuiMessage(player.getNickname() + " decided to land on the abandoned ship!");
            game.notifyAllViews("playerAction", player.getNickname(), "landShip", player.getNickname() + " landed on the abandoned ship");
        });

        game.forceSnapshotUpdate(player.getNickname(), "landShip");

        if (propertyChangeSupport != null) {
            propertyChangeSupport.firePropertyChange("playerAction", null,
                new Object[]{player.getNickname(), "landShip", player.getNickname() + " landed on the abandoned ship"});
        }

        setNextState();
    }

    /**
     * Handles a player's decision to pass on landing on the abandoned ship.
     * Adds the player to the pass list and advances to the next player if appropriate.
     * 
     * @param player the player choosing to pass
     * @throws IllegalArgumentException if the player has already chosen, already passed, or it's not their turn
     */
    @Override
    public void pass(Player player) {
        System.out.println("[SERVER] LandShip.pass() called by " + player.getNickname());
        int playerIndex = game.getPlayerIndex(player);
        if (game.getPlayerIndex(player) == playerWhoChoose) {
            throw new IllegalArgumentException(player.getNickname() + ", you have already chosen.");
        }
        if(playerIndex < currentPlayer) {
            throw new IllegalArgumentException(player.getNickname() + ", you have already choose.");
        }
        if(passPlayer.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + ", you have already passed.");
        }

        System.out.println("[SERVER] LandShip.pass() - player " + player.getNickname() + " is passing on landing");

        game.processPlayerAction(player.getNickname(), "passLanding", () -> {
            passPlayer.add(player);

            game.fireTuiMessage(player.getNickname() + " has passed on landing.");
            game.notifyAllViews("playerAction", player.getNickname(), "passLanding",
                    player.getNickname() + " passed on landing");
        });
        game.forceSnapshotUpdate(player.getNickname(), "passLanding");

        if (propertyChangeSupport != null) {
            propertyChangeSupport.firePropertyChange("playerAction", null,
                new Object[]{player.getNickname(), "passLanding", player.getNickname() + " passed on landing"});
        }

        if(allowedToChoose(player, currentPlayer)) {
            currentPlayer++;
        }

        if (currentPlayer >= game.getRanking().size()) {
            card.nextState();
        }
    }

    /**
     * Sets the next state after a player has chosen to land on the ship.
     * Notifies the abandoned ship card that the landing phase is complete.
     */
    private void setNextState(){
        card.onLandShipFinished(playerWhoChoose);
    }

    /**
     * Gets the index of the current player in the decision sequence.
     * 
     * @return the current player index
     */
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Gets the current player object in the decision sequence.
     * 
     * @return the current player object, or null if no valid current player
     */
    public Player getCurrentPlayerObject() {
        if (currentPlayer >= 0 && currentPlayer < game.getRanking().size()) {
            return game.getRanking().get(currentPlayer).getKey();
        }
        return null;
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
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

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
     * @param doubleEngine the double engine to choose
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {throw new IllegalStateException("Wrong State");}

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
     * @param deckIndex the index of the deck to pick from
     * @return never returns due to exception
     * @throws IllegalStateException always thrown in this state
     */
    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong state!");}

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
