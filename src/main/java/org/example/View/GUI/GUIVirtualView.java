package org.example.View.GUI;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.List;

import org.example.Network.Client.RMIClient;
import org.example.Network.Client.VirtualView;
import org.example.View.ViewController;

/**
 * Implementazione di VirtualView per la GUI
 * Gestisce l'interazione con il server RMI/TCP
 */
public class GUIVirtualView implements VirtualView, Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private final transient GUIController guiController;
    private final transient ViewController viewController;
    private final RMIClient rmiClient;
    
    public GUIVirtualView(GUIController guiController, RMIClient rmiClient) {
        this.guiController = guiController;
        this.viewController = guiController;
        this.rmiClient = rmiClient;
    }
    
    @Override
    public void associatePlayer(String nick, String color, int level) throws RemoteException {
        guiController.displayMessage("Player associated: " + nick + " with color " + color + " and level " + level);
    }
    
    @Override
    public int chooseMode() throws RemoteException {
        // 1 = create game, 2 = join game
        guiController.displayMessage("Server requested mode selection");
        
        // Usa la modalità impostata nel GUIController
        int mode = guiController.selectedMode + 1; // Converti da 0/1 a 1/2
        guiController.displayMessage("Using mode: " + (mode == 1 ? "Create new game" : "Join existing game"));
        return mode;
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
            // Prima controlla se un colore è già selezionato nella GUI
            if (guiController.redButton != null && guiController.redButton.isSelected() && availableColors.contains("r")) {
                guiController.displayMessage("Server requested color selection (using: red)");
                return "r";
            }
            if (guiController.blueButton != null && guiController.blueButton.isSelected() && availableColors.contains("b")) {
                guiController.displayMessage("Server requested color selection (using: blue)");
                return "b";
            }
            if (guiController.greenButton != null && guiController.greenButton.isSelected() && availableColors.contains("g")) {
                guiController.displayMessage("Server requested color selection (using: green)");
                return "g";
            }
            if (guiController.yellowButton != null && guiController.yellowButton.isSelected() && availableColors.contains("y")) {
                guiController.displayMessage("Server requested color selection (using: yellow)");
                return "y";
            }
            
            // Se nessun colore è selezionato, mostra le opzioni disponibili
            List<String> colorNames = new java.util.ArrayList<>();
            for (String colorCode : availableColors) {
                switch (colorCode) {
                    case "r" -> colorNames.add("red");
                    case "g" -> colorNames.add("green");
                    case "b" -> colorNames.add("blue");
                    case "y" -> colorNames.add("yellow");
                    default -> colorNames.add(colorCode);
                }
            }
            
            int choice = guiController.selectFromOptions("Select player color:", colorNames);
            guiController.displayMessage("Server requested color selection (using: " + availableColors.get(choice) + ")");
            return availableColors.get(choice);
        }
        guiController.displayError("No colors available");
        return "r"; // Fallback
    }

    @Override
    public String selectGame() throws RemoteException {
        guiController.displayMessage("Server requested game selection");
        
        // Prova a ottenere i giochi attivi dal server se disponibile
        if (guiController.serverStub != null) {
            try {
                guiController.displayMessage("Calling server.getActiveGames()...");
                java.util.Set<String> activeGames = guiController.serverStub.getActiveGames();
                guiController.displayMessage("Available games from server: " + activeGames);
                if (!activeGames.isEmpty()) {
                    guiController.displayMessage("Available games:");
                    for (String game : activeGames) {
                        guiController.displayMessage("- " + game);
                    }
                } else {
                    guiController.displayMessage("No active games found on server");
                }
            } catch (Exception e) {
                guiController.displayError("Failed to get active games: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            guiController.displayError("Server stub not available");
        }
        
        // Usa il valore dalla ComboBox se disponibile
        if (guiController.gameComboBox != null && guiController.gameComboBox.getValue() != null) {
            String selectedGame = guiController.gameComboBox.getValue();
            guiController.displayMessage("Server requested game selection (using: " + selectedGame + ")");
            return selectedGame;
        }
        
        // Fallback: usa il valore dalla GUI
        String selectedGame = guiController.getUserInput("game");
        if (selectedGame != null && !selectedGame.trim().isEmpty()) {
            guiController.displayMessage("Server requested game selection (using: " + selectedGame + ")");
            return selectedGame.trim();
        }
        guiController.displayError("No game selected");
        return "Game1"; // Fallback
    }

    public String selectGameName() throws RemoteException {
        guiController.displayMessage("Server requested game name");
        if (rmiClient != null && rmiClient.getInitialGameName() != null && !rmiClient.getInitialGameName().isEmpty()) {
            guiController.displayMessage("Server requested game name (using RMIClient: " + rmiClient.getInitialGameName() + ")");
            return rmiClient.getInitialGameName();
        }
        // fallback...
        String gameName = guiController.getUserInput("game name");
        if (gameName != null && !gameName.trim().isEmpty()) {
            guiController.displayMessage("Server requested game name (using input: " + gameName + ")");
            return gameName.trim();
        }
        guiController.displayError("No game name provided");
        return "Game" + System.currentTimeMillis() % 1000; // Fallback
    }
    
    @Override
    public int selectLevel() throws RemoteException {
        guiController.displayMessage("Server requested level selection");
        
        // Usa i valori dai ToggleButton se disponibili
        if (guiController.level1Button != null && guiController.level1Button.isSelected()) {
            guiController.displayMessage("Server requested level selection (using: 1)");
            return 1;
        }
        if (guiController.level2Button != null && guiController.level2Button.isSelected()) {
            guiController.displayMessage("Server requested level selection (using: 2)");
            return 2;
        }
        
        // Fallback: usa il valore dalla GUI
        int level = guiController.getIntInput("level");
        if (level == 1 || level == 2) {
            guiController.displayMessage("Server requested level selection (using: " + level + ")");
            return level;
        }
        guiController.displayError("Invalid level, using default: 1");
        return 1;
    }

    public String selectNickname() throws RemoteException {
        guiController.displayMessage("Server requested nickname");
        if (rmiClient != null && rmiClient.getInitialNickname() != null && !rmiClient.getInitialNickname().isEmpty()) {
            guiController.displayMessage("Server requested nickname (using RMIClient: " + rmiClient.getInitialNickname() + ")");
            return rmiClient.getInitialNickname();
        }
        // fallback...
        String nickname;
        do {
            guiController.displayMessage("Enter your nickname: ");
            nickname = guiController.getUserInput("");
            if (nickname != null && !nickname.trim().isEmpty()) {
                guiController.displayMessage("Server requested nickname (using input: " + nickname + ")");
                return nickname.trim();
            }
            guiController.displayError("Nickname cannot be empty");
        } while (true);
    }
    
    @Override
    public int selectPlayersNumber() throws RemoteException {
        guiController.displayMessage("Server requested players number");
        
        // Usa i valori dai ToggleButton se disponibili
        if (guiController.players2Button != null && guiController.players2Button.isSelected()) {
            guiController.displayMessage("Server requested players number (using: 2)");
            return 2;
        }
        if (guiController.players3Button != null && guiController.players3Button.isSelected()) {
            guiController.displayMessage("Server requested players number (using: 3)");
            return 3;
        }
        if (guiController.players4Button != null && guiController.players4Button.isSelected()) {
            guiController.displayMessage("Server requested players number (using: 4)");
            return 4;
        }
        
        // Fallback: usa il valore dalla GUI
        int players = guiController.getIntInput("players");
        if (players >= 2 && players <= 4) {
            guiController.displayMessage("Server requested players number (using: " + players + ")");
            return players;
        }
        guiController.displayError("Invalid players number, using default: 2");
        return 2;
    }
    
    @Override
    public void setGameName(String gameName) throws RemoteException {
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
} 