import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {

    private Socket socket;
    private BufferedInputStream input;
    private BufferedOutputStream output;
    private HttpRequest http_request;
    private HttpResponse http_response;
    private HttpSerializer http_serializer;

    public ClientHandler(
        Socket socket,
        HttpSerializer http_serializer
    ) {

        this.socket = socket;
        this.input = null;
        this.output = null;
        this.http_request = new HttpRequest();
        this.http_response = new HttpResponse();
        this.http_serializer = http_serializer;

    }

    public void exception_handler(
            BufferedOutputStream output,
            HttpResponse http_response,
            String STATUS_CODE,
            String REASON_PHRASE,
            String ERROR,
            String MESSAGE
    ) {

        try {

            http_response.setStatus("HTTP/1.1", STATUS_CODE, REASON_PHRASE);
            http_response.setHeaders("Content-Type", "application/json");
            http_response.setHeaders("Connection", "close");
            http_response.setBody("{\n" +
                    "  \"error\": " + ERROR + ",\n" +
                    "  \"message\": "+ MESSAGE + "\n" +
                    "}");

            byte[] response = http_serializer.serializer(http_response);

            output.write(response);

            output.flush();

        } catch (UnknownHostException h) {

            System.out.println("Unknown Host Exception Occured " + h.getMessage());

        } catch (IOException i) {

            System.out.println("I/O Exception Error Occured " + i.getMessage());

        }

    }

    @Override
    public void run() {

        try {

            System.out.println("The " + Thread.currentThread().getName().charAt(Thread.currentThread().getName().length() - 1) + " Client is Connected..!");

            this.input = new BufferedInputStream(socket.getInputStream());
            this.output = new BufferedOutputStream(socket.getOutputStream());

            HttpParser http_parser = new HttpParser(this.http_request, this.input);

            try {

                System.out.println(http_parser.request_line_parser() + " ---This is from Client " + Thread.currentThread().getId());

                System.out.println(http_parser.headers_parser());

                System.out.println(http_parser.body_parser());

                http_response = new HttpResponse();

                http_response.setBody(http_request.getBody());

                byte[] response = http_serializer.serializer(http_response);

                Thread.sleep(11000);

                output.write(response);

                output.flush();

                http_response.setBody("");

            } catch (IOException e) {

                http_response = new HttpResponse();

                exception_handler(
                        output,
                        http_response,
                        "400",
                        "Bad request",
                        "\"Bad Request\"",
                        "\"The HTTP request is malformed.\""
                );

            } catch (Exception e) {

                exception_handler(
                        output,
                        http_response,
                        "500",
                        "Internal Server Error",
                        "Internal Server Error",
                        "An unexpected error occurred on the server."
                );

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
