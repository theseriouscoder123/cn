import java.io.*;
import java.net.*;
import java.util.Scanner;

public class StopReciever {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Frame number to lose (0 = none): ");
        int loseFrame = Integer.parseInt(sc.nextLine().trim());
        System.out.print("ACK number to lose (0 = none): ");
        int loseAck = Integer.parseInt(sc.nextLine().trim());

        ServerSocket server = new ServerSocket(9003);
        System.out.println("Waiting on TCP port 9003");

        while (true) {                              // keep alive
            Socket socket = server.accept();
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            int expected = 0;
            String message = "", line;
            boolean frameLost = false, ackLost = false;

            while ((line = in.readLine()) != null) {
                if (line.equals("END")) {
                    System.out.println("Complete message: " + message + "\n");
                    message = "";
                    frameLost = false;
                    ackLost = false;
                    continue;
                }
                int seq = line.charAt(0) - '0';
                char data = line.charAt(2);

                if (seq == expected) {
                    if (!frameLost && message.length() + 1 == loseFrame) {
                        frameLost = true;
                        System.out.println("Frame seq=" + seq + " LOST");
                        continue;                   // no ACK sent
                    }
                    message += data;
                    expected = 1 - expected;
                    System.out.println("Accepted seq=" + seq + " data=" + data);
                } else {
                    System.out.println("Duplicate seq=" + seq + ", discarded");
                }

                if (!ackLost && message.length() == loseAck) {
                    ackLost = true;
                    System.out.println("ACK " + expected + " LOST");
                    continue;
                }
                out.println("ACK " + expected);
                System.out.println("Sent ACK " + expected);
            }
            socket.close();
        }
    }
}