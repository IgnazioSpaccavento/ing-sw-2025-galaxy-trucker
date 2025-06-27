package org.example.Main;

import java.util.InputMismatchException;
import java.util.Scanner;

import org.example.Network.Client.ClientFactory;
import org.example.View.GUI.GUIView;

/**
 * Main entry point for the client application.
 * 
 * This class handles the initialization of the client by prompting the user
 * to choose between different interfaces (TUI or GUI) and network protocols
 * (RMI or TCP). It then launches the appropriate client based on the user's choices.
 */
public class ClientMain {
    /**
     * Main method that starts the client application.
     * 
     * The method performs the following steps:
     * <ol>
     *   <li>Prompts the user to choose between TUI (Text User Interface) or GUI (Graphical User Interface)</li>
     *   <li>Prompts the user to choose between RMI (Remote Method Invocation) or TCP (Transmission Control Protocol)</li>
     *   <li>If GUI is selected, launches the GUI in a separate daemon thread</li>
     *   <li>Creates the appropriate client (RMI or TCP) using the ClientFactory</li>
     * </ol>
     * 
     * The method handles input validation and provides error messages for invalid inputs.
     * If any exception occurs during client creation, it prints an error message.
     * 
     * @param args command line arguments (not used in this implementation)
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Interface choice:
        int view = 0;
        boolean valid = false;
        do {
            System.out.println("Choose interface:");
            System.out.println("1 -> TUI");
            System.out.println("2 -> GUI");
            try {
                view = sc.nextInt();
                valid = true;
            } catch (InputMismatchException e) {
                System.err.println("Invalid input");
                sc.nextLine();
            }
        } while (!valid || (view != 1 && view != 2));
        boolean useGUI = (view == 2);


        int choice = 0;
        valid = false;
        do {
            System.out.println("Choose protocol:");
            System.out.println("1 -> RMI");
            System.out.println("2 -> TCP");
            try {
                choice = sc.nextInt();
                valid = true;
            } catch (InputMismatchException e) {
                System.err.println("Invalid input");
                sc.nextLine();
            }
        } while (!valid || (choice != 1 && choice != 2));

        try {
            if (useGUI) {
                Thread guiThread = new Thread(() -> GUIView.launchGUI(args));
                guiThread.setDaemon(true);
                guiThread.start();

                GUIView.getController();
            }

            switch (choice) {
                case 1: {
                    ClientFactory.createRMIClient(useGUI);
                    break;
                }
                case 2: {
                    ClientFactory.createTCPClient(useGUI);
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Error starting client: " + e.getMessage());
        }
    }
}