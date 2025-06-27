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

    public String getNickname() {
        return nickname;
    }

    public String getGameName() {
        return gameName;
    }

    public boolean isColor(String s){
        return s.equals("r") || s.equals("b") || s.equals("y") || s.equals("g");
    }

    public boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public void associatePlayer(String nick, String color, int level) {
        this.nickname = nick;
        out.println("PLAYER_ASSOCIATED:" + nick + "," + color + "," + level);
    }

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

    @Override
    public void ping() {

    }

    @Override
    public String selectNickname() {
        try{
            receiveMessage("Enter your nickname:");
            return in.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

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

    @Override
    public void setGameName(String gameName){
        this.gameName = gameName;
        out.println("GAME_NAME_SET:" + gameName);
    }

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

    @Override
    public void onShipUpdated(String playerNick) throws RemoteException {
        out.println("SHIP_UPDATE:" + playerNick);
        out.flush();

        if (manager != null && manager.getGame() != null) {
            manager.notifyAllTCPClients("SHIP_UPDATE:" + playerNick);
            sendGameSnapshot(this.gameName, nickname);
        }
    }

    @Override
    public void onComponentsUpdated() throws RemoteException {
        out.println("COMPONENTS_UPDATE");
        out.flush();

        if (manager != null && manager.getGame() != null) {
            manager.notifyAllTCPClients("COMPONENTS_UPDATE");
            sendGameSnapshot(this.gameName, nickname);
        }
    }

    @Override
    public void refreshView() throws RemoteException {
        out.println("REFRESH_VIEW");
        out.flush();

        if (manager != null && manager.getGame() != null) {
            manager.notifyAllTCPClients("REFRESH_VIEW");
            sendGameSnapshot(this.gameName, nickname);
        }
    }

    @Override
    public void receiveMessage(String message) {
        out.println(new InfoMessage(message).serialize());
        out.flush();
    }

    @Override
    public void receiveError(String err) {
        out.println("ERROR" + err);
        out.flush();
    }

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

    private String getColorString(Color color) {
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.BLUE)) return "blue";
        if (color.equals(Color.YELLOW)) return "yellow";
        return "black";
    }
}
