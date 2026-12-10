
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class PacketGenerator {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) throws Exception {

        if (args.length == 0) {
            System.out.println("Usage:");
            System.out.println("tcp-server");
            System.out.println("tcp-client <IP>");
            System.out.println("udp-server");
            System.out.println("udp-client <IP>");
            return;
        }

        switch (args[0]) {

            case "tcp-server":
                tcpServer();
                break;

            case "tcp-client":
                tcpClient(args[1]);
                break;

            case "udp-server":
                udpServer();
                break;

            case "udp-client":
                udpClient(args[1]);
                break;

            default:
                System.out.println("Invalid mode");
        }
    }

    // TCP SERVER
    static void tcpServer() throws Exception {

        ServerSocket ss = new ServerSocket(5000);

        System.out.println("TCP Server waiting...");

        Socket socket = ss.accept();

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        String msg;

        while ((msg = in.readLine()) != null) {
            System.out.println("TCP Received: " + msg);
        }

        socket.close();
        ss.close();
    }

    // TCP CLIENT
    static void tcpClient(String ip) throws Exception {

        Socket socket = new Socket(ip, 5000);

        PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true);

        System.out.println("Enter TCP messages:");

        while (sc.hasNextLine()) {
            String msg = sc.nextLine();
            out.println(msg);
        }

        socket.close();
    }

    // UDP SERVER
    static void udpServer() throws Exception {

        DatagramSocket socket = new DatagramSocket(5001);

        System.out.println("UDP Server waiting...");

        while (true) {

            byte[] buffer = new byte[1024];

            DatagramPacket packet = new DatagramPacket(
                    buffer, buffer.length);

            socket.receive(packet);

            String msg = new String(
                    packet.getData(), 0, packet.getLength());

            System.out.println("UDP Received: " + msg);
        }
    }

    // UDP CLIENT
    static void udpClient(String ip) throws Exception {

        DatagramSocket socket = new DatagramSocket();

        InetAddress address = InetAddress.getByName(ip);

        System.out.println("Enter UDP messages:");

        while (sc.hasNextLine()) {

            String msg = sc.nextLine();

            byte[] data = msg.getBytes();

            DatagramPacket packet = new DatagramPacket(
                    data, data.length, address, 5001);

            socket.send(packet);
        }

        socket.close();
    }
}
