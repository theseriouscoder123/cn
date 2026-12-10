import java.net.*;
import java.util.Scanner;

public class UDPPeer {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        System.out.print("Enter your port: ");
        int myPort = sc.nextInt();

        System.out.print("Enter peer port: ");
        int peerPort = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter peer IP: ");
        String peerIP = sc.nextLine();

        DatagramSocket socket = new DatagramSocket(myPort);

        InetAddress address = InetAddress.getByName(peerIP);

        System.out.println("Connected to UDP Chat!");

        // Receive messages
        Thread receive = new Thread(() -> {

            try {
                while (true) {

                    byte[] buffer = new byte[1024];

                    DatagramPacket packet = new DatagramPacket(
                            buffer, buffer.length);

                    socket.receive(packet);

                    String msg = new String(
                            packet.getData(), 0, packet.getLength());

                    System.out.println("\n" + msg);
                }

            } catch (Exception e) {
                System.out.println("Receiving stopped");
            }
        });

        receive.start();

        // Send messages
        while (true) {

            String msg = sc.nextLine();

            String message = name + ": " + msg;

            byte[] data = message.getBytes();

            DatagramPacket packet = new DatagramPacket(
                    data, data.length, address, peerPort);

            socket.send(packet);
        }
    }
}
