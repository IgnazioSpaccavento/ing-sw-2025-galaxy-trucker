package org.example.States;

import java.awt.Color;
import java.awt.Point;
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
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.DTO.PopulateShipStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;

public class PopulateShipState extends GameState {
    List<Player> playersReady = new ArrayList<>();
    private final List<String> recentCabinChanges = new ArrayList<>();
    private final Map<String, Boolean> playerHasBrownAlien = new HashMap<>();
    private final Map<String, Boolean> playerHasPurpleAlien = new HashMap<>();
    
    private final Map<String, Map<Point, CabineData>> pendingCabinChanges = new HashMap<>();

    public PopulateShipState(Game game){
        super(game);
        System.out.println("[SERVER] PopulateShipState constructor called - creating new PopulateShipState");
        for (Player player : game.getConnectedPlayersList()) {
            initializePlayerAlienState(player);
        }
        System.out.println("[SERVER] PopulateShipState initialization completed");
    }
    
    /**
     * Inizializza lo stato degli alieni per un giocatore
     */
    private void initializePlayerAlienState(Player player) {
        String playerName = player.getNickname();
        boolean hasBrown = false;
        boolean hasPurple = false;
        
        List<MutablePair<Component, Point>> cabins = player.getShip().getComponentType(Cabine.class);
        for (MutablePair<Component, Point> pair : cabins) {
            Cabine cabin = (Cabine) pair.getKey();
            if (cabin.hasBrownAlien()) {
                hasBrown = true;
            }
            if (cabin.hasPurpleAlien()) {
                hasPurple = true;
            }
        }
        
        playerHasBrownAlien.put(playerName, hasBrown);
        playerHasPurpleAlien.put(playerName, hasPurple);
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

        int astronautsBefore = cabin.getNumAstronauts();
        boolean hadBrownAlienBefore = cabin.hasBrownAlien();
        boolean hadPurpleAlienBefore = cabin.hasPurpleAlien();

        String playerName = player.getNickname();
        boolean currentHasBrown = playerHasBrownAlien.getOrDefault(playerName, false);
        boolean currentHasPurple = playerHasPurpleAlien.getOrDefault(playerName, false);
        
        CabineData previewCabin = createCabinPreview(cabin, x, y, player, currentHasBrown, currentHasPurple);
        
        if (!pendingCabinChanges.containsKey(playerName)) {
            pendingCabinChanges.put(playerName, new HashMap<>());
        }
        pendingCabinChanges.get(playerName).put(new Point(x, y), previewCabin);
        
        game.forceSnapshotUpdate(player.getNickname(), "chooseCabinePending");

        game.processPlayerAction(player.getNickname(), "chooseCabine", () -> {
            try {
                if (cabin.getNumAstronauts() > 1){
                    if(hasBrownVitalSupport(player, x, y) && !currentHasBrown) {
                        cabin.addAlien(Color.BLACK);
                        playerHasBrownAlien.put(playerName, true);
                    }else if (hasPurpleVitalSupport(player, x, y) && !currentHasPurple){
                        cabin.addAlien(Color.PINK);
                        playerHasPurpleAlien.put(playerName, true);
                    } else {
                        if (hasBrownVitalSupport(player, x, y) && currentHasBrown) {
                            throw new IllegalArgumentException("You already have a Brown alien in your ship. Maximum one alien per color allowed.");
                        } else if (hasPurpleVitalSupport(player, x, y) && currentHasPurple) {
                            throw new IllegalArgumentException("You already have a Purple alien in your ship. Maximum one alien per color allowed.");
                        }
                    }
                } else {
                    if (cabin.hasBrownAlien() && hasPurpleVitalSupport(player, x, y) && !currentHasPurple) {
                        cabin.removeAlien();
                        cabin.addAlien(Color.PINK);
                        playerHasPurpleAlien.put(playerName, true);
                        playerHasBrownAlien.put(playerName, false);
                    }else {
                        if (cabin.hasBrownAlien()) {
                            playerHasBrownAlien.put(playerName, false);
                        }
                        if (cabin.hasPurpleAlien()) {
                            playerHasPurpleAlien.put(playerName, false);
                        }
                        cabin.removeAlien();
                        cabin.setNumAstronauts(2);
                    }
                }

                System.out.println("SERVER:  -a" + cabin.getNumAstronauts() + "    -b" + cabin.hasBrownAlien() + "    -p" + cabin.hasPurpleAlien());

                String changeMessage = createCabinChangeMessage(player.getNickname(), x, y, astronautsBefore, hadBrownAlienBefore, hadPurpleAlienBefore, cabin);
                game.fireTuiMessage(changeMessage);

                String timestampedMessage = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date()) + " - " + changeMessage;
                recentCabinChanges.add(timestampedMessage);
                if (recentCabinChanges.size() > 10) {
                    recentCabinChanges.removeFirst();
                }

            } catch (Exception e) {
                throw e;
            }

        });
        
        game.notifyAllViews("playerAction", player.getNickname(), "chooseCabine", "Cabin at (" + x + "," + y + ") modified");
        game.notifyAllViews("shipUpdated", player.getNickname());
        game.forceSnapshotUpdate(player.getNickname(), "chooseCabine");
    }
    
    private String createCabinChangeMessage(String playerName, int x, int y, int astronautsBefore, boolean hadBrownAlienBefore, boolean hadPurpleAlienBefore, Cabine cabin) {
        StringBuilder message = new StringBuilder();
        message.append(playerName).append(" modified cabin at (").append(x).append(",").append(y).append("): ");
        
        if (astronautsBefore > 1) {
            if (cabin.hasBrownAlien()) {
                message.append("👥").append(astronautsBefore).append(" astronauts → 👽 Brown alien");
            } else if (cabin.hasPurpleAlien()) {
                message.append("👥").append(astronautsBefore).append(" astronauts → 👽 Purple alien");
            }
        }else if (cabin.getNumAstronauts() > 1) {
            if (hadBrownAlienBefore) {
                message.append("👽 Brown alien → 👥").append(cabin.getNumAstronauts()).append(" astronauts");
            } else if (hadPurpleAlienBefore) {
                message.append("👽 Purple alien → 👥").append(cabin.getNumAstronauts()).append(" astronauts");
            }
        } else {
            if (hadBrownAlienBefore && cabin.hasPurpleAlien()) {
                message.append("👽 Brown alien → 👽 Purple alien");
            } else if (hadPurpleAlienBefore && cabin.hasBrownAlien()) {
                message.append("👽 Purple alien → 👽 Brown alien");
            }
        }
        
        return message.toString();
    }

    /**
     * Crea un preview del cambiamento della cabina senza applicarlo
     */
    private CabineData createCabinPreview(Cabine cabin, int x, int y, Player player, boolean currentHasBrown, boolean currentHasPurple) {
        boolean isCentral = cabin.getIsCentral();
        int numAstronauts = cabin.getNumAstronauts();
        boolean hasBrownAlien = cabin.hasBrownAlien();
        boolean hasPurpleAlien = cabin.hasPurpleAlien();
        
        if (numAstronauts > 1) {
            if (hasBrownVitalSupport(player, x, y) && !currentHasBrown) {
                numAstronauts = 1;
                hasBrownAlien = true;
                hasPurpleAlien = false;
            } else if (hasPurpleVitalSupport(player, x, y) && !currentHasPurple) {
                numAstronauts = 1;
                hasBrownAlien = false;
                hasPurpleAlien = true;
            }
        } else {
            if (hasBrownAlien && hasPurpleVitalSupport(player, x, y) && !currentHasPurple) {
                numAstronauts = 1;
                hasBrownAlien = false;
                hasPurpleAlien = true;
            } else {
                numAstronauts = 2;
                hasBrownAlien = false;
                hasPurpleAlien = false;
            }
        }
        
        boolean canBeModified = !isCentral && (hasBrownVitalSupport(player, x, y) || hasPurpleVitalSupport(player, x, y));
        
        return new CabineData(cabin.getId(), "Cabine", cabin.getCovered(), isCentral, numAstronauts, hasPurpleAlien, hasBrownAlien, canBeModified, x, y);
    }

    private boolean hasBrownVitalSupport(Player player, int x, int y) {
        List<MutablePair<Component, Point>> list = player.getShip().getComponentType(VitalSupport.class);
        for (MutablePair<Component, Point> pair : list) {
            VitalSupport vitalSupport = (VitalSupport) pair.getKey();
            if (vitalSupport.getAlienColor().equals(java.awt.Color.BLACK)) {
                Point pos = pair.getValue();
                if (pos.x == x - 1 && pos.y == y && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x + 1 && pos.y == y && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x && pos.y == y - 1 && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x && pos.y == y + 1 && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
            }
        }
        return false;
    }

    private boolean hasPurpleVitalSupport(Player player, int x, int y) {
        List<MutablePair<Component, Point>> list = player.getShip().getComponentType(VitalSupport.class);
        for (MutablePair<Component, Point> pair : list) {
            VitalSupport vitalSupport = (VitalSupport) pair.getKey();
            if (vitalSupport.getAlienColor().equals(java.awt.Color.PINK)) {
                Point pos = pair.getValue();
                if (pos.x == x - 1 && pos.y == y && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x + 1 && pos.y == y && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x && pos.y == y - 1 && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
                if (pos.x == x && pos.y == y + 1 && areConnectionsCompatible(player.getShip(), pos.x, pos.y, x, y)) return true;
            }
        }
        return false;
    }

    private boolean areConnectionsCompatible(Ship ship, int x1, int y1, int x2, int y2) {
        Component c1 = ship.getComponent(x1, y1);
        Component c2 = ship.getComponent(x2, y2);
        if (c1 == null || c2 == null) return false;
        if (x1 == x2 - 1 && y1 == y2) {
            return c1.getBack().checkCompatibility(c2.getFront());
        } else if (x1 == x2 + 1 && y1 == y2) {
            return c1.getFront().checkCompatibility(c2.getBack());
        } else if (x1 == x2 && y1 == y2 - 1) {
            return c1.getRight().checkCompatibility(c2.getLeft());
        } else if (x1 == x2 && y1 == y2 + 1) {
            return c1.getLeft().checkCompatibility(c2.getRight());
        }
        return false;
    }

    @Override
    public void ready(Player player) {
        if (playersReady.contains(player)) {
            throw new IllegalArgumentException(player.getNickname() + " you are already ready");
        }
        game.processPlayerAction(player.getNickname(), "ready", () -> {
            playersReady.add(player);
            pendingCabinChanges.remove(player.getNickname());
            game.fireTuiMessage(player.getNickname() + " is ready! (" + playersReady.size() + "/" + game.getNumPlayers() + ")");
        });
        game.notifyAllViews("playerAction", player.getNickname(), "ready", "Player ready (" + playersReady.size() + "/" + game.getNumPlayers() + ")");
        game.forceSnapshotUpdate(player.getNickname(), "ready");

        if (playersReady.size() == game.getNumPlayers()) {
            try{
                pendingCabinChanges.clear();
                game.fireTuiMessage("All players ready! Transitioning to Draw Card State...");
                game.setNewGameState(new DrawCardState(game));
            } catch (Exception e){
                game.fireTuiMessage("Error transitioning to next state: " + e.getMessage());

            }
        }
    }

    @Override
    public String stateToString() {
        String stateName = "Populate Ship";
        System.out.println("[SERVER] PopulateShipState.stateToString() called - returning: \"" + stateName + "\"");
        return stateName;
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setStateName(stateToString());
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
            
            populateSnapshot.setRecentCabinChanges(new ArrayList<>(recentCabinChanges));
            
            Map<String, List<CabineData>> pendingChanges = new HashMap<>();
            for (Map.Entry<String, Map<Point, CabineData>> entry : pendingCabinChanges.entrySet()) {
                String playerName = entry.getKey();
                List<CabineData> changes = new ArrayList<>(entry.getValue().values());
                pendingChanges.put(playerName, changes);
            }
            populateSnapshot.setPendingCabinChanges(pendingChanges);

            snapshot.setPopulateShipStateSnapshot(populateSnapshot);
            
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: PopulateShipState snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare PopulateShipStateSnapshot: " + e.getMessage());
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
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent) {throw new IllegalStateException("Wrong State");}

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
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public String takeUncoveredComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}
}
