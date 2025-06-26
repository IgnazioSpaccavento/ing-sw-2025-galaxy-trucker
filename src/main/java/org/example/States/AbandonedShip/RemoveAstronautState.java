package org.example.States.AbandonedShip;

import java.awt.Color;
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
import org.jetbrains.annotations.NotNull;

public class RemoveAstronautState extends AbandonedShipState {
    private int astronautRemoved;
    private final HashMap<Cabine, Integer> tempAstronauts;

    public RemoveAstronautState(Game game, AbandonedShip card) {
        super(game);
        this.card = card;
        astronautRemoved = 0;
        tempAstronauts = new HashMap<>();
    }

    @Override
    public String stateToString(){
        return "Remove Astronaut";
    }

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
            snapshot.setPlayerWhoChose(game.getRanking().get(playerWhoChoose).getKey());
            snapshot.setAStroCabine(tempAstronauts);

            // Aggiungo i dati di tutti i giocatori per la vista TUI
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: RemoveAstronautState snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare RemoveAstronautState snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] RemoveAstronautState.ready() called by " + player.getNickname());

        if(!allowedToChoose(player, playerWhoChoose)){
            throw new IllegalArgumentException(player.getNickname() + " hasn't landed.");
        }

        if(astronautRemoved != card.getNumNeededAstronaut()) {
            throw new IllegalStateException(player.getNickname() + " hasn't removed enough astronauts.");
        }

        System.out.println("[SERVER] RemoveAstronautState.ready() - player " + player.getNickname() + " is confirming astronaut removal");

        game.processPlayerAction(player.getNickname(), "confirmAstronautRemoval", () -> {
            for(Cabine c : tempAstronauts.keySet()) {
                c.removeAstronaut(tempAstronauts.get(c));
            }
            card.giveCredit(player);
            game.stepBack(player, card.getLostDays());

            game.fireTuiMessage(player.getNickname() + " has successfully completed the abandoned ship mission!");
            game.notifyAllViews("playerAction", player.getNickname(), "completedAbandonedShip",
                    player.getNickname() + " completed the abandoned ship mission");
        });

        game.forceSnapshotUpdate(player.getNickname(), "confirmAstronautRemoval");

        // Notify listeners about the state change
        if (propertyChangeSupport != null) {
            propertyChangeSupport.firePropertyChange("playerAction", null,
                new Object[]{player.getNickname(), "confirmAstronautRemoval", player.getNickname() + " completed the abandoned ship mission"});
        }

        card.nextState();
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine){
        System.out.println("[SERVER] RemoveAstronautState.chooseCabine() called by " + player.getNickname() + " for cabin at position");

        if(!allowedToChoose(player, playerWhoChoose)){
            throw new IllegalArgumentException(player.getNickname() + " hasn't landed.");
        }

        System.out.println("[SERVER] RemoveAstronautState.chooseCabine() - player " + player.getNickname() + " is selecting astronaut from cabin");

        game.processPlayerAction(player.getNickname(), "chooseCabine", () -> {
            if (!tempAstronauts.containsKey(cabine)) {
                tempAstronauts.put(cabine, 0);
            }

            if(cabine.getNumAstronauts() == tempAstronauts.get(cabine)) {
                astronautRemoved -= tempAstronauts.get(cabine);
                tempAstronauts.put(cabine, 0);
                game.fireTuiMessage(player.getNickname() + " reset astronaut removal from cabin");
            } else {
                astronautRemoved++;
                tempAstronauts.put(cabine, tempAstronauts.get(cabine) + 1);
                game.fireTuiMessage(player.getNickname() + " selected astronaut for removal from cabin");
            }
            game.notifyAllViews("playerAction", player.getNickname(), "chooseCabine", "Astronaut selection updated");
        });
        game.forceSnapshotUpdate(player.getNickname(), "chooseCabine");

        // Notify listeners about the state change
        if (propertyChangeSupport != null) {
            propertyChangeSupport.firePropertyChange("playerAction", null,
                new Object[]{player.getNickname(), "chooseCabine", "Astronaut selection updated"});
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
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent)  {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {
        throw new IllegalStateException("Wrong State");
    }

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
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {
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
