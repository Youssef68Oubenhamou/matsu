import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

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

//    public String headers_parser() throws IOException {
//
//        String header;
//        while ((header = this.input.readLine()) != null && !header.isEmpty()) {
//
//            this.http_request.setHeaders(header.split(": ")[0], header.split(": ")[1]);
//
//            if (header.split(": ")[0].equals("Content-Length")) {
//
//                this.content_length = Integer.parseInt(header.split(": ")[1]);
//
//            }
//
//        }
//
//        return this.http_request.getHeaders();
//
//    }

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
