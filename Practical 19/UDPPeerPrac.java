import java.net.*;
import java.util.Scanner;
import java.io.*;

class UDPPeerPrac {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter name: ");
        String name = sc.nextLine();
        System.out.println("Enter Port: ");
        int port = sc.nextInt();
        sc.nextLine();
        DatagramSocket socket = new DatagramSocket(port);
        System.out.println("Enter peer port: ");
        int peerPort = sc.nextInt();
        sc.nextLine();
        System.out.println("Enter peer IP: ");
        String peerIP = sc.nextLine();
        InetAddress address = InetAddress.getByName(peerIP);
        Thread t = new Thread(() -> {
            try {
                while (true) {
                    byte[] buffer = new byte[1024];
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    String data = new String(packet.getData(), 0, packet.getLength());
                    System.out.println(data);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        t.start();
        while (true) {
            System.out.println("Enter Message: ");
            String msg = sc.nextLine();
            String data = name + " : " + msg;
            byte[] buf = data.getBytes();
            DatagramPacket packet = new DatagramPacket(buf, buf.length, address, peerPort);
            socket.send(packet);
        }
    }
}