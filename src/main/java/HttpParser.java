import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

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

                    return new String(line.toByteArray(), StandardCharsets.ISO_8859_1);

                }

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

                if (header.size() == 0) {

                    break;

                }

                this.http_request.setHeaders(new String(header.toByteArray(), StandardCharsets.ISO_8859_1).split(": ")[0],
                        new String(header.toByteArray(), StandardCharsets.ISO_8859_1).split(": ")[1]
                );

                header.reset();

                continue;

            }

            header.write(character);

        }

        return this.http_request.getHeaders();

    }

//    public String body_parser() throws IOException{
//
//        String body = "";
//
//
//
//        int i;
//        for (i = 1; i <= this.content_length; i++) {
//
//
//
//        }
//        this.http_request.setBody(body);
//
//        return this.http_request.getBody();
//
//    }

    public static void main(String[] args) {

        System.out.println("This message came from HTTP Parser !");

    }

}
