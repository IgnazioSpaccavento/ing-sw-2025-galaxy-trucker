package org.example;

import java.awt.Color;
import java.io.Serializable;
import java.util.Random;

import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.Ship.ShipTwo;

public class Player implements Serializable {
    private final String nickname;
    private final Color color;
    private int credit;
    private Ship ship;

    // Constructor:
    public Player(String nickname, Color color, int level) {
        this.nickname = nickname;
        this.color = color;
        this.credit = 0;
        if(level == 1){
            this.ship = new ShipOne();
        }else{
            this.ship = new ShipTwo();
        }
    }

    // Getters
    public int getCredit(){
        return credit;
    }
    public Color getColor(){
        return color;
    }
    public String getNickname(){
        return this.nickname;
    }
    public Ship getShip(){
        return ship;
    }

    // Setters:
    public void setCredit(int credit){this.credit = credit;}
    public void setShip(Ship ship){this.ship = ship;} //per i test

    public int throwDices(){
        Random rand = new Random();
        return rand.nextInt(6) + rand.nextInt(6) + 2;
    }

    /*
    * public String showComponent(){
        String result = "┌─" + getGraphicalConnectionType(front, Direction.FRONT) + "─┐\n";
        result += getGraphicalConnectionType(left, Direction.LEFT) + printComponent() + getGraphicalConnectionType(right, Direction.RIGHT) + "\n";
        result += "└─" + getGraphicalConnectionType(back, Direction.BACK) + "─┘\n";
        return result;
        * │─
    }
    *
    * */

    public String recap(){
        // Definisco la lunghezza dell'etichetta (emoji + :)
        int labelWidth = 5;
        // Definisco la larghezza fissa per i valori
        int valueWidth = 5;
        
        // Preparo i dati: etichette e valori
        String[][] data = new String[][]{
            {"🔫", String.valueOf(ship.getSingleCannonStrength())},
            {"🚂", String.valueOf(ship.getSingleEngineStrength())},
            {"🔋", String.valueOf(ship.getNumBatteries())},
            {"🏋🏻", String.valueOf(ship.getNumAstronaut())},
            {"🐻", String.valueOf(ship.getBrownAlien())},
            {"😈", String.valueOf(ship.getPurpleAlien())},
            {"🟦", String.valueOf(ship.getCargoColor(Color.BLUE))},
            {"🟩", String.valueOf(ship.getCargoColor(Color.GREEN))},
            {"🟨", String.valueOf(ship.getCargoColor(Color.YELLOW))},
            {"🟥", String.valueOf(ship.getCargoColor(Color.RED))},
            {"💰", String.valueOf(credit)},
            {"🛡️", ship.getDirectionShield()}
        };
        
        // Calcolo la larghezza totale della tabella (bordo a bordo)
        int totalWidth = labelWidth + valueWidth + 4; // +4 per i padding interni e bordi
        
        // Creo la tabella
        StringBuilder recapShip = new StringBuilder();
        
        // Bordo superiore
        recapShip.append("┌");
        for (int i = 0; i < totalWidth - 2; i++) recapShip.append("─");
        recapShip.append("┐\n");
        
        // Righe con dati
        for (String[] row : data) {
            recapShip.append("│ ");
            
            // Etichetta (emoji + :)
            recapShip.append(row[0]).append(": ");
            
            // Padding tra etichetta e valore per allineare i valori
            int labelPadding = labelWidth - (row[0].length() + 2); // +2 per ": "
            for (int i = 0; i < labelPadding; i++) recapShip.append(" ");
            
            // Valore allineato
            recapShip.append(row[1]);
            
            // Padding finale per arrivare al bordo destro
            int valuePadding = valueWidth - row[1].length();
            for (int i = 0; i < valuePadding; i++) recapShip.append(" ");
            
            recapShip.append(" │\n");
        }
        
        // Bordo inferiore
        recapShip.append("└");
        for (int i = 0; i < totalWidth - 2; i++) recapShip.append("─");
        recapShip.append("┘\n");
        
        return recapShip.toString();
    }

    public String printShipWithRecap() {
        String[] shipLines = ship.printShip().split("\n");
        String[] recapLines = recap().split("\n");

        int maxLenShip = 0;
        for (String l : shipLines) {
            if (l.length() > maxLenShip) maxLenShip = l.length();
        }

        int padding = 6;
        int totalWidth = maxLenShip + padding;

        int maxLines = Math.max(shipLines.length, recapLines.length);
        StringBuilder result = new StringBuilder();

        int recapPosition = totalWidth;

        for (int i = 0; i < maxLines; i++) {
            StringBuilder line = new StringBuilder();
            
            if (i < shipLines.length) {
                line.append(shipLines[i]);
            }
            
            int spacesToAdd = recapPosition - line.length();
            for (int j = 0; j < spacesToAdd; j++) {
                line.append(" ");
            }
            
            if (i < recapLines.length) {
                line.append(recapLines[i]);
            }
            
            result.append(line).append("\n");
        }
        
        return result.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Player p) {
            return p.nickname.equals(this.nickname);
        }
        return false;
    }
}
