package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.Game;
import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.Component.VitalSupportData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PopulateShipStateSnapshot;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.Ship.Ship;
import org.example.View.TUI.ComponentViews.ComponentTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

import java.util.List;

import java.util.List;
import java.util.stream.Collectors;

public class PopulateShipStateTUIView implements StateTUIView{
    private final Ship ship;
    private final Game game;
    private PopulateShipStateSnapshot populateSnapshot;

    public PopulateShipStateTUIView(Game game, Ship ship) {
        this.game = game;
        this.ship = ship;
        this.populateSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        if (gameSnapshot != null && gameSnapshot.getPopulateShipStateSnapshot() != null) {
            this.populateSnapshot = gameSnapshot.getPopulateShipStateSnapshot();
        }
    }

    public String renderInstructions() {
        return "Populate Ship State!";
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        // Colonna sinistra
        int leftCol = startX;
        int y = currentY;
        // Titolo
        buffer.writeString(leftCol, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;
        // Nave del player
        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;
        // Navi nemiche (compatto)
        buffer.writeString(leftCol, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        List<Player> enemies = game.getPlayers().stream()
                .filter(p -> !p.getNickname().equals(player.getNickname()))
                .collect(Collectors.toList());
        for (Player enemy : enemies) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, enemy.getNickname() + "'s Ship", TUIRenderer.COLOR_YELLOW);
            ShipTUIView enemyShipView = new ShipTUIView(enemy.getShip());
            String[] enemyShipArt = enemyShipView.renderCompactEnemyShip(enemy).split("\\r?\\n");
            for (String line : enemyShipArt) {
                if (y >= maxY) break;
                buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
            }
            y++;
        }
        // Dettagli nave player
        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;
        // (Per PopulateShipState non c'è una carta specifica, ma puoi aggiungere qui se serve)
        ry++;
        // Available commands
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        // State information
        buffer.writeString(rightCol, ry++, "🚀 Ship Population Phase", TUIRenderer.COLOR_BRIGHT_YELLOW);
        ry++;
        buffer.writeString(rightCol, ry++, "Place components on your ship", TUIRenderer.COLOR_BRIGHT_GREEN);
        ry++;
    }

    public String renderAvailableCommands() {
        return """
                quit                   - Exit the game
                chooseCabine - Change from Astronaut to an alien
                ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "🏠 SHIP POPULATION - Configure Your Cabins! 🚀";
    }

    private void renderPlayerInfo(TUIScreenBuffer buffer, int startY, Player player) {
        String playerInfo = String.format("🚀 Player: %s | Astronauts: %d | Credits: %d",
                player.getNickname(),
                player.getShip().getNumAstronaut(),
                player.getCredit());
        buffer.writeString(2, startY, playerInfo, TUIRenderer.COLOR_BRIGHT_WHITE);
    }

    private void renderPhaseProgress(TUIScreenBuffer buffer, int startY, Player player) {
        if (populateSnapshot == null) {
            buffer.writeString(2, startY, "⏳ Waiting for game data...", TUIRenderer.COLOR_YELLOW);
            return;
        }

        int readyPlayers = populateSnapshot.getNumPlayersReady();
        int totalPlayers = populateSnapshot.getTotalPlayers();
        boolean isPlayerReady = populateSnapshot.getPlayersReady().contains(player.getNickname());

        String progressInfo = String.format("📊 Phase Progress: %d/%d players ready", readyPlayers, totalPlayers);
        buffer.writeString(2, startY, progressInfo, TUIRenderer.COLOR_BRIGHT_YELLOW);

        if (isPlayerReady) {
            buffer.writeString(2, startY + 1, "✅ You are ready! Waiting for other players...", TUIRenderer.COLOR_GREEN);
        } else {
            buffer.writeString(2, startY + 1, "⚠️ Configure your cabins and type 'ready' when finished", TUIRenderer.COLOR_RED);
        }
    }

    private void renderShipWithCabinHighlights(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        int leftCol = 4;

        buffer.writeString(leftCol, startY, "🚀 Your Ship - Cabin Configuration:", TUIRenderer.COLOR_BRIGHT_BLUE);
        startY += 2;

        buffer.writeString(leftCol + 4, startY, "    ", TUIRenderer.COLOR_WHITE);
        for (int col = 4; col <= 10; col++) {
            buffer.writeString(leftCol + 4 + (col - 4) * 5, startY, String.format("  %d  ", col), TUIRenderer.COLOR_WHITE);
        }
        startY++;

        // Renderizza ogni riga della nave
        for (int row = 5; row <= 9; row++) {
            String[] rowLines = new String[]{"", "", ""};

            // Inizializza le righe
            rowLines[0] = "    ";
            rowLines[1] = row + "   ";
            rowLines[2] = "    ";

            for (int col = 4; col <= 10; col++) {
                Component component = ship.getComponent(row, col);
                if (component != null) {
                    String[] compLines;

                    if (component instanceof Cabine) {
                        Cabine cabin = (Cabine) component;
                        compLines = renderCabinWithStatus(cabin, row, col, player).split("\n");
                    } else {
                        compLines = renderComponent(component).split("\n");
                    }

                    for (int i = 0; i < 3 && i < compLines.length; i++) {
                        rowLines[i] += compLines[i];
                    }
                } else {
                    rowLines[0] += "     ";
                    rowLines[1] += "     ";
                    rowLines[2] += "     ";
                }
            }

            for (int i = 0; i < rowLines.length && startY + i < maxY; i++) {
                buffer.writeString(leftCol, startY + i, rowLines[i], TUIRenderer.COLOR_WHITE);
            }
            startY += 3;
        }
    }

    private String renderCabinWithStatus(Cabine cabin, int x, int y, Player player) {
        boolean canBeModified = canCabinBeModified(cabin, x, y, player);
        String content;
        String color;

        if (cabin.getNumAstronauts() > 1) {
            content = "👥" + cabin.getNumAstronauts();
            color = canBeModified ? "💚" : "🔒";
        } else if (cabin.hasBrownAlien()) {
            content = "👽B";
            color = canBeModified ? "🟫" : "🔒";
        } else if (cabin.hasPurpleAlien()) {
            content = "👽P";
            color = canBeModified ? "🟣" : "🔒";
        } else {
            content = "❓";
            color = "❓";
        }

        String border = canBeModified ? "┌═══┐" : "┌───┐";
        String middle = canBeModified ? "║" + String.format("%-3s", content) + "║" : "│" + String.format("%-3s", content) + "│";
        String bottom = canBeModified ? "└═══┘" : "└───┘";

        return border + "\n" + middle + "\n" + bottom;
    }

    private boolean canCabinBeModified(Cabine cabin, int x, int y, Player player) {
        if (populateSnapshot == null) {
            return false;
        }

        List<CabineData> playerCabins = populateSnapshot.getPlayerCabins().get(player.getNickname());
        if (playerCabins == null) {
            return false;
        }

        for (CabineData cabinData : playerCabins) {
            if (cabinData.getX() == x && cabinData.getY() == y) {
                return cabinData.isCanBeModified();
            }
        }

        return false;
    }

    private String renderComponent(Component component) {
        if (component == null) {
            return "     \n     \n     ";
        }

        try {
            ComponentTUIView view = ComponentTUIView.createViewForComponent(component);
            return view.render(component);
        } catch (Exception e) {
            return "┌───┐\n│ER │\n└───┘";
        }
    }

    /**
     * Renderizza le informazioni dettagliate sulle cabine
     */
    private void renderCabinInformation(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        buffer.writeString(2, startY, "🏠 Cabin Information:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        startY++;

        if (populateSnapshot == null) {
            buffer.writeString(4, startY, "Waiting for cabin data...", TUIRenderer.COLOR_YELLOW);
            return;
        }

        List<CabineData> playerCabins = populateSnapshot.getPlayerCabins().get(player.getNickname());
        if (playerCabins == null || playerCabins.isEmpty()) {
            buffer.writeString(4, startY, "No cabins found on your ship", TUIRenderer.COLOR_WHITE);
            return;
        }

        // Renderizza le cabine in formato tabellare
        buffer.writeString(4, startY, "Pos   | Content    | Status     | Commands", TUIRenderer.COLOR_CYAN);
        startY++;
        buffer.writeString(4, startY, "------|------------|------------|------------", TUIRenderer.COLOR_CYAN);
        startY++;

        int cabinIndex = 0;
        for (CabineData cabinData : playerCabins) {
            if (startY >= maxY) break;

            String position = String.format("(%d,%d)", cabinData.getX(), cabinData.getY());
            String content = getCabinContentDescription(cabinData);
            String status = getCabinStatusDescription(cabinData);
            String command = cabinData.isCanBeModified() ?
                    String.format("choose cabin %d %d", cabinData.getX(), cabinData.getY()) : "Locked";

            String line = String.format("%-6s| %-11s| %-11s| %s",
                    position, content, status, command);

            String color = cabinData.isCanBeModified() ? TUIRenderer.COLOR_GREEN : TUIRenderer.COLOR_WHITE;
            buffer.writeString(4, startY, line, color);
            startY++;
            cabinIndex++;
        }

        // Legenda
        if (startY + 2 < maxY) {
            startY++;
            buffer.writeString(4, startY, "💡 Legend:", TUIRenderer.COLOR_BRIGHT_CYAN);
            startY++;
            buffer.writeString(6, startY, "👥 = Astronauts | 👽B = Brown Alien | 👽P = Purple Alien", TUIRenderer.COLOR_WHITE);
            startY++;
            buffer.writeString(6, startY, "🟢 = Modifiable | 🔒 = Locked (Central or No VitalSupport)", TUIRenderer.COLOR_WHITE);
        }
    }

    /**
     * Ottiene la descrizione del contenuto di una cabina
     */
    private String getCabinContentDescription(CabineData cabinData) {
        if (cabinData.getNumAstronauts() > 1) {
            return "👥 " + cabinData.getNumAstronauts() + " Astro";
        } else if (cabinData.isHasBrownAlien()) {
            return "👽 Brown";
        } else if (cabinData.isHasPurpleAlien()) {
            return "👽 Purple";
        } else {
            return "❓ Unknown";
        }
    }

    /**
     * Ottiene la descrizione dello status di una cabina
     */
    private String getCabinStatusDescription(CabineData cabinData) {
        if (cabinData.isCentral()) {
            return "🔒 Central";
        } else if (cabinData.isCanBeModified()) {
            return "🟢 Available";
        } else {
            return "🔒 No Support";
        }
    }

    /**
     * Renderizza la sezione dei comandi disponibili
     */
    private void renderCommandsSection(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        if (startY >= maxY - 1) return;

        buffer.writeString(2, startY, "💡 Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        startY++;

        boolean isPlayerReady = populateSnapshot != null &&
                populateSnapshot.getPlayersReady().contains(player.getNickname());

        if (isPlayerReady) {
            if (startY < maxY) {
                buffer.writeString(4, startY, "✅ You are ready! Waiting for other players to finish...", TUIRenderer.COLOR_GREEN);
            }
        } else {
            if (startY < maxY) {
                buffer.writeString(4, startY, "choose cabin <row> <col> - Modify cabin configuration", TUIRenderer.COLOR_GREEN);
                startY++;
            }
            if (startY < maxY) {
                buffer.writeString(4, startY, "ready - Finish cabin configuration", TUIRenderer.COLOR_GREEN);
                startY++;
            }
            if (startY < maxY) {
                buffer.writeString(4, startY, "💡 Tip: Only cabins adjacent to VitalSupport can be modified", TUIRenderer.COLOR_YELLOW);
            }
        }
    }


    private void renderVitalSupportInfo(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        if (populateSnapshot == null) return;

        List<VitalSupportData> vitalSupports = populateSnapshot.getPlayerVitalSupports().get(player.getNickname());
        if (vitalSupports == null || vitalSupports.isEmpty()) {
            buffer.writeString(4, startY, "No VitalSupport components found", TUIRenderer.COLOR_WHITE);
            return;
        }

        buffer.writeString(4, startY, "🔧 VitalSupport Components:", TUIRenderer.COLOR_BRIGHT_GREEN);
        startY++;

        for (VitalSupportData vs : vitalSupports) {
            if (startY >= maxY) break;

            String colorSymbol = "BLACK".equals(vs.getAlienColor()) ? "🟫" :
                    "PINK".equals(vs.getAlienColor()) ? "🟣" : "❓";
            String info = String.format("%s (%d,%d) - %s Support",
                    colorSymbol, vs.getX(), vs.getY(), vs.getAlienColor());

            buffer.writeString(6, startY, info, TUIRenderer.COLOR_WHITE);
            startY++;
        }
    }

    private int getLeftColumnPosition() {
        return 4;
    }

    private int getCenterColumnPosition(int bufferWidth) {
        return Math.max(50, (bufferWidth * 40) / 100);
    }

    private int getRightColumnPosition(int bufferWidth) {
        return Math.max(80, (bufferWidth * 70) / 100);
    }

    private void renderDebugInfo(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        if (populateSnapshot == null) return;

        startY++;

        String debugInfo = String.format("Ready players: %s | Total: %d | Phase completed: %s",
                populateSnapshot.getPlayersReady(),
                populateSnapshot.getTotalPlayers(),
                populateSnapshot.isPhaseCompleted());

        buffer.writeString(4, startY, debugInfo, TUIRenderer.COLOR_RED);
    }

    private int getVisualWidth(String text) {
        if (text == null) return 0;

        int width = 0;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            if (isWideCharacter(codePoint)) {
                width += 2;
            } else {
                width += 1;
            }
            i += Character.charCount(codePoint);
        }
        return width;
    }

    private boolean isWideCharacter(int codePoint) {
        return (codePoint >= 0x1F300 && codePoint <= 0x1F9FF) ||
                (codePoint >= 0x1F600 && codePoint <= 0x1F64F) ||
                (codePoint >= 0x2600 && codePoint <= 0x26FF) ||
                (codePoint >= 0x2700 && codePoint <= 0x27BF) ||
                (codePoint >= 0xFE00 && codePoint <= 0xFE0F) ||
                (codePoint >= 0x1F1E6 && codePoint <= 0x1F1FF);
    }

    private String padToVisualWidth(String text, int targetWidth) {
        if (text == null) text = "";

        int currentWidth = getVisualWidth(text);
        int padding = Math.max(0, targetWidth - currentWidth);

        return text + " ".repeat(padding);
    }
}
