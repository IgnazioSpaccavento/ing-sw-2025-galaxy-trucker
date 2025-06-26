package org.example.States.Slavers;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Slavers;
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

public class DefeatSlaversState extends SlaversState{
    private final int lostAstronauts;
    private final Slavers card;
    private int removedAstronauts = 0;
    private final int currentPlayer;

    public DefeatSlaversState(Game game, Slavers card, int currentPlayer, int lostAstronauts) {
        super(game);
        this.card = card;
        this.currentPlayer = currentPlayer;
        int numAstronautPlayer = game.getRanking().get(currentPlayer).getKey().getShip().getNumAstronaut();
        if (lostAstronauts <= numAstronautPlayer) {
            this.lostAstronauts = lostAstronauts;
        } else {
            this.lostAstronauts = numAstronautPlayer;
        }
        
        System.out.println("DEBUG: DefeatSlaversState constructor called");
        support.firePropertyChange("gameState", null, this);
    }

    @Override
    public void removeAstronaut(Player player, Cabine cabin) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if(cabin.getNumAstronauts() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct Cabin");
        }

        System.out.println("DEBUG: DefeatSlaversState.removeAstronaut() called by " + player.getNickname());
        support.firePropertyChange("gameState", null, this);

        game.processPlayerAction(player.getNickname(), "removeAstronaut", () -> {
            cabin.removeAstronaut(1);
            removedAstronauts++;

            game.fireTuiMessage(player.getNickname() + " removed astronaut captured by slavers (removed: " + removedAstronauts + "/" + lostAstronauts + ")");
            game.notifyAllViews("playerAction", player.getNickname(), "removeAstronaut", "Astronaut removed from cabin");
        });
        game.forceSnapshotUpdate(player.getNickname(), "removeAstronaut");
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if(cabin.getNumAstronauts() == 2) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct Cabin");
        }
        if (removedAstronauts == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't retake astronauts that you didn't removed");
        }
        
        System.out.println("DEBUG: DefeatSlaversState.addAstronaut() called by " + player.getNickname());
        support.firePropertyChange("gameState", null, this);
        
        game.processPlayerAction(player.getNickname(), "addAstronaut", () -> {
            cabin.setNumAstronauts(cabin.getNumAstronauts() + 1);
            removedAstronauts--;

            game.fireTuiMessage(player.getNickname() + " restored astronaut to cabin (removed: " + removedAstronauts + "/" + lostAstronauts + ")");
            game.notifyAllViews("playerAction", player.getNickname(), "addAstronaut", "Astronaut added back to cabin");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addAstronaut");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void ready(Player player) {
        if(!allowedToChoose(player, currentPlayer)) {
            throw new IllegalStateException("Not your turn!");
        }
        if ((removedAstronauts != lostAstronauts)) {
            throw new IllegalStateException(player.getNickname() + ", you must remove exactly " + lostAstronauts + " astronauts (currently removed: " + removedAstronauts + ")");
        }

        System.out.println("DEBUG: DefeatSlaversState.ready() called by " + player.getNickname());
        support.firePropertyChange("gameState", null, this);

        game.processPlayerAction(player.getNickname(), "confirmAstronautLosses", () -> {
            game.fireTuiMessage(player.getNickname() + " confirmed astronaut losses to slavers: " + lostAstronauts + " astronauts captured");
            game.notifyAllViews("playerAction", player.getNickname(), "confirmAstronautLosses",
                    player.getNickname() + " completed slavers defeat consequences");

            card.nextPlayer();
        });

        game.forceSnapshotUpdate(player.getNickname(), "confirmAstronautLosses");
    }

    @Override
    public String stateToString(){
        return "Defeat Slavers";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setSlaversCard(cardData);
            }
            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            snapshot.setRanking(game.getRanking());
            snapshot.setCurrentPlayerIndex(currentPlayer);
            snapshot.setLostAstronauts(lostAstronauts);
            snapshot.setRemovedAstronauts(removedAstronauts);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating DefeatSlaversState snapshot: " + e.getMessage());
        }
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
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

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
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

}
