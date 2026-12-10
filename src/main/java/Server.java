import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.*;

public class Server {

    private Socket socket = null;
    private ServerSocket server_socket = null;
//    private BufferedInputStream input = null;
//    private BufferedOutputStream output = null;
    private HttpSerializer http_serializer;

    public Server(int port, HttpSerializer http_serializer) {

        this.http_serializer = http_serializer;

        try {

            this.server_socket = new ServerSocket(port);
            System.out.println("Running the server..!");

        } catch (BindException be) {

            System.out.println("Address Exception Error Occured " + be);

        } catch (IOException e) {

            System.out.println(e);

        }
    }

    public void connect_client() throws IOException {

        try (ExecutorService execute_client = Executors.newFixedThreadPool(20)) {

            try {
                int i = 0;
                while (execute_client.isShutdown() == false) {

                    Socket socket = this.server_socket.accept();

                    execute_client.submit(() -> {
                        new ClientHandler(
                                socket,
                                http_serializer
                        ).run();
                    });

                }
            } catch (IOException e) {
                System.out.println(e);
            } finally {
                System.out.println("The Server is down !");
                execute_client.shutdown();
            }
        }

    }

    public static void main(String[] args) throws IOException {

        System.out.println("Server File...");

        HttpSerializer http_serializer = new HttpSerializer();

        Server server = new Server(8000, http_serializer);
        server.connect_client();

    }

}