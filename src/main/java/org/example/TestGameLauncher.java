package org.example;

import java.awt.Color;
import java.io.IOException;
import java.rmi.RemoteException;
import java.util.List;

import org.example.Network.Client.VirtualView;
import org.example.View.TUI.TUIController;
import org.json.simple.parser.ParseException;

/**
 * Classe di test VirtualView che simula un client per test locali
 */
class TestVirtualView implements VirtualView {
    private TUIController tuiController;
    private String nickname;
    private String color;
    private int level;
    private int playersNumber;
    
    public TestVirtualView() {
        this.nickname = "TestPlayer";
        this.color = "r";
        this.level = 1;
        this.playersNumber = 2;
    }
    
    public TestVirtualView(String nickname, String color, int level, int playersNumber) {
        this.nickname = nickname;
        this.color = color;
        this.level = level;
        this.playersNumber = playersNumber;
    }
    
    public void setTUIController(TUIController controller) {
        this.tuiController = controller;
    }
    
    @Override
    public void associatePlayer(String nick, String color, int level) throws RemoteException {
        if (tuiController != null) {
            tuiController.displayMessage("✅ Giocatore associato: " + nick + " (" + color + ", livello " + level + ")");
        }
    }
    
    @Override
    public int chooseMode() throws RemoteException {
        return 1; // Default mode
    }
    
    @Override
    public void ping() throws RemoteException {
        // Test client is always alive
    }
    
    @Override
    public void receiveError(String err) throws RemoteException {
        if (tuiController != null) {
            tuiController.displayError(err);
        } else {
            System.err.println("Error: " + err);
        }
    }
    
    @Override
    public void receiveMessage(String message) throws RemoteException {
        if (tuiController != null) {
            tuiController.displayMessage(message);
        } else {
            System.out.println(message);
        }
    }
    
    @Override
    public void run() throws RemoteException {
        // Not needed for test
    }
    
    @Override
    public String selectColor(List<String> availableColors) throws RemoteException {
        if (availableColors.contains(color)) {
            return color;
        }
        return availableColors.get(0); // Fallback to first available
    }
    
    @Override
    public String selectGame() throws RemoteException {
        return "TestGame";
    }
    
    @Override
    public String selectGameName() throws RemoteException {
        return "TestGame";
    }
    
    @Override
    public int selectLevel() throws RemoteException {
        return level;
    }
    
    @Override
    public String selectNickname() throws RemoteException {
        return nickname;
    }
    
    @Override
    public int selectPlayersNumber() throws RemoteException {
        return playersNumber;
    }
    
    @Override
    public void setGameName(String gameName) throws RemoteException {
        // Not needed for test
    }
    
    @Override
    public void onGameStateChanged(String newStateName) throws RemoteException {
        if (tuiController != null) {
            tuiController.displayMessage("🔄 Stato cambiato in: " + newStateName);
        }
    }
    
    @Override
    public void onPlayerAction(String playerNick, String action, String details) throws RemoteException {
        if (tuiController != null) {
            String message = "👤 " + playerNick + " " + action;
            if (details != null && !details.isEmpty()) {
                message += " - " + details;
            }
            tuiController.displayMessage(message);
        }
    }
    
    @Override
    public void onShipUpdated(String playerNick) throws RemoteException {
        if (tuiController != null) {
            tuiController.displayMessage("🚀 Nave di " + playerNick + " aggiornata");
        }
    }
    
    @Override
    public void onComponentsUpdated() throws RemoteException {
        if (tuiController != null) {
            tuiController.displayMessage("🔧 Componenti disponibili aggiornati");
        }
    }
    
    @Override
    public void refreshView() throws RemoteException {
        // Not needed for test - TUI refreshes automatically
    }
}

/**
 * Classe di utilità per avviare rapidamente un gioco in uno stato specifico per test
 * Utile per testare la TUI e le funzionalità del gioco senza dover passare attraverso
 * tutto il processo di connessione e setup di rete.
 * 
 * Questa versione usa un ServerManager locale per replicare completamente 
 * l'esperienza del gioco server/client.
 */
public class TestGameLauncher {
    
    public static void main(String[] args) {
        try {
            // Configura il test per lo stato specificato (default: Ship Building)
            String testState = args.length > 0 ? args[0] : "ship-building";
            int gameLevel = args.length > 1 ? Integer.parseInt(args[1]) : 1;
            
            System.out.println("🚀 Avvio test con ServerManager locale per stato: " + testState + " (Livello " + gameLevel + ")");
            
            switch (testState.toLowerCase()) {
                case "ship-building":
                    launchShipBuildingTest(gameLevel);
                    break;
                case "no-action":
                    launchNoActionTest(gameLevel);
                    break;
                default:
                    System.out.println("❌ Stato non riconosciuto: " + testState);
                    printUsage();
            }
            
        } catch (Exception e) {
            System.err.println("❌ Errore durante l'avvio del test: " + e.getMessage());
            e.printStackTrace();
            printUsage();
        }
    }
    
    /**
     * Avvia un test nello stato Ship Building con ServerManager locale
     */
    public static void launchShipBuildingTest(int level) throws IOException, ParseException {
        System.out.println("🔧 Configurazione Game locale per Ship Building...");
        
        try {
            // Crea direttamente un Game per il test
            Game game = new Game();
            
            // Crea direttamente i giocatori di test
            Player testPlayer1 = new Player("TestPlayer", Color.RED, level);
            Player testPlayer2 = new Player("TestPlayer2", Color.BLUE, level);
            
            // Aggiungi i giocatori al game
            game.setNewPlayer(testPlayer1);
            game.setNewPlayer(testPlayer2);
            
            // Crea le VirtualView per i test
            TestVirtualView virtualView1 = new TestVirtualView("TestPlayer", "r", level, 2);
            TestVirtualView virtualView2 = new TestVirtualView("TestPlayer2", "b", level, 2);
            
            // Aggiungi le view al game
            game.addConnectedView(virtualView1);
            game.addConnectedView(virtualView2);
            
            // Avvia il gioco direttamente
            game.start();
            
            System.out.println("✅ Game configurato! Avvio TUI...");
            
            // Avvia la TUI connessa al Game
            launchTUIWithGame(game, "TestPlayer", virtualView1);
            
        } catch (Exception e) {
            System.err.println("❌ Errore nella configurazione: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Avvia un test nello stato No Action con Game locale
     */
    public static void launchNoActionTest(int level) {
        System.out.println("⏳ Configurazione Game locale per No Action...");
        
        try {
            // Crea direttamente un Game per il test
            Game game = new Game();
            
            // Crea direttamente il giocatore di test (solo uno per rimanere in No Action)
            Player testPlayer = new Player("TestPlayer", Color.RED, level);
            
            // Aggiungi il giocatore al game
            game.setNewPlayer(testPlayer);
            
            // Crea la VirtualView per il test
            TestVirtualView virtualView = new TestVirtualView("TestPlayer", "r", level, 2);
            
            // Aggiungi la view al game
            game.addConnectedView(virtualView);
            
            // Non avviare il gioco per rimanere in stato "No Action"
            
            System.out.println("✅ Game configurato! Avvio TUI...");
            
            // Avvia la TUI connessa al Game
            launchTUIWithGame(game, "TestPlayer", virtualView);
            
        } catch (Exception e) {
            System.err.println("❌ Errore nella configurazione: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Avvia la TUI connessa a un Game locale
     */
    private static void launchTUIWithGame(Game game, String playerName, TestVirtualView virtualView) {
        try {
            // Crea il controller TUI e il GameController
            TUIController tuiController = new TUIController();
            GameController gameController = new GameController(game);
            
            // Ottieni il Player dal Game usando getPlayerFromNickname2 che cerca in connectedPlayers
            Player player = game.getPlayerFromNickname2(playerName);
            
            // Configura la connessione tra VirtualView e TUIController
            virtualView.setTUIController(tuiController);
            
            // Imposta il contesto di gioco
            tuiController.setGameContext(game, player);
            
            System.out.println("🎮 TUI avviata! Digita 'help' per vedere i comandi disponibili.");
            tuiController.displayMessage("Benvenuto nel test del gioco, " + playerName + "!");
            tuiController.displayMessage("💡 Stato corrente: " + game.getCurrState().stateToString());
            
            // Loop di input manuale che processa i comandi tramite GameController
            boolean running = true;
            while (running) {
                try {
                    String command = tuiController.getUserInput("> ");
                    
                    if (command == null || command.trim().isEmpty()) {
                        continue;
                    }
                    
                    command = command.trim();
                    
                    // Comandi speciali del test
                    if (command.equalsIgnoreCase("quit") || command.equalsIgnoreCase("exit")) {
                        System.out.println("👋 Chiusura test...");
                        running = false;
                        continue;
                    }
                    
                    if (command.equalsIgnoreCase("help")) {
                        showTestCommands(tuiController);
                        continue;
                    }
                    
                    // Mostra informazioni sullo stato corrente
                    if (command.equalsIgnoreCase("status")) {
                        tuiController.displayMessage("🎮 Stato corrente: " + game.getCurrState().stateToString());
                        tuiController.displayMessage("👥 Giocatori: " + game.getNumPlayers());
                        tuiController.displayMessage("🔗 Giocatori connessi: " + game.getConnectedPlayers());
                        continue;
                    }
                    
                    // Comandi di gioco reali
                    try {
                        if (processGameCommand(command, gameController, player, tuiController)) {
                            // Comando processato con successo
                            tuiController.displayMessage("✅ Comando eseguito: " + command);
                            tuiController.displayMessage("🎮 Nuovo stato: " + game.getCurrState().stateToString());
                        } else {
                            // Comando non riconosciuto
                            tuiController.displayMessage("❓ Comando non riconosciuto: " + command);
                            tuiController.displayMessage("💡 Digita 'help' per vedere i comandi disponibili");
                        }
                    } catch (Exception e) {
                        tuiController.displayError("❌ Errore nell'esecuzione del comando: " + e.getMessage());
                    }
                    
                } catch (Exception e) {
                    tuiController.displayError("Errore nell'input: " + e.getMessage());
                }
            }
            
            // Pulizia
            if (tuiController != null) {
                System.out.println("🧹 Pulizia risorse TUI...");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Errore nell'avvio della TUI: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Processa i comandi di gioco e li esegue tramite il GameController
     */
    private static boolean processGameCommand(String command, GameController gameController, Player player, TUIController tuiController) {
        String[] parts = command.toLowerCase().split("\\s+");
        String baseCommand = parts[0];
        
        try {
            switch (baseCommand) {
                case "take":
                    if (parts.length == 1 || parts[1].equals("component")) {
                        gameController.takeComponent(player);
                        return true;
                    }
                    break;
                    
                case "put":
                    if (parts.length >= 3) {
                        try {
                            int x = Integer.parseInt(parts[1]);
                            int y = Integer.parseInt(parts[2]);
                            gameController.putComponent(player, x, y);
                            return true;
                        } catch (NumberFormatException e) {
                            tuiController.displayError("❌ Formato coordinate non valido. Usa: put <x> <y>");
                        }
                    } else {
                        tuiController.displayMessage("💡 Usa: put <x> <y>");
                    }
                    break;
                    
                case "ready":
                    gameController.ready(player);
                    return true;
                    
                case "pass":
                    gameController.pass(player);
                    return true;
                    
                case "book":
                    if (parts.length == 1 || parts[1].equals("component")) {
                        gameController.bookComponent(player);
                        return true;
                    }
                    break;
                    
                case "leave":
                    if (parts.length == 1 || parts[1].equals("component")) {
                        gameController.leaveComponent(player);
                        return true;
                    }
                    break;
                    
                case "throw":
                    if (parts.length >= 2 && parts[1].equals("dices")) {
                        gameController.throwDices(player);
                        return true;
                    }
                    break;
                    
                case "draw":
                    if (parts.length >= 2 && parts[1].equals("card")) {
                        gameController.drawCard(player);
                        return true;
                    }
                    break;
                    
                case "shift":
                    gameController.shiftClockWise90(player);
                    return true;
                    
                default:
                    return false;
            }
        } catch (Exception e) {
            tuiController.displayError("❌ Errore nell'esecuzione del comando: " + e.getMessage());
            return true; // Il comando è stato riconosciuto ma ha fallito
        }
        
        return false;
    }
    
    /**
     * Mostra i comandi disponibili per il test
     */
    private static void showTestCommands(TUIController controller) {
        controller.displayMessage("╔══════════════════════════════════════╗");
        controller.displayMessage("║           COMANDI TEST TUI           ║");
        controller.displayMessage("╠══════════════════════════════════════╣");
        controller.displayMessage("║ help          - Mostra questo aiuto  ║");
        controller.displayMessage("║ quit/exit     - Esce dal test        ║");
        controller.displayMessage("║ status        - Mostra stato corrente ║");
        controller.displayMessage("║                                      ║");
        controller.displayMessage("║ === COMANDI DI GIOCO REALI ===       ║");
        controller.displayMessage("║ take          - Prendi componente     ║");
        controller.displayMessage("║ put <x> <y>   - Posiziona componente  ║");
        controller.displayMessage("║ ready         - Segnala pronto        ║");
        controller.displayMessage("║ pass          - Passa il turno        ║");
        controller.displayMessage("║ book          - Prenota componente    ║");
        controller.displayMessage("║ leave         - Lascia componente     ║");
        controller.displayMessage("║ throw dices   - Lancia i dadi         ║");
        controller.displayMessage("║ draw card     - Pesca una carta       ║");
        controller.displayMessage("║ shift         - Ruota componente      ║");
        controller.displayMessage("╚══════════════════════════════════════╝");
    }
    
    /**
     * Mostra l'utilizzo corretto del programma
     */
    private static void printUsage() {
        System.out.println("\n📖 Utilizzo:");
        System.out.println("java TestGameLauncher [stato] [livello]");
        System.out.println("\nStati disponibili:");
        System.out.println("  ship-building  - Avvia nello stato di costruzione navi");
        System.out.println("  no-action      - Avvia nello stato di attesa");
        System.out.println("\nLivelli: 1-3");
        System.out.println("\nEsempi:");
        System.out.println("  java TestGameLauncher ship-building 2");
        System.out.println("  java TestGameLauncher no-action 1");
    }
} 