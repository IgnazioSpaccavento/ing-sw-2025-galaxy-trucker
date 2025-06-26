package org.example.States.CombatZone;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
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

public class MinAstronautState extends CombatZoneState {
    private final List<Player> readyPlayers;
    private final Player selectedPlayer;
    private final String zoneType; // "zoneOne", "zoneTwo", or "zoneThree"

    public MinAstronautState(Game game, CombatZone card, String zoneType) {
        super(game, card);
        this.readyPlayers = new ArrayList<>();
        this.zoneType = zoneType;
        this.selectedPlayer = game.getMinAstronautPlayer();
        card.setPlayerOne(selectedPlayer);
    }

    @Override
    public String stateToString() {
        return "Min Astronaut Selection";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        snapshot.setStateName("MinAstronautState");
        snapshot.setCurrentZone(card.getCurrentZone());
        snapshot.setMinAstronautPlayer(selectedPlayer.getNickname());
        snapshot.setZoneType(zoneType);
        
        // Imposta la carta CombatZone nello snapshot
        if (card != null) {
            AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
            snapshot.setCombatZoneCard(cardData);
        }
        
        // Popola l'elenco dei nomi dei giocatori
        List<String> playerNames = new ArrayList<>();
        for (Player player : game.getPlayers()) {
            playerNames.add(player.getNickname());
        }
        snapshot.setPlayerNames(playerNames);
        
        // Popola l'elenco dei giocatori pronti
        List<String> readyPlayerNames = new ArrayList<>();
        for (Player player : readyPlayers) {
            readyPlayerNames.add(player.getNickname());
        }
        snapshot.setReadyPlayers(readyPlayerNames);

        Map<String, PlayerShipData> allPlayersData = new HashMap<>();
        for (Player player : game.getPlayers()) {
            PlayerShipData playerData = convertPlayerToShipData(player);
            allPlayersData.put(player.getNickname(), playerData);
        }
        snapshot.setAllPlayersData(allPlayersData);

    }

    @Override
    public void ready(Player player) {
        System.out.println(player);
        if (readyPlayers.contains(player)) {
            throw new IllegalStateException(player.getNickname() + ", you are already ready!");
        }

        game.processPlayerAction(player.getNickname(), "readyForMinAstronaut", () -> {
            readyPlayers.add(player);

            game.fireTuiMessage(player.getNickname() + " confirmed the minimum astronaut selection!");
            game.notifyAllViews("playerAction", player.getNickname(), "readyForMinAstronaut",
                    player.getNickname() + " ready for min astronaut phase");

            // Quando tutti sono pronti, continua alla prossima fase
            if (readyPlayers.size() == game.getRanking().size()) {
                game.fireTuiMessage("All players confirmed! " + selectedPlayer.getNickname() + 
                    " has the fewest astronauts and will face the penalty.");
                
                // Imposta il giocatore nella zona appropriata PRIMA di chiamare nextState()
                switch (zoneType) {
                    case "Zona Uno":
                        card.setPlayerOne(selectedPlayer);
                        break;
                    case "Zona Due":
                        card.setPlayerTwo(selectedPlayer);
                        break;
                    case "Zona Tre":
                        card.setPlayerThree(selectedPlayer);
                        break;
                }
                
                card.nextState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "readyForMinAstronaut");
    }

    public List<Player> getReadyPlayers() {
        return new ArrayList<>(readyPlayers);
    }

    // Override dei metodi non permessi in questo stato
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void choosePlanet(Player player, int planet) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public AdventureCard drawCard(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void finishShip(Player player, int level) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void putComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeBattery(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void shiftClockWise90(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwDices(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {
        throw new IllegalStateException("Wrong State");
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
    public void choosePartShip(Player player, int choice) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void leaveDeck(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeBookedComponent(Player player, int id) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon doubleCannon) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public String takeUncoveredComponent(Player player, int id) {
        throw new IllegalStateException("Wrong State");
    }
} 