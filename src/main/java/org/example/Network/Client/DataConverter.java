package org.example.Network.Client;

import java.awt.Color;
import java.util.List;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import org.example.Components.Shield;
import org.example.Components.SingleCannon;
import org.example.Components.SingleEngine;
import org.example.Components.StructuralModules;
import org.example.Components.VitalSupport;
import org.example.EnumerationType.ConnectionType;
import org.example.Network.DTO.ComponentData;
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
            // Parse delle connessioni dai dati
            ConnectionType front = parseConnectionType(data.getFrontConnection());
            ConnectionType left = parseConnectionType(data.getLeftConnection());
            ConnectionType right = parseConnectionType(data.getRightConnection());
            ConnectionType back = parseConnectionType(data.getBackConnection());
            
            Component component = switch (data.getType()) {
                case "BatteryComponent" -> {
                    int capacity = data.getBatteryCapacity() > 0 ? data.getBatteryCapacity() : 3;
                    BatteryComponent batteryComp = new BatteryComponent(front, left, right, back, data.getId(), capacity);
                    if (data.getBatteryAvailable() >= 0) {
                        batteryComp.setAvailable(data.getBatteryAvailable());
                    }
                    yield batteryComp;
                }
                case "Cabine" -> {
                    boolean isCentral = data.isCentral();
                    yield new Cabine(front, left, right, back, data.getId(), isCentral);
                }
                case "CargoHold" -> {
                    boolean isSpecial = data.isSpecialCargo();
                    int size = data.getCargoSize() > 0 ? data.getCargoSize() : 2;
                    CargoHold cargoHold = new CargoHold(front, left, right, back, data.getId(), isSpecial, size);
                    if (data.getCargoColors() != null && !data.getCargoColors().isEmpty()) {
                        for (String colorStr : data.getCargoColors()) {
                            Color cargoColor = getColorFromString(colorStr);
                            cargoHold.addCargo(cargoColor);
                        }
                    }
                    yield cargoHold;
                }
                case "DoubleCannon" -> new DoubleCannon(front, left, right, back, data.getId());
                case "DoubleEngine" -> new DoubleEngine(front, left, right, back, data.getId());
                case "Empty" -> new Empty(front, left, right, back, data.getId());
                case "NotPlaceble" -> new NotPlaceble(front, left, right, back, data.getId());
                case "Shield" -> new Shield(front, left, right, back, data.getId());
                case "SingleCannon" -> new SingleCannon(front, left, right, back, data.getId());
                case "SingleEngine" -> new SingleEngine(front, left, right, back, data.getId());
                case "StructuralModules" -> new StructuralModules(front, left, right, back, data.getId());
                case "VitalSupport" -> {
                    Color alienColor = Color.BLACK;
                    if (data.getAlienColor() != null) {
                        alienColor = getColorFromString(data.getAlienColor());
                    }
                    yield new VitalSupport(front, left, right, back, data.getId(), alienColor);
                }
                default -> {
                    System.err.println("Unknown component type: " + data.getType());
                    yield null;
                }
            };

            return component;

        } catch (Exception e) {
            System.err.println("Error creating component from data: " + e.getMessage());
            return new Empty(parseConnectionType(data.getFrontConnection()), 
                           parseConnectionType(data.getLeftConnection()), 
                           parseConnectionType(data.getRightConnection()), 
                           parseConnectionType(data.getBackConnection()), 
                           data.getId()) {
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