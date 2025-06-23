package org.example.States.AbandonedShip;

import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;

public class LandShip extends AbandonedShipState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private int currentPlayer;
    private final List<Player> passPlayer;

    public LandShip(Game game, AbandonedShip card) {
        super(game);
        this.card = card;
        currentPlayer = 0;
        passPlayer = new ArrayList<>();
        playerWhoChoose = -1;
        moveToNextPlayer();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public String stateToString(){
        return "Land Ship";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setAbandonedShipCard(cardData);
            }
            long endTime = System.currentTimeMillis();
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void ready(Player player) {
        if(passPlayer.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + " has already passed.");
        }

        if(!allowedToChoose(player, currentPlayer)){
            throw new IllegalArgumentException(player.getNickname() + " is not your turn.");
        }


        game.processPlayerAction(player.getNickname(), "landShip", () -> {
            playerWhoChoose = game.getPlayerIndex(player);

            game.fireTuiMessage(player.getNickname() + " decided to land on the abandoned ship!");
            game.notifyAllViews("playerAction", player.getNickname(), "landShip",
                    player.getNickname() + " landed on the abandoned ship");
        });

        game.forceSnapshotUpdate(player.getNickname(), "landShip");

        setNextState();
        support.firePropertyChange("playerLanded", null, player);
    }

    @Override
    public void pass(Player player) {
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

        game.processPlayerAction(player.getNickname(), "passLanding", () -> {
            passPlayer.add(player);

            game.fireTuiMessage(player.getNickname() + " has passed on landing.");
            game.notifyAllViews("playerAction", player.getNickname(), "passLanding",
                    player.getNickname() + " passed on landing");
        });

        game.forceSnapshotUpdate(player.getNickname(), "passLanding");

        if(allowedToChoose(player, currentPlayer)) {
            moveToNextPlayer();
        }

        if (currentPlayer >= game.getRanking().size()) {
            setNextState();
        }

        support.firePropertyChange("playerPassed", null, player);
    }

    private void moveToNextPlayer() {
       do{
            currentPlayer++;
            if(currentPlayer >= game.getRanking().size()) {
                break;
            }
        } while (passPlayer.contains(game.getRanking().get(currentPlayer).getKey())
                || game.getRanking().get(currentPlayer).getKey().getShip().getNumAstronaut() < card.getNumNeededAstronaut());
    }

    private void setNextState(){
        RemoveAstronautState removeAstronaut = new RemoveAstronautState(game, card);
        if(playerWhoChoose != -1) {
            removeAstronaut.setPlayerWhoChoose(playerWhoChoose);
            Deque<GameState> phases = card.getPhases();
            phases.addFirst(removeAstronaut);
            card.setPhases(phases);
            card.playCard(game);
        }
        card.nextState();
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public List<Player> getPassedPlayers() {
        return new ArrayList<>(passPlayer);
    }

    public boolean hasPlayerPassed(Player player) {
        return passPlayer.contains(player);
    }

    public boolean isPlayerTurn(Player player) {
        return allowedToChoose(player, currentPlayer);
    }

    public boolean hasSomeoneChosen() {
        return playerWhoChoose != -1;
    }

    public Player getPlayerWhoChose() {
        if (playerWhoChoose >= 0 && playerWhoChoose < game.getRanking().size()) {
            return game.getRanking().get(playerWhoChoose).getKey();
        }
        return null;
    }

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
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong state!");}

    @Override
    public void putComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwDices(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }
}
