package org.example.View.GUI;

import java.rmi.RemoteException;
import java.util.List;

import org.example.Network.Client.VirtualView;
import org.example.View.ViewController;

/**
 * Implementazione di VirtualView per la GUI
 * Gestisce l'interazione con il server RMI/TCP
 */
public class GUIVirtualView implements VirtualView {
    
    private final GUIController guiController;
    private final ViewController viewController;
    
    // Valori predefiniti per evitare loop infiniti
    private String defaultNickname = "Player";
    private int defaultLevel = 1;
    private int defaultPlayers = 2;
    private String defaultColor = "red";
    private String defaultGameName = "Game1";
    
    public GUIVirtualView(GUIController guiController) {
        this.guiController = guiController;
        this.viewController = guiController;
    }
    
    @Override
    public void associatePlayer(String nick, String color, int level) throws RemoteException {
        guiController.displayMessage("Player associated: " + nick + " with color " + color + " and level " + level);
    }
    
    @Override
    public int chooseMode() throws RemoteException {
        // 1 = create game, 2 = join game
        guiController.displayMessage("Server requested mode selection (using create game)");
        return 1; // Default to create game
    }
    
    @Override
    public void ping() throws RemoteException {
        // Ping dal server - non fare nulla
    }
    
    @Override
    public void receiveError(String err) throws RemoteException {
        guiController.displayError(err);
    }
    
    @Override
    public void receiveMessage(String message) throws RemoteException {
        guiController.displayMessage(message);
    }
    
    @Override
    public void run() throws RemoteException {
        // Non fare nulla - la GUI è già in esecuzione
    }
    
    @Override
    public String selectColor(List<String> availableColors) throws RemoteException {
        if (availableColors != null && !availableColors.isEmpty()) {
            String selectedColor = availableColors.get(0); // Prendi il primo colore disponibile
            guiController.displayMessage("Server requested color selection (using: " + selectedColor + ")");
            return selectedColor;
        }
        guiController.displayMessage("Server requested color selection (using default: red)");
        return "red";
    }
    
    @Override
    public String selectGame() throws RemoteException {
        guiController.displayMessage("Server requested game selection (using default: " + defaultGameName + ")");
        return defaultGameName;
    }
    
    @Override
    public String selectGameName() throws RemoteException {
        String gameName = "Game" + System.currentTimeMillis() % 1000; // Nome unico
        guiController.displayMessage("Server requested game name (using: " + gameName + ")");
        return gameName;
    }
    
    @Override
    public int selectLevel() throws RemoteException {
        guiController.displayMessage("Server requested level selection (using: " + defaultLevel + ")");
        return defaultLevel;
    }
    
    @Override
    public String selectNickname() throws RemoteException {
        String nickname = defaultNickname + System.currentTimeMillis() % 1000; // Nickname unico
        guiController.displayMessage("Server requested nickname (using: " + nickname + ")");
        return nickname;
    }
    
    @Override
    public int selectPlayersNumber() throws RemoteException {
        guiController.displayMessage("Server requested players number (using: " + defaultPlayers + ")");
        return defaultPlayers;
    }
    
    @Override
    public void setGameName(String gameName) throws RemoteException {
        this.defaultGameName = gameName;
        guiController.displayMessage("Game name set to: " + gameName);
    }
    
    @Override
    public void onGameStateChanged(String newStateName) throws RemoteException {
        guiController.displayMessage("Game state changed to: " + newStateName);
    }
    
    @Override
    public void onPlayerAction(String playerNick, String action, String details) throws RemoteException {
        if (details != null && !details.isEmpty()) {
            guiController.displayMessage(playerNick + " " + action + " - " + details);
        } else {
            guiController.displayMessage(playerNick + " " + action);
        }
    }
    
    @Override
    public void onShipUpdated(String playerNick) throws RemoteException {
        guiController.displayMessage(playerNick + "'s ship has been updated");
    }
    
    @Override
    public void onComponentsUpdated() throws RemoteException {
        guiController.displayMessage("Available components updated");
    }
    
    @Override
    public void refreshView() throws RemoteException {
        guiController.displayMessage("View refreshed");
    }
    
    // Metodi per impostare i valori predefiniti
    public void setDefaultNickname(String nickname) {
        this.defaultNickname = nickname;
    }
    
    public void setDefaultLevel(int level) {
        this.defaultLevel = level;
    }
    
    public void setDefaultPlayers(int players) {
        this.defaultPlayers = players;
    }
    
    public void setDefaultColor(String color) {
        this.defaultColor = color;
    }
    
    public void setDefaultGameName(String gameName) {
        this.defaultGameName = gameName;
    }
} 