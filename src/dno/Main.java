package dno;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java dno.Main server | client [REVERSE|CAESAR]");
            return;
        }

        try {
            if ("server".equalsIgnoreCase(args[0])) {
                new NetworkProtocol.Server().start();
            } else if ("client".equalsIgnoreCase(args[0])) {
                String encoder = args.length > 1 ? args[1] : "REVERSE";
                new NetworkProtocol.Client("localhost", encoder).runInteractive();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}