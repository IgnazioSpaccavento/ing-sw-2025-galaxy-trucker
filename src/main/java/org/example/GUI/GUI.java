package org.example.GUI;
import javax.swing.*;

public class GUI {
    public static void main(String[] args){
        JFrame frame = new JFrame("Galaxy Trucker");
        frame.setSize(1920, 1080);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JButton button = new JButton("Bottone");
        button.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Hai cliccato il pulsante!"));

        frame.add(button);
        frame.setVisible(true);

    }
}
