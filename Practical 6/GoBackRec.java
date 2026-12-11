import java.io.*;
import java.net.*;
import java.util.Scanner;

public class GoBackRec {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Frame number to lose (0 = none): ");
        int loseFrame = Integer.parseInt(sc.nextLine().trim());
        System.out.print("ACK number to lose (0 = none): ");
        int loseAck = Integer.parseInt(sc.nextLine().trim());

        ServerSocket server = new ServerSocket(9004);
        System.out.println("Waiting on TCP port 9004");

        while (true) {                  // keep alive
            Socket socket = server.accept();
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            int total = 0;              // frames accepted on this connection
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
                boolean inOrder = (seq == total % 8);

                if (inOrder) {
                    if (!frameLost && message.length() + 1 == loseFrame) {
                        frameLost = true;
                        System.out.println("Frame seq=" + seq + " LOST");
                        continue;
                    }
                    message += data;
                    total++;
                    System.out.println("Accepted seq=" + seq + " data=" + data);
                } else {
                    System.out.println("Discarded seq=" + seq + ", expected " + (total % 8));
                }

                int ack = total % 8;    // next frame expected (cumulative ACK)
                if (inOrder && !ackLost && message.length() == loseAck) {
                    ackLost = true;
                    System.out.println("ACK " + ack + " LOST");
                    continue;
                }
                out.println("ACK " + ack);
                System.out.println("Sent ACK " + ack);
            }
            socket.close();
        }
    }
}