import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.net.*;

public class ClientHandler {

    private Socket socket;
    private ServerSocket server_socket;
    private int client_number;
    private BufferedInputStream input;
    private BufferedOutputStream output;
    private HttpRequest http_request;
    private HttpResponse http_response;
    private HttpSerializer http_serializer;

    public ClientHandler(
            Socket socket, ServerSocket server_socket,
            int client_number, BufferedInputStream input,
            BufferedOutputStream output, HttpRequest http_request,
            HttpResponse http_response, HttpSerializer http_serializer
    ) {

        this.socket = socket;
        this.server_socket = server_socket;
        this.client_number = client_number;
        this.input = input;
        this.output = output;
        this.http_request = http_request;
        this.http_response = http_response;
        this.http_serializer = http_serializer;

    }

    public void handler() {

        try {

            // accept() method waits for a client to connect , it blocks until a client is connected!
            this.socket = this.server_socket.accept();
            System.out.println("The " + this.client_number + " Client Connected..!");

            this.input = new BufferedInputStream(socket.getInputStream());

            HttpParser http_parser = new HttpParser(http_request, input);
            System.out.println(http_parser.request_line_parser());

            System.out.println(http_parser.headers_parser());

            System.out.println(http_parser.body_parser());

            try {

                output = new BufferedOutputStream(socket.getOutputStream());

                http_response = new HttpResponse();

                byte[] response = http_serializer.serializer(http_response);

                output.write(response);

                output.flush();

            } catch (UnknownHostException h) {

                System.out.println("Unknown Host Exception Occured " + h.getMessage());

            } catch (IOException e) {

                System.out.println("I/O Exception Error Occured " + e.getMessage());

            }

            System.out.println("Closing connection");

            try {

                output.flush();
                input.close();
                socket.close();

            } catch (IOException io) {

                System.out.println("I/O Exception Error Occured " + io.getMessage());

            }

        } catch (SocketTimeoutException s) {

            System.out.println("I/O Exception Error Occured " + s.getMessage());

        } catch (ConnectException ce) {

            System.out.println("The Connection has be refused when trying to connect " + ce);

        } catch (IOException e) {

            System.out.println("Timed out Socket Exception " + e.getMessage());

        }

    }

    public static void main(String[] args) {

        System.out.println("Client Handling Class just RIGHT HERE !");

    }

}
