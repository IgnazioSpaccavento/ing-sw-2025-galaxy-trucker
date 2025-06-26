package org.example.States.Planets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Planets;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

public class LandPlanet extends PlanetsState {
    private final List<Player> passPlayer;
    private int currentPlayer;


    public LandPlanet(Game game, Planets card) {
        super(game, card);
        currentPlayer = 0;
        passPlayer = new ArrayList<>();
        choices = new HashMap<>();
    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        System.out.println("[SERVER] LandPlanet.choosePlanet called for player: " + player.getNickname() + ", planet: " + indexOfPlanet);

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

            System.out.println("[SERVER] LandPlanet: Player " + player.getNickname() + " chose planet " + indexOfPlanet);
            propertyChangeSupport.firePropertyChange("planetChoice", null, player.getNickname() + ":" + indexOfPlanet);
        });

        game.forceSnapshotUpdate(player.getNickname(), "choosePlanet");
    }

    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] LandPlanet.ready called for player: " + player.getNickname());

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

            System.out.println("[SERVER] LandPlanet: Player " + player.getNickname() + " confirmed planet " + chosenPlanet);
            propertyChangeSupport.firePropertyChange("planetConfirmed", null, player.getNickname() + ":" + chosenPlanet);

            if(currentPlayer == game.getRanking().size()) {
                System.out.println("[SERVER] LandPlanet: All players have chosen, transitioning to PlanetCargo");
                propertyChangeSupport.firePropertyChange("stateTransition", "LandPlanet", "PlanetCargo");
                setPlanetCargoState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "confirmPlanetChoice");
    }

    @Override
    public void pass(Player player) {
        System.out.println("[SERVER] LandPlanet.pass called for player: " + player.getNickname());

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

            System.out.println("[SERVER] LandPlanet: Player " + player.getNickname() + " passed planet selection");
            propertyChangeSupport.firePropertyChange("planetPassed", null, player.getNickname());

            if(allowedToChoose(player, currentPlayer)) {
                moveToNextPlayer();
            }

            if (currentPlayer == game.getRanking().size()) {
                System.out.println("[SERVER] LandPlanet: All players have acted, transitioning to PlanetCargo");
                propertyChangeSupport.firePropertyChange("stateTransition", "LandPlanet", "PlanetCargo");
                setPlanetCargoState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "passPlanetSelection");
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
    public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setStateName(stateToString());
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setPlanetsCard(cardData);
            }

            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            snapshot.setRanking(game.getRanking());
            snapshot.setChoices(choices);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: LandPlanet snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare LandPlanet snapshot: " + e.getMessage());
            e.printStackTrace();
        }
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
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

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
