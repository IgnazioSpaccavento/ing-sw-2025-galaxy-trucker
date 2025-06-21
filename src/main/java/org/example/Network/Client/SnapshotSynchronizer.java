package org.example.Network.Client;

import java.rmi.RemoteException;
import java.util.Map;

import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.Server.VirtualServer;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.TUIController;
import org.example.View.TUI.TUIRenderer;
import org.example.View.ViewController;

/**
 * Gestisce la sincronizzazione degli snapshot tra client e server
 */
public class SnapshotSynchronizer {
    private final VirtualServer stub;
    private final ViewController ui;
    private final DataConverter dataConverter;
    private final Object syncLock = new Object();
    private long lastSyncTime = 0;
    private static final long MIN_SYNC_INTERVAL = 1000;

    public SnapshotSynchronizer(VirtualServer stub, ViewController ui) {
        this.stub = stub;
        this.ui = ui;
        this.dataConverter = new DataConverter();
    }

    /**
     * Sincronizzazione standard con controllo di intervallo minimo
     */
    public void performSync(String gameName, Player associatedPlayer, Game localGame) throws RemoteException {
        synchronized (syncLock) {
            try {
                if (stub == null || associatedPlayer == null || gameName == null) {
                    return;
                }

                long currentTime = System.currentTimeMillis();
                
                // Richiedi sempre uno snapshot fresco per garantire sincronizzazione
                GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());

                if (snapshot != null) {
                    // Aggiorna lo stato locale
                    syncLocalGameWithSnapshot(snapshot, associatedPlayer, localGame);

                    // Aggiorna il renderer con il nuovo snapshot
                    updateRenderer(snapshot);

                    lastSyncTime = currentTime;
                }

            } catch (Exception e) {
                System.err.println("CLIENT: Error during sync: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Sincronizzazione immediata per eventi critici
     */
    public void performImmediateSync(String gameName, Player associatedPlayer, Game localGame) throws RemoteException {
        synchronized (syncLock) {
            try {
                if (stub == null || associatedPlayer == null || gameName == null) {
                    return;
                }

                // Richiedi uno snapshot immediato
                GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());

                if (snapshot != null) {
                    // Aggiorna immediatamente lo stato locale
                    syncLocalGameWithSnapshot(snapshot, associatedPlayer, localGame);

                    // Forza l'aggiornamento immediato della UI
                    updateRenderer(snapshot);
                    forceUIUpdate();

                    lastSyncTime = System.currentTimeMillis();
                }

            } catch (Exception e) {
                System.err.println("CLIENT: Error during immediate sync: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void syncLocalGameWithSnapshot(GameStateSnapshot snapshot, Player associatedPlayer, Game localGame) {
        synchronized (syncLock) {
            try {
                if (localGame == null || snapshot == null) {
                    return;
                }

                localGame.setLevel(snapshot.getLevel());
                localGame.setNumPlayers(snapshot.getNumPlayers());
                localGame.clearPlayers();

                if (snapshot.getPlayerShip() != null) {
                    dataConverter.updatePlayerFromSnapshot(snapshot.getPlayerShip(), associatedPlayer);
                    localGame.setNewPlayer(associatedPlayer);

                    syncTookComponentFromSnapshot(snapshot, associatedPlayer);
                }

                if (snapshot.getOtherPlayersShips() != null) {
                    for (Map.Entry<String, PlayerShipData> entry : snapshot.getOtherPlayersShips().entrySet()) {
                        if (!entry.getKey().equals(associatedPlayer.getNickname())) {
                            Player otherPlayer = dataConverter.createPlayerFromShipData(entry.getValue(), localGame.getLevel());
                            if (otherPlayer != null) {
                                localGame.setNewPlayer(otherPlayer);
                            }
                        }
                    }
                }

                GameState mockState = createMockState(snapshot.getStateName(), localGame);
                localGame.forceUpdateGameState(mockState);
                
                // Passa lo snapshot al TUIController per aggiornare il renderer
                if (ui instanceof TUIController) {
                    TUIController tuiController = (TUIController) ui;
                    tuiController.updateSnapshot(snapshot);
                }

            } catch (Exception e) {
                ui.displayError("Error syncing game state: " + e.getMessage());
            }
        }
    }

    private void syncTookComponentFromSnapshot(GameStateSnapshot snapshot, Player associatedPlayer) {
        try {
            Ship playerShip = associatedPlayer.getShip();
            dataConverter.syncTookComponent(snapshot, playerShip);
        } catch (Exception e) {
            ui.displayError("Error syncing took component: " + e.getMessage());
        }
    }

    private GameState createMockState(String stateName, Game localGame) {
        try {
            return switch (stateName) {
                case "No Action" -> new org.example.States.NoActionState(localGame);
                case "Ship Building" -> new org.example.States.ShipBuildingState(localGame);
                default -> new org.example.States.NoActionState(localGame) {
                    @Override
                    public String stateToString() {
                        return stateName;
                    }
                };
            };
        } catch (Exception e) {
            return new org.example.States.NoActionState(localGame);
        }
    }

    private void updateRenderer(GameStateSnapshot snapshot) {
        if (ui instanceof TUIController) {
            TUIController tuiController = (TUIController) ui;
            TUIRenderer renderer = tuiController.getRenderer();
            if (renderer != null) {
                renderer.updateServerSnapshot(snapshot);
            }
        }
    }

    private void forceUIUpdate() {
        if (ui instanceof TUIController) {
            TUIController tuiController = (TUIController) ui;
            tuiController.forceUpdate();
        }
        
        if (ui != null) {
            try {
                ui.updateGameView();
            } catch (Exception e) {
                ui.displayError("Error updating UI view: " + e.getMessage());
            }
        }
    }

    public long getLastSyncTime() {
        return lastSyncTime;
    }

    public static long getMinSyncInterval() {
        return MIN_SYNC_INTERVAL;
    }
} 