package org.example.States.Planets;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Planets;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.States.DrawCardState;

public class PlanetCargo extends PlanetsState{
    private final List<Player> readyPlayer;

    public PlanetCargo(Game game, Planets card) {
        super(game, card);
        this.readyPlayer = new ArrayList<>();
        this.card = card;
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        System.out.println("[SERVER] PlanetCargo.addCargo called for player: " + player.getNickname() + ", color: " + color + ", cargoHold: " + cargoHold);

        List<MutablePair<Component, Point>> cargoInShip = player.getShip().getComponentType(CargoHold.class);

        boolean cargoHoldPresent = cargoInShip.stream()
                .map(MutablePair::getKey)
                .anyMatch(component -> component == cargoHold);

        if (!cargoHoldPresent) {
            throw new IllegalArgumentException(player.getNickname() + ", this cargo hold is not in your ship.");
        }

        if (!choices.containsKey(player)) {
            throw new IllegalArgumentException(player.getNickname() + ", you must choose a planet first.");
        }

        Map<Color, Integer> cargo = card.getCargoPlanet().get(choices.get(player));

        if (!cargo.containsKey(color) || cargo.get(color) <= 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you don't have " + color + " cargo available.");
        }

        if (cargoHold.getAvailableSpace() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", this cargo hold is full");
        }

        if(!cargoHold.getSpecial() && color.equals(Color.RED)) {
            throw new IllegalArgumentException(player.getNickname() + ", this cargo hold is not special");
        }

        game.processPlayerAction(player.getNickname(), "addCargo", () -> {
            cargo.put(color, cargo.get(color) - 1);
            cargoHold.addCargo(color);

            game.fireTuiMessage(player.getNickname() + " added " + getColorName(color) + " cargo to cargo hold");
            game.notifyAllViews("playerAction", player.getNickname(), "addCargo",
                    "Added " + getColorName(color) + " cargo");

            System.out.println("[SERVER] PlanetCargo: Player " + player.getNickname() + " added " + getColorName(color) + " cargo");
            propertyChangeSupport.firePropertyChange("cargoAdded", null, player.getNickname() + ":" + getColorName(color));
        });

        game.forceSnapshotUpdate(player.getNickname(), "addCargo");

    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        System.out.println("[SERVER] PlanetCargo.removeCargo called for player: " + player.getNickname() + ", color: " + color + ", cargoHold: " + cargoHold);

        if(!cargoHold.getCargo().contains(color)){
            throw new IllegalArgumentException(player.getNickname() + ", you don't have " + color + " cargo in that cargo hold.");
        }
        if (!choices.containsKey(player)) {
            throw new IllegalArgumentException(player.getNickname() + ", you must choose a planet first.");
        }
        game.processPlayerAction(player.getNickname(), "removeCargo", () -> {
            cargoHold.removeCargo(color);
            Map<Color, Integer> cargo = card.getCargoPlanet().get(choices.get(player));
            cargo.put(color, cargo.get(color) + 1);

            game.fireTuiMessage(player.getNickname() + " removed " + getColorName(color) + " cargo from cargo hold");
            game.notifyAllViews("playerAction", player.getNickname(), "removeCargo",
                    "Removed " + getColorName(color) + " cargo");

            System.out.println("[SERVER] PlanetCargo: Player " + player.getNickname() + " removed " + getColorName(color) + " cargo");
            propertyChangeSupport.firePropertyChange("cargoRemoved", null, player.getNickname() + ":" + getColorName(color));
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeCargo");

    }

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] PlanetCargo.ready called for player: " + player.getNickname());

        if(readyPlayer.contains(player)){
            throw new IllegalArgumentException(player.getNickname() + " you have already press ready.");
        }
        game.processPlayerAction(player.getNickname(), "readyPlanetCargo", () -> {
            readyPlayer.add(player);

            game.fireTuiMessage(player.getNickname() + " is ready to leave the planet");
            game.notifyAllViews("playerAction", player.getNickname(), "readyPlanetCargo",
                    player.getNickname() + " is ready");

            System.out.println("[SERVER] PlanetCargo: Player " + player.getNickname() + " is ready to leave planet");
            propertyChangeSupport.firePropertyChange("playerReady", null, player.getNickname());

            if (readyPlayer.size() == choices.size()) {
                System.out.println("[SERVER] PlanetCargo: All players ready! Moving to next phase with " + card.getLostDays() + " days lost");
                propertyChangeSupport.firePropertyChange("stateTransition", "PlanetCargo", "DrawCardState");

                for (int i = readyPlayer.size() - 1; i >= 0; i--) {
                    game.stepBack(readyPlayer.get(i), card.getLostDays());
                }
                game.fireTuiMessage("All players ready! Moving to next phase with " + card.getLostDays() + " days lost");
                game.setNewGameState(new DrawCardState(game));
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "readyPlanetCargo");
    }

    @Override
    public String stateToString(){
        return "Planet Cargo";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setStateName(stateToString());
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setPlanetsCard(cardData);
            }
            List<String> readyPlayers = new ArrayList<>();
            for(Player p : readyPlayer)
                readyPlayers.add(p.getNickname());

            snapshot.setReadyPlayers(readyPlayers);
            snapshot.setChoices(choices);
            snapshot.setPlanetCargo(card.getCargoPlanet());

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: PlanetCargo snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare PlanetCargo snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Player> getReadyPlayers() {
        return new ArrayList<>(readyPlayer);
    }

    public boolean isPlayerReady(Player player) {
        return readyPlayer.contains(player);
    }

    public Planets getCard() {
        return card;
    }

    public HashMap<Player, Integer> getChoices() {
        return new HashMap<>(choices);
    }

    public boolean hasPlayerChosenPlanet(Player player) {
        return choices.containsKey(player);
    }

    public Integer getPlayerPlanetChoice(Player player) {
        return choices.get(player);
    }

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.YELLOW)) return "Yellow";
        if (color.equals(Color.WHITE)) return "White";
        if (color.equals(Color.BLACK)) return "Black";
        return "Unknown";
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
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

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

