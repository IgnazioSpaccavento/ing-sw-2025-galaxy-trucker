package org.example.View.TUI;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.StateViews.*;
import org.example.View.TUI.StateViews.DrawCardStateTUIView;
import org.example.View.TUI.StateViews.NoActionStateTUIView;
import org.example.View.TUI.StateViews.ShipBuildingStateTUIView;
import org.example.View.TUI.StateViews.StateTUIView;
import org.example.View.TUI.StateViews.PopulateShipStateTUIView;
import org.example.View.TUI.StateViews.ActivateEngineStateTUIView;
import org.example.View.TUI.StateViews.BigCannonFireStateTUIView;
import org.example.View.TUI.StateViews.SmallCannonFireStateTUIView;
import org.example.View.TUI.StateViews.DefendCannonFireStateTUIView;
import org.example.View.TUI.StateViews.DeclareCannonStateTUIView;
import org.example.View.TUI.StateViews.DeclareCannonPowerStateSlaversTUIView;
import org.example.View.TUI.StateViews.DeclareCannonPowerStateSmugglersTUIView;
import org.example.View.TUI.StateViews.DeclareCannonPowerStatePiratesTUIView;
import org.example.View.TUI.StateViews.ChooseToAttackStateSlaversTUIView;
import org.example.View.TUI.StateViews.ChooseToAttackStateSmugglersTUIView;
import org.example.View.TUI.StateViews.ChooseToAttackStatePiratesTUIView;
import org.example.View.TUI.StateViews.DefeatSmugglersStateTUIView;
import org.example.View.TUI.StateViews.DefeatSlaversStateTUIView;
import org.example.View.TUI.StateViews.VictorySmugglersStateTUIView;
import org.example.View.TUI.StateViews.LandShipTUIView;
import org.example.View.TUI.StateViews.LandStationTUIView;
import org.example.View.TUI.StateViews.LandPlanetTUIView;
import org.example.View.TUI.StateViews.DeclareEnginePowerStateTUIView;
import org.example.View.TUI.StateViews.RemoveCargoStateTUIView;
import org.example.View.TUI.StateViews.RemoveAstronautStateTUIView;
import org.example.View.TUI.StateViews.ChooseAstronautStateTUIView;
import org.example.View.TUI.StateViews.CargoStationTUIView;
import org.example.View.TUI.StateViews.PlanetCargoTUIView;
import org.example.View.TUI.StateViews.DefendSmallMeteorTUIView;
import org.example.View.TUI.StateViews.DefendBigMeteorTUIView;
import org.jline.terminal.Terminal;

/**
 * Renderer principale della TUI che gestisce la matrice di caratteri e il rendering.
 * Coordina il rendering del gioco utilizzando il buffer dello schermo.
 */
public class TUIRenderer {
    // Dimensioni per tutto lo schermo del terminale
    public static final int DEFAULT_WIDTH = 150;  // Aumentato per coprire tutto lo schermo
    public static final int DEFAULT_HEIGHT = 49;  // Ridotto di 1 per lasciare spazio all'input

    // Codici colore ANSI
    public static final String COLOR_RESET = "\u001B[0m";
    public static final String COLOR_RED = "\u001B[31m";
    public static final String COLOR_GREEN = "\u001B[32m";
    public static final String COLOR_YELLOW = "\u001B[33m";
    public static final String COLOR_BLUE = "\u001B[34m";
    public static final String COLOR_PURPLE = "\u001B[35m";
    public static final String COLOR_CYAN = "\u001B[36m";
    public static final String COLOR_WHITE = "\u001B[37m";
    public static final String COLOR_BRIGHT_RED = "\u001B[91m";
    public static final String COLOR_BRIGHT_GREEN = "\u001B[92m";
    public static final String COLOR_BRIGHT_YELLOW = "\u001B[93m";
    public static final String COLOR_BRIGHT_BLUE = "\u001B[94m";
    public static final String COLOR_BRIGHT_PURPLE = "\u001B[95m";
    public static final String COLOR_BRIGHT_CYAN = "\u001B[96m";
    public static final String COLOR_BRIGHT_WHITE = "\u001B[97m";
    public static final String COLOR_BRIGHT_BLACK = "\u001B[90m";

    // Sistema operativo detection per ottimizzazioni specifiche
    private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("windows");
    private static final boolean USE_OPTIMIZED_CLEARING = true;

    private final TUIScreenBuffer screenBuffer;
    private final TUIView tuiView;
    private final Game game;
    private final Player player;
    private final Terminal terminal; // JLine Terminal per output ottimizzato

    // Double buffering per evitare flickering
    private String lastRenderedContent = "";
    private boolean firstRender = true;

    private String currentInputPrompt = "";
    private String currentInputText = "";
    private boolean showInputBar = true;

    // Sistema di messaggi persistenti
    private String persistentMessage = "";
    private String persistentMessageColor = COLOR_RESET;
    private boolean hasPersistentMessage = false;

    // Snapshot dal server RMI per i client remoti
    private org.example.Network.DTO.GameStateSnapshot serverSnapshot = null;
    private long lastSnapshotTime = 0;

    // Sistema di debouncing per evitare rendering corrotto
    private volatile boolean isRendering = false;
    private long lastInputTime = 0;
    private static final long INPUT_RENDER_DELAY_MS = IS_WINDOWS ? 200 : 100; // Delay più lungo su Windows
    private long lastRenderTime = 0;
    private static final long MIN_RENDER_INTERVAL_MS = IS_WINDOWS ? 50 : 33; // FPS più bassi su Windows per stabilità

    public TUIRenderer(TUIView tuiView, Game game, Player player) {
        this(tuiView, game, player, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    public TUIRenderer(TUIView tuiView, Game game, Player player, int width, int height) {
        this(tuiView, game, player, width, height, null);
    }

    /**
     * Costruttore con supporto JLine Terminal per performance ottimizzate
     */
    public TUIRenderer(TUIView tuiView, Game game, Player player, int width, int height, Terminal terminal) {
        this.tuiView = tuiView;
        this.game = game;
        this.player = player;
        this.terminal = terminal;

        // Usa le dimensioni del terminale JLine se disponibile
        if (terminal != null) {
            this.screenBuffer = new TUIScreenBuffer(terminal.getWidth(), terminal.getHeight() - 1);
        } else {
            this.screenBuffer = new TUIScreenBuffer(width, height);
        }

        this.currentInputPrompt = "> ";
        this.currentInputText = "";
        this.showInputBar = true;
    }

    /**
     * Esegue il rendering del frame corrente con output ottimizzato
     */
    public void render() {
        // Controlla se dovrebbe ritardare il rendering dopo un input recente
        long currentTime = System.currentTimeMillis();

        // Previene sovrapposizioni di rendering
        if (isRendering) {
            return;
        }

        // Implementa throttling del rendering per evitare sovraccarico
        if (currentTime - lastRenderTime < MIN_RENDER_INTERVAL_MS) {
            return;
        }

        // Ritarda il rendering se è avvenuto un input recente (per stabilizzare il terminale)
        if (lastInputTime > 0 && (currentTime - lastInputTime) < INPUT_RENDER_DELAY_MS) {
            return;
        }

        try {
            isRendering = true;
            lastRenderTime = currentTime;

            long startTime = System.currentTimeMillis();

            // Pulisce il buffer (ma NON l'ultima riga per l'input)
            screenBuffer.clearExceptLastLine();

            // Renderizza il contenuto del gioco
            renderGameContent();

            // Renderizza il messaggio persistente se presente
            if (hasPersistentMessage) {
                renderPersistentMessage();
            }

            // Renderizza la barra di input persistente
            if (showInputBar) {
                renderInputBar();
            }

            // Ottiene il contenuto renderizzato
            String content = screenBuffer.renderToString();

            // Output ottimizzato usando JLine o fallback standard
            outputToTerminal(content);

        } catch (Exception e) {
            System.err.println("Rendering error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            isRendering = false;
        }
    }

    /**
     * Output ottimizzato al terminale usando JLine se disponibile
     */
    private void outputToTerminal(String content) {
        try {
            if (terminal != null) {
                // Usa JLine per output ottimizzato
                if (IS_WINDOWS && USE_OPTIMIZED_CLEARING) {
                    optimizedWindowsOutput(content);
                } else {
                    clearGameArea();
                    terminal.writer().print(content);
                }
                positionCursorForInput();
                terminal.writer().flush();
            } else {
                // Fallback al sistema standard
                if (IS_WINDOWS && USE_OPTIMIZED_CLEARING) {
                    optimizedWindowsOutput(content);
                } else {
                    clearGameArea();
                    System.out.print(content);
                }
                positionCursorForInput();
                System.out.flush();
            }
        } catch (Exception e) {
            // Fallback in caso di errore
            System.out.print(content);
            System.out.flush();
        }
    }

    /**
     * Output ottimizzato per Windows che minimizza il flickering
     */
    private void optimizedWindowsOutput(String content) {
        try {
            // Su Windows, evita il clear completo dello schermo
            if (firstRender || !content.equals(lastRenderedContent)) {
                if (firstRender) {
                    // Solo al primo render, pulisce lo schermo
                    String clearCommand = "\033[2J\033[H";
                    if (terminal != null) {
                        terminal.writer().print(clearCommand);
                    } else {
                        System.out.print(clearCommand);
                    }
                    firstRender = false;
                } else {
                    // Nei render successivi, va semplicemente all'inizio
                    String homeCommand = "\033[H";
                    if (terminal != null) {
                        terminal.writer().print(homeCommand);
                    } else {
                        System.out.print(homeCommand);
                    }
                }

                // Scrive il nuovo contenuto
                if (terminal != null) {
                    terminal.writer().print(content);
                } else {
                    System.out.print(content);
                }

                lastRenderedContent = content;
            }
        } catch (Exception e) {
            // Fallback al metodo standard
            clearGameArea();
            if (terminal != null) {
                terminal.writer().print(content);
            } else {
                System.out.print(content);
            }
        }
    }

    /**
     * Renderizza il contenuto principale del gioco
     */
    private void renderGameContent() {
        try {
            if (game == null || player == null) {
                renderErrorMessage("Game not initialized");
                return;
            }

            // Renderizza l'header
            renderHeader();

            // Renderizza il contenuto principale basato sullo stato del gioco
            if ("No Action".equals(game.getCurrState().stateToString()) && game.getConnectedPlayers() < game.getNumPlayers()) {
                renderWaitingScreen();
            } else {
                renderGameScreen();
            }

            // Renderizza il footer
            renderFooter();

        } catch (Exception e) {
            renderErrorMessage("Game rendering error: " + e.getMessage());
        }
    }

    /**
     * Renderizza l'header del gioco
     */
    private void renderHeader() {
        int y = 0;

        // Linea superiore del bordo
        screenBuffer.drawUnicodeBox(0, y, screenBuffer.getWidth(), 3, COLOR_CYAN);

        // Titolo del gioco
        String title = "🚀 GALAXY TRUCKER - " + player.getNickname() + " 🚀";
        screenBuffer.writeCenteredString(y + 1, title, COLOR_BRIGHT_CYAN);
    }

    /**
     * Renderizza il footer con informazioni di stato
     */
    private void renderFooter() {
        int footerY = screenBuffer.getHeight() - 3;

        // Linea del bordo
        screenBuffer.drawUnicodeBox(0, footerY, screenBuffer.getWidth(), 3, COLOR_CYAN);

        // Informazioni di stato
        String stateInfo = "State: " + (game.getCurrState() != null ? game.getCurrState().stateToString() : "Unknown");
        String playerInfo = "Players: " + game.getConnectedPlayers() + "/" + game.getNumPlayers();

        screenBuffer.writeString(2, footerY + 1, stateInfo, COLOR_YELLOW);
        screenBuffer.writeString(screenBuffer.getWidth() - playerInfo.length() - 2, footerY + 1, playerInfo, COLOR_GREEN);
    }

    /**
     * Renderizza la schermata di attesa
     */
    private void renderWaitingScreen() {
        int startY = 5;
        int centerX = screenBuffer.getWidth() / 2;

        // Box centrale
        int boxWidth = 60;
        int boxHeight = 10;
        int boxX = centerX - boxWidth / 2;

        screenBuffer.drawUnicodeBox(boxX, startY, boxWidth, boxHeight, COLOR_YELLOW);

        // Contenuto del box
        screenBuffer.writeCenteredString(startY + 2, "WAITING FOR PLAYERS", COLOR_BRIGHT_YELLOW);
        screenBuffer.writeCenteredString(startY + 4, "Connected players: " + game.getConnectedPlayers() + "/" + game.getNumPlayers(), COLOR_WHITE);
        screenBuffer.writeCenteredString(startY + 5, "Waiting for " + (game.getNumPlayers() - game.getConnectedPlayers()) + " more players...", COLOR_CYAN);

        // Comandi disponibili
        screenBuffer.writeCenteredString(startY + 7, "Commands: -chat <message> | state | quit", COLOR_GREEN);
    }

    /**
     * Renderizza la schermata principale del gioco
     */
    private void renderGameScreen() {
        int contentStartY = 4;
        int contentHeight = screenBuffer.getHeight() - 7; // Spazio per header e footer

        try {
            // Prima prova a usare il sistema StateView specifico per lo stato corrente
            if (game != null && game.getCurrState() != null) {
                renderStateSpecificContent(contentStartY, contentHeight);
            } else if (tuiView != null) {
                // Fallback al sistema TUIView originale
                renderTUIViewContent(contentStartY, contentHeight);
            } else {
                screenBuffer.writeCenteredString(contentStartY + contentHeight/2,
                    "TUI View not available", COLOR_RED);
            }
        } catch (Exception e) {
            screenBuffer.writeCenteredString(contentStartY + contentHeight/2,
                "Game rendering error: " + e.getMessage(), COLOR_RED);
        }
    }

    /**
     * Rendering del contenuto specifico dello stato corrente con supporto per StateView
     */
    private void renderStateSpecificContent(int contentStartY, int contentHeight) {
        try {
            String currentStateName = game.getCurrState().stateToString();

            // Crea la StateView appropriata per lo stato corrente
            StateTUIView stateView = createStateView(currentStateName);

            if (stateView != null) {
                // Usa la StateView specifica
                stateView.render(screenBuffer, player, contentStartY, contentHeight);
            } else {
                // Fallback alla TUIView originale
                renderTUIViewContent(contentStartY, contentHeight);
            }

        } catch (Exception e) {
            // In caso di errore, usa il fallback TUIView
            renderTUIViewContent(contentStartY, contentHeight);
        }
    }

    /**
     * Crea l'istanza StateView appropriata per lo stato corrente
     */
    private StateTUIView createStateView(String stateName) {
        int width = screenBuffer.getWidth();
        int height = screenBuffer.getHeight() - 4;

            switch (stateName) {
                case "Ship Building":
                    ShipBuildingStateTUIView shipBuildingView = new ShipBuildingStateTUIView(game, player.getShip(), game.getLevel());
                    if (serverSnapshot != null) {
                        shipBuildingView.setGameSnapshot(serverSnapshot);
                    }
                    return shipBuildingView;

                case "No Action":
                    NoActionStateTUIView noActionView = new NoActionStateTUIView();
                    if (serverSnapshot != null) {
                        noActionView.setGameSnapshot(serverSnapshot);
                    }
                    return noActionView;

                case "Draw Card":
                    return new DrawCardStateTUIView(game);

            case "Populate Ship":
                return new PopulateShipStateTUIView(game);

            case "Activate Engine":
                ActivateEngineStateTUIView activateEngineView = new ActivateEngineStateTUIView(game);
                if (serverSnapshot != null) {
                    activateEngineView.setGameSnapshot(serverSnapshot);
                }
                return activateEngineView;

            // Stati di Combattimento/Attacco
            case "Big Cannon Fire":
                BigCannonFireStateTUIView bigCannonFireView = new BigCannonFireStateTUIView(game);
                if (serverSnapshot != null) {
                    bigCannonFireView.setGameSnapshot(serverSnapshot);
                }
                return bigCannonFireView;

            case "Small Cannon Fire":
                SmallCannonFireStateTUIView smallCannonFireView = new SmallCannonFireStateTUIView(game);
                if (serverSnapshot != null) {
                    smallCannonFireView.setGameSnapshot(serverSnapshot);
                }
                return smallCannonFireView;

            case "Defend Cannon Fire":
                return new DefendCannonFireStateTUIView(game);

            case "Declare Cannon":
                DeclareCannonStateTUIView declareCannonView = new DeclareCannonStateTUIView(game);
                if (serverSnapshot != null) {
                    declareCannonView.setGameSnapshot(serverSnapshot);
                }
                return declareCannonView;

            case "Declare Cannon Power Slavers":
                DeclareCannonPowerStateSlaversTUIView declareCannonPowerSlaversView = new DeclareCannonPowerStateSlaversTUIView(game);
                if (serverSnapshot != null) {
                    declareCannonPowerSlaversView.setGameSnapshot(serverSnapshot);
                }
                return declareCannonPowerSlaversView;

            case "Declare Cannon Power Smugglers":
                DeclareCannonPowerStateSmugglersTUIView declareCannonPowerSmugglersView = new DeclareCannonPowerStateSmugglersTUIView(game);
                if (serverSnapshot != null) {
                    declareCannonPowerSmugglersView.setGameSnapshot(serverSnapshot);
                }
                return declareCannonPowerSmugglersView;

            case "Declare Cannon Power Pirates":
                DeclareCannonPowerStatePiratesTUIView declareCannonPowerPiratesView = new DeclareCannonPowerStatePiratesTUIView(game);
                if (serverSnapshot != null) {
                    declareCannonPowerPiratesView.setGameSnapshot(serverSnapshot);
                }
                return declareCannonPowerPiratesView;

            case "Choose To Attack Slavers":
                ChooseToAttackStateSlaversTUIView chooseToAttackSlaversView = new ChooseToAttackStateSlaversTUIView(game);
                if (serverSnapshot != null) {
                    chooseToAttackSlaversView.setGameSnapshot(serverSnapshot);
                }
                return chooseToAttackSlaversView;

            case "Choose To Attack Smugglers":
                ChooseToAttackStateSmugglersTUIView chooseToAttackSmugglersView = new ChooseToAttackStateSmugglersTUIView(game);
                if (serverSnapshot != null) {
                    chooseToAttackSmugglersView.setGameSnapshot(serverSnapshot);
                }
                return chooseToAttackSmugglersView;

            case "Choose To Attack Pirates":
                ChooseToAttackStatePiratesTUIView chooseToAttackPiratesView = new ChooseToAttackStatePiratesTUIView(game);
                if (serverSnapshot != null) {
                    chooseToAttackPiratesView.setGameSnapshot(serverSnapshot);
                }
                return chooseToAttackPiratesView;

            case "Defeat Smugglers":
                DefeatSmugglersStateTUIView defeatSmugglersView = new DefeatSmugglersStateTUIView(game);
                if (serverSnapshot != null) {
                    defeatSmugglersView.setGameSnapshot(serverSnapshot);
                }
                return defeatSmugglersView;

            case "Defeat Slavers":
                DefeatSlaversStateTUIView defeatSlaversView = new DefeatSlaversStateTUIView(game);
                if (serverSnapshot != null) {
                    defeatSlaversView.setGameSnapshot(serverSnapshot);
                }
                return defeatSlaversView;

            case "Victory Smugglers":
                VictorySmugglersStateTUIView victorySmugglersView = new VictorySmugglersStateTUIView(game);
                if (serverSnapshot != null) {
                    victorySmugglersView.setGameSnapshot(serverSnapshot);
                }
                return victorySmugglersView;

            case "Land Ship":
                LandShipTUIView landShipView = new LandShipTUIView(game);
                if (serverSnapshot != null) {
                    landShipView.setGameSnapshot(serverSnapshot);
                }
                return landShipView;

            case "Land Station":
                LandStationTUIView landStationView = new LandStationTUIView(game);
                if (serverSnapshot != null) {
                    landStationView.setGameSnapshot(serverSnapshot);
                }
                return landStationView;

            case "Land Planet":
                LandPlanetTUIView landPlanetView = new LandPlanetTUIView(game);
                if (serverSnapshot != null) {
                    landPlanetView.setGameSnapshot(serverSnapshot);
                }
                return landPlanetView;

            case "Declare Engine Power":
                return new DeclareEnginePowerStateTUIView(game);

            case "Remove Cargo":
                return new RemoveCargoStateTUIView(game);

            case "Remove Astronaut":
                RemoveAstronautStateTUIView removeAstronautView = new RemoveAstronautStateTUIView(game);
                    if (serverSnapshot != null) {
                    removeAstronautView.setGameSnapshot(serverSnapshot);
                }
                return removeAstronautView;

            case "Choose Astronaut":
                return new ChooseAstronautStateTUIView(game);

            case "Cargo Station":
                return new CargoStationTUIView(game);

            case "Planet Cargo":
                PlanetCargoTUIView planetCargoView = new PlanetCargoTUIView(game);
                if (serverSnapshot != null) {
                    planetCargoView.setGameSnapshot(serverSnapshot);
                }
                return planetCargoView;

            case "Defend Small Meteor":
                DefendSmallMeteorTUIView defendSmallMeteorView = new DefendSmallMeteorTUIView(game);
                if (serverSnapshot != null) {
                    defendSmallMeteorView.setGameSnapshot(serverSnapshot);
                }
                return defendSmallMeteorView;

            case "Defend Big Meteor":
                DefendBigMeteorTUIView defendBigMeteorView = new DefendBigMeteorTUIView(game);
                if (serverSnapshot != null) {
                    defendBigMeteorView.setGameSnapshot(serverSnapshot);
                }
                return defendBigMeteorView;

                default:
                return new StateTUIView() {
                    @Override
                    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
                        buffer.writeString(2, startY, "No specific TUI view for state: " + stateName, TUIRenderer.COLOR_RED);
                    }
                    @Override
                    public String renderAvailableCommands() { return "No commands for this state."; }
                    @Override
                    public String getStateTitle() { return "Unknown State"; }
                };
        }
    }

    /**
     * Renderizza il contenuto della TUIView nel buffer
     */
    private void renderTUIViewContent(int startY, int maxHeight) {
        try {
            // Redirect temporaneo dell'output per catturare quello che stampa TUIView
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PrintStream originalOut = System.out;
            System.setOut(new PrintStream(baos));

            // Chiama il metodo di rendering della TUIView
            tuiView.renderGame();

            // Ripristina l'output originale
            System.setOut(originalOut);

            // Processa l'output catturato e lo scrive nel buffer
            String output = baos.toString();
            String[] lines = output.split("\n");

            int currentY = startY;
            for (String line : lines) {
                if (currentY >= startY + maxHeight - 1) break;

                // Rimuove i caratteri di controllo ANSI se presenti
                String cleanLine = line.replaceAll("\u001B\\[[;\\d]*m", "");

                // Scrive la linea nel buffer
                if (cleanLine.length() > screenBuffer.getWidth() - 4) {
                    cleanLine = cleanLine.substring(0, screenBuffer.getWidth() - 4);
                }

                screenBuffer.writeString(2, currentY, cleanLine, COLOR_WHITE);
                currentY++;
            }

        } catch (Exception e) {
            screenBuffer.writeString(2, startY, "TUIView rendering error: " + e.getMessage(), COLOR_RED);
        }
    }

    /**
     * Renderizza un messaggio di errore
     */
    private void renderErrorMessage(String message) {
        int centerY = screenBuffer.getHeight() / 2;
        screenBuffer.writeCenteredString(centerY, "ERROR: " + message, COLOR_BRIGHT_RED);
    }

    /**
     * Renderizza la barra di input nell'ultima riga
     */
    private void renderInputBar() {
        int inputY = screenBuffer.getHeight() - 1;

        // Pulisce l'ultima riga
        for (int x = 0; x < screenBuffer.getWidth(); x++) {
            screenBuffer.setChar(x, inputY, ' ', COLOR_RESET);
        }

        // Scrive il prompt e il testo corrente
        String inputLine = currentInputPrompt + currentInputText;
        if (inputLine.length() > screenBuffer.getWidth()) {
            // Se l'input è troppo lungo, mostra solo la parte finale
            inputLine = inputLine.substring(inputLine.length() - screenBuffer.getWidth());
        }

        screenBuffer.writeString(0, inputY, inputLine, COLOR_BRIGHT_WHITE);

        // Aggiunge un cursore lampeggiante (simulato)
        long time = System.currentTimeMillis();
        if ((time / 500) % 2 == 0) { // Lampeggia ogni 500ms
            int cursorPos = inputLine.length();
            if (cursorPos < screenBuffer.getWidth()) {
                screenBuffer.setChar(cursorPos, inputY, '_', COLOR_BRIGHT_WHITE);
            }
        }
    }

    /**
     * Posiziona il cursore per l'input usando JLine se disponibile
     */
    private void positionCursorForInput() {
        try {
            int inputY = screenBuffer.getHeight();
            int inputX = (currentInputPrompt + currentInputText).length() + 1;

            if (inputX > screenBuffer.getWidth()) {
                inputX = screenBuffer.getWidth();
            }

            String cursorCommand = "\033[" + inputY + ";" + inputX + "H";

            if (terminal != null) {
                terminal.writer().print(cursorCommand);
            } else {
                System.out.print(cursorCommand);
            }
        } catch (Exception e) {
            // Ignora errori di posizionamento cursore
        }
    }

    /**
     * Pulisce l'area di gioco mantenendo l'input bar (versione ottimizzata per Windows)
     */
    private void clearGameArea() {
        try {
            if (IS_WINDOWS && USE_OPTIMIZED_CLEARING && !firstRender) {
                // Su Windows, dopo il primo render, usa solo il comando home
                String homeCommand = "\033[H";
                if (terminal != null) {
                    terminal.writer().print(homeCommand);
                } else {
                    System.out.print(homeCommand);
                }
            } else {
                // Comando completo per altri OS o primo render
                String clearCommand = "\033[2J\033[H";
                if (terminal != null) {
                    terminal.writer().print(clearCommand);
                } else {
                    System.out.print(clearCommand);
                }
            }
        } catch (Exception e) {
            // Fallback: pulisce con metodo standard
            System.out.print("\033[2J\033[H");
        }
    }

    /**
     * Aggiorna il testo di input corrente
     */
    public void updateInputText(String prompt, String text) {
        this.currentInputPrompt = prompt != null ? prompt : "> ";
        this.currentInputText = text != null ? text : "";
    }

    /**
     * Aggiorna il messaggio persistente
     */
    public void updatePersistentMessage(String message, String color) {
        this.persistentMessage = message;
        this.persistentMessageColor = color;
        this.hasPersistentMessage = true;
    }

    /**
     * Pulisce il messaggio persistente
     */
    public void clearPersistentMessage() {
        this.persistentMessage = "";
        this.persistentMessageColor = COLOR_RESET;
        this.hasPersistentMessage = false;
    }

    /**
     * Renderizza il messaggio persistente sopra la barra di input
     */
    private void renderPersistentMessage() {
        if (!hasPersistentMessage || persistentMessage == null || persistentMessage.isEmpty()) {
            return;
        }

        // Posiziona il messaggio nella penultima riga (sopra la barra di input)
        int messageY = screenBuffer.getHeight() - 2;

        // Pulisce la riga del messaggio
        for (int x = 0; x < screenBuffer.getWidth(); x++) {
            screenBuffer.setChar(x, messageY, ' ', COLOR_RESET);
        }

        // Rimuove tutti i caratteri di newline e altri caratteri di controllo dal messaggio
        String cleanMessage = persistentMessage.replaceAll("[\n\r\t]", " ").trim();

        // Prepara il messaggio con prefisso di errore/notifica
        String fullMessage = "❌ " + cleanMessage;

        // Tronca il messaggio se è troppo lungo
        if (fullMessage.length() > screenBuffer.getWidth()) {
            fullMessage = fullMessage.substring(0, screenBuffer.getWidth() - 3) + "...";
        }

        // Scrive il messaggio persistente
        screenBuffer.writeString(0, messageY, fullMessage, persistentMessageColor);
    }

    /**
     * Aggiorna lo snapshot ricevuto dal server (per client RMI)
     * Usa il sistema di debouncing per evitare rendering corrotto
     */
    public void updateServerSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
        if (snapshot != null) {
            this.serverSnapshot = snapshot;
            this.lastSnapshotTime = System.currentTimeMillis();

            // Non forza più il rendering immediato, lascia che il thread di rendering
            // lo gestisca nel prossimo ciclo rispettando il debouncing
            // Il rendering avverrà automaticamente nel prossimo frame
        }
    }

    /**
     * Segnala che è avvenuto un input dell'utente per attivare il sistema di debouncing
     */
    public void notifyUserInput() {
        this.lastInputTime = System.currentTimeMillis();
    }

    /**
     * Segnala un input critico (come selezioni da menu) che richiede un debouncing più lungo
     */
    public void notifyCriticalUserInput() {
        // Per input critici come selezioni del colore, usa un delay più lungo
        this.lastInputTime = System.currentTimeMillis() + INPUT_RENDER_DELAY_MS; // Delay esteso
    }

    /**
     * Forza un rendering immediato bypassando il sistema di debouncing
     * Usa con cautela - solo per situazioni critiche
     */
    public void forceRender() {
        boolean wasRendering = isRendering;
        isRendering = false;
        lastInputTime = 0; // Resetta il debouncing
        try {
            render();
        } finally {
            isRendering = wasRendering;
        }
    }

    /**
     * Verifica se il renderer è attualmente occupato
     */
    public boolean isRendering() {
        return isRendering;
    }
}
