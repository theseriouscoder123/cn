import java.io.*;
import java.net.*;
import java.util.Scanner;

public class SelRepRec {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Frame number to lose (0 = none): ");
        int loseFrame = Integer.parseInt(sc.nextLine().trim());
        System.out.print("ACK number to lose (0 = none): ");
        int loseAck = Integer.parseInt(sc.nextLine().trim());

        ServerSocket server = new ServerSocket(9005);
        System.out.println("Waiting on TCP port 9005");

        while (true) {                      // keep alive
            Socket socket = server.accept();
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            int total = 0;                  // frames delivered on this connection
            String[] buffer = new String[8];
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
                int offset = (seq - total % 8 + 8) % 8;
                boolean inWindow = offset < 4;
                // position of this frame in the message
                int number = message.length() + 1 + (inWindow ? offset : offset - 8);

                if (inWindow) {
                    if (!frameLost && number == loseFrame) {
                        frameLost = true;
                        System.out.println("Frame seq=" + seq + " LOST");
                        continue;
                    }
                    buffer[seq] = line.substring(2);
                    System.out.println("Received seq=" + seq + " data=" + buffer[seq]);

                    // deliver all frames that are now in order
                    while (buffer[total % 8] != null) {
                        System.out.println("  Delivered " + buffer[total % 8]);
                        message += buffer[total % 8];
                        buffer[total % 8] = null;
                        total++;
                    }
                } else {
                    System.out.println("Duplicate seq=" + seq);
                }

                if (!ackLost && number == loseAck) {
                    ackLost = true;
                    System.out.println("ACK " + seq + " LOST");
                    continue;
                }
                out.println("ACK " + seq);  // ACK only this frame
                System.out.println("Sent ACK " + seq);
            }
            socket.close();
        }
    }
}