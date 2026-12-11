
// import java.net.*;
// import java.util.ArrayList;
// import java.io.*;

// class TCPChatServer {

//     static ArrayList<PrintWriter> out = new ArrayList<>();

//     public static void main(String[] args) {

//         try (ServerSocket ss = new ServerSocket(5000)) {

//             System.out.println("Server Started!");

//             while (true) {

//                 Socket socket = ss.accept();

//                 DataInputStream in = new DataInputStream(
//                         socket.getInputStream());

//                 String name = in.readUTF();

//                 System.out.println(name + " connected!");

//                 PrintWriter writer = new PrintWriter(
//                         socket.getOutputStream(), true);

//                 out.add(writer);

//                 Thread t = new Thread(() -> {

//                     try {
//                         BufferedReader in1 = new BufferedReader(
//                                 new InputStreamReader(socket.getInputStream()));

//                         String msg;

//                         while ((msg = in1.readLine()) != null) {

//                             String message = name + ": " + msg;

//                             System.out.println(message);

//                             // Broadcast to all clients
//                             for (PrintWriter client : out) {
//                                 client.println(message);
//                             }
//                         }

//                     } catch (Exception e) {
//                         System.out.println(name + " disconnected");
//                     }
//                 });

//                 t.start();
//             }

//         } catch (IOException e) {
//             System.out.println("Couldn't start server");
//         }
//     }
// }

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

class TCPChatServer {
    static ArrayList<PrintWriter> out = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5000);
        while (true) {
            Socket s = ss.accept();
            DataInputStream in = new DataInputStream(s.getInputStream());
            String name = in.readUTF();
            System.out.println(name + "connected to server");
            PrintWriter writer = new PrintWriter(s.getOutputStream(), true);
            out.add(writer);
            Thread t = new Thread(() -> {
                try {
                    BufferedReader in1 = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    String mString;
                    while ((mString = in1.readLine()) != null) {
                        System.out.println(mString);
                        for (PrintWriter client : out) {
                            client.write(mString);
                        }
                    }
                } catch (Exception e) {
                    // TODO: handle exception
                }
            });
            t.start();
        }

    }
}