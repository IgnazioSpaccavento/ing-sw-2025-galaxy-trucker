package org.example.States.Planets;

import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.*;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Planets;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Player;

public class LandPlanet extends PlanetsState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final List<Player> passPlayer;
    private int currentPlayer;

    public LandPlanet(Game game, Planets card) {
        super(game, card);
        currentPlayer = 0;
        passPlayer = new ArrayList<>();
        choices = new HashMap<>();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        if(!allowedToChoose(player, currentPlayer)){
            throw new IllegalArgumentException(player.getNickname() + " is not your turn.");
        }
        if(choices.containsKey(player)) {
            throw new IllegalArgumentException(player.getNickname() + " is already in a planet.");
        }
        if(choices.containsValue(indexOfPlanet)){
            throw new IllegalArgumentException(player.getNickname() + " this planet is already chosen.");
        }
        if(indexOfPlanet < 0 || indexOfPlanet >= card.getCargoPlanet().size()) {
            throw new IllegalArgumentException("Invalid planet index: " + indexOfPlanet);
        }
        game.processPlayerAction(player.getNickname(), "choosePlanet", () -> {
            choices.put(player, indexOfPlanet);

            game.fireTuiMessage(player.getNickname() + " selected Planet " + indexOfPlanet + " for landing");
            game.notifyAllViews("playerAction", player.getNickname(), "choosePlanet", "Planet " + indexOfPlanet + " selected");
        });

        game.forceSnapshotUpdate(player.getNickname(), "choosePlanet");
        support.firePropertyChange("planetChosen", null, indexOfPlanet);
    }

    @Override
    public void ready(Player player) {
        if(passPlayer.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + " has already passed.");
        }

        if(!allowedToChoose(player, currentPlayer)){
            throw new IllegalArgumentException(player.getNickname() + " is not your turn.");
        }

        if(!choices.containsKey(player)) {
            throw new IllegalArgumentException(player.getNickname() + " must choose a planet first.");
        }

        game.processPlayerAction(player.getNickname(), "confirmPlanetChoice", () -> {
            int chosenPlanet = choices.get(player);
            game.fireTuiMessage(player.getNickname() + " confirmed landing on Planet " + chosenPlanet);
            game.notifyAllViews("playerAction", player.getNickname(), "confirmPlanetChoice",
                    "Confirmed Planet " + chosenPlanet);

            moveToNextPlayer();

            if(currentPlayer == game.getRanking().size()) {
                setPlanetCargoState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "confirmPlanetChoice");
        support.firePropertyChange("planetConfirmed", null, player);
    }

    @Override
    public void pass(Player player) {
        System.out.println("ooooooooooooooooooooooo");
        int playerIndex = game.getPlayerIndex(player);

        if(playerIndex < currentPlayer) {
            throw new IllegalArgumentException(player.getNickname() + ", you have already choose.");
        }

        if(passPlayer.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + ", you have already passed.");
        }

        game.processPlayerAction(player.getNickname(), "passPlanetSelection", () -> {
            choices.remove(player);
            passPlayer.add(player);

            game.fireTuiMessage(player.getNickname() + " passed on planet selection");
            game.notifyAllViews("playerAction", player.getNickname(), "passPlanetSelection", "Passed planet selection");

            if(allowedToChoose(player, currentPlayer)) {
                moveToNextPlayer();
            }

            if (currentPlayer == game.getRanking().size()) {
                setPlanetCargoState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "passPlanetSelection");
        support.firePropertyChange("playerPassed", null, player);
    }

    private void setPlanetCargoState(){
        PlanetCargo planetCargo = new PlanetCargo(game, card);
        planetCargo.setChoices(choices);
        Deque<PlanetsState> phases = card.getPhases();
        phases.addFirst(planetCargo);
        card.setPhases(phases);
        card.nextState();
    }

    private void moveToNextPlayer() {
        do {
            currentPlayer++;
            if(currentPlayer == game.getRanking().size()) {
                break;
            }
        } while (passPlayer.contains(game.getRanking().get(currentPlayer).getKey()));
    }

    @Override
    public String stateToString(){
        return "Land Planet";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            // Aggiorna il timestamp dello snapshot
            snapshot.setTimestamp(startTime);

            // Popola i dati della carta direttamente nel GameStateSnapshot
            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setPlanetsCard(cardData);
            }

            long endTime = System.currentTimeMillis();
            System.out.println("SERVER: LandPlanet snapshot populated in " + (endTime - startTime) + "ms");

        } catch (Exception e) {
            System.err.println("Errore nel popolare LandPlanet snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Metodi pubblici per permettere alla View di ottenere informazioni sullo stato
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public Player getCurrentPlayerObject() {
        if (currentPlayer >= 0 && currentPlayer < game.getRanking().size()) {
            return game.getRanking().get(currentPlayer).getKey();
        }
        return null;
    }

    public boolean isPlayerTurn(Player player) {
        return allowedToChoose(player, currentPlayer);
    }

    public Planets getCard() {
        return card;
    }

    public List<Player> getPassedPlayers() {
        return new ArrayList<>(passPlayer);
    }

    public boolean hasPlayerChosen(Player player) {
        return choices.containsKey(player);
    }

    public int getPlayerChoice(Player player) {
        return choices.getOrDefault(player, -1);
    }

    public boolean isPlanetOccupied(int planetIndex) {
        return choices.containsValue(planetIndex);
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
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong state");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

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

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

}
