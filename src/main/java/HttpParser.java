import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class HttpParser {

    private HttpRequest http_request;
    private BufferedInputStream input;
    private int content_length;
    private String status;

    public HttpParser(HttpRequest http_request, BufferedInputStream input) {

        this.http_request = http_request;
        this.input = input;
        this.content_length = 0;
        this.status = "";

    }

    public String request_line_parser() throws IOException {

        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int character;

        while ((character = this.input.read()) != -1) {

            if (character == '\r') {

                int next = this.input.read();

                if (next == '\n') {

                    String[] req_line = new String(line.toByteArray(), StandardCharsets.ISO_8859_1).split(" ");
                    if (req_line[0].isEmpty() || req_line[1].isEmpty() || req_line[2].isEmpty() || req_line.length > 3) {
                        throw new IOException("3 HTTP request line parts needed the number of parts given is unsupported !");
                    } else if (!Set.of("POST", "PUT", "PATCH", "GET", "DELETE").contains(req_line[0])) {
                        throw new IOException("No such HTTP method like: " + req_line[0] + " exists !");
                    } else if (!req_line[2].equals("HTTP/1.1")) {
                        throw new IOException("The HTTP request version given is unsupported !");
                    } else if (!req_line[1].contains("/")) {
                        throw new IOException("The HTTP request path provided is unsupported !");
                    } else {
                        this.http_request.setMethod(req_line[0]);
                        this.http_request.setPath(req_line[1]);
                        this.http_request.setVersion(req_line[2]);
                        return this.http_request.getMethod() + " " + this.http_request.getPath() + " " + this.http_request.getVersion();
                    }

                }
                throw new IOException("Unsupported end of request line !");

            }

            line.write(character);

        }

        if (line.size() == 0) {

            return null;

        }

        throw new EOFException("Some HTTP Request line details are missing !");

    }

    public String headers_parser() throws IOException {

        ByteArrayOutputStream header = new ByteArrayOutputStream();
        int character;

        while ((character = this.input.read()) != -1) {

            if (character == '\r') {

                int nextLine = this.input.read();
                if (nextLine != '\n') {

                    throw new IOException("Invalid HTTP ending line !");

                }

                // Why should I check the header size?
                // -> when the new line is selected, and we start
                // with the first character, in the normal situation:
                // we should find a character not CR and LF
                // -> so when we discover that the size of the
                // header is 0, then we know that the line is empty
                // -> then break the loop !
                if (header.size() == 0) {

                    break;

                }

                if (new String(header.toByteArray()).split(": ").length != 1 &&  !new String(header.toByteArray()).contains(" :")) {
                    this.http_request.setHeaders(new String(header.toByteArray(), StandardCharsets.ISO_8859_1).split(": ")[0],
                            new String(header.toByteArray(), StandardCharsets.ISO_8859_1).split(": ")[1]
                    );
                } else {
                    throw new IOException("A malformed header or group of headers are detected !");
                }

                if (new String(header.toByteArray(), StandardCharsets.ISO_8859_1).split(": ")[0].equals("Content-Length")) {
                    try {
                        this.content_length = Integer.parseInt(new String(header.toByteArray(), StandardCharsets.ISO_8859_1).split(": ")[1]);
                    } catch (NumberFormatException e) {
                        System.out.println("The Content-Length provided is not a valid Number " + e);
                    }
                }

                header.reset();

                continue;

            }

            header.write(character);

        }

        return this.http_request.getHeaders();

    }

    public String body_parser() throws EOFException {

        byte[] bodyContainer = null;
        try {
            bodyContainer = this.input.readNBytes(this.content_length);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        if (bodyContainer.length != this.content_length) {

            throw new EOFException("HTTP Request Body is incomplete or the Content-Length provided is not correct !");

        }

        String bodyContent = new String(bodyContainer, StandardCharsets.UTF_8);

        this.http_request.setBody(bodyContent);

        return this.http_request.getBody();

    }

    public static void main(String[] args) {

        System.out.println("This message came from HTTP Parser !");

    }

}
