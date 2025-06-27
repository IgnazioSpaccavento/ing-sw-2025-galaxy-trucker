package org.example.States;

import java.awt.Color;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.StarDust;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

public class StarDustState extends GameState {
    List<Player> readyPlayers = new ArrayList<>();
    private final StarDust card;
    protected PropertyChangeSupport support = new PropertyChangeSupport(this);

    public StarDustState(Game game, StarDust card) {
        super(game);
        this.card = card;
        readyPlayers = new ArrayList<>();

        System.out.println("DEBUG: StarDustState constructor called");
        support.firePropertyChange("gameState", null, this);

        // Forza l'aggiornamento del snapshot per tutti i giocatori dopo aver modificato il ranking
        for (Player player : game.getPlayers()) {
            game.forceSnapshotUpdate(player.getNickname(), "rankingUpdated");
        }
    }

    public PropertyChangeSupport getSupport() {
        return support;
    }

    @Override
    public String stateToString() {
        return "StarDust";
    }

    @Override
    public void ready(Player player) {
        if (readyPlayers.contains(player)) {
            throw new IllegalStateException("You're already ready!");
        }

        System.out.println("DEBUG: StarDustState.ready() called by " + player.getNickname());
        support.firePropertyChange("gameState", null, this);


        game.processPlayerAction(player.getNickname(), "ready", () -> {
            readyPlayers.add(player);

            game.fireTuiMessage(player.getNickname() + " is ready to continue the journey!");
            game.notifyAllViews("playerAction", player.getNickname(), "ready",
                    player.getNickname() + " is ready");

            if (readyPlayers.size() == game.getRanking().size()) {
                game.fireTuiMessage("All players are ready! Continuing journey...");
                card.nextState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "ready");
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setStateName(stateToString());
            snapshot.setTimestamp(startTime);

            if (card != null) {
                snapshot.setStarDustCard(AdventureCardDataFactory.createAdventureCardData(card));
            }

            List<String> readyPlayerNames = new ArrayList<>();
            for (Player player : readyPlayers) {
                readyPlayerNames.add(player.getNickname());
            }
            snapshot.setReadyPlayers(readyPlayerNames);
            snapshot.setRanking(game.getRanking());


            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: StarDustState snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare StarDustState snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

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
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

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
    public String takeUncoveredComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void viewShip(Player player, String playerName) {throw new IllegalStateException("Wrong State");}

    @Override
    public void hideEnemyShip(Player player) {throw new IllegalStateException("Wrong State");}
}
