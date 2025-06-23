package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardData;
import org.example.Player;
import org.example.States.Planets.PlanetsState;
import org.example.States.Planets.LandPlanet;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.AdventureCardViews.PlanetsTUIView;
import org.example.AdventureCard.Planets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LandPlanetTUIView implements StateTUIView {
    private Game game;
    private GameStateSnapshot gameSnapshot;

    public LandPlanetTUIView(Game game) {
        this.game = game;
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        // Titolo
        buffer.writeString(startX, currentY++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_YELLOW);
        currentY++;

        // Ottieni lo stato LandPlanet dal game
        LandPlanet landState = null;
        if (game != null && game.getCurrState() instanceof LandPlanet) {
            landState = (LandPlanet) game.getCurrState();
        }

        // Status della selezione pianeti
        if (landState != null) {
            String statusMsg = getPlanetSelectionStatusMessage(landState, player);
            if (!statusMsg.isEmpty()) {
                buffer.writeString(startX, currentY++, statusMsg, TUIRenderer.COLOR_BRIGHT_CYAN);
                currentY++; // Spazio extra
            }
        }

        // Calcola la posizione per la carta (metà destra in alto)
        int cardStartX = screenWidth / 2 + 2;
        int cardStartY = startY + 1;

        // Renderizza la carta Planets se disponibile
        if (gameSnapshot != null && gameSnapshot.getPlanetsCard() != null) {
            AdventureCardData cardData = gameSnapshot.getPlanetsCard();
            if (cardData != null && "Planets".equals(cardData.getCardType())) {
                List<HashMap<Color, Integer>> cargoList = new ArrayList<>();
                if (cardData.getCargoForPlanet() != null) {
                    for (Map<Color, Integer> map : cardData.getCargoForPlanet()) {
                        cargoList.add(new HashMap<>(map));
                    }
                }
                Planets tempCard = new Planets(
                        cardData.getNumPlanets() != null ? cardData.getNumPlanets() : 0,
                        cardData.getLostDays() != null ? cardData.getLostDays() : 0,
                        cargoList,
                        cardData.getId(),
                        cardData.getLevel()
                );
                PlanetsTUIView cardView = new PlanetsTUIView();
                String cardArt = cardView.renderCard(tempCard);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        } else if (game != null && game.getCurrState() instanceof PlanetsState) {
            LandPlanet state = (LandPlanet) game.getCurrState();
            Planets card = state.getCard();
            if (card != null) {
                PlanetsTUIView cardView = new PlanetsTUIView();
                String cardArt = cardView.renderCard(card);
                String[] cardLines = cardArt.split("\\r?\\n");
                for (int i = 0; i < cardLines.length && cardStartY + i < maxY; i++) {
                    buffer.writeString(cardStartX, cardStartY + i, cardLines[i], TUIRenderer.COLOR_WHITE);
                }
            }
        }

        // Nave del giocatore
        if (currentY < maxY) {
            buffer.writeString(startX, currentY++, player.getNickname() + "'s Ship (You)", TUIRenderer.COLOR_BRIGHT_GREEN);
            ShipTUIView playerShipView = new ShipTUIView(player.getShip());
            String[] playerShipArt = playerShipView.renderShip().split("\\r?\\n");
            for (String line : playerShipArt) {
                if (currentY >= maxY) break;
                buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
            }
            currentY++;
        }

        // Informazioni sui pianeti disponibili e scelte se è il turno del giocatore
        if (landState != null && landState.isPlayerTurn(player)) {
            currentY = renderPlanetSelection(buffer, startX, currentY, maxY, landState, player);
        }

        // Stato delle scelte dei giocatori
        if (landState != null) {
            currentY = renderPlayerChoices(buffer, startX, currentY, maxY, landState);
        }

        // Navi Nemiche
        if (currentY < maxY && game != null) {
            buffer.writeString(startX, currentY++, "--- Enemy Ships ---", TUIRenderer.COLOR_BRIGHT_RED);
            List<Player> enemies = game.getPlayers().stream()
                    .filter(p -> !p.getNickname().equals(player.getNickname()))
                    .collect(Collectors.toList());

            for (Player enemy : enemies) {
                if (currentY >= maxY) break;
                buffer.writeString(startX, currentY++, enemy.getNickname() + "'s Ship", TUIRenderer.COLOR_YELLOW);
                ShipTUIView enemyShipView = new ShipTUIView(enemy.getShip());
                String[] enemyShipArt = enemyShipView.renderCompactEnemyShip(enemy).split("\\r?\\n");
                for (String line : enemyShipArt) {
                    if (currentY >= maxY) break;
                    buffer.writeString(startX, currentY++, line, TUIRenderer.COLOR_WHITE);
                }
                currentY++;
            }
        }

        // Comandi
        buffer.writeString(startX, currentY++, "💡 Available Commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
        String[] commands = renderAvailableCommands().split("\\r?\\n");
        for (String command : commands) {
            if (!command.trim().isEmpty()) {
                buffer.writeString(startX + 2, currentY++, command.trim(), TUIRenderer.COLOR_GREEN);
            }
        }
    }

    // Metodo helper per ottenere il messaggio di status
    private String getPlanetSelectionStatusMessage(LandPlanet landState, Player player) {
        Player currentPlayer = landState.getCurrentPlayerObject();

        if (currentPlayer != null && currentPlayer.equals(player)) {
            if (landState.hasPlayerChosen(player)) {
                int chosenPlanet = landState.getPlayerChoice(player);
                return String.format("🌍 YOUR TURN: Chosen planet %d - Use 'ready' to confirm or 'pass' to skip", chosenPlanet);
            } else {
                return "🌍 YOUR TURN: Choose a planet to land on, or 'pass' to skip this opportunity";
            }
        } else if (currentPlayer != null) {
            return "⏳ Waiting for " + currentPlayer.getNickname() + " to choose a planet...";
        }
        return "";
    }

    // Metodo per renderizzare la selezione dei pianeti
    private int renderPlanetSelection(TUIScreenBuffer buffer, int startX, int currentY, int maxY,
                                      LandPlanet landState, Player player) {
        if (currentY >= maxY - 15) return currentY;

        buffer.writeString(startX, currentY++, "🌍 Planet Selection:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        Planets card = landState.getCard();
        if (card != null) {
            int numPlanets = card.getCargoPlanet().size();
            List<HashMap<Color, Integer>> cargoForPlanet = card.getCargoPlanet();

            buffer.writeString(startX + 2, currentY++, "Available Planets:", TUIRenderer.COLOR_CYAN);

            for (int i = 0; i < numPlanets && currentY < maxY; i++) {
                boolean isOccupied = landState.isPlanetOccupied(i);
                boolean isPlayerChoice = landState.hasPlayerChosen(player) && landState.getPlayerChoice(player) == i;

                String planetStatus = "";
                if (isOccupied) {
                    planetStatus = " [OCCUPIED]";
                } else if (isPlayerChoice) {
                    planetStatus = " [YOUR CHOICE]";
                } else {
                    planetStatus = " [AVAILABLE]";
                }

                String planetInfo = String.format("  %d. Planet %d%s", i, i, planetStatus);

                String color;
                if (isPlayerChoice) {
                    color = TUIRenderer.COLOR_BRIGHT_GREEN;
                } else if (isOccupied) {
                    color = TUIRenderer.COLOR_RED;
                } else {
                    color = TUIRenderer.COLOR_WHITE;
                }

                buffer.writeString(startX + 4, currentY++, planetInfo, color);

                // Mostra i cargo reward del pianeta
                if (i < cargoForPlanet.size()) {
                    HashMap<Color, Integer> cargo = cargoForPlanet.get(i);
                    if (!cargo.isEmpty()) {
                        StringBuilder cargoStr = new StringBuilder("     Rewards: ");
                        for (Map.Entry<Color, Integer> entry : cargo.entrySet()) {
                            String colorName = getColorName(entry.getKey());
                            cargoStr.append(String.format("%s x%d ", colorName, entry.getValue()));
                        }
                        buffer.writeString(startX + 4, currentY++, cargoStr.toString(), TUIRenderer.COLOR_YELLOW);
                    }
                }
            }

            currentY++;

            // Informazioni sulla selezione
            if (landState.hasPlayerChosen(player)) {
                int chosenPlanet = landState.getPlayerChoice(player);
                buffer.writeString(startX + 2, currentY++, String.format("✅ You selected Planet %d", chosenPlanet), TUIRenderer.COLOR_BRIGHT_GREEN);
                buffer.writeString(startX + 2, currentY++, "Use 'ready' to confirm or choose a different planet", TUIRenderer.COLOR_CYAN);
            } else {
                buffer.writeString(startX + 2, currentY++, "💡 Choose a planet with 'choose planet <number>' or 'pass' to skip", TUIRenderer.COLOR_CYAN);
            }
        }

        return currentY + 1;
    }

    // Metodo per renderizzare le scelte dei giocatori
    private int renderPlayerChoices(TUIScreenBuffer buffer, int startX, int currentY, int maxY, LandPlanet landState) {
        if (currentY >= maxY - 8) return currentY;

        buffer.writeString(startX, currentY++, "👥 Player Choices:", TUIRenderer.COLOR_BRIGHT_PURPLE);
        currentY++;

        Map<Player, Integer> choices = landState.getChoices();
        List<Player> passedPlayers = landState.getPassedPlayers();

        if (game != null) {
            for (Player p : game.getPlayers()) {
                if (currentY >= maxY) break;

                String status;
                String color;

                if (choices.containsKey(p)) {
                    int planetChoice = choices.get(p);
                    status = String.format("chose Planet %d", planetChoice);
                    color = TUIRenderer.COLOR_GREEN;
                } else if (passedPlayers.contains(p)) {
                    status = "passed";
                    color = TUIRenderer.COLOR_BRIGHT_BLACK;
                } else {
                    Player currentPlayer = landState.getCurrentPlayerObject();
                    if (p.equals(currentPlayer)) {
                        status = "choosing...";
                        color = TUIRenderer.COLOR_BRIGHT_YELLOW;
                    } else {
                        status = "waiting";
                        color = TUIRenderer.COLOR_WHITE;
                    }
                }

                String playerInfo = String.format("  %s: %s", p.getNickname(), status);
                buffer.writeString(startX + 2, currentY++, playerInfo, color);
            }
        }

        return currentY + 1;
    }

    private String getColorName(Color color) {
        if (Color.RED.equals(color)) return "Red";
        if (Color.BLUE.equals(color)) return "Blue";
        if (Color.GREEN.equals(color)) return "Green";
        if (Color.YELLOW.equals(color)) return "Yellow";
        if (Color.MAGENTA.equals(color)) return "Purple";
        if (Color.CYAN.equals(color)) return "Cyan";
        if (Color.WHITE.equals(color)) return "White";
        if (Color.BLACK.equals(color)) return "Black";
        if (Color.ORANGE.equals(color)) return "Orange";
        if (Color.PINK.equals(color)) return "Pink";
        return "Unknown";
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                choose planet <planet_number> - Select a planet to land on
                ready - Confirm your planet choice
                pass - Skip planet selection this turn
                """;
    }

    @Override
    public String getStateTitle() {
        return "🌍 LAND PLANET - Choose your destination! 🌍";
    }
}