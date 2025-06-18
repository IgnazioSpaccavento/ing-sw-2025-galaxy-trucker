package org.example.View.TUI;

import org.example.Game;
import org.example.Player;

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
    
    private String lastRenderedContent;
    private boolean forceFullRedraw;
    private long lastRenderTime;
    private boolean showDebugInfo;
    private String currentInputPrompt = "";
    private String currentInputText = "";
    private boolean showInputBar = true;

    public TUIRenderer(TUIView tuiView, Game game, Player player) {
        this(tuiView, game, player, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    public TUIRenderer(TUIView tuiView, Game game, Player player, int width, int height) {
        this.tuiView = tuiView;
        this.game = game;
        this.player = player;
        this.screenBuffer = new TUIScreenBuffer(width, height);
        this.lastRenderedContent = "";
        this.forceFullRedraw = true;
        this.lastRenderTime = 0;
        this.showDebugInfo = false;
        this.currentInputPrompt = "> ";
        this.currentInputText = "";
        this.showInputBar = true;
    }

    /**
     * Esegue il rendering del frame corrente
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
            
            // Renderizza la barra di input persistente
            if (showInputBar) {
                renderInputBar();
            }
            
            // Stampa il buffer sempre (per garantire 60 FPS)
            String content = screenBuffer.renderToString();
            
            // Pulisce solo la parte di gioco dello schermo, non l'input
            clearGameArea();
            System.out.print(content);
            
            // Posiziona il cursore alla fine dell'input
            positionCursorForInput();
            System.out.flush();
            
            lastRenderedContent = content;
            screenBuffer.markAsRendered();
            forceFullRedraw = false;
            
            lastRenderTime = System.currentTimeMillis() - startTime;
            
        } catch (Exception e) {
            System.err.println("Errore durante il rendering: " + e.getMessage());
            e.printStackTrace();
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
            // Renderizza direttamente il contenuto del gioco usando TUIView
            if (tuiView != null) {
                // Cattura l'output di TUIView e lo integra nel buffer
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
     * Pulisce solo l'area di gioco, non l'input
     */
    private void clearGameArea() {
        // Pulisce solo le righe del gioco (tutte tranne l'ultima)
        System.out.print("\033[H"); // Posiziona cursore in alto a sinistra
        for (int i = 0; i < screenBuffer.getHeight(); i++) {
            System.out.print("\033[K"); // Pulisce la riga corrente
            if (i < screenBuffer.getHeight() - 1) {
                System.out.print("\n"); // Va alla riga successiva
            }
        }
        System.out.print("\033[H"); // Torna in alto a sinistra
    }

    /**
     * Posiziona il cursore alla fine dell'input
     */
    private void positionCursorForInput() {
        int inputY = screenBuffer.getHeight();
        int inputX = (currentInputPrompt + currentInputText).length() + 1;
        
        // Limita la posizione X alla larghezza dello schermo
        if (inputX > screenBuffer.getWidth()) {
            inputX = screenBuffer.getWidth();
        }
        
        // Posiziona il cursore alla fine dell'input
        System.out.print("\033[" + inputY + ";" + inputX + "H");
    }

    /**
     * Aggiorna il testo di input corrente
     */
    public void updateInputText(String prompt, String text) {
        this.currentInputPrompt = prompt != null ? prompt : "> ";
        this.currentInputText = text != null ? text : "";
    }

    /**
     * Abilita o disabilita la visualizzazione della barra di input
     */
    public void setShowInputBar(boolean show) {
        this.showInputBar = show;
    }

    /**
     * Ottiene lo stato della barra di input
     */
    public boolean isShowingInputBar() {
        return showInputBar;
    }

    /**
     * Forza un redraw completo al prossimo frame
     */
    public void forceRedraw() {
        forceFullRedraw = true;
    }

    /**
     * Abilita/disabilita le informazioni di debug
     */
    public void setShowDebugInfo(boolean show) {
        this.showDebugInfo = show;
        forceRedraw();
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

    private void clearScreen() {
        // Mantiene la compatibilità con il metodo precedente
        clearGameArea();
    }
} 