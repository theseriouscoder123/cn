import java.io.*;
import java.net.*;

public class AVServer {
    private static final int PORT = 5000;

    public static void main(String[] args) throws IOException {
        ServerSocket ss = new ServerSocket(PORT);
        System.out.println("Server started on port " + PORT);
        while (true) {                                    // keep accepting new clients
            Socket s = ss.accept();
            System.out.println("Client connected: " + s.getRemoteSocketAddress());
            try {
                handleClient(s);
            } catch (IOException e) {
                System.out.println("Client dropped: " + e);
            }
            s.close();
            System.out.println("Waiting for next client...");
        }
    }

    private static void handleClient(Socket s) throws IOException {
        DataInputStream in = new DataInputStream(s.getInputStream());
        DataOutputStream out = new DataOutputStream(s.getOutputStream());
        while (true) {
            int choice = in.readInt();
            if (choice == 1) {
                receiveFile(in, out, "received_audio_");
            } else if (choice == 2) {
                receiveFile(in, out, "received_video_");
            } else if (choice == 3) {
                System.out.println("Client disconnected");
                return;
            }
        }
    }

    private static void receiveFile(DataInputStream in, DataOutputStream out, String prefix) throws IOException {
        String fileName = new File(in.readUTF()).getName();   // strip any path
        long fileSize = in.readLong();
        File f = new File(prefix + fileName);

        FileOutputStream fos = new FileOutputStream(f);
        byte[] buffer = new byte[4096];
        long received = 0;
        while (received < fileSize) {
            int bytesToRead = (int) Math.min(buffer.length, fileSize - received);
            int bytesRead = in.read(buffer, 0, bytesToRead);
            if (bytesRead == -1) {
                fos.close();
                throw new EOFException("Client disconnected during transfer");
            }
            fos.write(buffer, 0, bytesRead);
            received += bytesRead;
        }
        fos.close();
        System.out.println("Saved " + f.getName() + " (" + fileSize + " bytes)");
        out.writeUTF("Received " + fileName + " successfully (" + fileSize + " bytes)");
    }
}