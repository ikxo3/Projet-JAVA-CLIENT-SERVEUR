package dno;

import dno.DNOExceptions.*;
import dno.DistinguishedNameObjectFactory.PublicView;
import dno.DistinguishedNameObjectFactory.DistinguishedNameObjectList;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class NetworkProtocol {

    public static final int SERVER_PORT = 5555;
    public static final String SEP = "|";

    private NetworkProtocol() {}

    // ==========================================================
    //                     SERVEUR
    // ==========================================================
    public static class Server {
        private final Map<String, Meta> metadata = new ConcurrentHashMap<>();
        private final Map<String, PrintWriter> clients = new ConcurrentHashMap<>();
        // Associe chaque connexion à un nom d'utilisateur pour vérifier l'identité
        private final Map<PrintWriter, String> sessions = new ConcurrentHashMap<>();

        public static final class Meta {
            public final String name;
            public final String owner;
            public final String type;
            public Meta(String name, String owner, String type) {
                this.name = name; this.owner = owner; this.type = type;
            }
        }

        public void start() throws IOException {
            ServerSocket ss = new ServerSocket(SERVER_PORT);
            System.out.println("********************************");
            System.out.println("*          SERVER              *");
            System.out.println("********************************");
            System.out.println("[SERVER] Ecoute sur le port " + SERVER_PORT);

            ExecutorService pool = Executors.newCachedThreadPool();
            while (true) {
                Socket s = ss.accept();
                pool.submit(() -> handleConnection(s));
            }
        }

        private void handleConnection(Socket s) {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                 PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()), true)) {
                String line;
                while ((line = in.readLine()) != null) {
                    String[] p = line.split("\\|", -1);
                    String cmd = p[0];

                    if ("CONNECT".equals(cmd)) {
                        String user = p[1];
                        clients.put(user, out);
                        sessions.put(out, user);
                        System.out.println("<SERVER> Registered client " + user);
                        out.println("<SERVER> Registered client " + user);
                    }
                    else if ("ADD".equals(cmd) || "FILE".equals(cmd)) {
                        String name = p[2]; // Le vrai nom de l'objet
                        String owner = p[4];
                        // Vérifier que l'utilisateur est bien celui qu'il prétend être
                        if (!owner.equals(sessions.get(out))) {
                            out.println("<SERVER> Security failed: not your identity.");
                            continue;
                        }
                        String code = p[3], type = p.length > 5 ? p[5] : "UNKNOWN";
                        metadata.put(code, new Meta(name, owner, type));
                        System.out.println("<SERVER> " + (cmd.equals("ADD") ? "Added String" : "Added File") + " code " + code + " for " + owner);
                        out.println("<SERVER> " + (cmd.equals("ADD") ? "String" : "File") + " added with code " + code);
                    }
                    else if ("LIST".equals(cmd)) {
                        System.out.println("<SERVER> List Received");
                        out.println("<SERVER> List Received");
                        for (int i = 2; i < p.length; i++) {
                            String[] t = p[i].split(",");
                            // Format attendu : name,owner,code,type
                            if (t.length >= 4) metadata.put(t[2], new Meta(t[0], t[1], t[3]));
                        }
                    }
                    else if ("DISPLAY".equals(cmd)) {
                        System.out.println("display list server");
                        System.out.println("<SERVER>  list: ");

                        // Construire le texte pour l'affichage côté client
                        StringBuilder displayText = new StringBuilder("\n<SERVER> list:\n");

                        metadata.forEach((code, m) -> {
                            // Préparer le texte pour le client
                            displayText.append("  ************\n");
                            displayText.append("     ").append(m.name).append("\n");
                            displayText.append("  ************\n");
                            displayText.append("  ").append(code).append("\n");
                        });

                        // Envoyer le texte formaté au client pour l'afficher sur son écran
                        out.println(displayText.toString());
                    }
                    else if ("GET".equals(cmd)) {
                        String code = p[1], owner = p[2], requester = p[3];
                        // Vérifier l'identité du demandeur
                        if (!requester.equals(sessions.get(out))) {
                            out.println("<SERVER> Security failed: not your identity.");
                            continue;
                        }
                        Meta m = metadata.get(code);
                        if (m == null || !m.owner.equals(owner)) {
                            System.out.println("<SERVER> Security failed");
                            out.println("<SERVER> Security failed");
                        } else {
                            System.out.println("<SERVER> Security suceded, waiting object from " + owner + " to " + requester + " with code " + code);
                            out.println("<SERVER> Security suceded, waiting object from " + owner + " to " + requester + " with code " + code);
                            PrintWriter ownerOut = clients.get(m.owner);
                            if (ownerOut != null) {
                                ownerOut.println("<REQUEST_OBJ>" + SEP + code + SEP + requester);
                            } else {
                                out.println("<SERVER> Owner is disconnected.");
                            }
                        }
                    }
                    else if ("SEND_OBJECT".equals(cmd)) {
                        String code = p[1], owner = p[2], dest = p[3], type = p[4], payload = p[5];
                        // Vérifier que c'est bien le propriétaire qui envoie l'objet
                        if (!owner.equals(sessions.get(out))) {
                            out.println("<SERVER> Security failed: object owner is not you.");
                            continue;
                        }
                        PrintWriter destOut = clients.get(dest);
                        if (destOut != null) {
                            String objType = type.split(":")[0];
                            System.out.println("<SERVER> - Received " + objType + "Object: " + payload);
                            destOut.println("<OBJECT>" + SEP + owner + SEP + code + SEP + type + SEP + payload);
                        }
                    }
                    else if ("PRIVATE".equals(cmd)) {
                        String from = p[1], dest = p[2], msg = p[3];
                        // Vérifier que l'expéditeur est bien celui qui est connecté
                        if (!from.equals(sessions.get(out))) {
                            out.println("<SERVER> Security failed: not your identity.");
                            continue;
                        }
                        PrintWriter destOut = clients.get(dest);
                        if (destOut != null) {
                            System.out.println("<SERVER> Message (" + msg + ") sent to " + dest);
                            destOut.println("<PRIVATE>" + SEP + from + SEP + msg);
                        } else {
                            out.println("<SERVER> Destinataire introuvable");
                        }
                    }
                    else if ("DEL".equals(cmd)) {
                        String owner = p[1], code = p[2];
                        // Vérifier l'identité avant suppression
                        if (!owner.equals(sessions.get(out))) {
                            out.println("<SERVER> Security failed: not your identity.");
                            continue;
                        }
                        metadata.remove(code);
                        System.out.println("<SERVER> Deleted code " + code + " for " + owner);
                        out.println("<SERVER> Deleted code " + code);
                    }
                }
            } catch (IOException e) {
                // Déconnexion silencieuse
            }
        }
    }

    // ==========================================================
    //                     CLIENT
    // ==========================================================
    public static class Client {
        private final BufferedReader in;
        private final PrintWriter out;
        private final DistinguishedNameObjectList list;
        private final Scanner sc = new Scanner(System.in);
        private String currentUsername = null;
        private String downloadDir = "downloads";

        public Client(String host, String encoderName) throws IOException {
            Socket socket = new Socket(host, SERVER_PORT);
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
            this.list = DistinguishedNameObjectFactory.getInstance().newList();
            Encoder enc = "HASH".equalsIgnoreCase(encoderName)
                    ? new Encoder.RandomNumericEncoder()
                    : new Encoder.RandomNumericEncoder2();

            DistinguishedNameObjectFactory.getInstance().setEncoder(enc);

            Thread listener = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) handleServerMessage(line);
                } catch (IOException e) { /* ignore */ }
            });
            listener.setDaemon(true);
            listener.start();
        }

        private void handleServerMessage(String line) {
            if (line.startsWith("<PRIVATE>")) {
                String[] p = line.split("\\|", -1);
                String from = p[1], msg = p[2];
                System.out.println("\n<CLIENT> " + msg + " #" + from);
            }
            else if (line.startsWith("<REQUEST_OBJ>")) {
                String[] p = line.split("\\|", -1);
                String code = p[1], requester = p[2];
                for (PublicView v : list.toPublicViews()) {
                    if (v.code.equals(code)) {
                        String payload = v.type.startsWith("FILE:")
                                ? Base64.getEncoder().encodeToString((byte[]) v.content)
                                : (String) v.content;
                        out.println("SEND_OBJECT" + SEP + code + SEP + v.owner + SEP + requester
                                + SEP + v.type + SEP + payload);
                        break;
                    }
                }
            }
            else if (line.startsWith("<OBJECT>")) {
                String[] p = line.split("\\|", -1);
                String owner = p[1], code = p[2], type = p[3], payload = p[4];

                System.out.println("\n<CLIENT> Received from " + owner + " (Code: " + code + ")");

                if (type.startsWith("FILE:")) {
                    try {
                        String fileName = type.substring(5);
                        byte[] data = Base64.getDecoder().decode(payload);
                        Path target = Paths.get(downloadDir, fileName);
                        Files.createDirectories(target.getParent());
                        Files.write(target, data);
                        System.out.println("File saved in: " + target.toAbsolutePath());
                    } catch (IOException e) {
                        System.out.println("Erreur sauvegarde: " + e.getMessage());
                    }
                } else {
                    System.out.println("Content: " + payload);
                }
            }
            else {
                System.out.println("\n" + line);
            }
        }

        public void runInteractive() {
            System.out.println("****************************");
            System.out.println("*          CLIENT          *");
            System.out.println("****************************");

            while (true) {
                System.out.print("\n> ");
                String cmd = sc.nextLine().trim().toUpperCase();
                if (cmd.isEmpty()) continue;
                if (cmd.equals("QUIT")) break;

                if (currentUsername == null && !cmd.equals("CONNECT")) {
                    System.out.println("Veuillez d'abord vous connecter avec CONNECT.");
                    continue;
                }

                switch (cmd) {
                    case "CONNECT":
                        System.out.println("CONNECT");
                        System.out.println("Connexion in progress ...");
                        System.out.print("Name:\n");
                        String name = sc.nextLine().trim();
                        out.println("CONNECT" + SEP + name);
                        this.currentUsername = name;
                        this.downloadDir = "downloads/" + name;
                        break;
                    case "ADD":
                        System.out.println("ADD");
                        System.out.print("Name:\n");
                        String nameAdd = sc.nextLine().trim();
                        System.out.print("Information:\n");
                        String info = sc.nextLine().trim();
                        try {
                            DistinguishedNameObjectFactory.getInstance().addStringObject(list, nameAdd, info, currentUsername);
                            PublicView v = list.toPublicViews().get(list.size() - 1);
                            out.println("ADD" + SEP + currentUsername + SEP + v.name + SEP + v.code + SEP + v.owner + SEP + "STRING");
                        } catch (DNOException e) { System.out.println("Erreur: " + e.getMessage()); }
                        break;
                    case "FILE":
                        System.out.println("FILE");
                        System.out.print("Name:\n");
                        String nameFile = sc.nextLine().trim();
                        System.out.print("File:\n");
                        String path = sc.nextLine().trim();
                        try {
                            byte[] data = Files.readAllBytes(Paths.get(path));
                            DistinguishedNameObjectFactory.getInstance().addFileObject(list, nameFile, Paths.get(path).getFileName().toString(), data, currentUsername);
                            PublicView v = list.toPublicViews().get(list.size() - 1);
                            out.println("FILE" + SEP + currentUsername + SEP + v.name + SEP + v.code + SEP + v.owner + SEP + v.type);
                            System.out.println("<CLIENT> file added to list.");
                        } catch (Exception e) {
                            System.out.println("Erreur lecture fichier: " + e.getMessage());
                        }
                        break;
                    case "LIST":
                        StringBuilder sb = new StringBuilder("LIST").append(SEP).append(currentUsername);
                        for (PublicView v : list.toPublicViews()) {
                            // Format : name,owner,code,type
                            sb.append(SEP).append(v.name).append(',').append(v.owner).append(',').append(v.code).append(',').append(v.type);
                        }
                        out.println(sb.toString());
                        break;
                    case "DISPLAY":
                        out.println("DISPLAY");
                        break;
                    case "GET":
                        System.out.println("GET");
                        System.out.print("Code:\n");
                        String codeGet = sc.nextLine().trim();
                        System.out.print("From:\n");
                        String fromGet = sc.nextLine().trim();
                        out.println("GET" + SEP + codeGet + SEP + fromGet + SEP + currentUsername);
                        break;
                    case "PRIVATE":
                        System.out.println("PRIVATE");
                        System.out.print("Message:\n");
                        String msg = sc.nextLine().trim();
                        System.out.print("To:\n");
                        String to = sc.nextLine().trim();
                        out.println("PRIVATE" + SEP + currentUsername + SEP + to + SEP + msg);
                        break;
                    case "DEL":
                        System.out.println("DEL");
                        System.out.print("Code:\n");
                        String codeDel = sc.nextLine().trim();
                        boolean removed = false;
                        for (int i = 0; i < list.size(); i++) {
                            if (list.toPublicViews().get(i).code.equals(codeDel)) {
                                list.remove(i);
                                removed = true;
                                break;
                            }
                        }
                        if (removed) {
                            out.println("DEL" + SEP + currentUsername + SEP + codeDel);
                            System.out.println("<CLIENT> Deleted code " + codeDel);
                        } else {
                            System.out.println("Code introuvable.");
                        }
                        break;
                    default:
                        System.out.println("Commande inconnue.");
                }
            }
        }
    }
}