
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class UDPFileTransfer {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("1. Send File");
        System.out.println("2. Receive File");
        System.out.print("Enter choice: ");

        int choice = sc.nextInt();
        sc.nextLine();

        DatagramSocket socket = new DatagramSocket(5000);

        if (choice == 1) {

            System.out.print("Enter receiver IP: ");
            String ip = sc.nextLine();

            System.out.print("Enter file path: ");
            String path = sc.nextLine();

            File file = new File(path);

            if (!file.isFile()) {
                System.out.println("File not found!");
                socket.close();
                return;
            }

            InetAddress address = InetAddress.getByName(ip);

            // Send filename first
            byte[] name = file.getName().getBytes();

            DatagramPacket namePacket = new DatagramPacket(
                    name, name.length, address, 5000);

            socket.send(namePacket);

            // Send file data in chunks
            FileInputStream fis = new FileInputStream(file);

            byte[] buffer = new byte[1024];
            int count;

            while ((count = fis.read(buffer)) != -1) {

                DatagramPacket packet = new DatagramPacket(
                        buffer, count, address, 5000);

                socket.send(packet);
            }

            fis.close();

            System.out.println("File sent successfully!");
        }

        else if (choice == 2) {

            System.out.println("Waiting for file...");

            // Receive filename
            byte[] nameBuffer = new byte[1024];

            DatagramPacket namePacket = new DatagramPacket(
                    nameBuffer, nameBuffer.length);

            socket.receive(namePacket);

            String fileName = new String(
                    namePacket.getData(), 0, namePacket.getLength());

            fileName = new File(fileName).getName();

            FileOutputStream fos = new FileOutputStream(
                    "received_" + fileName);

            System.out.println("Receiving: " + fileName);

            // Receive file data
            socket.setSoTimeout(3000);

            try {

                while (true) {

                    byte[] buffer = new byte[1024];

                    DatagramPacket packet = new DatagramPacket(
                            buffer, buffer.length);

                    socket.receive(packet);

                    fos.write(packet.getData(), 0,
                            packet.getLength());
                }

            } catch (SocketTimeoutException e) {

                fos.close();

                System.out.println("File received successfully!");
            }
        }

        socket.close();
    }
}
