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
 * Gestisce la conversione tra DTO e oggetti di dominio
 */
public class DataConverter {

    /**
     * Aggiorna un player locale con i dati dello snapshot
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
            
            // Sincronizza i componenti prenotati
            if (shipData.getBookedComponents() != null) {
                syncBookedComponents(shipData, ship);
            }

        } catch (Exception e) {
            System.err.println("Error updating player from snapshot: " + e.getMessage());
        }
    }

    /**
     * Sincronizza i componenti prenotati
     */
    private void syncBookedComponents(PlayerShipData shipData, Ship ship) {
        try {
            // Cancella i componenti prenotati attuali impostando a null
            List<Component> bookedList = ship.getBookedComponents();
            bookedList.set(0, null);
            bookedList.set(1, null);
            
            // Aggiunge i componenti prenotati dallo snapshot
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
     * Sincronizza il componente preso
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
     * Aggiorna la griglia della nave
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
     * Crea un componente dai dati DTO
     */
    public Component createComponentFromData(ComponentData data) {
        if (data == null) return null;

        try {
            // Usa il polimorfismo: ogni DTO sa come creare il proprio componente
            return data.createComponent();

        } catch (Exception e) {
            System.err.println("Error creating component from data: " + e.getMessage());
            // Fallback component in caso di errore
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
     * Crea un player dai dati DTO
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
     * Aggiorna la griglia di un altro player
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
     * Converte una stringa in ConnectionType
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
     * Converte una stringa in Color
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