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
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;

public class LandShip extends AbandonedShipState {
    private int currentPlayer;
    private final List<Player> passPlayer;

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

    @Override
    public String stateToString(){
        return "Land Ship";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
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
            snapshot.setRanking(game.getRanking());

            // Aggiungo i dati di tutti i giocatori per la vista TUI
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: LandShip snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare LandShip snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }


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

        // Notify listeners about the state change
        if (propertyChangeSupport != null) {
            propertyChangeSupport.firePropertyChange("playerAction", null,
                new Object[]{player.getNickname(), "landShip", player.getNickname() + " landed on the abandoned ship"});
        }

        setNextState();
    }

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

        // Notify listeners about the state change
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

    private void setNextState(){
        card.onLandShipFinished(playerWhoChoose);
    }

    public int getCurrentPlayer() {
        return currentPlayer;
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
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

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
