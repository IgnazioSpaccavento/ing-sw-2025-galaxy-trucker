//package org.example.GUI;
//
//import javax.swing.*;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.Timer;
//import java.util.TimerTask;
//
//public class GuiTestMain {
//
//    static SmallModel smallModel = new SmallModel();
//
//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(() -> createAndShowGUI());
//    }
//
//    private static void createAndShowGUI() {
//        CustomFrame f = new CustomFrame();
//        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        f.setSize(450, 450);
//        f.setVisible(true);
//
//        smallModel.setListener(f);
//        mockNetworkMessages();
//    }
//
//    private static void mockNetworkMessages() {
//        Timer timer = new Timer("mock");
//        TimerTask task = new TimerTask() {
//            int tick = 0;
//
//            public void run() {
//                ArrayList<DrawableCard> cards = new ArrayList<>();
//                cards.add(new DrawableCard(12, 100 + tick * 10, 100));
//                cards.add(new DrawableCard(13, 300 - tick * 10, 200));
//
//                RenderingMessage msg = new RenderingMessage(cards);
//                smallModel.setRenderingMessage(msg);
//                tick = (tick + 1) % 10;
//            }
//        };
//        timer.schedule(task, 0, 1000);
//    }
//
//}
