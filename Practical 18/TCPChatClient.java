
import java.net.*;
import java.util.Scanner;
import java.io.*;

public class TCPChatClient {

    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5000);

        Scanner keyboard = new Scanner(System.in);

        DataOutputStream out = new DataOutputStream(
                socket.getOutputStream());

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        System.out.print("Enter your name: ");
        String name = keyboard.nextLine();

        // Send username
        out.writeUTF(name);

        System.out.println("Connected to Chat Server!");

        // Receive messages
        Thread receive = new Thread(() -> {
            try {
                String msg;

                while ((msg = in.readLine()) != null) {
                    System.out.println(msg);
                }

            } catch (Exception e) {
            }
        });

        receive.start();

        // Send messages
        while (keyboard.hasNextLine()) {
            String msg = keyboard.nextLine();
            PrintWriter writer = new PrintWriter(
                    socket.getOutputStream(), true);
            writer.println(msg);
        }
    }
}
