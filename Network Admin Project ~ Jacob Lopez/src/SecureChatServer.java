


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
import java.util.*;

public class SecureChatServer {

    private static final int PORT = 8888;
    private static Map<String, ClientHandler> clients = Collections.synchronizedMap(new HashMap<>());

    public static void main(String[] args) throws Exception {
        SSLServerSocket serverSocket = createSSLServerSocket();
        System.out.println("Secure Chat Server running on port " + PORT);

        while (true) {
            SSLSocket socket = (SSLSocket) serverSocket.accept();
            ClientHandler handler = new ClientHandler(socket, clients);
            handler.start();
        }
    }

    private static SSLServerSocket createSSLServerSocket() throws Exception {
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(new FileInputStream("serverkeystore.jks"), "password".toCharArray());

        KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
        kmf.init(ks, "password".toCharArray());

        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(kmf.getKeyManagers(), null, null);

        SSLServerSocketFactory ssf = sc.getServerSocketFactory();
        return (SSLServerSocket) ssf.createServerSocket(PORT);
    }
}
