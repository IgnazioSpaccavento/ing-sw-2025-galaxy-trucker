package org.example.Network.Server;

import org.example.Game;

import java.util.Scanner;

public class ServerMain {
    public Game initializeGame(Game game){
        System.out.println("Initializing the game...");
        
        Scanner scanner = new Scanner(System.in);
        int level = 0;
        
        while (level != 1 && level != 2) {
            System.out.print("Which level do you want to play? (1 or 2): ");
            try {
                level = Integer.parseInt(scanner.nextLine());
                if (level != 1 && level != 2) {
                    System.out.println("Please enter 1 or 2.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter 1 or 2.");
            }
        }

        game.setLevel(level);
        
        System.out.println("The level " + level + " Game is about to start!");

        scanner.close();
        return game;
    }
}
