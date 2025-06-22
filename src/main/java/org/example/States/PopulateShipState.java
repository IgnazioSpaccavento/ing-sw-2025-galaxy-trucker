package org.example.States;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.VitalSupport;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.Component.VitalSupportData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PopulateShipStateSnapshot;
import org.example.Player;

public class PopulateShipState extends GameState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    List<Player> playersReady = new ArrayList<>();

    public PopulateShipState(Game game){
        super(game);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void chooseCabine(Player player, Cabine cabin) {
        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        Point cabinPosition = null;
        for(MutablePair<Component, Point> pair : cabins){
            if(pair.getKey().equals(cabin)) {
                cabinPosition = pair.getValue();
                break;
            }
        }

        if(cabinPosition == null) throw new IllegalArgumentException("Cabin not found!");

        int x = cabinPosition.x;
        int y = cabinPosition.y;

        if ((!hasBrownVitalSupport(player, x, y) && !hasPurpleVitalSupport(player, x, y)) || cabin.getIsCentral()) {
            throw new IllegalArgumentException("You can't change the astronauts in this cabin");
        }

        game.processPlayerAction(player.getNickname(), "chooseCabine", () -> {
            if (cabin.getNumAstronauts() > 1){
                if(hasBrownVitalSupport(player, x, y)) {
                    cabin.addAlien(Color.BLACK);
                }
                else if (hasPurpleVitalSupport(player, x, y)){
                    cabin.addAlien(Color.PINK);
                }
            } else {
                if (cabin.hasBrownAlien()) {
                    cabin.removeAlien();
                    cabin.addAlien(Color.PINK);
                }
                else {
                    cabin.removeAlien();
                    cabin.setNumAstronauts(2);
                }
            }
            game.fireTuiMessage(player.getNickname() + " modified cabin at (" + x + "," + y + ")");
        });
        game.notifyAllViews("playerAction", player.getNickname(), "chooseCabine", "Cabin at (" + x + "," + y + ") modified");
        game.notifyAllViews("shipUpdated", player.getNickname());
        game.forceSnapshotUpdate(player.getNickname(), "chooseCabine");
        support.firePropertyChange("cabinModified", null, cabin);
    }

    private boolean hasBrownVitalSupport(Player player, int x, int y) {
        List<MutablePair<Component, Point>> list = player.getShip().getComponentType(VitalSupport.class);
        List<VitalSupport> brownVitalSupports = new ArrayList<>();
        for (MutablePair<Component, Point> pair : list) {
            VitalSupport vitalSupport = (VitalSupport) pair.getKey();
            if (vitalSupport.getAlienColor().equals(Color.BLACK)) {
                brownVitalSupports.add(vitalSupport);
            }
        }
        return brownVitalSupports.contains(player.getShip().getComponent(x, y + 1)) || brownVitalSupports.contains(player.getShip().getComponent(x + 1, y)) || brownVitalSupports.contains(player.getShip().getComponent(x, y + 1)) || brownVitalSupports.contains(player.getShip().getComponent(x, y - 1));
    }

    private boolean hasPurpleVitalSupport(Player player, int x, int y) {
        List<MutablePair<Component, Point>> list = player.getShip().getComponentType(VitalSupport.class);
        List<VitalSupport> purpleVitalSupports = new ArrayList<>();
        for (MutablePair<Component, Point> pair : list) {
            VitalSupport vitalSupport = (VitalSupport) pair.getKey();
            if (vitalSupport.getAlienColor().equals(Color.PINK)) {
                purpleVitalSupports.add(vitalSupport);
            }
        }
        return purpleVitalSupports.contains(player.getShip().getComponent(x, y + 1)) || purpleVitalSupports.contains(player.getShip().getComponent(x + 1, y)) || purpleVitalSupports.contains(player.getShip().getComponent(x, y + 1)) || purpleVitalSupports.contains(player.getShip().getComponent(x, y - 1));
    }

    @Override
    public void ready(Player player) {
        if (playersReady.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + " you are already ready");
        }
        game.processPlayerAction(player.getNickname(), "ready", () -> {
            playersReady.add(player);
            game.fireTuiMessage(player.getNickname() + " is ready! (" + playersReady.size() + "/" + game.getNumPlayers() + ")");
        });
        game.notifyAllViews("playerAction", player.getNickname(), "ready", "Player ready (" + playersReady.size() + "/" + game.getNumPlayers() + ")");
        game.forceSnapshotUpdate(player.getNickname(), "ready");

        if (playersReady.size() == game.getNumPlayers()) {
            try{
                game.fireTuiMessage("All players ready! Transitioning to Draw Card State...");
                game.setNewGameState(new DrawCardState(game));
            } catch (Exception e){
                game.fireTuiMessage("Error transitioning to next state: " + e.getMessage());

            }
        }
        support.firePropertyChange("playerReady", null, player);
    }

    @Override
    public String stateToString() {
        return "Populate Ship State";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            PopulateShipStateSnapshot populateSnapshot = new PopulateShipStateSnapshot();

            List<String> readyPlayerNames = new ArrayList<>();
            for (Player player : playersReady) {
                readyPlayerNames.add(player.getNickname());
            }

            populateSnapshot.setPlayersReady(readyPlayerNames);
            populateSnapshot.setNumPlayersReady(playersReady.size());
            populateSnapshot.setTotalPlayers(game.getNumPlayers());
            populateSnapshot.setPhaseCompleted(playersReady.size() == game.getNumPlayers());

            Map<String, List<CabineData>> playerCabinsData = new HashMap<>();
            Map<String, List<VitalSupportData>> playerVitalSupportsData = new HashMap<>();

            for (Player player : game.getConnectedPlayersList()) {
                String playerNickname = player.getNickname();

                List<CabineData> cabinDataList = new ArrayList<>();
                List<MutablePair<Component, Point>> playerCabins = player.getShip().getComponentType(Cabine.class);

                for (MutablePair<Component, Point> pair : playerCabins) {
                    Cabine cabin = (Cabine) pair.getKey();
                    Point position = pair.getValue();

                    boolean canBeModified = !cabin.getIsCentral() &&
                            (hasBrownVitalSupport(player, position.x, position.y) ||
                                    hasPurpleVitalSupport(player, position.x, position.y));

                    CabineData cabinData = new CabineData(cabin.getId(), "Cabine", cabin.getCovered(), cabin.getIsCentral(), cabin.getNumAstronauts(), cabin.hasPurpleAlien(), cabin.hasBrownAlien(), canBeModified, position.x, position.y);
                    cabinDataList.add(cabinData);
                }

                playerCabinsData.put(playerNickname, cabinDataList);

                List<VitalSupportData> vitalSupportDataList = new ArrayList<>();
                List<MutablePair<Component, Point>> playerVitalSupports = player.getShip().getComponentType(VitalSupport.class);

                for (MutablePair<Component, Point> pair : playerVitalSupports) {
                    VitalSupport vitalSupport = (VitalSupport) pair.getKey();
                    Point position = pair.getValue();

                    String alienColorStr = "UNKNOWN";
                    if (vitalSupport.getAlienColor().equals(Color.BLACK)) {
                        alienColorStr = "BLACK";
                    } else if (vitalSupport.getAlienColor().equals(Color.PINK)) {
                        alienColorStr = "PINK";
                    }

                    VitalSupportData vitalSupportData = new VitalSupportData(vitalSupport.getId(), "VitalSupport", vitalSupport.getCovered(), alienColorStr, position.x, position.y);
                    vitalSupportDataList.add(vitalSupportData);
                }

                playerVitalSupportsData.put(playerNickname, vitalSupportDataList);
            }

            populateSnapshot.setPlayerCabins(playerCabinsData);
            populateSnapshot.setPlayerVitalSupports(playerVitalSupportsData);

            snapshot.setPopulateShipStateSnapshot(populateSnapshot);

            long endTime = System.currentTimeMillis();
            System.out.println("SERVER: PopulateShipState snapshot populated in " + (endTime - startTime) + "ms");

        } catch (Exception e) {
            System.err.println("Errore nel popolare PopulateShipStateSnapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Player> getPlayersReady() {
        return new ArrayList<>(playersReady);
    }

    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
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
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent) {throw new IllegalStateException("Wrong State");}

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
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public String takeUncoveredComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}
}
