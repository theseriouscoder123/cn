import java.net.*;
import java.io.*;

public class CalcServer {
    public static void main(String[] args) {
        try (ServerSocket ss = new ServerSocket(5000); Socket s = ss.accept()) {
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            System.out.println("Server started on port 5000....");
            while (true) {
                int choice = in.readInt();
                switch (choice) {
                    case 1:
                        arithmeticCalc(in, out);
                        break;
                    case 2:
                        trignoCalc(in, out);
                        break;
                    case 3:
                        System.out.println("Client requested disconncet");
                        System.out.println("Client disconnected");
                        return;

                    default:
                        System.out.println("Invalid Choice");
                        break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void arithmeticCalc(DataInputStream in,
            DataOutputStream out) throws IOException {
        int num1 = in.readInt();
        int num2 = in.readInt();
        String op = in.readUTF();
        switch (op) {
            case "+":
                out.writeUTF("num1 + num2 = " + (num1 + num2));
                out.flush();
                break;
            case "-":
                out.writeUTF("num1 - num2 = " + (num1 - num2));
                out.flush();
                break;
            case "*":
                out.writeUTF("num1 * num2 = " + (num1 * num2));
                out.flush();
                break;
            case "/":
                out.writeUTF("num1 / num2 = " + (num1 / num2));
                out.flush();
                break;

            default:
                out.writeUTF("Invalid Opreator");
                break;
        }
    }

    private static void trignoCalc(DataInputStream in, DataOutputStream out) throws IOException {
        double angle = in.readDouble();
        String function = in.readUTF();
        double radians = Math.toRadians(angle);
        switch (function) {
            case "cos":
                out.writeUTF(function + angle + " = " + Math.cos(radians));
                out.flush();
                break;
            case "sin":
                out.writeUTF(function + angle + " = " + Math.sin(radians));
                out.flush();

                break;
            case "tan":
                out.writeUTF(function + angle + " = " + Math.tan(radians));
                out.flush();

                break;
            default:
                out.writeUTF("Invalid Function");
                out.flush();

                break;
        }
    }

}
