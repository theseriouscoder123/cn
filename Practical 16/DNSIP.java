import java.util.Scanner;
import java.net.InetAddress;

class DNSIP {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("1. Domain to IP");
        System.out.println("2. IP to Domain");
        System.out.println("3. Exit");
        int choice = 0;
        while (choice != 3) {
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1:
                    try {
                        System.out.print("Enter Domain name: ");
                        String name = sc.nextLine();
                        InetAddress address = InetAddress.getByName(name);
                        System.out.println("IP address of " + name + " is " + address.getHostAddress());

                    } catch (Exception e) {
                        System.out.println("Invalid Domain Name ");
                    }
                    break;

                case 2:
                    try {
                        System.out.println("Enter IP Address: ");
                        String address = sc.nextLine();
                        InetAddress inetAddress = InetAddress.getByName(address);
                        System.out.println("DNS of IP " + address + " is " + inetAddress.getCanonicalHostName());

                    } catch (Exception e) {
                        System.out.println("Invalid IP ");

                    }
                    break;
                case 3:
                    System.out.println("Goodbye");
                    break;
                default:
                    System.out.println("INVALID");
                    break;
            }
        }

    }
}