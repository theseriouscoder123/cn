import java.io.*;
import java.net.*;
import java.util.Scanner;

public class GoBackSender {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket(args.length > 0 ? args[0] : "127.0.0.1", 9004);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        Scanner sc = new Scanner(System.in);

        String data = "";               // all characters typed so far
        int base = 0, next = 0;         // oldest unACKed frame, next frame to send
        long timer = 0;

        while (true) {                  // keep alive
            System.out.print("\nEnter message (or exit): ");
            String msg = sc.nextLine();
            if (msg.equals("exit")) break;
            data += msg;

            while (base < data.length()) {
                // send frames while the window (size 4) has space
                while (next < data.length() && next < base + 4) {
                    if (base == next) timer = System.currentTimeMillis();
                    out.println((next % 8) + "|" + data.charAt(next));
                    System.out.println("Sent seq=" + (next % 8) + " data=" + data.charAt(next));
                    next++;
                }
                try {
                    long left = timer + 2000 - System.currentTimeMillis();
                    socket.setSoTimeout((int) Math.max(1, left));
                    String reply = in.readLine();
                    if (reply == null) {
                        System.out.println("Receiver closed.");
                        return;
                    }
                    int ack = Integer.parseInt(reply.substring(4));
                    int count = (ack - base % 8 + 8) % 8;   // frames this ACK confirms
                    if (count >= 1 && count <= next - base) {
                        base += count;                      // slide the window
                        timer = System.currentTimeMillis();
                        System.out.println("Got " + reply);
                    } else {
                        System.out.println("Got duplicate " + reply);
                    }
                } catch (SocketTimeoutException e) {
                    System.out.println("Timeout, going back to seq=" + (base % 8));
                    timer = System.currentTimeMillis();
                    for (int i = base; i < next; i++) {     // resend whole window
                        out.println((i % 8) + "|" + data.charAt(i));
                        System.out.println("Resent seq=" + (i % 8) + " data=" + data.charAt(i));
                    }
                }
            }
            out.println("END");
        }
        socket.close();
    }
}