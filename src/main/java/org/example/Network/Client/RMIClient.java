package org.example.Network.Client;

import java.awt.Color;
import static java.lang.Integer.parseInt;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Timer;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.RequestHandlers.ActivateRequest;
import org.example.Network.RequestHandlers.AddAstronautRequest;
import org.example.Network.RequestHandlers.AddCargoRequest;
import org.example.Network.RequestHandlers.BookComponentRequest;
import org.example.Network.RequestHandlers.ChooseBatteryRequest;
import org.example.Network.RequestHandlers.ChooseCabineRequest;
import org.example.Network.RequestHandlers.ChooseDoubleEngineRequest;
import org.example.Network.RequestHandlers.ChoosePartShipRequest;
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
import org.example.Network.RequestHandlers.RemoveAstronautRequest;
import org.example.Network.RequestHandlers.RemoveBatteryRequest;
import org.example.Network.RequestHandlers.RemoveCargoRequest;
import org.example.Network.RequestHandlers.RemoveComponentRequest;
import org.example.Network.RequestHandlers.ShiftComponentRequest;
import org.example.Network.RequestHandlers.StartGameRequest;
import org.example.Network.RequestHandlers.TakeBookedComponentRequest;
import org.example.Network.RequestHandlers.TakeComponentRequest;
import org.example.Network.RequestHandlers.TakeUncoveredComponent;
import org.example.Network.RequestHandlers.ThrowComponentRequest;
import org.example.Network.RequestHandlers.ThrowDicesRequest;
import org.example.Network.RequestHandlers.ViewShipRequest;
import org.example.Network.Server.VirtualServer;
import org.example.Player;
import org.example.View.GUI.GUIController;
import org.example.View.GUI.GUIVirtualView;
import org.example.View.TUI.TUIController;
import org.example.View.ViewController;

public class RMIClient extends UnicastRemoteObject implements VirtualView {
    /**
     * Represents the remote VirtualServer instance used by the client to communicate with the server.
     * This object provides access to remote methods that facilitate operations such as game state
     * synchronization, player actions, and server-client communication.
     *
     * The `stub` variable is final to ensure its reference cannot be changed after initialization,
     * ensuring the integrity of the connection throughout the lifecycle of the `RMIClient` instance.
     */
    private final VirtualServer stub;
    /**
     * A reference to the ViewController implementation used for interacting
     * with the user interface. This object is responsible for managing the
     * communication between the client and the user interface, such as displaying
     * messages, handling user input, updating the game view, and setting the game
     * context. It acts as an intermediary to ensure the client logic and the user
     * interface are decoupled.
     */
    private final ViewController ui;
    /**
     *
     */
    private final GUIVirtualView guiVirtualView;
    /**
     * Represents the player currently associated with the RMIClient.
     * This variable holds a reference to the Player object that the client
     * interacts with during the game.
     */
    private Player associatedPlayer;
    /**
     * Represents the name of the current game being played or interacted with.
     * This variable is used to store and manage the game name associated
     * with the client instance.
     */
    private String gameName;
    /**
     * Represents the current state of the game managed locally by the RMIClient instance.
     * This variable is used to track and manipulate the game state during the client's operations.
     */
    private Game localGame;
    /**
     * Indicates whether the Text User Interface (TUI) has been successfully initialized.
     * This variable is used to track the setup status of the TUI component for the client.
     * It is set to {@code false} by default and updated once the TUI setup is completed.
     */
    private boolean tuiSetupDone = false;
    /**
     * Represents the connection state of the RMIClient.
     * This flag indicates whether the client is currently connected to the remote server.
     * It is initialized to false and may be updated based on the connection status.
     */
    private boolean isConnected = false;

    /**
     * Represents the default delay time, in milliseconds, used for scheduling standard synchronization
     * operations in the RMI client. This delay helps manage the timing of deferred synchronization tasks
     * with the remote server, ensuring consistent updates without overwhelming the system.
     */
    private static final long STANDARD_SYNC_DELAY = 100;
    /**
     * A timer utilized to schedule and manage periodic synchronization tasks
     * between the client and the server. Ensures the client stays updated with
     * the latest game state and environment changes.
     *
     * This timer is initialized as final, ensuring its reference cannot be
     * re-assigned after instantiation. It is primarily used for executing
     * delayed or periodic synchronization operations, such as refreshing the
     * user interface or fetching the latest updates from the server.
     */
    private final Timer syncTimer;
    /**
     * Stores the initial game name chosen by the user or assigned to the session.
     * This is used to identify the game during the initial setup phase of the client.
     */
    private String initialGameName;
    /**
     * Represents the initial nickname chosen by the client before connecting to the server or starting the game.
     * This field is used to store the client's desired nickname during the setup phase of the game.
     */
    private String initialNickname;
    /**
     * Represents the initial level set for the player or game session.
     * This variable is utilized to define or track the starting level
     * configuration for the client within the game environment. The value
     * defaults to -1, serving as a placeholder for uninitialized state.
     */
    private int initialLevel = -1;
    /**
     * Represents the initial number of players expected to participate in the game.
     * This value is used during the setup phase of the game to determine the required configuration.
     * The variable is initialized to -1, indicating that no value has been set yet.
     */
    private int initialPlayersNumber = -1;

    /**
     * Responsible for ensuring synchronization between the client state and the server's state.
     * Acts as a mechanism to manage state updates between the local client and the remote server.
     * Utilized in scheduling, performing, and managing synchronization processes throughout the client communication lifecycle.
     */
    private final SnapshotSynchronizer synchronizer;
    /**
     * A final instance of {@code DataConverter} used to handle conversions of data
     * between various formats or representations as required by the RMI client operations.
     *
     * This variable is intended to streamline and centralize data conversion logic,
     * ensuring consistency and reducing redundancy across the client's methods.
     *
     * It is initialized during the construction of the RMIClient and remains immutable
     * for the lifecycle of the client.
     */
    private final DataConverter dataConverter;

    /**
     * Constructs an RMIClient instance, initializing it with a VirtualServer stub and a ViewController UI.
     * This constructor sets up the appropriate virtual view based on the type of UI provided,
     * initializes synchronization mechanisms, and configures the state of the UI if necessary.
     *
     * @param stub the VirtualServer stub used for remote method interactions
     * @param ui the ViewController instance for handling user interactions and updates
     * @throws RemoteException if a remote communication error occurs during the client setup
     */
    public RMIClient(VirtualServer stub, ViewController ui) throws RemoteException {
        this.stub = stub;
        this.ui = ui;

        if (ui.getClass() == GUIController.class) {
            this.guiVirtualView = new GUIVirtualView((GUIController) ui, this);
        } else {
            this.guiVirtualView = null;
        }

        this.syncTimer = new Timer(true);
        this.synchronizer = new SnapshotSynchronizer(stub, ui);
        this.dataConverter = new DataConverter();

        if (ui.getClass() == TUIController.class) {
            ((TUIController) ui).setRemoteClient(true);
        }
    }

    /**
     * Establishes a connection with the server and configures the client for either a TUI (Text User Interface)
     * or GUI (Graphical User Interface) based on the current UI type. If the connection fails, the method will
     * retry until successful, pausing briefly between attempts. Once connected, it prepares the client for updates
     * from the server and initiates the command loop if operating in a TUI environment.
     *
     * @throws RemoteException if a remote communication issue occurs during the connection or while handling
     *                         interrupted retries.
     */
    @Override
    public void run() throws RemoteException {
        boolean joined = false;
        do {
            try {
                stub.connect(this);
                stub.registerForUpdates(gameName, this);

                if (ui.getClass() == TUIController.class) {
                    setupTUIAfterConnection();
                } else {
                    setupGUIAfterConnection();
                }

                joined = true;
                isConnected = true;
            } catch (IllegalAccessException e) {
                receiveError("Connection failed: " + e.getMessage());
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RemoteException("Connection interrupted", ie);
                }
            }
        } while (!joined);

        if (ui.getClass() == TUIController.class)
            runCommandLoop();
    }

    /**
     * Runs the main command loop for accepting and processing user input.
     * This method continuously prompts the user for input, processes the input
     * as commands, and handles errors during command execution. The loop exits
     * when the user enters the "quit" command.
     *
     * @throws RemoteException if a remote communication error occurs.
     *
     * Key behaviors:
     * - Ensures an associated player is available before starting the loop.
     * - Prompts the user for input and processes commands using the {@code processCommand} method.
     * - Handles unexpected exceptions during command execution by displaying error messages to the user.
     * - Performs cleanup operations upon exiting the loop.
     */
    private void runCommandLoop() throws RemoteException {
        if (associatedPlayer == null) {
            receiveError("No associated player found!");
            return;
        }

        String input;

        do {
            try {
                input = ui.getUserInput("> ");
                if (input == null || input.trim().isEmpty())
                    continue;

                input = input.trim();

                if (input.equals("quit")) {
                    break;
                }

                processCommand(input, associatedPlayer.getNickname());

            } catch (Exception e) {
                ui.displayError("Command failed: " + e.getMessage());
                System.err.println("Command processing error: " + e.getMessage());
            }

        } while (true);

        cleanup();
    }

    /**
     * Schedules a delayed synchronization task that executes after a specified delay.
     * The synchronization is performed on a separate thread and handles any errors
     * by displaying them on the user interface.
     *
     * @param delay the duration in milliseconds to wait before initiating the synchronization
     */
    private void scheduleDelayedSyncWithDelay(long delay) {
        new Thread(() -> {
            try {
                Thread.sleep(delay);
                performImmediateSync();
            } catch (Exception e) {
                ui.displayError("Sync error: " + e.getMessage());
            }
        }).start();
    }


    /**
     * Executes a synchronization process to ensure the local game state is updated
     * with the latest server snapshot and reflects the current game progress.
     * This method invokes the `synchronizer.performSync` method to synchronize the
     * local game state with the server-side game state based on the game name and
     * the associated player. Upon successful synchronization, the UI view is updated
     * to reflect the latest state.
     *
     * @throws RemoteException if a remote communication error occurs while
     *         performing synchronization.
     */
    private void performSync() throws RemoteException {
        synchronizer.performSync(gameName, associatedPlayer, localGame);
        updateUIView();
    }

    /**
     * Synchronizes the client state with the server immediately and updates the user interface.
     *
     * This method triggers an immediate synchronization process by invoking the
     * {@code performImmediateSync} method of the synchronizer, passing the current game details
     * such as {@code gameName}, {@code associatedPlayer}, and {@code localGame}.
     *
     * After the synchronization process is completed successfully, the user interface is updated
     * by calling {@code updateUIView()} to reflect the latest game state.
     *
     * @throws RemoteException if a remote communication error occurs during the synchronization process.
     */
    private void performImmediateSync() throws RemoteException {
        synchronizer.performImmediateSync(gameName, associatedPlayer, localGame);
        updateUIView();
    }

    /**
     * Processes a command input by splitting it into components, determining the required action,
     * and delegating to the appropriate handler method for execution.
     *
     * @param input the raw command string entered by the user, expected to include an action and optional parameters
     * @param nickname the nickname of the player issuing the command, used to associate the action with a specific user
     * @throws RemoteException if there is a communication-related exception during the processing of the command
     */
    private void processCommand(String input, String nickname) throws RemoteException {
        String[] phrase = input.split("\\s+");
        String actionToBePerformed = phrase[0];

        try {
            switch (actionToBePerformed) {
                case "activate" -> handleActivateCommand(phrase, nickname);
                case "add" -> handleAddCommand(phrase, nickname);
                case "book" -> handleBookCommand(phrase, nickname);
                case "leave" -> handleLeaveCommand(phrase, nickname);
                case "put" -> handlePutCommand(phrase, nickname);
                case "shift" -> handleShiftCommand(phrase, nickname);
                case "take" -> handleTakeCommand(phrase, nickname);
                case "choose" -> handleChooseCommand(phrase, nickname);
                case "declare" -> handleDeclareCommand(phrase, nickname);
                case "draw" -> handleDrawCommand(phrase, nickname);
                case "pass" -> stub.createNewRequest(gameName, new PassRequest(nickname));
                case "pick" -> handlePickCommand(phrase, nickname);
                case "ready" -> stub.createNewRequest(gameName, new ReadyRequest(nickname));
                case "remove" -> handleRemoveCommand(phrase, nickname);
                case "start" -> handleStartCommand(phrase, nickname);
                case "throw" -> handleThrowCommand(phrase, nickname);
                case "finish" -> handleFinishCommand(phrase, nickname);
                case "view" -> handleViewCommand(phrase, nickname);
                case "hide" -> handleHideCommand(phrase, nickname);
                default -> ui.displayMessage("Unknown command: " + input);
            }
        } catch (RemoteException e) {
            ui.displayError("Network error: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Handles the "finish" command issued by the player. Specifically, processes commands
     * related to completing a ship action within the game.
     *
     * @param phrase   An array of strings representing the parsed command input. Expected
     *                 format: ["finish", "ship", "<position>"].
     * @param nickname The nickname of the player issuing the command.
     * @throws RemoteException If an error occurs during remote method invocation.
     */
    private void handleFinishCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 3 && phrase[1].equals("ship")) {
            stub.createNewRequest(gameName, new FinishShipRequest(nickname, parseInt(phrase[2])));
        } else {
            ui.displayError("Usage: finish ship <position>");
        }
    }

    /**
     * Handles the "take" command by processing its arguments and executing appropriate actions.
     * Depending on the command structure, this method creates requests to take a component,
     * a booked component, or an uncovered component and schedules a delayed synchronization.
     * If the command is not valid, it displays an error message.
     *
     * @param phrase an array of strings representing the command and its arguments
     * @param nickname the nickname of the player issuing the command
     * @throws RemoteException if a remote communication error occurs while processing the command
     */
    private void handleTakeCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new TakeComponentRequest(nickname));
            scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
        }
        else if (phrase.length == 4 && phrase[1].equals("booked") && phrase[2].equals("component")) {
            stub.createNewRequest(gameName, new TakeBookedComponentRequest(nickname, Integer.parseInt(phrase[3])));
            scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
        }else if (phrase.length == 4 && phrase[1].equals("uncovered") && phrase[2].equals("component")) {
            stub.createNewRequest(gameName, new TakeUncoveredComponent(nickname, Integer.parseInt(phrase[3])));
            scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
        } else ui.displayError("Usage: 'take component' or 'take booked component <integer>'");
    }

    /**
     * Handles the "put" command issued by a user. This command allows the user to place a component
     * on a specific row and column in the game grid. If the command is valid, a request is sent
     * to the server, and a synchronization is triggered after a short delay. If the command is invalid
     * or the inputs cannot be parsed, an error message is displayed to the user.
     *
     * @param phrase an array of strings representing the command and its arguments.
     *               Expected format: {"put", "component", "<row>", "<col>"}
     * @param nickname the nickname of the user issuing the command
     * @throws RemoteException if a remote communication error occurs
     */
    private void handlePutCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 4 && phrase[1].equals("component")) {
            try {
                stub.createNewRequest(gameName, new PutComponentRequest(nickname, parseInt(phrase[2]), parseInt(phrase[3])));
                scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);

                new Thread(() -> {
                    try {
                        Thread.sleep(200);
                        performImmediateSync();
                    } catch (Exception e) {
                        ui.displayError("Error syncing after put: " + e.getMessage());
                    }
                }).start();

            } catch (NumberFormatException e) {
                ui.displayError("Usage: put component <row> <col>");
            }
        } else {
            ui.displayError("Usage: put component <row> <col>");
        }
    }

    /**
     * Handles the "book" command from the user.
     * Specifically, it validates the command input and, if valid, initiates
     * a request to book a component for the given game session. If the input
     * is invalid, it displays an error message to the user.
     *
     * @param phrase the command and its arguments provided by the user, split into an array
     * @param nickname the nickname of the user issuing the command
     * @throws RemoteException if there is an issue with remote method execution during the request
     */
    private void handleBookCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new BookComponentRequest(nickname));
            scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
        } else {
            ui.displayError("Usage: book component");
        }
    }

    /**
     * Handles the "leave" command for a player in a game. The command allows a player to
     * leave a specific game component or deck. Depending on the input phrase, the appropriate
     * request is created and sent. If the command is invalid, an error message is displayed.
     *
     * @param phrase an array containing the split command input, where the second argument should be
     *               "component" or "deck". A valid format consists of two elements.
     * @param nickname the nickname of the player initiating the request.
     * @throws RemoteException if a remote communication error occurs during the execution of the command.
     */
    private void handleLeaveCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new LeaveComponentRequest(nickname));

            new Thread(() -> {
                try {
                    Thread.sleep(150);
                    performImmediateSync();
                } catch (Exception e) {
                    ui.displayError("Error syncing after leave: " + e.getMessage());
                }
            }).start();

        } else if (phrase.length == 2 && phrase[1].equals("deck")) {
            stub.createNewRequest(gameName, new LeaveDeckRequest(nickname));

            new Thread(() -> {
                try {
                    Thread.sleep(150);
                    performImmediateSync();
                } catch (Exception e) {
                    ui.displayError("Error syncing after leave deck: " + e.getMessage());
                }
            }).start();

        } else {
            ui.displayError("Usage: 'leave component' or 'leave deck'");
        }
    }

    /**
     * Processes the "shift" command from a player, validating the input and initiating a shift operation.
     * If the command specifies "component" as the target and the syntax is valid, it creates a new
     * shift request and schedules a synchronization after the shift operation. Otherwise, an error message
     * is displayed to the user.
     *
     * @param phrase the array of strings representing the player's command input, where the first
     *               element is the primary command ("shift") and the second element is the target component.
     * @param nickname the nickname of the player issuing the shift command.
     * @throws RemoteException if a remote communication error occurs during the creation of the shift
     *                          request or the synchronization operation.
     */
    private void handleShiftCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new ShiftComponentRequest(nickname));

            new Thread(() -> {
                try {
                    Thread.sleep(600);
                    performImmediateSync();
                } catch (Exception e) {
                    ui.displayError("Error syncing after shift: " + e.getMessage());
                }
            }).start();

        } else {
            ui.displayError("Usage: shift component");
        }
    }

    /**
     * Handles the "activate" command by parsing the provided phrase for row and column values
     * to create an activation request. Notifies the user if the input format is incorrect.
     *
     * @param phrase   The command phrase split into its components. The second and third elements
     *                 should represent the row and column to be activated, respectively.
     * @param nickname The nickname of the player issuing the command.
     * @throws RemoteException If a RMI-related issue occurs during request creation or execution.
     */
    private void handleActivateCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 3) {
            try {
                int x = parseInt(phrase[1]);
                int y = parseInt(phrase[2]);
                stub.createNewRequest(gameName, new ActivateRequest(nickname, x, y));

                scheduleDelayedSyncWithDelay(250);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: activate <row> <col>");
            }
        } else {
            ui.displayError("Usage: activate <row> <col>");
        }
    }

    /**
     * Handles the "add" command issued by a user. This command can be used to add cargo or astronauts
     * to the game based on the specified parameters. The method verifies the input format and creates
     * appropriate requests that are sent to the associated server.
     *
     * @param phrase an array of strings representing the parsed input command. It includes the command keyword
     *               and subsequent parameters (e.g., "add cargo <color> <row> <col>" or "add astronaut <row> <col>").
     * @param nickname the nickname of the user issuing the command. This is included in the server request to
     *                 track its origin.
     * @throws RemoteException if there is a communication-related error occurring during the RMI interaction.
     */
    private void handleAddCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length >= 2 && phrase[1].equals("cargo") && phrase.length == 5) {
            try {
                stub.createNewRequest(gameName, new AddCargoRequest(nickname, phrase[2],
                        parseInt(phrase[3]), parseInt(phrase[4])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: add cargo <color> <row> <col>");
            }
        } else if (phrase.length == 4 && phrase[1].equals("astronaut")) {
            try {
                stub.createNewRequest(gameName, new AddAstronautRequest(nickname, parseInt(phrase[2]), parseInt(phrase[3])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: add astronaut <row> <col>");
            }
        } else {
            ui.displayError("Usage: 'add battery <row> <col>' or 'add cargo <color> <row> <col>'");
        }
    }

    /**
     * Handles the "choose" command by interpreting the provided phrase and issuing the appropriate request
     * to the server. The command allows the user to select a cabin, battery, double engine, planet, or part of a ship,
     * depending on the input.
     *
     * @param phrase   The command parameters specifying the selection target and its details. Expected formats include:
     *                 - For cabins: "choose cabin <row> <col>"
     *                 - For batteries: "choose battery <row> <col>"
     *                 - For double engines: "choose double engine <row> <col>"
     *                 - For planets: "choose planet <index>"
     *                 - For ship parts: "choose part ship <choice>"
     * @param nickname The nickname of the user issuing the command.
     * @throws RemoteException If there is a communication error with the server.
     */
    private void handleChooseCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase[1].equals("cabin") && phrase.length == 4) {
            try {
                stub.createNewRequest(gameName, new ChooseCabineRequest(nickname, parseInt(phrase[2]), parseInt(phrase[3])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose cabin <row> <col>");
            }
        } else if (phrase.length == 4 && phrase[1].equals("battery")) {
            try {
                stub.createNewRequest(gameName, new ChooseBatteryRequest(nickname, parseInt(phrase[2]), parseInt(phrase[3])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose battery <row> <col>");
            }
        } else if (phrase.length == 5 && phrase[1].equals("double") && phrase[2].equals("engine")) {
            try {
                stub.createNewRequest(gameName, new ChooseDoubleEngineRequest(nickname, parseInt(phrase[3]), parseInt(phrase[4])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose double engine <row> <col>");
            }
        } else if (phrase.length == 3 && phrase[1].equals("planet")) {
            try {
                stub.createNewRequest(gameName, new ChoosePlanetRequest(nickname,
                        parseInt(phrase[2])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose planet <index>");
            }
        } else if (phrase.length == 4 && phrase[1].equals("part") && phrase[2].equals("ship")) {
            try {
                stub.createNewRequest(gameName, new ChoosePartShipRequest(nickname, parseInt(phrase[3])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose part ship <choice>");
            }
        } else {
            ui.displayError("Invalid 'choose' command.");
        }
    }

    /**
     * Handles the "declare" command related to a double cannon action.
     * Validates the command syntax and coordinates, and initiates a request for the action.
     * If the command is invalid, an error message is displayed to the user.
     *
     * @param phrase An array of strings representing the command input, where the expected
     *               format is "declare double cannon <row> <col>". The array must have exactly
     *               5 elements, with the second element being "double", the third "cannon",
     *               and the last two representing the row and column of the target coordinates.
     * @param nickname The nickname of the player issuing the command.
     * @throws RemoteException If there is an issue with remote method invocation while creating the action request.
     */
    private void handleDeclareCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 5 && phrase[1].equals("double") && phrase[2].equals("cannon")) {
            try {
                stub.createNewRequest(gameName, new DeclareDoubleCannonRequest(nickname, parseInt(phrase[3]), parseInt(phrase[4])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: declare double cannon <row> <col>");
            }
        } else {
            ui.displayError("Usage: declare double cannon <row> <col>");
        }
    }

    /**
     * Processes a draw command issued by a player. If the command is valid and follows
     * the expected format, it creates a new draw card request. Otherwise, it displays an error
     * indicating the proper usage.
     *
     * @param phrase An array containing the command issued by the player. The command is expected
     *               to be in the format of two elements where the second element is "card".
     * @param nickname The nickname of the player issuing the command.
     * @throws RemoteException If an error occurs while communicating with the server.
     */
    private void handleDrawCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("card")) {
            stub.createNewRequest(gameName, new DrawCardRequest(nickname));
        } else {
            ui.displayError("Usage: draw card");
        }
    }

    /**
     * Handles the "pick" command by verifying the input and triggering a request to pick a specific deck.
     * If the command syntax is incorrect or the deck index is not an integer, an error message is displayed.
     *
     * @param phrase   The command input split into an array of strings, where the second element should be "deck"
     *                 and the third element should represent the deck index as an integer.
     * @param nickname The nickname of the player issuing the command.
     * @throws RemoteException If a communication-related error occurs during the remote method invocation.
     */
    private void handlePickCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 3 && phrase[1].equals("deck")) {
            try {
                stub.createNewRequest(gameName, new PickSmallDeckRequest(nickname,
                        parseInt(phrase[2])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: pick deck <integer>");
            }
        } else {
            ui.displayError("Usage: pick deck <integer>");
        }
    }

    /**
     * Handles the "remove" command by processing removal requests for various types of objects
     * such as batteries, cargo, astronauts, or components in the game. Sends appropriate
     * requests to the server and performs synchronization if needed. Displays error messages
     * if the command usage is incorrect.
     *
     * @param phrase an array of strings representing parsed input from the user, where each element
     *               corresponds to a part of the command.
     * @param nickname the nickname of the user sending the command.
     * @throws RemoteException if there is an issue with the remote communication.
     */
    private void handleRemoveCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length >= 2 && phrase[1].equals("battery") && phrase.length == 4) {
            try {
                stub.createNewRequest(gameName, new RemoveBatteryRequest(nickname,
                        parseInt(phrase[2]), parseInt(phrase[3])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: remove battery <row> <col>");
            }
        } else if (phrase.length >= 2 && phrase[1].equals("cargo") && phrase.length == 5) {
            try {
                stub.createNewRequest(gameName, new RemoveCargoRequest(nickname, phrase[2],
                        parseInt(phrase[3]), parseInt(phrase[4])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: remove cargo <color> <row> <col>");
            }
        } else if (phrase.length == 4 && phrase[1].equals("astronaut")) {
            try {
                stub.createNewRequest(gameName, new RemoveAstronautRequest(nickname, parseInt(phrase[2]), parseInt(phrase[3])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: remove astronaut <row> <col>");
            }
        } else if (phrase.length == 4 && phrase[1].equals("component")) {
            try {
                stub.createNewRequest(gameName, new RemoveComponentRequest(nickname, parseInt(phrase[2]), parseInt(phrase[3])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: remove component <row> <col>");
            }
        }else {
            ui.displayError("Usage: 'remove battery <row> <col>' or 'remove cargo <color> <row> <col>' or remove component <row> <col>");
        }
    }

    /**
     * Handles the "start" command issued by a client. If the command is valid and
     * matches the expected "start game" format, it sends a new request to initiate
     * a game. Otherwise, it displays an error message.
     *
     * @param phrase an array of strings representing the parsed command and its arguments
     * @param nickname the nickname of the player issuing the command
     * @throws RemoteException if a communication-related exception occurs during the remote method call
     */
    private void handleStartCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("game")) {
            stub.createNewRequest(gameName, new StartGameRequest(nickname));
        } else {
            ui.displayError("Usage: start game");
        }
    }

    /**
     *
     */
    private void handleThrowCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("dices")) {
            stub.createNewRequest(gameName, new ThrowDicesRequest(nickname));
        } else if (phrase.length == 2 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new ThrowComponentRequest(nickname));
        } else {
            ui.displayError("Usage: 'throw dices' or 'throw component'");
        }
    }

    /**
     * Handles the "view" command issued by a player to perform specific actions.
     * The command allows a player to request information about another player's ship.
     * Validates the command syntax and triggers an action if the syntax is correct.
     * Displays an error message to the user if the command is invalid.
     *
     * @param phrase   The command input split into an array of strings. The length and structure of the array
     *                 determine whether the command is valid. Expected format: ["view", "ship", "<playerName>"].
     * @param nickname The nickname of the player issuing the command.
     * @throws RemoteException If a remote communication error occurs during the handling of the command.
     */
    private void handleViewCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 3 && phrase[1].equals("ship")) {
            stub.createNewRequest(gameName, new ViewShipRequest(nickname, phrase[2]));
            scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
        } else {
            ui.displayError("Usage: view ship <playerName>");
        }
    }

    /**
     * Handles the "hide enemy ship" command issued by the user.
     * Validates the input command and requests the server to hide the enemy ship
     * if the command is correctly formatted. If not, an error message is displayed
     * to the user.
     *
     * @param phrase the array of words representing the command issued by the user
     * @param nickname the nickname of the user issuing the command
     * @throws RemoteException if a remote method invocation error occurs
     */
    private void handleHideCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 3 && phrase[1].equals("enemy") && phrase[2].equals("ship")) {
            stub.createNewRequest(gameName, new HideEnemyShipRequest(nickname));
            scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
        } else {
            ui.displayError("Usage: hide enemy ship");
        }
    }

    /**
     * Handles the event when the game state is changed. This method ensures that
     * an immediate synchronization is performed and the new game state is
     * updated in the GUI virtual view, if available.
     *
     * @param newStateName the name of the new game state that has been set
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void onGameStateChanged(String newStateName) throws RemoteException {
        performImmediateSync();
        if (guiVirtualView != null) {
            guiVirtualView.onGameStateChanged(newStateName);
        }
    }

    /**
     * Handles a player action within the game. Depending on the action type, it may force an
     * immediate synchronization or schedule a delayed synchronization. Also updates the user interface
     * based on the type of UI being used (Text-based or Graphical).
     *
     * @param playerNick the nickname of the player who performed the action
     * @param action the action performed by the player
     * @param details additional details or parameters associated with the action
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void onPlayerAction(String playerNick, String action, String details) throws RemoteException {
        try {
            if (shouldForceSyncForAction(action)) {
                performImmediateSync();
            } else {
                scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
            }

            if (ui.getClass() == TUIController.class) {
                ((TUIController) ui).onPlayerAction(playerNick, action, details);
            } else if (ui instanceof GUIController){
                ui.updateGameView();
            }
        } catch (Exception e) {
            System.err.println("CLIENT: Error handling player action: " + e.getMessage());
        }
    }

    /**
     * Handles the event when a player's ship is updated and syncs the view accordingly.
     *
     * @param playerNick The nickname of the player whose ship has been updated.
     * @throws RemoteException If there is an error during remote method execution.
     */
    @Override
    public void onShipUpdated(String playerNick) throws RemoteException {
        try {
            performImmediateSync();

            if (ui.getClass() == TUIController.class) {
                ((TUIController) ui).onShipUpdated(playerNick);
            } else if (ui instanceof GUIController){
                ui.updateGameView();
            }
        } catch (Exception e) {
            System.err.println("CLIENT: Error handling ship update: " + e.getMessage());
        }
    }

    /**
     * Handles the update of game components by performing necessary synchronization
     * and updating the user interface based on its type.
     *
     * This method first initiates an immediate synchronization of the client state.
     * Following synchronization, it determines the type of user interface (TUI or GUI)
     * and invokes the appropriate update method for that interface:
     * - If the UI is a TUIController, its `onComponentsUpdated` method is called.
     * - If the UI is a GUIController, the `updateGameView` method is invoked.
     *
     * Any exceptions encountered during the process are caught and logged to the
     * standard error output for debugging purposes.
     *
     * @throws RemoteException if a remote communication error occurs during synchronization.
     */
    @Override
    public void onComponentsUpdated() throws RemoteException {
        try {
            performImmediateSync();

            if (ui.getClass() == TUIController.class) {
                ((TUIController) ui).onComponentsUpdated();
            } else if (ui instanceof GUIController){
                ui.updateGameView();
            }
        } catch (Exception e) {
            System.err.println("CLIENT: Error handling components update: " + e.getMessage());
        }
    }

    /**
     * Updates and refreshes the current view of the client.
     *
     * This method first attempts to synchronize the client state with the server
     * by invoking the {@code performSync()} method. If an exception occurs during
     * synchronization, an error message is displayed to the user using the
     * {@code ui.displayError()} method.
     *
     * Depending on the specific implementation of the user interface
     * (either a {@code TUIController} or another type), the method will
     * trigger a refresh of the corresponding view. For a {@code TUIController},
     * it invokes its own {@code refreshView()} method, whereas for other
     * user interface implementations, the {@code updateUIView()} method is called.
     *
     * @throws RemoteException If a remote communication error occurs during
     *         the synchronization process.
     */
    @Override
    public void refreshView() throws RemoteException {
        try {
            performSync();
        } catch (Exception e) {
            ui.displayError("Error refreshing view: " + e.getMessage());
        }

        if (ui.getClass() == TUIController.class) {
            ((TUIController) ui).refreshView();
        } else {
            updateUIView();
        }
    }

    /**
     * Updates the user interface view by invoking the appropriate method on the UI instance.
     * If the UI instance is not null, it attempts to call the <code>updateGameView</code> method.
     * In case of an exception during the update process, an error message is displayed via
     * the <code>displayError</code> method of the UI.
     */
    private void updateUIView() {
        if (ui != null) {
            try {
                ui.updateGameView();
            } catch (Exception e) {
                ui.displayError("Error updating UI view: " + e.getMessage());
            }
        }
    }

    /**
     * Sets up the client-side environment after establishing a successful connection to the server.
     * This method is responsible for initializing local game objects, syncing client state with the server,
     * and updating the user interface to reflect the current game state. The method ensures that setup is
     * performed only once by checking and updating a setup flag.
     *
     * @throws RemoteException if an error occurs during remote interaction or setup fails.
     */
    private void setupClientAfterConnection() throws RemoteException {
        if (tuiSetupDone)
            return;

        try {
            this.localGame = new Game();
            GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());
            
            if (snapshot != null && snapshot.getShipBuildingStateSnapshot() != null) {
                snapshot.getShipBuildingStateSnapshot().getPlayerDeckView().size();
            }

            synchronizer.performImmediateSync(gameName, associatedPlayer, localGame);
            ui.setGameContext(localGame, associatedPlayer);


            if (snapshot != null) {
                if (ui.getClass() == TUIController.class){
                    TUIController tuiController = (TUIController) ui;
                    tuiController.updateSnapshot(snapshot);
                }
                else if (ui instanceof GUIController){
                    ui.updateGameView();
                }
            }

            tuiSetupDone = true;

        } catch (Exception e) {
            ui.displayError("Error setting up client: " + e.getMessage());
            throw new RemoteException("Setup failed", e);
        }
    }

    /**
     * Cleans up resources related to the client instance and ensures a graceful
     * disconnection from the server. This method performs the following steps:
     * 1. Sets the client connection status to false.
     * 2. Cancels any ongoing synchronization timer if one exists.
     * 3. Unregisters the client from receiving updates from the server if the
     *    required parameters are non-null.
     * 4. Cleans up resources associated with the client-side user interface
     *    if it is an instance of TUIController.
     * 5. Displays a disconnection message to the user via the interface.
     * 6. Handles any RemoteException that may occur during the process and
     *    outputs an error message to the console.
     * 7. If the user interface is an instance of TUIController, the program
     *    is terminated with a system exit.
     */
    private void cleanup() {
        try {
            isConnected = false;

            if (syncTimer != null)
                syncTimer.cancel();
            if (stub != null && gameName != null)
                stub.unregisterFromUpdates(gameName, this);
            if (ui.getClass() == TUIController.class)
                ((TUIController) ui).cleanup();

            ui.displayMessage("Disconnected from server. Goodbye!");

        } catch (RemoteException e) {
            System.err.println("Error during cleanup: " + e.getMessage());
        }

        if (ui.getClass() == TUIController.class){
            System.exit(0);
        }
    }

    /**
     * Sets the name of the game and updates the user interface to display the new game name.
     *
     * @param gameName the name of the game to be set
     * @throws RemoteException if a communication-related exception occurs
     */
    @Override
    public void setGameName(String gameName) throws RemoteException {
        this.gameName = gameName;
        ui.displayMessage("Game name set to: " + gameName);
    }

    /**
     * Associates a player with the provided nickname, color, and level.
     * The player's color is derived from the given string input, and a new {@code Player} object is created.
     * A message indicating the associated player is displayed, and an immediate synchronization is performed.
     *
     * @param nick the nickname of the player to be associated
     * @param color the string representation of the color for the player (e.g., "red", "blue")
     * @param level the level of the player, which affects initialization specifics
     * @throws RemoteException if a remote communication error occurs during the method execution
     */
    @Override
    public void associatePlayer(String nick, String color, int level) throws RemoteException {
        Color pColor = dataConverter.getColorFromString(color);
        this.associatedPlayer = new Player(nick, pColor, level);
        ui.displayMessage("Player associated: " + nick + " (" + color + ", Level " + level + ")");
        performImmediateSync();
    }

    /**
     * Allows the user to select a mode of operation for the game.
     * If a graphical user interface (GUI) is available, it delegates the selection to the GUI.
     * Otherwise, the user is presented with a text-based menu to choose between
     * "Join existing game" or "Create new game".
     *
     * @return an integer representing the selected mode: 1 for "Join existing game"
     *         or 2 for "Create new game".
     * @throws RemoteException if a communication error occurs during the selection process.
     */
    @Override
    public int chooseMode() throws RemoteException {
        if (guiVirtualView != null) {
            return guiVirtualView.chooseMode();
        }
        List<String> options = Arrays.asList("Join existing game", "Create new game");
        return ui.selectFromOptions("Choose mode:", options) + 1;
    }

    /**
     * Sends a ping signal to verify the connectivity between the client and the server.
     * This method is part of a remote interface and is used to ensure that the remote
     * client is still accessible and active.
     *
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public void ping() throws RemoteException {
    }

    /**
     * Handles receiving a message from the server and displays it using the client UI.
     *
     * @param message the message received from the server. It must not be null or empty; otherwise, it will not be displayed.
     * @throws RemoteException if a remote communication error occurs.
     */
    @Override
    public void receiveMessage(String message) throws RemoteException {
        if (message != null && !message.trim().isEmpty()) {
            ui.displayMessage(message);
        }
    }

    /**
     * Receives an error message and displays it via the UI if it is not null or empty.
     *
     * @param err the error message to be displayed; must be a non-null, non-empty string.
     * @throws RemoteException if a communication-related error occurs during the remote method call.
     */
    @Override
    public void receiveError(String err) throws RemoteException {
        if (err != null && !err.trim().isEmpty()) {
            ui.displayError(err);
        }
    }

    /**
     * Selects and returns a nickname for the user. The method first checks if an
     * initial nickname is already set and returns it if available. If the GUI
     * virtual view is present, it delegates nickname selection to the GUI virtual
     * view. Otherwise, the method prompts the user via the UI for a valid nickname
     * and continues until the user provides a non-empty input.
     *
     * @return the selected nickname as a non-null, non-empty trimmed string
     * @throws RemoteException if there is an issue with remote communication
     */
    @Override
    public String selectNickname() throws RemoteException {
        if (this.initialNickname != null && !this.initialNickname.isEmpty()) {
            return this.initialNickname;
        }
        
        if (guiVirtualView != null) {
            return guiVirtualView.selectNickname();
        }
        String nickname;
        do {
            ui.displayMessage("Enter your nickname: ");
            nickname = ui.getUserInput("");
            if (nickname != null && !nickname.trim().isEmpty()) {
                return nickname.trim();
            }
            ui.displayError("Nickname cannot be empty");
        } while (true);
    }

    /**
     * Allows the user to select a game name. If a GUI-based virtual view is available, the selection is
     * delegated to the `guiVirtualView`. Otherwise, the method uses a text-based user interface
     * to prompt the user to enter a valid game name.
     *
     * @return The selected game name as a non-empty, trimmed string.
     * @throws RemoteException If a remote communication error occurs.
     */
    @Override
    public String selectGame() throws RemoteException {
        if (guiVirtualView != null) {
            return guiVirtualView.selectGame();
        }
        String gameName;
        do {
            ui.displayMessage("Enter game name to join: ");
            gameName = ui.getUserInput("");
            if (gameName != null && !gameName.trim().isEmpty()) {
                return gameName.trim();
            }
            ui.displayError("Game name cannot be empty");
        } while (true);
    }

    /**
     * Selects a game name for the current session. This method first checks if an initial
     * game name is available and returns it if not empty. If not, it delegates the selection
     * to a GUI-based virtual view if available. Otherwise, it repeatedly prompts the user
     * through a text-based interface to input a valid game name, ensuring it is non-empty.
     *
     * @return The selected game name as a non-empty string.
     * @throws RemoteException If a remote invocation error occurs during the process.
     */
    @Override
    public String selectGameName() throws RemoteException {
        if (this.initialGameName != null && !this.initialGameName.isEmpty()) {
            return this.initialGameName;
        }
        if (guiVirtualView != null) {
            return guiVirtualView.selectGameName();
        }
        String newGameName;
        do {
            ui.displayMessage("Enter new game name: ");
            newGameName = ui.getUserInput("");
            if (newGameName != null && !newGameName.trim().isEmpty()) {
                this.gameName = newGameName.trim();
                return this.gameName;
            }
            ui.displayError("Game name cannot be empty");
        } while (true);
    }

    /**
     * Selects and returns the level of gameplay based on the user's input or predefined configuration.
     * If the initial level is already defined, it is returned directly.
     * If a GUI-based virtual view is available, it delegates the level selection to it.
     * Otherwise, it prompts the user for a valid level selection (1 or 2),
     * displaying appropriate messages or error prompts as necessary.
     *
     * @return the selected level, either 1 or 2
     * @throws RemoteException if a remote communication error occurs
     */
    @Override
    public int selectLevel() throws RemoteException {
        if (initialLevel != -1) {
            return initialLevel;
        }

        if (guiVirtualView != null) {
            return guiVirtualView.selectLevel();
        }
        int level;
        do {
            ui.displayMessage("Select level (1 or 2): ");
            level = ui.getIntInput("");
            if (level == 1 || level == 2) {
                return level;
            }
            ui.displayError("Invalid level. Please select 1 or 2.");
        } while (true);
    }

    /**
     * Allows the user to select the number of players for the game. The method prioritizes
     * a preselected players number if it has been set previously. If not, it uses either
     * the GUI interface or a text-based user interface to prompt the user to input a
     * valid number of players. Only valid selections between 2 and 4 are accepted.
     *
     * @return the selected number of players as an integer in the range of 2 to 4.
     * @throws RemoteException if a remote communication error occurs.
     */
    @Override
    public int selectPlayersNumber() throws RemoteException {
        if (this.initialPlayersNumber != -1) {
            ui.displayMessage("Using preselected players number: " + this.initialPlayersNumber);
            return this.initialPlayersNumber;
        }

        if (guiVirtualView != null) {
            return guiVirtualView.selectPlayersNumber();
        }
        int playersNumber;
        do {
            ui.displayMessage("Select number of players (2-4): ");
            playersNumber = ui.getIntInput("");
            if (playersNumber >= 2 && playersNumber <= 4) {
                return playersNumber;
            }
            ui.displayError("Invalid number. Please select between 2 and 4.");
        } while (true);
    }

    /**
     * Selects a color from a list of available colors. The method provides the user with
     * an interface to choose a color by mapping shorthand color codes to their corresponding
     * full names and handling the selection process.
     *
     * @param availableColors a list of shorthand strings representing the available colors
     *                        (e.g., "r" for red, "g" for green).
     * @return the shorthand representation of the color chosen by the user from the given list.
     * @throws RemoteException if there is an error in the remote method invocation during interaction.
     */
    @Override
    public String selectColor(List<String> availableColors) throws RemoteException {
        if (guiVirtualView != null) {
            return guiVirtualView.selectColor(availableColors);
        }
        List<String> colorOptions = new ArrayList<>();
        for (String color : availableColors) {
            switch (color) {
                case "r" -> colorOptions.add("red");
                case "g" -> colorOptions.add("green");
                case "b" -> colorOptions.add("blue");
                case "y" -> colorOptions.add("yellow");
                default -> colorOptions.add(color);
            }
        }

        int choice = ui.selectFromOptions("Select player color:", colorOptions);
        return availableColors.get(choice);
    }

    
    /**
     * Determines whether the given action requires a forced synchronization.
     *
     * @param action the action string to be evaluated, which may represent
     *               a type of operation that might require synchronization.
     * @return true if the action requires forced synchronization, false otherwise.
     */
    private boolean shouldForceSyncForAction(String action) {
        return action != null && (
                action.contains("takeComponent") ||
                        action.contains("putComponent") ||
                        action.contains("leaveComponent") ||
                        action.contains("takeUncoveredComponent") ||
                        action.contains("bookComponent") ||
                        action.contains("throwComponent") ||
                        action.contains("ready") ||
                        action.contains("finishShip")
        );
    }

    /**
     * Sets the initial name of the game.
     *
     * @param initialGameName the initial name to be assigned to the game
     * @throws RemoteException if there is an issue with the remote method call
     */
    public void setInitialGameName(String initialGameName) throws RemoteException {
        this.initialGameName = initialGameName;
    }

    /**
     * Sets the initial nickname for the client.
     *
     * @param initialNickname the initial nickname to be set
     * @throws RemoteException if a communication-related exception occurs
     */
    public void setInitialNickname(String initialNickname) throws RemoteException {
        this.initialNickname = initialNickname;
    }

    /**
     * Retrieves the name of the initial game.
     *
     * @return the initial game name as a String
     * @throws RemoteException if a communication-related exception occurs
     */
    public String getInitialGameName() throws RemoteException {
        return initialGameName;
    }

    /**
     * Retrieves the initial nickname of the player.
     *
     * @return the initial nickname of the player as a String
     * @throws RemoteException if a remote communication error occurs
     */
    public String getInitialNickname() throws RemoteException {
        return initialNickname;
    }

    /**
     * Sets up the graphical user interface (GUI) after a successful connection to the server.
     *
     * This method initializes the local game context and configures the user interface
     * according to the associated player and game information. It performs immediate
     * synchronization between the client and the server to ensure that the local game
     * state is aligned with the server state.
     *
     * Throws a RemoteException if the associated player is null or if the setup process
     * encounters an error. Any exceptions encountered during GUI setup are logged and
     * reported to the user interface for display.
     *
     * @throws RemoteException if the setup process fails due to a null associated player or other issues
     */
    private void setupGUIAfterConnection() throws RemoteException {
        try {
            this.localGame = new Game();

            if (associatedPlayer != null) {
                ui.setGameContext(localGame, associatedPlayer);

                synchronizer.performImmediateSync(gameName, associatedPlayer, localGame);
            } else {
                throw new RemoteException("Associated player is null during GUI setup");
            }

        } catch (Exception e) {
            ui.displayError("Error setting up GUI client: " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("GUI Setup failed", e);
        }
    }

    /**
     * Sets up the Text User Interface (TUI) after establishing a connection with the server.
     * This method initializes the local game instance, synchronizes its state with the server,
     * configures the UI context, and updates the game state snapshot if available.
     *
     * The method ensures the setup occurs only once by checking and setting the `tuiSetupDone` flag.
     * If any error occurs during the setup process, it displays an error message on the UI and
     * throws a {@link RemoteException}.
     *
     * @throws RemoteException if an error occurs during the setup or due to a failure in communication with the server.
     */
    private void setupTUIAfterConnection() throws RemoteException {
        if (tuiSetupDone)
            return;

        try {
            this.localGame = new Game();
            GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());

            synchronizer.performImmediateSync(gameName, associatedPlayer, localGame);
            ui.setGameContext(localGame, associatedPlayer);

            if (snapshot != null) {
                TUIController tuiController = (TUIController) ui;
                tuiController.updateSnapshot(snapshot);
            }

            tuiSetupDone = true;

        } catch (Exception e) {
            ui.displayError("Error setting up client: " + e.getMessage());
            throw new RemoteException("Setup failed", e);
        }
    }

    /**
     * Sets the initial level to the specified value.
     *
     * @param level the value to set as the initial level
     */
    public void setInitialLevel(int level) {
        this.initialLevel = level;
    }

    /**
     * Sets the initial number of players for the game or session.
     *
     * @param playersNumber the number of players to initialize at the start
     */
    public void setInitialPlayersNumber(int playersNumber) {
        this.initialPlayersNumber = playersNumber;
    }

    /**
     * Retrieves the GUIVirtualView instance.
     *
     * @return the GUIVirtualView instance associated with this class.
     */
    public GUIVirtualView getGuiVirtualView() {
        return guiVirtualView;
    }
}