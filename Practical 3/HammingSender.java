import java.io.*;
import java.net.*;
import java.util.Scanner;

public class HammingSender {
    // HAMMING: even parity of all positions that parity bit p checks
    static int parity(int[] code, int p) {
        int sum = 0;
        for (int pos = 1; pos < code.length; pos++)
            if ((pos & p) != 0) sum += code[pos];
        return sum % 2;
    }
    // HAMMING: build the codeword
    static String encode(String data) {
        int n = data.length() + 4;          // 4 parity bits
        int[] code = new int[n + 1];        // index 0 is not used
        // Step 1: put data bits everywhere except positions 1, 2, 4, 8
        int d = 0;
        for (int pos = 1; pos <= n; pos++)
            if (pos != 1 && pos != 2 && pos != 4 && pos != 8)
                code[pos] = data.charAt(d++) - '0';
        // Step 2: calculate the parity bits
        for (int p = 1; p <= 8; p = p * 2)
            code[p] = parity(code, p);
        String result = "";
        for (int pos = 1; pos <= n; pos++) result += code[pos];
        return result;
    }

    public static void main(String[] args) throws Exception {
        String ip = args.length > 0 ? args[0] : "127.0.0.1";
        Scanner sc = new Scanner(System.in);

        Socket socket = new Socket(ip, 9001);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // KEEP ALIVE: same connection is used until you type exit
        while (true) {
            System.out.print("\nEnter message (or exit): ");
            String msg = sc.nextLine();
            if (msg.equals("exit")) break;
            System.out.print("ASCII size (7 or 8): ");
            int bits = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Frame number to corrupt (0 = none): ");
            int badFrame = Integer.parseInt(sc.nextLine().trim());
            int badBit = 0;
            if (badFrame > 0) {
                System.out.print("Bit position to flip (1-" + (bits + 4) + "): ");
                badBit = Integer.parseInt(sc.nextLine().trim());
            }

            for (int i = 0; i < msg.length(); i++) {
                // character -> 7 or 8 bit binary
                String data = Integer.toBinaryString(msg.charAt(i));
                while (data.length() < bits) data = "0" + data;

                String code = encode(data);
                System.out.println("\nChar '" + msg.charAt(i) + "'  data=" + data + "  codeword=" + code);

                // add an error on purpose
                if (i + 1 == badFrame) {
                    char[] c = code.toCharArray();
                    c[badBit - 1] = (c[badBit - 1] == '0') ? '1' : '0';
                    code = new String(c);
                    System.out.println("Error added at bit " + badBit + ", sending " + code);
                }

                out.println(code);
                String reply = in.readLine();
                if (reply == null) {
                    System.out.println("Receiver closed the connection.");
                    socket.close();
                    return;
                }
                System.out.println("Receiver: " + reply);
            }
            out.println("END");     // tells the receiver the message is complete
        }
        socket.close();
    }
}