package org.example.Main;

import java.util.InputMismatchException;
import java.util.Scanner;

import org.example.Network.Client.ClientFactory;
import org.example.View.GUI.GUIView;

public class ClientMain {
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


        // Communication protocol choice:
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