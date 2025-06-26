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
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

public class LandStation extends AbandonedStationState {
    private final AbandonedStation card;
    private final Deque<Integer> enoughAstroPlayers;
    private final List<Player> playersWhoPassed;
    private final List<String> enoughAstroNicknames;

    /// CONSTRUCTOR: ////////////////////////////////////////////////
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

    @Override
    public String stateToString(){
        return "Land Station";
    }

    @Override
    public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setStateName(stateToString());
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setAbandonedStationCard(cardData);
            }

            snapshot.setPassedPlayers(playersWhoPassed);
            if(enoughAstroPlayers.peek() != null){
                int currentPlayer = enoughAstroPlayers.peek();
                snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            }
            snapshot.setRanking(game.getRanking());
            snapshot.setLandingPlayer(getLandingPlayer());
            snapshot.setEnoughAstroPlayers(enoughAstroNicknames.stream().toList());
            
            // Aggiungo i dati di tutti i giocatori per la vista TUI
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: LandStation snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare LandStation snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void ready(Player player){
        System.out.println("[SERVER] LandStation.ready() called by " + player.getNickname());
        
        if(enoughAstroPlayers.peek() != null && !allowedToChoose(player, enoughAstroPlayers.peek()))
            throw new IllegalStateException(player.getNickname() + " isn't your turn now");

        System.out.println("[SERVER] LandStation.ready() - player " + player.getNickname() + " is landing at the abandoned station");

        game.processPlayerAction(player.getNickname(), "landAtStation", () -> {
            setLandingPlayer(game.getPlayerIndex(player));
            card.setCurrentLandingPlayer(game.getPlayerIndex(player));

            game.fireTuiMessage(player.getNickname() + " has landed at the abandoned station!");
            game.notifyAllViews("playerAction", player.getNickname(), "landAtStation",
                    player.getNickname() + " landed at the abandoned station");

            // Notify GUI listeners
            propertyChangeSupport.firePropertyChange("stateChanged", null, "landAtStation");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "landAtStation");
    }


    @Override
    public void pass(Player player){
        System.out.println("[SERVER] LandStation.pass() called by " + player.getNickname());
        
        if(enoughAstroPlayers.peek() != null && !allowedToChoose(player, enoughAstroPlayers.peek()))
            throw new IllegalStateException(player.getNickname() + " isn't your turn now");

        System.out.println("[SERVER] LandStation.pass() - player " + player.getNickname() + " is passing on the abandoned station");

        game.processPlayerAction(player.getNickname(), "skipStation", () -> {
            enoughAstroPlayers.pop();
            playersWhoPassed.add(player);
            game.fireTuiMessage(player.getNickname() + " has passed on landing at the station.");
            game.notifyAllViews("playerAction", player.getNickname(), "skipStation",
                    player.getNickname() + " skipped the abandoned station");

            // Notify GUI listeners
            propertyChangeSupport.firePropertyChange("stateChanged", null, "skipStation");

            if(enoughAstroPlayers.isEmpty()){
                game.fireTuiMessage("All players have made their choice. Moving to next phase.");
                card.nextState();
                card.nextState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "skipStation");
    }

    public int getCurrentPlayerTurn() {
        return enoughAstroPlayers.isEmpty() ? -1 : enoughAstroPlayers.peek();
    }

    public Player getCurrentPlayerObject() {
        int currentPlayer = getCurrentPlayerTurn();
        if (currentPlayer >= 0 && currentPlayer < game.getRanking().size()) {
            return game.getRanking().get(currentPlayer).getKey();
        }
        return null;
    }

    public boolean isPlayerTurn(Player player) {
        return allowedToChoose(player, getCurrentPlayerTurn());
    }

    public AbandonedStation getCard() {
        return card;
    }

    public Deque<Integer> getEnoughAstroPlayers() {
        return enoughAstroPlayers;
    }

    public boolean hasPlayersWaiting() {
        return !enoughAstroPlayers.isEmpty();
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
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

}
