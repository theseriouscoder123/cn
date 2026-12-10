import java.net.*;
import java.io.*;
import java.util.Scanner;

public class TenClient {
    private static final String SERVER_IP = "127.0.0.1";
    private static final int PORT = 5000;

    public static void main(String[] args) {
        try (Socket ss = new Socket(SERVER_IP, PORT);
                DataInputStream in = new DataInputStream(ss.getInputStream());
                DataOutputStream out = new DataOutputStream(ss.getOutputStream());
                Scanner sc = new Scanner(System.in)) {
            System.out.println("Connected to server");
            boolean running = true;
            while (running) {
                System.out.print("Enter message (type 'exit' to quit): ");
                String message = sc.nextLine();
                out.writeUTF(message);
                if (message.equalsIgnoreCase("exit")) {
                    running = false;
                } else {
                    String response = in.readUTF();
                    System.out.println("Server response: " + response);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}