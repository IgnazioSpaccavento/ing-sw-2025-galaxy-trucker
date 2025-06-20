package org.example.View.TUI;

import org.example.Game;
import org.example.Player;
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
    
    private final TUIScreenBuffer screenBuffer;
    private final TUIView tuiView;
    private final Game game;
    private final Player player;
    private final Terminal terminal; // JLine Terminal per output ottimizzato
    
    private long lastRenderTime;
    private boolean showDebugInfo;
    private String currentInputPrompt = "";
    private String currentInputText = "";
    private boolean showInputBar = true;
    
    // Sistema di messaggi persistenti
    private String persistentMessage = "";
    private String persistentMessageColor = COLOR_RESET;
    private boolean hasPersistentMessage = false;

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
        
        this.lastRenderTime = 0;
        this.showDebugInfo = false;
        this.currentInputPrompt = "> ";
        this.currentInputText = "";
        this.showInputBar = true;
    }

    /**
     * Esegue il rendering del frame corrente con output ottimizzato
     */
    public void render() {
        try {
            long startTime = System.currentTimeMillis();
            
            // Pulisce il buffer (ma NON l'ultima riga per l'input)
            screenBuffer.clearExceptLastLine();
            
            // Renderizza il contenuto del gioco
            renderGameContent();
            
            // Aggiunge informazioni di debug se abilitate
            if (showDebugInfo) {
                renderDebugInfo();
            }
            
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
            
            lastRenderTime = System.currentTimeMillis() - startTime;
            
        } catch (Exception e) {
            System.err.println("Errore durante il rendering: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Output ottimizzato al terminale usando JLine se disponibile
     */
    private void outputToTerminal(String content) {
        try {
            if (terminal != null) {
                // Usa JLine per output ottimizzato
                clearGameArea();
                terminal.writer().print(content);
                positionCursorForInput();
                terminal.writer().flush();
            } else {
                // Fallback al sistema standard
                clearGameArea();
                System.out.print(content);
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
     * Renderizza il contenuto principale del gioco
     */
    private void renderGameContent() {
        try {
            if (game == null || player == null) {
                renderErrorMessage("Gioco non inizializzato");
                return;
            }

            // Renderizza l'header
            renderHeader();
            
            // Renderizza il contenuto principale basato sullo stato del gioco
            if ("No action".equals(game.getCurrState().stateToString()) && 
                game.getConnectedPlayers() < game.getNumPlayers()) {
                renderWaitingScreen();
            } else {
                renderGameScreen();
            }
            
            // Renderizza il footer
            renderFooter();
            
        } catch (Exception e) {
            renderErrorMessage("Errore nel rendering del gioco: " + e.getMessage());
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
        String stateInfo = "Stato: " + (game.getCurrState() != null ? game.getCurrState().stateToString() : "Sconosciuto");
        String playerInfo = "Giocatori: " + game.getConnectedPlayers() + "/" + game.getNumPlayers();
        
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
        screenBuffer.writeCenteredString(startY + 2, "IN ATTESA DI GIOCATORI", COLOR_BRIGHT_YELLOW);
        screenBuffer.writeCenteredString(startY + 4, "Giocatori connessi: " + game.getConnectedPlayers() + "/" + game.getNumPlayers(), COLOR_WHITE);
        screenBuffer.writeCenteredString(startY + 5, "In attesa di " + (game.getNumPlayers() - game.getConnectedPlayers()) + " giocatori...", COLOR_CYAN);
        
        // Comandi disponibili
        screenBuffer.writeCenteredString(startY + 7, "Comandi: -chat <messaggio> | state | quit", COLOR_GREEN);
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
                    "TUI View non disponibile", COLOR_RED);
            }
        } catch (Exception e) {
            screenBuffer.writeCenteredString(contentStartY + contentHeight/2, 
                "Errore nel rendering del gioco: " + e.getMessage(), COLOR_RED);
        }
    }

    /**
     * Renderizza il contenuto specifico dello stato corrente usando gli StateView
     */
    private void renderStateSpecificContent(int startY, int maxHeight) {
        try {
            String currentStateName = game.getCurrState().stateToString();
            
            // Crea l'istanza StateView appropriata per lo stato corrente
            org.example.View.TUI.StateViews.StateTUIView stateView = createStateView(currentStateName);
            
            if (stateView != null) {
                // Usa il sistema StateView per il rendering specifico
                stateView.render(screenBuffer, game, player, startY, maxHeight);
            } else {
                // Fallback al sistema TUIView originale se non c'è uno StateView specifico
                renderTUIViewContent(startY, maxHeight);
            }
            
        } catch (Exception e) {
            // Fallback in caso di errore
            screenBuffer.writeString(2, startY, "Errore nel rendering dello stato: " + e.getMessage(), COLOR_RED);
            renderTUIViewContent(startY, maxHeight);
        }
    }

    /**
     * Crea l'istanza StateView appropriata per lo stato corrente
     */
    private org.example.View.TUI.StateViews.StateTUIView createStateView(String stateName) {
        try {
            // Controlla lo stato e crea la view appropriata
            switch (stateName) {
                case "Ship Building State":
                    return new org.example.View.TUI.StateViews.ShipBuildingStateTUIView(player.getShip());
                
                case "No action":
                    return new org.example.View.TUI.StateViews.NoActionStateTUIView();
                
                // Aggiungi altri stati qui quando implementi le relative StateView
                // case "Planet Cargo State":
                //     return new org.example.View.TUI.StateViews.PlanetCargoTUIView(...);
                
                default:
                    // Se non c'è una StateView specifica, restituisce null per usare il fallback
                    return null;
            }
        } catch (Exception e) {
            System.err.println("Errore nella creazione della StateView per " + stateName + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Renderizza il contenuto della TUIView nel buffer
     */
    private void renderTUIViewContent(int startY, int maxHeight) {
        try {
            // Redirect temporaneo dell'output per catturare quello che stampa TUIView
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            java.io.PrintStream originalOut = System.out;
            System.setOut(new java.io.PrintStream(baos));
            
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
            screenBuffer.writeString(2, startY, "Errore nel rendering TUIView: " + e.getMessage(), COLOR_RED);
        }
    }

    /**
     * Renderizza informazioni di debug
     */
    private void renderDebugInfo() {
        int debugY = screenBuffer.getHeight() - 1;
        String debugInfo = String.format("FPS: ? | Render: %dms | Buffer: %dx%d", 
                                        lastRenderTime, screenBuffer.getWidth(), screenBuffer.getHeight());
        screenBuffer.writeString(0, debugY, debugInfo, COLOR_BRIGHT_BLACK);
    }

    /**
     * Renderizza un messaggio di errore
     */
    private void renderErrorMessage(String message) {
        int centerY = screenBuffer.getHeight() / 2;
        screenBuffer.writeCenteredString(centerY, "ERRORE: " + message, COLOR_BRIGHT_RED);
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
     * Pulisce l'area di gioco mantenendo l'input bar
     */
    private void clearGameArea() {
        try {
            String clearCommand = "\033[2J\033[H"; // Pulisce schermo e va all'inizio
            
            if (terminal != null) {
                terminal.writer().print(clearCommand);
            } else {
                System.out.print(clearCommand);
            }
        } catch (Exception e) {
            // Fallback: pulisce con metodo standard
            System.out.print("\033[2J\033[H");
        }
    }

    /**
     * Ottiene informazioni sul terminale JLine
     */
    public String getTerminalInfo() {
        if (terminal != null) {
            return String.format("JLine Terminal: %dx%d (Buffer: %dx%d)", 
                terminal.getWidth(), terminal.getHeight(),
                screenBuffer.getWidth(), screenBuffer.getHeight());
        }
        return String.format("Standard Terminal (Buffer: %dx%d)", 
            screenBuffer.getWidth(), screenBuffer.getHeight());
    }

    /**
     * Verifica se JLine è attivo
     */
    public boolean isUsingJLine() {
        return terminal != null;
    }

    /**
     * Aggiorna il testo di input corrente
     */
    public void updateInputText(String prompt, String text) {
        this.currentInputPrompt = prompt != null ? prompt : "> ";
        this.currentInputText = text != null ? text : "";
    }

    /**
     * Ottiene il buffer dello schermo
     */
    public TUIScreenBuffer getScreenBuffer() {
        return screenBuffer;
    }

    /**
     * Ottiene la view TUI associata
     */
    public TUIView getTuiView() {
        return tuiView;
    }

    /**
     * Ottiene il tempo dell'ultimo rendering in millisecondi
     */
    public long getLastRenderTime() {
        return lastRenderTime;
    }

    /**
     * Abilita/disabilita le informazioni di debug
     */
    public void setShowDebugInfo(boolean show) {
        this.showDebugInfo = show;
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
     * Ottiene il messaggio persistente
     */
    public String getPersistentMessage() {
        return persistentMessage;
    }

    /**
     * Ottiene il colore del messaggio persistente
     */
    public String getPersistentMessageColor() {
        return persistentMessageColor;
    }

    /**
     * Verifica se c'è un messaggio persistente
     */
    public boolean hasPersistentMessage() {
        return hasPersistentMessage;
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
} 