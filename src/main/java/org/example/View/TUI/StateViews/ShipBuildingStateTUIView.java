package org.example.View.TUI.StateViews;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class ShipBuildingStateTUIView implements StateTUIView {
    private final Ship ship;

    public ShipBuildingStateTUIView(Ship ship) {
        this.ship = ship;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {
        int currentY = startY;
        int maxY = startY + maxHeight - 1;
        
        // Titolo dello stato
        buffer.writeString(2, currentY, getStateTitle(), TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY += 2;
        
        // Informazioni del giocatore
        if (currentY < maxY) {
            String playerInfo = String.format("Giocatore: %s | Crediti: %d | Astronauti: %d", 
                player.getNickname(), player.getCredit(), player.getShip().getNumAstronaut());
            buffer.writeString(2, currentY, playerInfo, TUIRenderer.COLOR_BRIGHT_WHITE);
            currentY += 2;
        }
        
        // Renderizza la nave e il componente preso side-by-side
        if (currentY < maxY - 20) {
            renderShipAndTookComponent(buffer, currentY, maxY);
            currentY += 20; // Spazio per la nave (circa 15 righe) + margine
        }
        
        // Renderizza i small decks disponibili
        if (currentY < maxY - 5) {
            buffer.writeString(2, currentY, "📦 Small Decks disponibili:", TUIRenderer.COLOR_YELLOW);
            currentY++;
            
            // Assumiamo che ci siano 3 small decks per ora (puoi personalizzare)
            String smallDecksOutput = renderSmallDecks(3);
            String[] deckLines = smallDecksOutput.split("\n");
            for (String line : deckLines) {
                if (currentY >= maxY) break;
                buffer.writeString(4, currentY, line, TUIRenderer.COLOR_CYAN);
                currentY++;
            }
            currentY++;
        }
        
        // Renderizza i componenti prenotati (se presenti)
        if (currentY < maxY - 3) {
            buffer.writeString(2, currentY, "📋 Componenti prenotati:", TUIRenderer.COLOR_BRIGHT_PURPLE);
            currentY++;
            
            String bookedComponentOutput = renderBookedComponent();
            String[] bookedLines = bookedComponentOutput.split("\n");
            for (String line : bookedLines) {
                if (currentY >= maxY) break;
                buffer.writeString(4, currentY, line, TUIRenderer.COLOR_PURPLE);
                currentY++;
            }
            currentY++;
        }
        
        // Comandi disponibili (se c'è spazio)
        if (currentY < maxY - 2) {
            buffer.writeString(2, currentY, "💡 Comandi:", TUIRenderer.COLOR_BRIGHT_CYAN);
            currentY++;
            String commandsOutput = renderAvailableCommands();
            String[] commandLines = commandsOutput.split("\n");
            for (String line : commandLines) {
                if (currentY >= maxY) break;
                if (!line.trim().isEmpty()) {
                    buffer.writeString(4, currentY, line.trim(), TUIRenderer.COLOR_GREEN);
                    currentY++;
                }
            }
        }
    }

    /**
     * Renderizza la nave a sinistra e il componente preso a destra
     */
    private void renderShipAndTookComponent(TUIScreenBuffer buffer, int startY, int maxY) {
        // Renderizza il titolo della nave
        buffer.writeString(2, startY, "🚀 La tua nave:", TUIRenderer.COLOR_BRIGHT_CYAN);
        
        // Renderizza il titolo del componente preso sulla destra
        buffer.writeString(70, startY, "🔧 Componente in mano:", TUIRenderer.COLOR_BRIGHT_YELLOW);
        
        int shipStartY = startY + 1;
        
        // Genera la visualizzazione della nave
        String shipOutput = renderShip();
        String[] shipLines = shipOutput.split("\n");
        
        // Genera la visualizzazione del componente preso
        String tookComponentOutput = renderTookComponent();
        String[] componentLines = tookComponentOutput.split("\n");
        
        // Renderizza riga per riga, posizionando la nave a sinistra e il componente a destra
        int maxLines = Math.max(shipLines.length, componentLines.length);
        
        for (int i = 0; i < maxLines && (shipStartY + i) < maxY; i++) {
            // Renderizza la riga della nave (a sinistra)
            if (i < shipLines.length) {
                buffer.writeString(4, shipStartY + i, shipLines[i], TUIRenderer.COLOR_WHITE);
            }
            
            // Renderizza la riga del componente (a destra)
            if (i < componentLines.length) {
                buffer.writeString(72, shipStartY + i, componentLines[i], TUIRenderer.COLOR_BRIGHT_GREEN);
            }
        }
    }

    /**
     * Renderizza la nave utilizzando la stessa logica di ShipTUIView
     */
    private String renderShip() {
        StringBuilder sb = new StringBuilder();

        // Header con le coordinate delle colonne
        sb.append("    ");
        for (int col = 4; col <= 10; col++) {
            sb.append("  ").append(col).append("  ");
        }
        sb.append("\n");

        // Renderizza ogni riga della nave
        for (int row = 5; row <= 9; row++) {
            String[] rowLines = new String[]{"", "", ""};

            rowLines[0] = "    ";
            rowLines[1] = row + "   ";
            rowLines[2] = "    ";

            for (int col = 4; col <= 10; col++) {
                org.example.Components.Component component = ship.getComponent(row, col);
                if (component != null) {
                    String[] compLines = renderComponent(component).split("\n");
                    for (int i = 0; i < 3; i++) {
                        rowLines[i] += compLines[i];
                    }
                } else {
                    rowLines[0] += "      ";
                    rowLines[1] += "      ";
                    rowLines[2] += "      ";
                }
            }

            for (String line : rowLines) {
                sb.append(line).append("\n");
            }
        }

        return sb.toString();
    }

    /**
     * Renderizza un singolo componente utilizzando la stessa logica di ShipTUIView
     */
    private String renderComponent(org.example.Components.Component component) {
        if (component == null)
            return "      \n      \n      ";

        try {
            if (component.getClass().getSimpleName().equals("Empty")) {
                return ".....\n.....\n.....\n";
            }
            if (component.getClass().getSimpleName().equals("NotPlaceble")) {
                return "#####\n#####\n#####\n";
            }

            String result = "┌─" + getGraphicalConnectionType(component.getFront(), Direction.FRONT) + "─┐\n";
            result += getGraphicalConnectionType(component.getLeft(), Direction.LEFT) + getComponentSymbol(component) + getGraphicalConnectionType(component.getRight(), Direction.RIGHT) + "\n";
            result += "└─" + getGraphicalConnectionType(component.getBack(), Direction.BACK) + "─┘";

            return result;
        } catch (Exception e) {
            return "┌────┐\n│ ER │\n└────┘";
        }
    }

    /**
     * Ottiene il simbolo per un componente
     */
    private String getComponentSymbol(org.example.Components.Component component) {
        if (component == null)
            return " ";

        String className = component.getClass().getSimpleName();
        return switch (className) {
            case "Cabine" -> "🛸";
            case "SingleCannon" -> "🔫";
            case "DoubleCannon" -> "🔫D";
            case "SingleEngine" -> "🚂";
            case "DoubleEngine" -> "🚂D";
            case "BatteryComponent" -> "🔋";
            case "Shield" -> "🛡️";
            case "StructuralModules" -> "⚙️";
            case "VitalSupport" -> "👽";
            case "CargoHold" -> "📦";
            case "Empty" -> "⬜";
            case "NotPlaceable" -> "❌";
            default -> "";
        };
    }

    @Override
    public String getStateTitle() {
        return "🚀 SHIP BUILDING STATE - Costruisci la tua nave! 🚀";
    }

    public String renderInstructions() {
        return "Ship Building State!";
    }

    @Override
    public String renderAvailableCommands() {
        return """
                take component         - Prendi un componente dal deck
                book component         - Prenota un componente
                take booked component  - Prendi un componente prenotato (richiede indice)
                put component          - Piazza un componente sulla nave (richiede coordinate)
                shift component        - Ruota il componente corrente
                leave component        - Scarta il componente corrente
                ready                  - Dichiara che hai finito di costruire la nave
                state                  - Mostra lo stato corrente del gioco
                quit                   - Esci dal gioco
                """;
    }

    public String renderSmallDecks(int numSmallDecks) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("┌─────────┐");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│    ").append(i).append("    │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("│         │");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int i = 0; i < numSmallDecks && i < 3; i++) {
            sb.append("└─────────┘");
            if (i < numSmallDecks - 1 && i < 2) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        return sb.toString();
    }

    public String renderTookComponent() {
        Component tookComponent = ship.getTookComponent();

        if (tookComponent == null) {
            return "Nessun componente in mano";
        }

        return renderComponentWithConnections(tookComponent);
    }

    public String renderBookedComponent() {
        if (ship.getBookedComponents().isEmpty()) {
            return "Nessun componente prenotato";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ship.getBookedComponents().size(); i++) {
            Component bookedComp = ship.getBookedComponents().get(i);
            sb.append(i).append(": ").append(renderComponentWithConnections(bookedComp));
            if (i < ship.getBookedComponents().size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    private String renderComponentWithConnections(Component component) {
        if (component == null) {
            return "No component";
        }

        StringBuilder sb = new StringBuilder();

        String frontConn = getGraphicalConnectionType(component.getFront(), Direction.FRONT);
        String rightConn = getGraphicalConnectionType(component.getRight(), Direction.RIGHT);
        String backConn = getGraphicalConnectionType(component.getBack(), Direction.BACK);
        String leftConn = getGraphicalConnectionType(component.getLeft(), Direction.LEFT);
        String componentSymbol = getComponentTypeSymbol(component);

        sb.append("┌─").append(frontConn).append("─┐\n");
        sb.append(leftConn).append(" ").append(componentSymbol).append(" ").append(rightConn).append("\n");
        sb.append("└─").append(backConn).append("─┘");

        return sb.toString();
    }

    private String getGraphicalConnectionType(ConnectionType type, Direction direction) {
        if (type == null) return " ";

        if (direction == Direction.FRONT) {
            return switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "↑";
                case SMOOTH -> "─";
            };
        } else if (direction == Direction.BACK) {
            return switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "↓";
                case SMOOTH -> "─";
            };
        } else if (direction == Direction.LEFT) {
            return switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "←";
                case SMOOTH -> "│";
            };
        } else { // RIGHT
            return switch (type) {
                case UNIVERSAL -> "3";
                case DOUBLE -> "2";
                case SINGLE -> "1";
                case FUNCTION -> "→";
                case SMOOTH -> "│";
            };
        }
    }

    private String getComponentTypeSymbol(Component component) {
        if (component == null) {
            return "?";
        }

        String className = component.getClass().getSimpleName();

        return switch (className) {
            case "Cabine" -> "🛸";
            case "SingleCannon" -> "🔫";
            case "DoubleCannon" -> "🔫D";
            case "SingleEngine" -> "🚂";
            case "DoubleEngine" -> "🚂D";
            case "BatteryComponent" -> "🔋";
            case "Shield" -> "🛡️";
            case "StructuralModules" -> "⚙️";
            case "VitalSupport" -> "👽";
            case "CargoHold" -> "📦";
            default -> "⚙️";
        };
    }
}