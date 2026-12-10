import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.net.*;

public class ClientHandler implements Runnable{

    private Socket socket;
    private BufferedInputStream input;
    private BufferedOutputStream output;
    private HttpRequest http_request;
    private HttpResponse http_response;
    private HttpSerializer http_serializer;

    public ClientHandler(
            Socket socket, BufferedInputStream input,
            BufferedOutputStream output, HttpRequest http_request,
            HttpResponse http_response, HttpSerializer http_serializer
    ) {

        this.socket = socket;
        this.input = input;
        this.output = output;
        this.http_request = http_request;
        this.http_response = http_response;
        this.http_serializer = http_serializer;

    }

    public void exception_handler(BufferedOutputStream output, HttpResponse http_response, String STATUS_CODE, String REASON_PHRASE, String ERROR, String MESSAGE) {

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

            // accept() method waits for a client to connect , it blocks until a client is connected!
            System.out.println("The New Client Connected..!");

            this.input = new BufferedInputStream(this.socket.getInputStream());

            HttpParser http_parser = new HttpParser(http_request, input);
            try {

                System.out.println(http_parser.request_line_parser());

                System.out.println(http_parser.headers_parser());

                System.out.println(http_parser.body_parser());

                output = new BufferedOutputStream(socket.getOutputStream());

                http_response = new HttpResponse();

                byte[] response = http_serializer.serializer(http_response);

                output.write(response);

                output.flush();

            } catch (IOException e) {

                output = new BufferedOutputStream(socket.getOutputStream());

                http_response = new HttpResponse();

                exception_handler(
                        output,
                        http_response,
                        "400",
                        "Bad request",
                        "Bad Request",
                        "The HTTP request is malformed."
                );

            } catch (Exception e) {

                exception_handler(
                        output,
                        http_response,
                        "500",
                        "Internal Server Error",
                        "Bad Request",
                        "The HTTP request is malformed."
                );

            }

//            try {
//
//                output = new BufferedOutputStream(socket.getOutputStream());
//
//                http_response = new HttpResponse();
//
//                byte[] response = http_serializer.serializer(http_response);
//
//                output.write(response);
//
//                output.flush();
//
//            } catch (UnknownHostException h) {
//
//                System.out.println("Unknown Host Exception Occured " + h.getMessage());
//
//            } catch (IOException e) {
//
//                System.out.println("I/O Exception Error Occured " + e.getMessage());
//
//            }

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
