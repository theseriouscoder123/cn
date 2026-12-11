import java.io.*;
import java.net.*;

public class HammingRec {

    // HAMMING: even parity of all positions that parity bit p checks
    static int parity(int[] code, int p) {
        int sum = 0;
        for (int pos = 1; pos < code.length; pos++)
            if ((pos & p) != 0) sum += code[pos];
        return sum % 2;
    }

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(9001);
        System.out.println("Receiver waiting on TCP port 9001 (Ctrl+C to stop)");

        // KEEP ALIVE: after one sender leaves, wait for the next one
        while (true) {
            Socket socket = server.accept();
            System.out.println("\nSender connected");
            try {
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                String message = "";
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.equals("END")) {
                        System.out.println("\nComplete message: " + message);
                        message = "";
                        continue;
                    }

                    System.out.println("\nReceived: " + line);
                    int n = line.length();
                    int[] code = new int[n + 1];
                    for (int pos = 1; pos <= n; pos++) code[pos] = line.charAt(pos - 1) - '0';

                    // HAMMING Step 1: find the error (add up the parity checks that fail)
                    int error = 0;
                    for (int p = 1; p <= 8; p = p * 2)
                        if (parity(code, p) != 0) error += p;

                    // HAMMING Step 2: correct it by flipping that bit
                    String reply = "NO ERROR";
                    if (error > n) {
                        reply = "CANNOT CORRECT (more than 1 bit wrong)";
                    } else if (error > 0) {
                        code[error] = 1 - code[error];
                        reply = "CORRECTED BIT " + error;
                    }

                    // HAMMING Step 3: remove parity bits to get the data back
                    String data = "";
                    for (int pos = 1; pos <= n; pos++)
                        if (pos != 1 && pos != 2 && pos != 4 && pos != 8)
                            data += code[pos];

                    char ch = (char) Integer.parseInt(data, 2);
                    message += ch;
                    System.out.println(reply + "  data=" + data + "  char='" + ch + "'");
                    out.println(reply);
                }
            } catch (IOException e) {
                System.out.println("Connection lost: " + e.getMessage());
            }
            socket.close();
            System.out.println("Sender disconnected, waiting again");
        }
    }
}