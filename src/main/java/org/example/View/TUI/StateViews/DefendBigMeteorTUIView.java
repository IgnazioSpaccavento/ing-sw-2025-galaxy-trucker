package org.example.View.TUI.StateViews;

import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.AdventureCard.MeteorSwarm;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.AdventureCardViews.MeteorSwarmTUIView;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class DefendBigMeteorTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    public DefendBigMeteorTUIView() {
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            buffer.writeString(2, startY, "Game state not available", TUIRenderer.COLOR_RED);
            return;
        }

        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        // Colonna sinistra
        int leftCol = startX;
        int y = currentY;
        buffer.writeString(leftCol, y++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        y++;

        buffer.writeString(leftCol, y++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
        ShipTUIView playerShipView = new ShipTUIView(player.getShip());
        String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
        for (String line : playerShipArt) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
        }
        y++;

        buffer.writeString(leftCol, y++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
        if (gameSnapshot.getAllPlayersData() != null) {
            for (Map.Entry<String, PlayerShipData> entry : gameSnapshot.getAllPlayersData().entrySet()) {
                String enemyNickname = entry.getKey();
                if (!enemyNickname.equals(player.getNickname())) {
                    if (y >= maxY) break;
                    buffer.writeString(leftCol, y++, enemyNickname + "'s Ship", TUIRenderer.COLOR_YELLOW);
                    String compactInfo = renderCompactEnemyShipFromData(entry.getValue());
                    String[] compactLines = compactInfo.split("\\r?\\n");
                    for (String line : compactLines) {
                        if (y >= maxY) break;
                        buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_WHITE);
                    }
                    y++;
                }
            }
        }

        buffer.writeString(leftCol, y++, "--- Ship Details ---", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] details = playerShipView.renderCompactShipDetails().split("\\r?\\n");
        for (String line : details) {
            if (y >= maxY) break;
            buffer.writeString(leftCol, y++, line, TUIRenderer.COLOR_BRIGHT_WHITE);
        }

        // Colonna destra
        int rightCol = screenWidth / 2 + 2;
        int ry = startY + 1;

        // Card
        if (gameSnapshot != null && gameSnapshot.getMeteorSwarmCard() != null) {
            renderCardFromSnapshot(buffer, rightCol, ry, maxY);
            ry += 12;
        }

        ry += 5;
        buffer.writeString(rightCol, ry++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(rightCol + 2, ry++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
        ry++;

        String direction = renderMeteorDirection();
        int temp = ry++;
        buffer.writeString(rightCol + 2, temp, "Approaching: " + direction, TUIRenderer.COLOR_GREEN);
        if(gameSnapshot != null){
            if(gameSnapshot.getNeedsDiceThrow()){
                String firstPlayerNickname = gameSnapshot.getRanking().getFirst().getKey().getNickname();
                buffer.writeString(rightCol + 2, ry++, String.format("🎲 %s throwing the dices...", firstPlayerNickname), TUIRenderer.COLOR_GREEN);
            }
            else{
                int diceResult = gameSnapshot.getDices();
                buffer.writeString(rightCol + 18, temp, String.format(": %d", diceResult), TUIRenderer.COLOR_GREEN);

                List<MutablePair<Player, Integer>> ranking = gameSnapshot.getRanking();
                int i = 1;
                for(MutablePair<Player, Integer> mp : ranking){
                    Player currentPlayer = mp.getKey();
                    String currentPlayerNickname = currentPlayer.getNickname();
                    String terminalPlayer = player.getNickname();
                    boolean choosePart = gameSnapshot.getListChooseShipPart().get(i-1);
                    if(currentPlayerNickname.equals(terminalPlayer)){
                        if(choosePart)
                            renderChooseShipPartsMessage(buffer, ry++, maxY, mp.getKey());
                        else if(gameSnapshot.getCanUseShield().get(i-1) == 2)
                            buffer.writeString(rightCol, ry++, String.format("%d. 🛡️ You can activate a shield to defend!", i), TUIRenderer.COLOR_BRIGHT_YELLOW);
                        else if(gameSnapshot.getCanUseShield().get(i-1) == 0)
                            buffer.writeString(rightCol, ry++, String.format("%d. 💀️ You will take the damage!", i), TUIRenderer.COLOR_BRIGHT_RED);
                        else if(gameSnapshot.getCanUseShield().get(i-1) == 1)
                            buffer.writeString(rightCol, ry++, String.format("%d. ✅ You defended yourself!", i), TUIRenderer.COLOR_BRIGHT_GREEN);
                    }
                    else{
                        if(gameSnapshot.getCanUseShield().get(i-1) == 2)
                            buffer.writeString(rightCol, ry++, String.format("%d. 🛡️ %s can activate a shield to defend!", i, currentPlayerNickname), TUIRenderer.COLOR_BRIGHT_YELLOW);
                        else if(gameSnapshot.getCanUseShield().get(i-1) == 0)
                            buffer.writeString(rightCol, ry++, String.format("%d. 💀️ %s will take the damage!", i, currentPlayerNickname), TUIRenderer.COLOR_BRIGHT_RED);
                        else if(gameSnapshot.getCanUseShield().get(i-1) == 1)
                            buffer.writeString(rightCol, ry++, String.format("%d. ✅ %s defended himself!", i, currentPlayerNickname), TUIRenderer.COLOR_BRIGHT_GREEN);
                    }
                    i++;
                }
            }
        }

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    private String renderCompactEnemyShipFromData(PlayerShipData playerData) {
        StringBuilder sb = new StringBuilder();
        sb.append("  Color: ").append(playerData.getPlayerColor()).append("\n");
        sb.append("  Credit: ").append(playerData.getCredit()).append("\n");
        sb.append("  Astronauts: ").append(playerData.getNumAstronaut()).append("\n");
        sb.append("  Connectors: ").append(playerData.getExposedConnectors());
        return sb.toString();
    }

    private void renderCardFromSnapshot(TUIScreenBuffer buffer, int cardStartX, int cardStartY, int maxY) {
        AdventureCardData cardData = gameSnapshot.getMeteorSwarmCard();
        if (cardData != null && "MeteorSwarm".equals(cardData.getCardType())) {
            Deque<Meteor> meteors = new LinkedList<>();
            if (cardData.getCardSpecificData() != null && cardData.getCardSpecificData().get("meteors") instanceof List) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> meteorList = (List<Map<String, Object>>) cardData.getCardSpecificData().get("meteors");
                for (Map<String, Object> meteorMap : meteorList) {
                    try {
                        Dimension dim = Dimension.valueOf((String) meteorMap.get("dimension"));
                        Direction dir = Direction.valueOf((String) meteorMap.get("direction"));
                        meteors.add(new Meteor(dir, dim));
                    } catch (Exception ignored) {}
                }
            }
            MeteorSwarm tempCard = new MeteorSwarm(meteors, cardData.getId(), cardData.getLevel());
            MeteorSwarmTUIView cardView = new MeteorSwarmTUIView();
            String cardArt = cardView.renderCard(tempCard);
            String[] cardLines = cardArt.split("\\r?\\n");
            for (int i = 0; i < Math.min(cardLines.length, 10) && cardStartY + i < maxY; i++) {
                buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
            }
        }
    }


    private String renderMeteorDirection(){
        int direction = gameSnapshot.getCurrentCannonFireDirection();
        switch (direction){
            case 0 -> {
                return "☄️ ↓";
            }
            case 1 -> {
                return "☄️ ←";
            }
            case 2 -> {
                return "☄️ ↑";
            }
            case 3 -> {
                return "☄️ →";
            }
            default -> {
                return "error rendering direction";
            }
        }
    }

    private void renderChooseShipPartsMessage(TUIScreenBuffer buffer, int startY, int maxY, Player player) {
        String playerNickname = player.getNickname();
        Map<String, List<List<List<Integer>>>> playerShipParts = null;
        ShipBuildingStateSnapshot shipBuildingSnapshot = gameSnapshot.getShipBuildingStateSnapshot();

        if (shipBuildingSnapshot != null) {
            playerShipParts = shipBuildingSnapshot.getPlayerShipParts();
        }
        if (playerShipParts == null || !playerShipParts.containsKey(playerNickname)) {
            buffer.writeString(2, startY, "No ship parts available", TUIRenderer.COLOR_BRIGHT_RED);
            return;
        }
        List<List<List<Integer>>> parts = playerShipParts.get(playerNickname);
        if (parts == null || parts.isEmpty()) {
            buffer.writeString(2, startY, "No ship parts available", TUIRenderer.COLOR_BRIGHT_RED);
            return;
        }
        int bufferWidth = buffer.getWidth();
        int currentY = startY;

        String headerText = "🔥 SHIP DIVISION - Choose which part to keep! 🔥";
        int headerX = Math.max(0, (bufferWidth - getVisualWidth(headerText)) / 2);
        buffer.writeString(headerX, currentY++, headerText, TUIRenderer.COLOR_BRIGHT_YELLOW);

        String partsInfo = "Your ship has been divided into " + parts.size() + " parts. Use: choose part <index>";
        int partsX = Math.max(0, (bufferWidth - getVisualWidth(partsInfo)) / 2);
        buffer.writeString(partsX, currentY++, partsInfo, TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY++;
        // Colori per le parti
        String[] partColors = {
                TUIRenderer.COLOR_BRIGHT_RED,
                TUIRenderer.COLOR_BRIGHT_GREEN,
                TUIRenderer.COLOR_BRIGHT_BLUE,
                TUIRenderer.COLOR_BRIGHT_PURPLE,
                TUIRenderer.COLOR_BRIGHT_YELLOW,
                TUIRenderer.COLOR_BRIGHT_CYAN
        };
        // Renderizza la nave estesa con le parti evidenziate, centrata
        String shipTitle = "🚀 Your Ship with highlighted parts:";
        int shipTitleX = Math.max(0, (bufferWidth - getVisualWidth(shipTitle)) / 2);
        buffer.writeString(shipTitleX, currentY++, shipTitle, TUIRenderer.COLOR_BRIGHT_BLUE);
        // Ottieni la nave del giocatore
        Ship playerShip = player.getShip();
        if (playerShip == null) {
            buffer.writeString(4, currentY++, "❌ Ship not available", TUIRenderer.COLOR_RED);
            return;
        }
        Component[][] matrix = playerShip.getShipMatrix();
        if (matrix == null) {
            buffer.writeString(4, currentY++, "❌ Ship matrix not available", TUIRenderer.COLOR_RED);
            return;
        }
        // Mappa delle posizioni alle parti
        Map<String, Integer> positionToPartMap = new HashMap<>();
        for (int partIndex = 0; partIndex < parts.size(); partIndex++) {
            List<List<Integer>> part = parts.get(partIndex);
            for (List<Integer> position : part) {
                if (position.size() >= 2) {
                    String posKey = position.get(0) + "," + position.get(1);
                    positionToPartMap.put(posKey, partIndex);
                }
            }
        }
        // Renderizza la nave centrata
        ShipTUIView shipTUIView = new ShipTUIView(player.getShip());
        String[] fullShipLines = shipTUIView.renderShip().split("\n");
        int naveMaxWidth = 0;
        for (String l : fullShipLines) naveMaxWidth = Math.max(naveMaxWidth, getVisualWidth(l));
        int naveStartX = Math.max(0, (bufferWidth - naveMaxWidth) / 2);
        for (int lineIndex = 0; lineIndex < fullShipLines.length && (currentY + lineIndex) < maxY; lineIndex++) {
            String line = fullShipLines[lineIndex];
            int y = currentY + lineIndex;
            // Colorazione delle parti
            boolean isComponentRow = lineIndex > 0;
            if (isComponentRow && matrix != null) {
                int matrixRow = 5 + ((lineIndex - 1) / 3);
                if (matrixRow >= 5 && matrixRow <= 9) {
                    renderLineWithColorsCentered(buffer, naveStartX, y, line, matrixRow, positionToPartMap, partColors, naveMaxWidth);
                } else {
                    buffer.writeString(naveStartX, y, line, TUIRenderer.COLOR_WHITE);
                }
            } else {
                buffer.writeString(naveStartX, y, line, TUIRenderer.COLOR_WHITE);
            }
        }
        currentY += fullShipLines.length;
        currentY++;

        if (currentY < maxY - 8) {
            String detailsTitle = "📊 Ship Details:";
            int detailsTitleX = Math.max(0, (bufferWidth - getVisualWidth(detailsTitle)) / 2);
            buffer.writeString(detailsTitleX, currentY++, detailsTitle, TUIRenderer.COLOR_BRIGHT_YELLOW);
            ShipTUIView tempShipView = new ShipTUIView(playerShip);
            String details = tempShipView.renderCompactShipDetails();
            String[] detailLines = details.split("\n");
            for (String line : detailLines) {
                if (currentY < maxY && !line.trim().isEmpty()) {
                    int dx = Math.max(0, (bufferWidth - getVisualWidth(line)) / 2);
                    buffer.writeString(dx, currentY++, line, TUIRenderer.COLOR_WHITE);
                }
            }
        }
        currentY++;

        if (currentY < maxY - parts.size() - 2) {
            String legendTitle = "🎨 Parts Legend:";
            int legendTitleX = Math.max(0, (bufferWidth - getVisualWidth(legendTitle)) / 2);
            buffer.writeString(legendTitleX, currentY++, legendTitle, TUIRenderer.COLOR_BRIGHT_WHITE);
            for (int i = 0; i < parts.size(); i++) {
                String partInfo = "  Part " + i + ": " + parts.get(i).size() + " components";
                String colorToUse = (i < partColors.length) ? partColors[i] : TUIRenderer.COLOR_WHITE;
                int px = Math.max(0, (bufferWidth - getVisualWidth(partInfo)) / 2);
                if (currentY < maxY) {
                    buffer.writeString(px, currentY++, partInfo, colorToUse);
                }
            }
        }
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

    private void renderLineWithColorsCentered(TUIScreenBuffer buffer, int naveStartX, int y, String line, int matrixRow, Map<String, Integer> positionToPartMap, String[] partColors, int naveMaxWidth) {
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            String color = TUIRenderer.COLOR_WHITE;
            if (i >= 4) {
                int adjustedIndex = i - 4;
                int matrixCol = 4 + (adjustedIndex / 5);
                if (matrixCol >= 4 && matrixCol <= 10) {
                    String posKey = matrixRow + "," + matrixCol;
                    if (positionToPartMap.containsKey(posKey)) {
                        int partIndex = positionToPartMap.get(posKey);
                        if (partIndex < partColors.length) {
                            color = partColors[partIndex];
                        }
                    }
                }
            }
            buffer.writeString(naveStartX + i, y, String.valueOf(c), color);
        }
    }

    @Override
    public String renderAvailableCommands() {
        return """
                throw dices                  - Throw the dices
                activate <row> <col>         - Use battery for double cannon defense
                choose part ship <index>     - Choose ship part to keep
                pass                         - Skip
                ready                        - Finish
                quit                         - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "☄️ DEFEND BIG METEOR ☄️";
    }
}
