import java.io.*;
import java.net.*;
import java.util.Scanner;

public class StopSender {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket(args.length > 0 ? args[0] : "127.0.0.1", 9003);
        socket.setSoTimeout(2000);                  // wait 2 seconds for ACK
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        Scanner sc = new Scanner(System.in);
        int seq = 0;

        while (true) {                              // keep alive
            System.out.print("\nEnter message (or exit): ");
            String msg = sc.nextLine();
            if (msg.equals("exit")) break;

            for (int i = 0; i < msg.length(); i++) {
                while (true) {                      // repeat until ACK arrives
                    out.println(seq + "|" + msg.charAt(i));
                    System.out.println("Sent seq=" + seq + " data=" + msg.charAt(i));
                    try {
                        String ack = in.readLine();
                        if (ack == null) {
                            System.out.println("Receiver closed.");
                            return;
                        }
                        System.out.println("Got " + ack);
                        if (ack.equals("ACK " + (1 - seq))) break;
                    } catch (SocketTimeoutException e) {
                        System.out.println("Timeout, sending again");
                    }
                }
                seq = 1 - seq;                      // 0 -> 1 -> 0
            }
            out.println("END");
        }
        socket.close();
    }
}