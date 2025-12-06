


/**
 * 
 * @author Jacob
 *
 * @version 1.0 2025-11-24 Initial implementation
 *
 *
 * @since 1.0
 */
import javax.net.ssl.*;
import java.io.*;
import java.security.KeyStore;

public class SecureChatClient {

    public static void main(String[] args) throws Exception {

        SSLSocket socket = createSSLSocket("localhost", 8888);

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        BufferedReader console = new BufferedReader(
                new InputStreamReader(System.in));

        
        new Thread(() -> {
            try {
                String fromServer;
                while ((fromServer = in.readLine()) != null) {
                    System.out.println(fromServer);
                }
                System.out.println("Disconnected from server.");
            } catch (IOException e) {
                System.out.println("Connection closed.");
            }
        }).start();

       
        String line;
        while ((line = console.readLine()) != null) {
            out.println(line);
            if (line.trim().equals("/quit")) {
                break;
            }
        }

        socket.close();
        System.out.println("Client closed.");
    }

    private static SSLSocket createSSLSocket(String host, int port) throws Exception {
        KeyStore ts = KeyStore.getInstance("JKS");
        ts.load(new FileInputStream("clienttruststore.jks"), "password".toCharArray());

        TrustManagerFactory tmf = TrustManagerFactory.getInstance("SunX509");
        tmf.init(ts);

        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(null, tmf.getTrustManagers(), null);

        SSLSocketFactory ssf = sc.getSocketFactory();
        return (SSLSocket) ssf.createSocket(host, port);
    }
}