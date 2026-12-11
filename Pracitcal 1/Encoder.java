import java.io.*;
import java.util.*;

public class Encoder {
    public static void main(String[] args) {
        //use the below functions take input as a string of 0s and 1s, and return the encoded string of 0s and 1s
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter the binary string: ");
        String input = sc.nextLine();
        System.out.println("Unipolar: " + unipolar(input));
        System.out.println("NRZ-L: " + nrzL(input));
        System.out.println("NRZ-I: " + new Encoder().nrzI(input));
        System.out.println("AMI: " + ami(input));
        System.out.println("Manchester: " + manchester(input));
        System.out.println("Differential Manchester: " + new Encoder().diffManchester(input));
    }

    private static String unipolar(String ip) {
        String ans = "";
        for (int i = 0; i < ip.length(); i++) {
            if (ip.charAt(i) == '0') {
                ans += " 0 ";
            } else {
                ans += " + ";
            }
        }
        return ans;
    }

    private static String nrzL(String ip) {
        String ans = "";
        for (int i = 0; i < ip.length(); i++) {
            if (ip.charAt(i) == '0') {
                ans += " + ";
            } else {
                ans += " - ";
            }
        }
        return ans;
    }

    private String nrzI(String ip) {
        int mode = 0;
        String ans = "";
        for (int i = 0; i < ip.length(); i++) {
            if (ip.charAt(i) == '0') {
                if (mode == 0) {
                    ans += " - ";
                } else {
                    ans += " + ";
                }
            } else {
                mode = mode == 0 ? 1 : 0;
                if (mode == 0) {
                    ans += " - ";
                } else {
                    ans += " + ";
                }
            }

        }
        return ans;
    }

    private static String ami(String ip) {
        boolean mode = false;
        String ans = "";
        for (int i = 0; i < ip.length(); i++) {
            if (ip.charAt(i) == '0') {
                ans += " 0 ";
            } else {
                mode = !mode;
                if (mode) {
                    ans += " + ";
                } else {
                    ans += " - ";
                }
            }
        }
        return ans;
    }

    private static String manchester(String ip) {
        String zero = " -+ ";
        String one = " +- ";
        String ans = "";
        for (int i = 0; i < ip.length(); i++) {
            if (ip.charAt(i) == '0') {
                ans += zero;
            } else {
                ans += one;
            }
        }
        return ans;
    }
    private String diffManchester(String ip) {
        String ans = "";
        boolean mode = false;
        for (int i = 0; i < ip.length(); i++) {
            if (ip.charAt(i) == '0') {
                if (mode) {
                    ans += " +- ";
                } else {
                    ans += " -+ ";
                }
            } else {
                mode = !mode;
                if (mode) {
                    ans += " +- ";
                } else {
                    ans += " -+ ";
                }
            }
        }
        return ans;
    }
}
