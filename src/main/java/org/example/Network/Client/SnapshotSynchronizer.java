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
import org.example.States.NoActionState;
import org.example.States.ShipBuildingState;
import org.example.View.TUI.TUIController;
import org.example.View.TUI.TUIRenderer;
import org.example.View.ViewController;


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
     * Performs synchronization between the local game state and a remote game snapshot
     * obtained from the server for a specific game and player. This method ensures that
     * the local game is updated with the current state from the server.
     *
     * @param gameName          the name of the game to synchronize; must not be null
     * @param associatedPlayer  the player associated with the synchronization request; must not be null
     * @param localGame         the local game instance to*/
    public void performSync(String gameName, Player associatedPlayer, Game localGame) throws RemoteException {
        synchronized (syncLock) {
            try {
                if (stub == null || associatedPlayer == null || gameName == null) {
                    return;
                }

                long currentTime = System.currentTimeMillis();
                
                
                GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());

                if (snapshot != null) {
                    
                    syncLocalGameWithSnapshot(snapshot, associatedPlayer, localGame);

                    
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
     * Performs an immediate synchronization of the local game state with the server snapshot.
     * Ensures that the local representation of the game stays consistent with the server-side data.
     * This method executes the synchronization process immediately, bypassing any interval restrictions.
     *
     * @param gameName        the name of the game to synchronize; must not be null
     * @param associatedPlayer the player associated with the synchronization; must not be null
     * @param localGame       the local game instance to update based on snapshot data; must not be null
     * @throws RemoteException if a communication-related*/
    public void performImmediateSync(String gameName, Player associatedPlayer, Game localGame) throws RemoteException {
        synchronized (syncLock) {
            try {
                if (stub == null || associatedPlayer == null || gameName == null) {
                    return;
                }

                
                GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());

                if (snapshot != null) {
                    
                    syncLocalGameWithSnapshot(snapshot, associatedPlayer, localGame);

                    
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

    /**
     * Synchronizes the local game state with the provided snapshot, including updating the player data,
     * game level, state, and associated components. This method ensures thread safety during the synchronization process.
     *
     * @param snapshot The {@code GameStateSnapshot} that contains the state details to be used for synchronization.
     * @param associatedPlayer The {@code Player} object associated with this local game that will be updated.
     * @param localGame The {@code Game} instance representing the local game*/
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
                
                
                if (ui.getClass() == TUIController.class) {
                    TUIController tuiController = (TUIController) ui;
                    tuiController.updateSnapshot(snapshot);
                }

            } catch (Exception e) {
                ui.displayError("Error syncing game state: " + e.getMessage());
            }
        }
    }

    /**
     * Synchronizes the "took component" status from the provided game state snapshot
     * for the specified player by updating the player's ship state accordingly.
     *
     * @param snapshot the game state snapshot to synchronize the "took component" status from
     * @param associatedPlayer the player whose ship state is to be updated based on the snapshot
     */
    private void syncTookComponentFromSnapshot(GameStateSnapshot snapshot, Player associatedPlayer) {
        try {
            Ship playerShip = associatedPlayer.getShip();
            dataConverter.syncTookComponent(snapshot, playerShip);
        } catch (Exception e) {
            ui.displayError("Error syncing took component: " + e.getMessage());
        }
    }

    /**
     * Creates a mock or placeholder GameState instance based on the specified state name.
     * If the state name matches predefined state types, it constructs and returns the corresponding GameState.
     * If an unknown state name is provided, a default GameState is returned that overrides the stateToString method
     * to reflect the provided state name. If an exception occurs during the creation of the GameState,
     * it returns a default "No Action" Game*/
    private GameState createMockState(String stateName, Game localGame) {
        try {
            return switch (stateName) {
                case "No Action" -> new NoActionState(localGame);
                case "Ship Building" -> new ShipBuildingState(localGame);
                default -> new NoActionState(localGame) {
                    @Override
                    public String stateToString() {
                        return stateName;
                    }
                };
            };
        } catch (Exception e) {
            return new NoActionState(localGame);
        }
    }

    /**
     * Updates the renderer associated with the Text User Interface (TUI) controller if available.
     * The method checks if the current user interface is an instance of {@code TUIController}, retrieves
     * its renderer, and updates the renderer with the provided game state snapshot.
     *
     * @param snapshot The {@code GameStateSnapshot} containing the game state information to update the renderer.
     */
    private void updateRenderer(GameStateSnapshot snapshot) {
        if (ui.getClass() == TUIController.class) {
            TUIController tuiController = (TUIController) ui;
            TUIRenderer renderer = tuiController.getRenderer();
            if (renderer != null) {
                renderer.updateServerSnapshot(snapshot);
            }
        }
    }

    /**
     * Forces an update of the user interface (UI) tied to the current instance.
     *
     * This method performs a specific update process depending on the type of UI being used:
     * - If the UI is an instance of `TUIController`, it casts the UI to `TUIController` and invokes the `forceUpdate` method.
     * - For any UI implementation, the `updateGameView` method is called to refresh the UI's game display.
     *
     * If an exception occurs during the UI update process*/
    private void forceUIUpdate() {
        if (ui.getClass() == TUIController.class) {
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

} 