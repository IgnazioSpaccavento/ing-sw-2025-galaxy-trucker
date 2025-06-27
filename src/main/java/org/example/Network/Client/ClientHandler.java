package org.example.Network.Client;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import static java.lang.Integer.parseInt;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.example.Components.Component;
import org.example.Game;
import org.example.Main.ServerManager;
import org.example.Network.Lobby.Lobby;
import org.example.Network.RequestHandlers.ActivateRequest;
import org.example.Network.RequestHandlers.AddCargoRequest;
import org.example.Network.RequestHandlers.BookComponentRequest;
import org.example.Network.RequestHandlers.ChooseBatteryRequest;
import org.example.Network.RequestHandlers.ChooseCabineRequest;
import org.example.Network.RequestHandlers.ChooseDoubleEngineRequest;
import org.example.Network.RequestHandlers.ChoosePlanetRequest;
import org.example.Network.RequestHandlers.DeclareDoubleCannonRequest;
import org.example.Network.RequestHandlers.DrawCardRequest;
import org.example.Network.RequestHandlers.FinishShipRequest;
import org.example.Network.RequestHandlers.HideEnemyShipRequest;
import org.example.Network.RequestHandlers.LeaveComponentRequest;
import org.example.Network.RequestHandlers.LeaveDeckRequest;
import org.example.Network.RequestHandlers.PassRequest;
import org.example.Network.RequestHandlers.PickSmallDeckRequest;
import org.example.Network.RequestHandlers.PutComponentRequest;
import org.example.Network.RequestHandlers.ReadyRequest;
import org.example.Network.RequestHandlers.RemoveBatteryRequest;
import org.example.Network.RequestHandlers.RemoveCargoRequest;
import org.example.Network.RequestHandlers.RemoveComponentRequest;
import org.example.Network.RequestHandlers.ShiftComponentRequest;
import org.example.Network.RequestHandlers.StartGameRequest;
import org.example.Network.RequestHandlers.TakeBookedComponentRequest;
import org.example.Network.RequestHandlers.TakeComponentRequest;
import org.example.Network.RequestHandlers.TakeUncoveredComponent;
import org.example.Network.RequestHandlers.ThrowDicesRequest;
import org.example.Network.RequestHandlers.ViewShipRequest;
import org.example.Network.TCPCommand.ActiveGamesStart;
import org.example.Network.TCPCommand.ColorOptionCommand;
import org.example.Network.TCPCommand.ColorSelectionEnd;
import org.example.Network.TCPCommand.ColorSelectionStart;
import org.example.Network.TCPCommand.GameNameCommand;
import org.example.Network.TCPCommand.InfoMessage;
import org.example.Network.TCPCommand.ModeSelection;
import org.example.Network.TCPCommand.SelectGame;
import org.example.Player;

/**
 * The ClientHandler class represents the server-side handler for a client connection in a multiplayer game system.
 * It is responsible for managing communication between the server and a connected client, including the exchange
 * of messages, game state updates, and player actions.
 *
 * This class extends the Runnable interface for handling multi-threaded execution and implements the VirtualView
 * interface, which defines the methods required for client-server interactions in the application.
 */
public class ClientHandler implements Runnable, VirtualView {
    private final Socket socket;
    private ServerManager manager;
    private String nickname;
    private String gameName;
    private BufferedReader in;
    public PrintWriter out;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    /**
     * Handles the communication flow between a client connection and the server for a multiplayer game.
     * The `run` method is responsible for processing the client's input, interpreting commands, and
     * forwarding them to the appropriate game manager for execution.
     *
     * The following functionalities are supported by this method:
     * - Establishing client-server communication by initializing input and output streams.
     * - Allowing the user to connect to an existing game or lobby by selecting or naming the game.
     * - Parsing client commands and executing relevant requests such as game actions, gameplay moves,
     *   and game state management.
     * - Commands are validated for correctness, and appropriate error messages are sent in case of malformed inputs.
     * - Examples of supported commands include: activating game elements, booking components, selecting ships,
     *   drawing cards, configuring game elements, starting the game, and more.
     *
     * Thread-safe handling of requests ensures smooth communication, and the method ensures
     * consistent interaction between the client and game manager. If any errors occur while
     * dealing with input, output, or game logic, they are handled internally without affecting server
     * stability.
     *
     * Commands need to follow strict formats to execute predefined actions. If the command
     * format is invalid, a descriptive error message will be sent back to the client.
     */
    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            boolean joined = false;
            do{
                int choice = chooseMode();

                String gameName;
                if (choice == 1)
                    gameName = selectGame();
                else
                    gameName = selectGameName();

                manager = Lobby.getExisting(gameName);
                try{
                    manager.connect(this);
                    joined = true;
                    receiveMessage("Connected to game: " + gameName);
                    setGameName(gameName);
                } catch (IllegalAccessException e) {
                    receiveError(e.getMessage());
                }
            }while(!joined);

            String input;
            do{
                try{
                    input = in.readLine();
                } catch (IOException e) {
                    break;
                }
                if(input == null)
                    break;

                String[] phrase = input.split("\\s+");
                if(input.isEmpty())
                    continue;

                String actionToBePerformed = phrase[0];

                switch(actionToBePerformed){
                    case "REQUEST_SNAPSHOT":{
                        if (manager != null && manager.getGame() != null && nickname != null) {
                            sendGameSnapshot(this.gameName, nickname);
                        }
                        break;
                    }
                    case "activate":{
                        if(phrase.length == 3 && isInteger(phrase[1]) && isInteger(phrase[2]))
                            manager.createNewRequest(new ActivateRequest(nickname, Integer.parseInt(phrase[1]), Integer.parseInt(phrase[2])));
                        else
                            out.println("ERROR:Correct input: 'activate <row> <col>'");
                        break;
                    }
                    case "add":{
                        if (phrase.length == 5 && phrase[1].equals("cargo") && isColor(phrase[2]) && isInteger(phrase[3]) && isInteger(phrase[4]))
                            manager.createNewRequest(new AddCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        else if (phrase.length == 4 && phrase[1].equals("battery") && isInteger(phrase[2]) && isInteger(phrase[3]) )
                            manager.createNewRequest(new ChooseBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        else
                            out.println("ERROR:Correct input: 'add battery <row> <col>' OR 'add cargo <color> <row> <col>'");
                        break;
                    }
                    case "book":{
                        if(phrase.length == 2 && phrase[1].equals("component"))
                            manager.createNewRequest(new BookComponentRequest(nickname));
                        else out.println("ERROR:Correct input: 'book component'");
                        break;
                    }
                    case "choose":{
                        if (phrase.length == 4 && phrase[1].equals("cabin") && isInteger(phrase[2]) && isInteger(phrase[3]))
                            manager.createNewRequest(new ChooseCabineRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        else if (phrase.length == 5 && phrase[1].equals("double") && phrase[2].equals("engine") && isInteger(phrase[3]) && isInteger(phrase[4]))
                            manager.createNewRequest(new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        else if (phrase.length == 3 && phrase[1].equals("planet") && isInteger(phrase[2]))
                            manager.createNewRequest(new ChoosePlanetRequest(nickname, Integer.parseInt(phrase[2])));
                        else
                            out.println("ERROR:Correct input: 'choose cabin <row> <col>' OR 'choose double engine <row> <col>' OR 'choose planet <integer>'");
                        break;
                    }
                    case "declare":{
                        if (phrase.length == 5 && phrase[1].equals("double") && phrase[2].equals("cannon") && isInteger(phrase[3]) && isInteger(phrase[4]))
                            manager.createNewRequest(new DeclareDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        else
                            out.println("ERROR:Correct input: 'declare double cannon <row> <col>' OR 'declare double cannon <row> <col> + battery <row> <col>'");
                        break;
                    }
                    case "draw":{
                        if (phrase.length == 2 && phrase[1].equals("card"))
                            manager.createNewRequest(new DrawCardRequest(nickname));
                        else out.println("ERROR:Correct input: 'draw card'");
                        break;
                    }
                    case "finish":{
                        if (phrase.length == 3 && phrase[1].equals("ship"))
                            manager.createNewRequest(new FinishShipRequest(nickname, parseInt(phrase[2])));
                        else out.println("ERROR:Correct input: 'finish ship <integer>'");
                        break;
                    }
                    case "leave":{
                        if(phrase.length == 2 && phrase[1].equals("component"))
                            manager.createNewRequest(new LeaveComponentRequest(nickname));
                        else if(phrase.length == 2 && phrase[1].equals("deck"))
                            manager.createNewRequest(new LeaveDeckRequest(nickname));
                        else out.println("ERROR:Correct input: 'leave component' OR 'leave deck'");
                        break;
                    }
                    case "pass":{
                        manager.createNewRequest(new PassRequest(nickname));
                        break;
                    }
                    case "pick":{
                        if(phrase.length == 3 && phrase[1].equals("deck") && isInteger(phrase[2]))
                            manager.createNewRequest(new PickSmallDeckRequest(nickname, Integer.parseInt(phrase[2])));
                        else
                            out.println("ERROR:Correct input: 'pick deck <integer>'");
                        break;
                    }
                    case "put":{
                        if(phrase.length == 4 && phrase[1].equals("component") && isInteger(phrase[2]) && isInteger(phrase[3])){
                            manager.createNewRequest(new PutComponentRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        }
                        else out.println("ERROR:Correct input: 'put component <row> <col>'");
                        break;
                    }
                    case "ready":{
                        manager.createNewRequest(new ReadyRequest(nickname));
                        break;
                    }
                    case "remove":{
                        if (phrase.length == 4 && phrase[1].equals("battery") && isInteger(phrase[2]) && isInteger(phrase[3]))
                            manager.createNewRequest(new RemoveBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        else if (phrase.length == 5 && phrase[1].equals("cargo") && isColor(phrase[2]) && isInteger(phrase[3]) && isInteger(phrase[4]))
                            manager.createNewRequest(new RemoveCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        else if (phrase.length == 4 && phrase[1].equals("component") && isInteger(phrase[2]) && isInteger(phrase[3]))
                            manager.createNewRequest(new RemoveComponentRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        else
                            out.println("ERROR:Correct input: 'remove battery <row> <col>' OR 'remove cargo <color> <row> <col>'");
                        break;
                    }
                    case "shift":{
                        if(phrase.length == 2 && phrase[1].equals("component"))
                            manager.createNewRequest(new ShiftComponentRequest(nickname));
                        else out.println("ERROR:Correct input: 'shift component'");
                        break;
                    }
                    case "start":{
                        if(phrase.length == 2 && phrase[1].equals("game"))
                            manager.createNewRequest(new StartGameRequest(nickname));
                        else out.println("ERROR:Correct input: 'start game'");
                        break;
                    }
                    case "take":{
                        if(phrase.length == 4 && phrase[1].equals("uncovered") && phrase[2].equals("component") && isInteger(phrase[3]))
                            manager.createNewRequest(new TakeUncoveredComponent(nickname, Integer.parseInt(phrase[3])));
                        else if(phrase.length == 2 && phrase[1].equals("component")){
                            manager.createNewRequest(new TakeComponentRequest(nickname));
                        }
                        else if(phrase.length == 4 && phrase[1].equals("booked") && phrase[2].equals("component") && isInteger(phrase[3]))
                            manager.createNewRequest(new TakeBookedComponentRequest(nickname, Integer.parseInt(phrase[3])));
                        else out.println("ERROR:Correct input: 'take uncovered component <integer>' OR 'take component' OR 'take booked component <integer>'");
                        break;
                    }
                    case "throw":{
                        if(phrase.length == 2 && phrase[1].equals("dices"))
                            manager.createNewRequest(new ThrowDicesRequest(nickname));
                        else out.println("ERROR:Correct input: 'throw dices'");
                        break;
                    }
                    case "view":{
                        if(phrase.length == 3 && phrase[1].equals("ship"))
                            manager.createNewRequest(new ViewShipRequest(nickname, phrase[2]));
                        else out.println("ERROR:Correct input: 'view ship <playerName>'");
                        break;
                    }
                    case "hide":{
                        if(phrase.length == 3 && phrase[1].equals("enemy") && phrase[2].equals("ship"))
                            manager.createNewRequest(new HideEnemyShipRequest(nickname));
                        else out.println("ERROR:Correct input: 'hide enemy ship'");
                        break;
                    }
                    default: {
                        out.println("ERROR:" + input + " command does not exist!");
                        break;
                    }
                }
            } while(!input.equals("quit"));
        } finally {
            try {
                socket.close();
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
            manager.manageDisconnection(this);
        }
    }

    /**
     * Retrieves the nickname associated with this client handler.
     *
     * @return the nickname of the client.
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * Retrieves the name of the game associated with the client.
     *
     * @return the name of the game as a String
     */
    public String getGameName() {
        return gameName;
    }

    /**
     * Checks if the given string corresponds to one of the valid color identifiers.
     *
     * @param s the input string to check, expected to represent a color identifier
     * @return true if the input string is "r", "b", "y", or "g"; false otherwise
     */
    public boolean isColor(String s){
        return s.equals("r") || s.equals("b") || s.equals("y") || s.equals("g");
    }

    /**
     * Checks if the given string can be parsed into an integer.
     *
     * @param s the string to check
     * @return true if the string can be parsed into an integer, false otherwise
     */
    public boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Associates a player with the current session by setting their nickname and logging their association details.
     *
     * @param nick the nickname of the player to be associated
     * @param color the color selected by the player
     * @param level the player's selected level
     */
    @Override
    public void associatePlayer(String nick, String color, int level) {
        this.nickname = nick;
        out.println("PLAYER_ASSOCIATED:" + nick + "," + color + "," + level);
    }

    /**
     * Handles the selection of an operational mode by the client.
     * The method prompts the client to choose between two predefined modes
     * and validates the input. The process continues until the client provides
     * a valid selection: 1 or 2.
     *
     * @return the mode selected by the client (1 or 2). Returns -1 in case of a connection error.
     */
    @Override
    public int chooseMode() {
        int choice = -1;
        do {
            out.println(new ModeSelection().serialize());

            try {
                String line = in.readLine();
                choice = Integer.parseInt(line.trim());

                if (choice != 1 && choice != 2) {
                    receiveError("Invalid input");
                }
            } catch (NumberFormatException e) {
                receiveError("Please enter a valid number (1 or 2)");
            } catch (IOException e) {
                receiveError("Connection error");
                break;
            }
        } while (choice != 1 && choice != 2);

        return choice;
    }

    /**
     * Sends a ping signal to verify connectivity or to perform a simple
     * keep-alive check for the connection.
     *
     * This method is used to ensure the client-server communication is
     * functional and the connection has not been lost. It might be used
     * periodically or in response to specific triggers related to network
     * communication.
     */
    @Override
    public void ping() {

    }

    /**
     * Prompts the user to enter their nickname and captures the input.
     *
     * @return the nickname entered by the user
     * @throws RuntimeException if an I/O error occurs while reading the input
     */
    @Override
    public String selectNickname() {
        try{
            receiveMessage("Enter your nickname:");
            return in.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Prompts the user to select a level and validates the input.
     * This method repeatedly asks the user to choose between level 1 or 2,
     * providing error messages for invalid inputs until a valid selection is made.
     *
     * @return the chosen level as an integer (1 or 2).
     */
    @Override
    public int selectLevel() {
        int level = -1;
        do{
            receiveMessage("Select level (1 or 2):");
            try{
                String line = in.readLine().trim();
                level = Integer.parseInt(line);
                if(level != 1 && level != 2) {
                    receiveError("Invalid level. Please select 1 or 2.");
                }
            } catch (NumberFormatException e) {
                receiveError("Invalid input. Please enter a number.");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }while(level != 1 && level != 2);

        return level;
    }

    /**
     * Prompts the user to select the number of players for a game within the range of 2 to 4.
     * Continuously requests input until a valid number is provided.
     *
     * @return the selected number of players, which is guaranteed to be between 2 and 4.
     */
    @Override
    public int selectPlayersNumber() {
        int playersNumber = -1;
        do {
            receiveMessage("Select the number of players (2-4):");
            try{
                String line = in.readLine().trim();
                playersNumber = Integer.parseInt(line);
                if(playersNumber < 2 || playersNumber > 4) {
                    receiveMessage("Invalid number. Please select between 2 and 4.");
                }
            } catch (NumberFormatException e) {
                receiveMessage("Invalid input. Please enter a number.");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } while (playersNumber < 2 || playersNumber > 4);

        return playersNumber;
    }

    /**
     * Allows the user to select a color from the list of available colors. The method displays
     * the color selections to the user, processes the user's input, and returns the selected color.
     * If the user input is invalid or an error occurs during input, the first color in the list
     * is returned as the default.
     *
     * @param availableColors a list of strings representing the colors that the user can select from
     * @return the selected color code as a string, or the first color in the list as a default if user input is invalid
     */
    @Override
    public String selectColor(List<String> availableColors) {
        Map<String, String> indexToColorCode = new HashMap<>();

        out.println(new ColorSelectionStart().serialize());

        int index = 1;
        for (String colorCode : availableColors) {
            indexToColorCode.put(String.valueOf(index), colorCode);
            out.println(new ColorOptionCommand(index, colorCode).serialize());
            index++;
        }

        out.println(new ColorSelectionEnd().serialize());

        try {
            String userInput = in.readLine();
            String selectedColorCode = indexToColorCode.get(userInput);

            if (selectedColorCode != null) {
                return selectedColorCode;
            } else {
                return availableColors.get(0);
            }
        } catch (IOException e) {
            return availableColors.get(0);
        }
    }

    /**
     * Allows the selection of an active game from the available game rooms in the lobby.
     * If there are no active games, the user is prompted to create a new game room.
     * Continuously prompts the user until a valid game name is entered.
     *
     * @return the name of the selected or newly created game.
     */
    @Override
    public String selectGame() {
        Set<String> activeGames = Lobby.getActiveGames();

        if (activeGames.isEmpty()) {
            receiveError("No active games available, create a new one.");
            return selectGameName();
        }

        out.println(new ActiveGamesStart().serialize());
        for (String name : activeGames) {
            receiveMessage("Room: " + name);
        }

        String gameName = null;
        do {
            out.println(new SelectGame().serialize());
            try {
                gameName = in.readLine();
                if (!activeGames.contains(gameName)) {
                    receiveError("This game does not exist! Try again.");
                    gameName = null;
                }
            } catch (IOException e) {
                receiveError(e.getMessage());
            }
        } while (gameName == null);

        return gameName;
    }

    /**
     * Prompts the user to select a unique game name, ensuring it does not conflict with existing active game names.
     * The user is asked to input a game name, and if the chosen name is already taken, an error message is displayed.
     * If the game name is valid, a new game is created in the lobby with the provided name.
     *
     * @return The valid, user-selected game name.
     */
    @Override
    public String selectGameName(){
        String gameName = null;
        Set<String> activeGames = Lobby.getActiveGames();

        do {
            out.println(new GameNameCommand().serialize());

            try {
                gameName = in.readLine();

                if (activeGames.contains(gameName)) {
                    receiveError("This game name is already taken!");
                    gameName = null;
                }
                else Lobby.createNew(gameName);
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        } while (gameName == null);

        return gameName;
    }

    /**
     * Sets the name of the game for the client and notifies by outputting a message.
     *
     * @param gameName the name of the game to be set
     */
    @Override
    public void setGameName(String gameName){
        this.gameName = gameName;
        out.println("GAME_NAME_SET:" + gameName);
    }

    /**
     * Handles the game state change event and notifies the client and other necessary components.
     * This method sends the updated game state to the client and, if applicable,
     * notifies all TCP clients about the new game state. It also ensures that a game snapshot
     * is sent to the specific client.
     *
     * @param newStateName the name of the new game state to be processed and sent to the client.
     * @throws RemoteException if a communication-related error occurs during remote method invocation.
     */
    @Override
    public void onGameStateChanged(String newStateName) throws RemoteException {
        System.out.println("ClientHandler: onGameStateChanged called with state: " + newStateName);
        System.out.println("ClientHandler: Sending GAME_STATE:" + newStateName + " to client " + nickname);
        out.println("GAME_STATE:" + newStateName);
        out.flush();

        if (manager != null && manager.getGame() != null) {
            manager.notifyAllTCPClients("GAME_STATE:" + newStateName);
            sendGameSnapshot(this.gameName, nickname);
        }
    }

    /**
     * Handles the player action event and propagates it to all relevant clients.
     * This method is invoked when a player performs an action in the game, such as interacting with components
     * or joining the game, and ensures that the action is broadcasted to all connected clients.
     *
     * @param playerNick the nickname of the player performing the action
     * @param action the specific action performed by the player
     * @param details additional details about the action, if any
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void onPlayerAction(String playerNick, String action, String details) throws RemoteException {
        System.out.println("ClientHandler: onPlayerAction called - Player: " + playerNick + ", Action: " + action + ", Details: " + details);
        out.println("PLAYER_ACTION:" + playerNick + "|" + action + "|" + (details != null ? details : ""));
        out.flush();

        if (manager != null && manager.getGame() != null) {
            manager.notifyAllTCPClients("PLAYER_ACTION:" + playerNick + "|" + action + "|" + (details != null ? details : ""));

            if (action.contains("Component") || action.equals("takeComponent") ||
                action.equals("putComponent") || action.equals("bookComponent") ||
                action.equals("leaveComponent") || action.equals("shiftComponent") ||
                action.equals("ready") || action.equals("playerJoined")) {
                sendGameSnapshot(this.gameName, nickname);
            }
        }
    }

    /**
     * Handles the event of a ship update for a specific player. This method is invoked
     * when the state of a player's ship is updated, and it performs actions including
     * notifying connected clients and sending an updated game snapshot.
     *
     * @param playerNick the nickname of the player whose ship was updated
     * @throws RemoteException if there is an error in the remote invocation
     */
    @Override
    public void onShipUpdated(String playerNick) throws RemoteException {
        out.println("SHIP_UPDATE:" + playerNick);
        out.flush();

        if (manager != null && manager.getGame() != null) {
            manager.notifyAllTCPClients("SHIP_UPDATE:" + playerNick);
            sendGameSnapshot(this.gameName, nickname);
        }
    }

    /**
     * Handles the event where components of the game are updated.
     * This method sends a "COMPONENTS_UPDATE" message to the client and informs all connected TCP clients
     * about the update through the `manager` instance. Subsequently, it sends the updated game state snapshot
     * to the associated client based on the current game and player information.
     *
     * @throws RemoteException if a remote communication error occurs during the execution of the method
     */
    @Override
    public void onComponentsUpdated() throws RemoteException {
        out.println("COMPONENTS_UPDATE");
        out.flush();

        if (manager != null && manager.getGame() != null) {
            manager.notifyAllTCPClients("COMPONENTS_UPDATE");
            sendGameSnapshot(this.gameName, nickname);
        }
    }

    /**
     * Refreshes the view for the client and ensures the visual representation of the game state
     * is updated. This method sends a refresh command to the client, notifies all TCP clients
     * associated with the game, and sends an updated game snapshot to the specific client.
     *
     * @throws RemoteException if a remote communication error occurs during execution
     *
     * The method performs the following actions:
     * 1. Sends a "REFRESH_VIEW" command to the output stream for the client.
     * 2. Flushes the output stream to synchronize communication.
     * 3. If the `manager` and its associated game are not null:
     *    - Notifies all TCP clients with a "REFRESH_VIEW" message.
     *    - Sends a refreshed game snapshot to the client, providing the game name and player's nickname.
     */
    @Override
    public void refreshView() throws RemoteException {
        out.println("REFRESH_VIEW");
        out.flush();

        if (manager != null && manager.getGame() != null) {
            manager.notifyAllTCPClients("REFRESH_VIEW");
            sendGameSnapshot(this.gameName, nickname);
        }
    }

    /**
     * Receives a message from the client and processes it by serializing
     * the message into a predefined format and sending it to the output stream.
     *
     * @param message the message sent by the client to be processed and sent back
     */
    @Override
    public void receiveMessage(String message) {
        out.println(new InfoMessage(message).serialize());
        out.flush();
    }

    /**
     * Handles the reception of an error message and processes it by
     * outputting the error.
     *
     * @param err the error message to be handled and output
     */
    @Override
    public void receiveError(String err) {
        out.println("ERROR" + err);
        out.flush();
    }

    /**
     * Sends a snapshot of the game's current state to a specific player.
     *
     * @param gameName   the name of the game for which the snapshot is being sent
     * @param playerNick the nickname of the player to whom the snapshot is sent
     */
    public void sendGameSnapshot(String gameName, String playerNick) {
        try {
            if (manager != null && manager.getGame() != null) {
                String snapshotJson = createGameSnapshotJson(manager.getGame(), playerNick);
                out.println("SNAPSHOT:" + snapshotJson);
                out.flush();
                System.out.println("ClientHandler: Sent snapshot to " + playerNick + " - Length: " + snapshotJson.length());
            }
        } catch (Exception e) {
            out.println("ERROR:Failed to send game snapshot: " + e.getMessage());
            out.flush();
        }
    }

    /**
     * Creates a JSON representation of the current game state including relevant details about
     * the provided player's data and the overall game information.
     *
     * @param game the {@link Game} object containing the current game state
     * @param playerNick the nickname of the player for whom the snapshot is being created
     * @return a JSON string representing the snapshot of the game's current state, including
     *         details of the player and other connected players. If an error occurs during
     *         the creation of the snapshot, the JSON will contain an error message.
     */
    private String createGameSnapshotJson(Game game, String playerNick) {
        try {
            StringBuilder json = new StringBuilder();
            json.append("{");

            json.append("\"level\":").append(game.getLevel()).append(",");
            json.append("\"numPlayers\":").append(game.getNumPlayers()).append(",");
            json.append("\"stateName\":\"").append(game.getCurrState() != null ? game.getCurrState().stateToString() : "No Action").append("\",");
            json.append("\"playerNickname\":\"").append(playerNick).append("\",");
            json.append("\"timestamp\":").append(System.currentTimeMillis()).append(",");

            Player requestingPlayer = null;
            try {
                requestingPlayer = game.getPlayerFromNickname(playerNick);
            } catch (Exception e1) {
                try {
                    requestingPlayer = game.getPlayerFromNickname2(playerNick);
                } catch (Exception e2) {
                    for (Player p : game.getConnectedPlayersList()) {
                        if (p.getNickname().equals(playerNick)) {
                            requestingPlayer = p;
                            break;
                        }
                    }
                }
            }

            if (requestingPlayer != null) {
    
                json.append("\"playerShip\":{");
                json.append("\"nickname\":\"").append(requestingPlayer.getNickname()).append("\",");
                json.append("\"color\":\"").append(getColorString(requestingPlayer.getColor())).append("\",");
                json.append("\"credit\":").append(requestingPlayer.getCredit()).append(",");

                if (requestingPlayer.getShip() != null) {
                    json.append("\"numAstronaut\":").append(requestingPlayer.getShip().getNumAstronaut()).append(",");

                    try {
                        if (requestingPlayer.getShip().getTookComponent() != null) {
                            Component tookComp = requestingPlayer.getShip().getTookComponent();
                            json.append("\"tookComponent\":{");
                            json.append("\"type\":\"").append(tookComp.getClass().getSimpleName()).append("\",");
                            json.append("\"id\":").append(tookComp.getId());
                            json.append("}");
                        } else {
                            json.append("\"tookComponent\":null");
                        }
                    } catch (Exception e) {
                        json.append("\"tookComponent\":null");
                    }

                    try {
                        List<Component> bookedComponents = requestingPlayer.getShip().getBookedComponents();
                        if (bookedComponents != null && !bookedComponents.isEmpty()) {
                            json.append(",\"bookedComponents\":[");
                            boolean first = true;
                            for (Component comp : bookedComponents) {
                                if (comp != null) {
                                    if (!first) json.append(",");
                                    json.append(comp.getId());
                                    first = false;
                                }
                            }
                            json.append("]");
                        } else {
                            json.append(",\"bookedComponents\":[]");
                        }
                    } catch (Exception e) {
                        json.append(",\"bookedComponents\":[]");
                    }
                } else {
                    json.append("\"numAstronaut\":0,");
                    json.append("\"tookComponent\":null,");
                    json.append("\"bookedComponents\":[]");
                }

                json.append("},");

    
                json.append("\"allPlayersData\":{");
                boolean firstPlayer = true;
                for (Player p : game.getConnectedPlayersList()) {
                    if (!firstPlayer) json.append(",");
                    json.append("\"").append(p.getNickname()).append("\":{");
                    json.append("\"credit\":").append(p.getCredit()).append(",");
                    if (p.getShip() != null) {
                        json.append("\"numAstronaut\":").append(p.getShip().getNumAstronaut());
                    } else {
                        json.append("\"numAstronaut\":0");
                    }
                    json.append("}");
                    firstPlayer = false;
                }
                json.append("},");

    
                json.append("\"otherPlayersShips\":{");
                boolean firstOther = true;
                for (Player p : game.getConnectedPlayersList()) {
                    if (!p.getNickname().equals(playerNick)) {
                        if (!firstOther) json.append(",");
                        json.append("\"").append(p.getNickname()).append("\":{");
                        json.append("\"credit\":").append(p.getCredit()).append(",");
                        if (p.getShip() != null) {
                            json.append("\"numAstronaut\":").append(p.getShip().getNumAstronaut());
                        } else {
                            json.append("\"numAstronaut\":0");
                        }
                        json.append("}");
                        firstOther = false;
                    }
                }
                json.append("},");

                if (game.getCurrState() != null && game.getCurrState().stateToString().equals("Ship Building")) {
                    try {
                        List<Component> allComponents = game.getAllComponents();
                        if (allComponents != null) {
                            json.append("\"componentsCount\":").append(allComponents.size()).append(",");
                            json.append("\"forceUpdate\":true,");

                            json.append("\"uncoveredComponents\":[]");
                        } else {
                            json.append("\"componentsCount\":0,");
                            json.append("\"forceUpdate\":true,");
                            json.append("\"uncoveredComponents\":[]");
                        }
                    } catch (Exception e) {
                        json.append("\"componentsCount\":0,");
                        json.append("\"forceUpdate\":true,");
                        json.append("\"uncoveredComponents\":[]");
                    }
                } else {
                    json.append("\"forceUpdate\":false,");
                }

    
                try {
                    var smallDecks = game.getSmallDecks();
                    if (smallDecks != null) {
                        json.append("\"decksCount\":").append(smallDecks.size()).append(",");
                    } else {
                        json.append("\"decksCount\":0,");
                    }
                } catch (Exception e) {
                    json.append("\"decksCount\":0,");
                }

                json.append("\"otherPlayers\":[");
                boolean first = true;
                try {
                    for (Player p : game.getConnectedPlayersList()) {
                        if (!p.getNickname().equals(playerNick)) {
                            if (!first) json.append(",");
                            json.append("{");
                            json.append("\"nickname\":\"").append(p.getNickname()).append("\",");
                            json.append("\"color\":\"").append(getColorString(p.getColor())).append("\"");
                            json.append("}");
                            first = false;
                        }
                    }
                } catch (Exception e) {
        
                }
                json.append("]");
            } else {
                json.append("\"error\":\"player_not_found\",");
                json.append("\"playerShip\":null,");
                json.append("\"allPlayersData\":{},");
                json.append("\"otherPlayersShips\":{},");
                json.append("\"otherPlayers\":[]");
            }

            json.append("}");
            return json.toString();

        } catch (Exception e) {
            return "{\"error\":\"" + e.getMessage().replace("\"", "'") + "\"}";
        }
    }

    /**
     * Converts a given Color object to its corresponding string representation.
     *
     * @param color the Color object to be converted
     * @return a string representing the color name. Possible values are "red", "green", "blue", "yellow".
     *         Returns "black" if the color does not match any predefined colors.
     */
    private String getColorString(Color color) {
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.BLUE)) return "blue";
        if (color.equals(Color.YELLOW)) return "yellow";
        return "black";
    }
}
