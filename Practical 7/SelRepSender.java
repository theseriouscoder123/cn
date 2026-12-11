import java.io.*;
import java.net.*;
import java.util.Scanner;

public class SelRepSender {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket(args.length > 0 ? args[0] : "127.0.0.1", 9005);
        socket.setSoTimeout(100);           // check the timers every 100 ms
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        Scanner sc = new Scanner(System.in);

        String data = "";                   // all characters typed so far
        int base = 0, next = 0;             // oldest unACKed frame, next frame to send
        boolean[] acked = new boolean[8];   // one flag per sequence number
        long[] sentAt = new long[8];        // one timer per sequence number

        while (true) {                      // keep alive
            System.out.print("\nEnter message (or exit): ");
            String msg = sc.nextLine();
            if (msg.equals("exit")) break;
            data += msg;

            while (base < data.length()) {
                // send frames while the window (size 4) has space
                while (next < data.length() && next < base + 4) {
                    out.println((next % 8) + "|" + data.charAt(next));
                    System.out.println("Sent seq=" + (next % 8) + " data=" + data.charAt(next));
                    acked[next % 8] = false;
                    sentAt[next % 8] = System.currentTimeMillis();
                    next++;
                }
                try {
                    String reply = in.readLine();
                    if (reply == null) {
                        System.out.println("Receiver closed.");
                        return;
                    }
                    System.out.println("Got " + reply);
                    int ack = Integer.parseInt(reply.substring(4));
                    if ((ack - base % 8 + 8) % 8 < next - base)     // inside window
                        acked[ack] = true;
                    while (base < next && acked[base % 8]) base++;  // slide the window
                } catch (SocketTimeoutException e) {
                    // no ACK yet
                }

                // resend ONLY the frames whose own timer is over 2 seconds
                for (int i = base; i < next; i++) {
                    if (!acked[i % 8] && System.currentTimeMillis() - sentAt[i % 8] >= 2000) {
                        out.println((i % 8) + "|" + data.charAt(i));
                        System.out.println("Timeout, resent seq=" + (i % 8) + " data=" + data.charAt(i));
                        sentAt[i % 8] = System.currentTimeMillis();
                    }
                }
            }
            out.println("END");
        }
        socket.close();
    }
}