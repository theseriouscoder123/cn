import java.io.*;
import java.net.*;

public class TenServer {
    private static final int port = 5000;

    public static void main(String[] args) {
        try (ServerSocket ss = new ServerSocket(port)) {
            try (Socket s = ss.accept()) {
                System.out.println("Socket opened on port " + port);
                DataInputStream in = new DataInputStream(s.getInputStream());
                DataOutputStream out = new DataOutputStream(s.getOutputStream());
                boolean isRunning = true;
                while (isRunning) {
                    int choice = in.readInt();
                    switch (choice) {
                        case 1:
                            System.out.println("Client Says Hello!");
                            out.writeUTF("Server Says Hello !");
                            out.flush();
                            break;
                        case 2:
                            System.out.println("Reciveing file!");
                            receiveFile(in);
                            break;
                        case 3:
                            System.out.println("Client requested close!");
                            out.writeUTF("Server Closed Connection");
                            out.flush();
                            isRunning = false;
                            break;
                        default:
                            out.writeUTF("Invalid Choice");
                            out.flush();
                            break;
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void receiveFile(DataInputStream in)
            throws IOException {
        String fileName = in.readUTF();
        long fileSize = in.readLong();
        File op = new File("recived_" + fileName);
        try (FileOutputStream fos = new FileOutputStream(op)) {
            byte[] buffer = new byte[4096];
            long totalRecieved = 0;
            while (totalRecieved < fileSize) {
                int bytesToRead = (int) Math.min(buffer.length, fileSize - totalRecieved);
                int bytesRead = in.read(buffer, 0, bytesToRead);
                if (bytesRead == -1) {
                    throw new EOFException("Connection closed during Transfer!");
                }
                fos.write(buffer, 0, bytesRead);
                totalRecieved += bytesRead;

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("File received: " + op.getName()); 
        System.out.println("File size: " + fileSize + " bytes");

    }
}