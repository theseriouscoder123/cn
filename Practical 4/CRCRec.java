
import java.io.*;
import java.net.*;

public class CRCRec {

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

    static String flip(String s, int pos) {
        char[] c = s.toCharArray();
        c[pos - 1] = (c[pos - 1] == '0') ? '1' : '0';
        return new String(c);
    }

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(9002);
        System.out.println("Waiting on TCP port 9002");

        while (true) {                                  // keep alive
            Socket socket = server.accept();
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String message = "", code;

            while ((code = in.readLine()) != null) {
                if (code.equals("END")) {
                    System.out.println("\nComplete message: " + message);
                    message = "";
                    continue;
                }
                String rem = remainder(code);
                System.out.println("\nReceived " + code + "  remainder=" + rem);

                String reply = "NO ERROR";
                if (!rem.equals("00000000")) {          // error detected
                    reply = "NAK, resend";
                    // correction: find the single bit that makes the remainder 0
                    for (int pos = 1; pos <= code.length(); pos++) {
                        if (remainder(flip(code, pos)).equals("00000000")) {
                            code = flip(code, pos);
                            reply = "CORRECTED BIT " + pos;
                            break;
                        }
                    }
                }
                System.out.println(reply);
                out.println(reply);

                if (!reply.startsWith("NAK"))
                    message += (char) Integer.parseInt(code.substring(0, 8), 2);
            }
            socket.close();
        }
    }
}