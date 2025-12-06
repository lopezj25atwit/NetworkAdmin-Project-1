


/**
 * 
 * @author Jacob
 *
 * @version 1.0 2025-11-24 Initial implementation
 *
 *
 * @since 1.0
 */
import javax.net.ssl.SSLSocket;
import java.io.*;
import java.util.*;

public class ClientHandler extends Thread {
    private SSLSocket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Map<String, ClientHandler> clients;
    private String username;

    public ClientHandler(SSLSocket socket, Map<String, ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
    }

    public void sendMessage(String msg) {
        out.println(msg);
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println("Welcome to Secure Chat. LOGIN <user> <pass>");

            while (true) {
                String line = in.readLine();
                if (line == null) break;

                if (line.startsWith("LOGIN")) {
                    String[] p = line.split(" ");
                    String u = p[1];
                    String pwd = p[2];

                    if (PasswordUtil.verify(u, pwd)) {
                        username = u;
                        clients.put(username, this);
                        out.println("LOGIN OK");
                        broadcast(username + " joined the chat.");
                        break;
                    } else {
                        out.println("LOGIN FAILED");
                    }
                }
            }
            
            

            String msg;
            
           
            
            
            while ((msg = in.readLine()) != null) {
            if (msg.equalsIgnoreCase("/list")) {
            StringBuilder sb = new StringBuilder("Users online: ");

            synchronized (clients) {
                for (String user : clients.keySet()) {
                    sb.append(user).append(" ");
                }
            }

            out.println(sb.toString().trim());
            continue;
        }      
                if (msg.startsWith("/msg")) {
                    String[] p = msg.split(" ", 3);
                    String target = p[1];
                    String body = p[2];
                    if (clients.containsKey(target)) {
                        clients.get(target).sendMessage("[PM from " + username + "] " + body);
                    }
                } else {
                    broadcast(username + ": " + msg);
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            if (username != null) {
                clients.remove(username);
                broadcast(username + " left the chat.");
            }
        }
    }

    private void broadcast(String msg) {
        synchronized (clients) {
            for (ClientHandler ch : clients.values()) {
                ch.sendMessage(msg);
            }
        }
    }
}
