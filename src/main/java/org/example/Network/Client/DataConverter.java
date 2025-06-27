package org.example.Network.Client;

import java.awt.Color;
import java.util.List;

import org.example.Components.Component;
import org.example.Components.Empty;
import org.example.EnumerationType.ConnectionType;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.Ship.Ship;


/**
 * The DataConverter class provides methods to synchronize and convert
 * data between various game objects, primarily focusing on player and ship data.
 * It includes functionality for updating player states, synchronizing ship components,
 * and handling data transformations.
 */
public class DataConverter {

 
    /**
     * Updates the state of a Player object based on the provided snapshot data from PlayerShipData.
     * It synchronizes the player's credit, ship configuration, cargo list, and booked components
     * based on the snapshot data.
     *
     * @param shipData The PlayerShipData object containing the snapshot data to update from.
     *                 If this is null, the method will not perform any updates.
     * @param associatedPlayer The Player object to be updated. If this is null or the Player's ship is null,
     *                         the method will not perform any updates.
     */
    public void updatePlayerFromSnapshot(PlayerShipData shipData, Player associatedPlayer) {
        if (shipData == null || associatedPlayer == null || associatedPlayer.getShip() == null) {
            return;
        }

        Ship ship = associatedPlayer.getShip();

        try {
            associatedPlayer.setCredit(shipData.getCredit());

            if (shipData.getShipGrid() != null) {
                updateShipGrid(shipData.getShipGrid(), ship);
            }

            if (shipData.getCargoList() != null) {
                ship.getCargo().clear();
                for (String colorStr : shipData.getCargoList()) {
                    ship.getCargo().add(getColorFromString(colorStr));
                }
            }
            
            
            if (shipData.getBookedComponents() != null) {
                syncBookedComponents(shipData, ship);
            }

        } catch (Exception e) {
            System.err.println("Error updating player from snapshot: " + e.getMessage());
        }
    }


    /**
     * Synchronizes the booked components of a ship with the provided player ship data.
     * This method updates the ship's booked components based on the corresponding
     * component data from the player ship data.
     *
     * @param shipData the player ship data containing the booked components to be synchronized
     * @param ship the ship whose booked components are being updated
     */
    private void syncBookedComponents(PlayerShipData shipData, Ship ship) {
        try {
            
            List<Component> bookedList = ship.getBookedComponents();
            bookedList.set(0, null);
            bookedList.set(1, null);
            
            
            int index = 0;
            for (ComponentData bookedData : shipData.getBookedComponents()) {
                if (bookedData != null && index < 2) {
                    Component bookedComponent = createComponentFromData(bookedData);
                    if (bookedComponent != null) {
                        bookedList.set(index, bookedComponent);
                        index++;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error syncing booked components: " + e.getMessage());
        }
    }

    /**
     * Synchronizes the components currently being "took" (interacted with or held) by the player's ship
     * with the corresponding data from the server snapshot. This ensures consistency between the local
     * state and the server's authoritative state.
     *
     * @param snapshot The current snapshot of the game state received from the server.
     * @param playerShip The ship instance representing the player's current state.
     */
    public void syncTookComponent(GameStateSnapshot snapshot, Ship playerShip) {
        try {
            Component currentTookComponent = playerShip.getTookComponent();

            if (snapshot.getTookComponent() != null) {
                ComponentData serverTookData = snapshot.getTookComponent();

                if (currentTookComponent == null || currentTookComponent.getId() != serverTookData.getId()) {
                    if (currentTookComponent != null) {
                        playerShip.leaveComponent();
                    }
                    Component realComponent = createComponentFromData(serverTookData);
                    if (realComponent != null) {
                        playerShip.takeComponent(realComponent);
                    }
                } else {
                    playerShip.leaveComponent();
                    Component realComponent = createComponentFromData(serverTookData);
                    if (realComponent != null) {
                        playerShip.takeComponent(realComponent);
                    }
                }
            } else {
                if (currentTookComponent != null) {
                    playerShip.leaveComponent();
                }
            }
        } catch (Exception e) {
            System.err.println("Error syncing took component: " + e.getMessage());
        }
    }


    /**
     * Updates the grid of the specified ship with data from the provided server-side grid.
     * Compares the components between the server grid and the local ship grid, replacing
     * or nullifying components in the local grid based on the server data.
     *
     * @param serverGrid the 2D array of ComponentData representing the server-side grid.
     *                   If null, the method exits without making changes.
     * @param ship       the Ship object whose internal grid will be updated. If null or if
     *                   its grid is null, the method exits without making changes.
     */
    private void updateShipGrid(ComponentData[][] serverGrid, Ship ship) {
        if (serverGrid == null || ship == null) return;

        Component[][] localGrid = ship.getShipMatrix();
        if (localGrid == null) return;

        int maxRows = Math.min(serverGrid.length, localGrid.length);

        for (int i = 0; i < maxRows; i++) {
            if (serverGrid[i] != null && localGrid[i] != null) {
                int maxCols = Math.min(serverGrid[i].length, localGrid[i].length);
                for (int j = 0; j < maxCols; j++) {
                    try {
                        if (serverGrid[i][j] != null) {
                            Component convertedComponent = createComponentFromData(serverGrid[i][j]);
                            localGrid[i][j] = convertedComponent;
                        } else {
                            localGrid[i][j] = null;
                        }
                    } catch (Exception e) {
                        System.err.println("Error updating grid at [" + i + "," + j + "]: " + e.getMessage());
                    }
                }
            }
        }
    }

    /**
     * Creates a Component from the provided ComponentData object. If the creation fails,
     * an Empty component is returned with specified connection types and an error identifier.
     *
     * @param data the ComponentData object containing the information used to create the component.
     *             If null, the method returns null.
     * @return the created Component object if successful, or an Empty component in case of failure.
     */
    public Component createComponentFromData(ComponentData data) {
        if (data == null) return null;

        try {
            
            return data.createComponent();

        } catch (Exception e) {
            System.err.println("Error creating component from data: " + e.getMessage());
            
            ConnectionType front = parseConnectionType(data.getFrontConnection());
            ConnectionType left = parseConnectionType(data.getLeftConnection());
            ConnectionType right = parseConnectionType(data.getRightConnection());
            ConnectionType back = parseConnectionType(data.getBackConnection());
            
            return new Empty(front, left, right, back, data.getId()) {
                @Override
                public String toString() {
                    return "ErrorComponent[" + data.getType() + "]";
                }
            };
        }
    }


    /**
     * Creates a Player instance using the data provided in the PlayerShipData object.
     * Initializes Player attributes such as color, nickname, credit, ship grid, and cargo list
     * based on the provided data. If the data is incomplete or invalid, the method returns null.
     *
     * @param shipData the PlayerShipData object containing information about the player, including nickname,
     *                 color, credit, ship grid configuration, and cargo list; must not be null.
     * @param gameLevel the game level that determines the type of ship to assign to the player.
     * @return a Player object initialized with the provided ship data, or null if shipData is null
     *         or if an error occurs during player creation.
     */
    public Player createPlayerFromShipData(PlayerShipData shipData, int gameLevel) {
        if (shipData == null || shipData.getPlayerNickname() == null) {
            return null;
        }

        try {
            Color playerColor = getColorFromString(shipData.getPlayerColor());
            Player player = new Player(shipData.getPlayerNickname(), playerColor, gameLevel);
            player.setCredit(shipData.getCredit());

            if (shipData.getShipGrid() != null) {
                updateOtherPlayerShipGrid(player.getShip(), shipData.getShipGrid());
            }

            if (shipData.getCargoList() != null) {
                player.getShip().getCargo().clear();
                for (String colorStr : shipData.getCargoList()) {
                    player.getShip().getCargo().add(getColorFromString(colorStr));
                }
            }

            return player;

        } catch (Exception e) {
            System.err.println("Error creating player from ship data: " + e.getMessage());
            return null;
        }
    }

    /**
     * Updates the ship grid of another player based on the server's ship grid data.
     * Transfers the component data from the server grid to the specified ship's local grid.
     * Performs updates only if both the server grid and the local grid are valid.
     * If an error occurs while converting a component, it logs the issue and skips the update for that grid cell.
     *
     * @param ship        The ship object representing the player's ship to be updated.
     * @param serverGrid  A 2D array of ComponentData representing the server's grid state to synchronize with the local grid.
     */
    private void updateOtherPlayerShipGrid(Ship ship, ComponentData[][] serverGrid) {
        if (serverGrid == null || ship == null) return;

        Component[][] localGrid = ship.getShipMatrix();
        if (localGrid == null) return;

        int maxRows = Math.min(serverGrid.length, localGrid.length);

        for (int i = 0; i < maxRows; i++) {
            if (serverGrid[i] != null && localGrid[i] != null) {
                int maxCols = Math.min(serverGrid[i].length, localGrid[i].length);
                for (int j = 0; j < maxCols; j++) {
                    try {
                        if (serverGrid[i][j] != null) {
                            Component convertedComponent = createComponentFromData(serverGrid[i][j]);
                            localGrid[i][j] = convertedComponent;
                        } else {
                            localGrid[i][j] = null;
                        }
                    } catch (Exception e) {
                        System.err.println("Error updating other player grid at [" + i + "," + j + "]: " + e.getMessage());
                    }
                }
            }
        }
    }

 
    /**
     * Parses a given connection type string into an enumerated {@link ConnectionType} value.
     * If the input string is null or cannot be matched to a valid {@link ConnectionType},
     * it defaults to {@link ConnectionType#SMOOTH}.
     *
     * @param connectionStr the string representation of a connection type. Can be null or an invalid string.
     * @return the corresponding {@link ConnectionType} if the input is valid; otherwise, {@link ConnectionType#SMOOTH}.
     */
    private ConnectionType parseConnectionType(String connectionStr) {
        if (connectionStr == null) return ConnectionType.SMOOTH;
        
        try {
            return ConnectionType.valueOf(connectionStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ConnectionType.SMOOTH;
        }
    }


    /**
     * Converts a color name string to a corresponding Color object. If the input string
     * does not match any predefined color, the method returns Color.BLACK by default.
     *
     * @param colorStr the name of the color as a string. Case-insensitive. If null, returns Color.BLACK.
     * @return the corresponding Color object based on the input string, or Color.BLACK if the input
     *         is null or does not match any predefined color.
     */
    public Color getColorFromString(String colorStr) {
        if (colorStr == null) return Color.BLACK;

        return switch (colorStr.toLowerCase()) {
            case "red" -> Color.RED;
            case "blue" -> Color.BLUE;
            case "green" -> Color.GREEN;
            case "yellow" -> Color.YELLOW;
            case "black" -> Color.BLACK;
            case "white" -> Color.WHITE;
            case "orange" -> Color.ORANGE;
            case "pink" -> Color.PINK;
            case "cyan" -> Color.CYAN;
            case "magenta" -> Color.MAGENTA;
            default -> Color.BLACK;
        };
    }
} 