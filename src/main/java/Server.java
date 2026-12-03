import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class Server {

    private Socket socket = null;
    private ServerSocket server_socket = null;
    private BufferedInputStream input = null;
    private HttpRequest http_request = null;
    private BufferedOutputStream output = null;
    private HttpResponse http_response;
    private HttpSerializer http_serializer;

    public Server(int port, HttpSerializer http_serializer) {

        this.http_request = new HttpRequest();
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

    public void connect_client() {

        int i = 0;
        while (true) {

            i += 1;
            ClientHandler client_handler = new ClientHandler(
                    this.socket, this.server_socket,
                    i, this.input,
                    this.output, this.http_request,
                    this.http_response, http_serializer
            );

            client_handler.handler();

        }

    }

    public static void main(String[] args) {

        System.out.println("Server File...");

        HttpSerializer http_serializer = new HttpSerializer();

        Server server = new Server(8000, http_serializer);
        server.connect_client();

    }

}