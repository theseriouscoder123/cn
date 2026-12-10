import java.net.*;
import java.io.*;
import java.util.Scanner;

public class AVClient {
    private static final int PORT = 5000;

    public static void main(String[] args) {
        String host = "localhost";
        if (args.length > 0) host = args[0];

        try (Socket s = new Socket(host, PORT)) {
            System.out.println("Client Connected!");
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.println("\n1. Send Audio");
                System.out.println("2. Send Video");
                System.out.println("3. Close Connection");
                System.out.print("Enter Choice: ");
                int choice = Integer.parseInt(sc.nextLine().trim());

                if (choice == 1 || choice == 2) {
                    System.out.print("Enter file path: ");
                    File f = new File(sc.nextLine().trim());
                    if (!f.exists()) {
                        System.out.println("File not found!");
                        continue;
                    }
                    out.writeInt(choice);
                    sendFile(f, out);
                    System.out.println("Server: " + in.readUTF());
                } else if (choice == 3) {
                    out.writeInt(3);
                    System.out.println("Closing Connection");
                    return;
                } else {
                    System.out.println("Invalid Choice");
                }
            }
        } catch (IOException e) {
            System.out.println("Connection error: " + e);
        }
    }

    private static void sendFile(File f, DataOutputStream out) throws IOException {
        out.writeUTF(f.getName());
        out.writeLong(f.length());
        FileInputStream fis = new FileInputStream(f);
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = fis.read(buffer)) != -1) {
            out.write(buffer, 0, bytesRead);
        }
        fis.close();
    }
}