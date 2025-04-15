//package org.example.TCP;
//
//import java.io.BufferedWriter;
//import java.io.PrintWriter;
//
//public class VirtualSocketServer implements es3.socket.VirtualServer {
//    final PrintWriter output;
//
//    public VirtualSocketServer(BufferedWriter output){
//        this.output = new PrintWriter(output);
//    }
//
//
//    @Override
//    public void add(Integer number) {
//        output.println("add");
//        output.println(number);
//        output.flush();
//    }
//
//    @Override
//    public void reset() {
//        output.print("reset");
//        output.flush();
//    }
//}
