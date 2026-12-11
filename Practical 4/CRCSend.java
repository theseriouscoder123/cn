import java.io.*;
import java.net.*;
import java.util.Scanner;

public class CRCSend {

    // CRC: XOR division by x^8+x^2+x+1, returns the 8 bit remainder
    static String remainder(String bits) {
        String g = "100000111";
        char[] r = bits.toCharArray();
        for (int i = 0; i <= r.length - 9; i++)
            if (r[i] == '1')
                for (int j = 0; j < 9; j++)
                    r[i + j] = (r[i + j] == g.charAt(j)) ? '0' : '1';
        return new String(r, r.length - 8, 8);
    }

    // add an error: flip the bit at position pos (1 = leftmost)
    static String flip(String s, int pos) {
        char[] c = s.toCharArray();
        c[pos - 1] = (c[pos - 1] == '0') ? '1' : '0';
        return new String(c);
    }

    public static void main(String[] args) throws Exception {
        Socket socket = new Socket(args.length > 0 ? args[0] : "127.0.0.1", 9002);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        Scanner sc = new Scanner(System.in);

        while (true) { // keep alive
            System.out.print("\nEnter message (or exit): ");
            String msg = sc.nextLine();
            if (msg.equals("exit"))
                break;

            System.out.print("Frame number to corrupt (0 = none): ");
            int badFrame = Integer.parseInt(sc.nextLine().trim());
            int bit1 = 0, bit2 = 0;
            if (badFrame > 0) {
                System.out.print("First bit to flip (1-16): ");
                bit1 = Integer.parseInt(sc.nextLine().trim());
                System.out.print("Second bit to flip (0 = none): ");
                bit2 = Integer.parseInt(sc.nextLine().trim());
            }

            for (int i = 0; i < msg.length(); i++) {
                String data = Integer.toBinaryString(msg.charAt(i));
                while (data.length() < 8)
                    data = "0" + data;

                // codeword = data + CRC of (data followed by 8 zeros)
                String code = data + remainder(data + "00000000");
                System.out.println("\nChar '" + msg.charAt(i) + "'  codeword=" + code);

                String frame = code;
                if (i + 1 == badFrame) {
                    frame = flip(frame, bit1);
                    if (bit2 > 0)
                        frame = flip(frame, bit2);
                    System.out.println("Error added, sending " + frame);
                }

                while (true) {
                    out.println(frame);
                    String reply = in.readLine();
                    if (reply == null) {
                        System.out.println("Receiver closed.");
                        return;
                    }
                    System.out.println("Receiver: " + reply);
                    if (!reply.startsWith("NAK"))
                        break;
                    frame = code; // resend the correct codeword
                }
            }
            out.println("END");
        }
        socket.close();
    }
}