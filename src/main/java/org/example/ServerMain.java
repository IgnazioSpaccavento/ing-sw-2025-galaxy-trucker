package org.example;

import java.io.IOException;
import java.util.Scanner;

import org.example.GameStartHelpers.SetGame;
import org.json.simple.parser.ParseException;

public class ServerMain {
    public static void main(String[] args) {
        try {
            System.out.println("Initializing game...");
            
            SetGame setGame = new SetGame();
            
            Scanner scanner = new Scanner(System.in);
            int level = 0;
            
            while (level != 1 && level != 2) {
                System.out.print("What level do you want to play? (1 or 2): ");
                try {
                    level = Integer.parseInt(scanner.nextLine());
                    if (level != 1 && level != 2) {
                        System.out.println("Please enter 1 or 2.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter 1 or 2.");
                }
            }
            
            Game game = new Game(level);

            setGame.initializeGame(game);
            
            System.out.println("The game is about to start...");
            
            scanner.close();
            
        } catch (IOException | ParseException e) {
            System.err.println("Error during game initialization: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
