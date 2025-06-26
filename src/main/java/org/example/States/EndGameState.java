package org.example.States;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

public class EndGameState extends GameState {

    public EndGameState(Game game) {
        super(game);
        String finalMessage = game.endGame();
    }

    @Override
    public String stateToString() {
        return "EndGame";
    }

    @Override
    public void ready(Player player) {

    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setStateName(stateToString());
            snapshot.setTimestamp(startTime);
            snapshot.setLevel(game.getLevel());

            List<Player> sortedPlayers = getSortedPlayersByScore();
            List<String> finalRankings = new ArrayList<>();
            List<Integer> finalScores = new ArrayList<>();

            for (Player player : sortedPlayers) {
                finalRankings.add(player.getNickname());
                finalScores.add(player.getCredit());
            }

            snapshot.setFinalRankings(finalRankings);
            snapshot.setFinalScores(finalScores);

            List<Player> beautifulShipPlayers = game.getPlayersBeautifulShip();
            List<String> beautifulShipNames = new ArrayList<>();
            for (Player player : beautifulShipPlayers) {
                beautifulShipNames.add(player.getNickname());
            }
            snapshot.setBeautifulShipPlayers(beautifulShipNames);
            
            // Aggiungo i dati di tutti i giocatori per la vista TUI
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: EndGameState snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare EndGameState snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private List<Player> getSortedPlayersByScore() {
        List<Player> players = new ArrayList<>(game.getConnectedPlayersList());
        players.sort((p1, p2) -> Integer.compare(p2.getCredit(), p1.getCredit()));
        return players;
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
