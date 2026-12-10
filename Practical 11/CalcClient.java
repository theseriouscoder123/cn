import java.net.*;
import java.io.*;
import java.util.Scanner;

public class CalcClient {
    public static void main(String[] args) {
        try (Socket s = new Socket("127.0.0.1", 5000);) {
            System.out.println("Client connected to server!");
            DataInputStream in = new DataInputStream(s.getInputStream());
            DataOutputStream out = new DataOutputStream(s.getOutputStream());
            System.out.println("1. Arithmetic Calculator");
            System.out.println("2. Trignometric Calculator");
            System.out.println("3. Exit Calculator");
            int choice = 0;
            Scanner sc = new Scanner(System.in);
            while (true) {
                System.out.println("Enter Choice: ");
                choice = sc.nextInt();
                out.writeInt(choice);
                switch (choice) {
                    case 1:
                        System.out.println("Enter number 1: ");
                        int a = sc.nextInt();
                        System.out.println("Enter number 2: ");
                        int b = sc.nextInt();
                        System.out.println("Enter operator: ");
                        String op = sc.next();
                        out.writeInt(a);
                        out.writeInt(b);
                        out.writeUTF(op);
                        String result1 = in.readUTF();
                        System.out.println("Result: " + result1);
                        break;
                    case 2:
                        System.out.println("Enter angle in degrees: ");
                        double angle = sc.nextDouble();
                        out.writeDouble(angle);
                        System.out.println("Enter trignometric function (sin, cos, tan): ");
                        String func = sc.next();
                        out.writeUTF(func);
                        String result = in.readUTF();
                        System.out.println("Result: " + result);
                        break;
                    case 3:
                        System.out.println("Closing Connection! ");
                        return;
                    default:
                        System.out.println("Invalid Choice!");
                        break;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
