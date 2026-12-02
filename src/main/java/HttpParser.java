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

                    this.http_request.setMethod(new String(line.toByteArray(), StandardCharsets.ISO_8859_1).split(" ")[0]);
                    this.http_request.setPath(new String(line.toByteArray(), StandardCharsets.ISO_8859_1).split(" ")[1]);
                    this.http_request.setVersion(new String(line.toByteArray(), StandardCharsets.ISO_8859_1).split(" ")[2]);

                    return this.http_request.getMethod() + " " + this.http_request.getPath() + " " + this.http_request.getVersion();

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

                this.http_request.setHeaders(new String(header.toByteArray(), StandardCharsets.ISO_8859_1).split(": ")[0],
                        new String(header.toByteArray(), StandardCharsets.ISO_8859_1).split(": ")[1]
                );

                if (new String(header.toByteArray(), StandardCharsets.ISO_8859_1).split(": ")[0].equals("Content-Length")) {

                    this.content_length = Integer.parseInt(new String(header.toByteArray(), StandardCharsets.ISO_8859_1).split(": ")[1]);

                }

                header.reset();

                continue;

            }

            header.write(character);

        }

        return this.http_request.getHeaders();

    }

    public String body_parser() throws IOException{

        ByteArrayOutputStream body = new ByteArrayOutputStream();
        int character;
        String bodyContent = "";

        int i = 1;
        while ((character = this.input.read()) != -1) { // }

//            if (i == this.content_length) {
//
//                bodyContent += new String(body.toByteArray(), StandardCharsets.ISO_8859_1);
//                this.http_request.setBody(bodyContent);
//                break;
//
//            }

            if (character == '\r') {

                int next = this.input.read();
                if (next != '\n') {

                    throw new IOException("Invalid HTTP ending line !");

                }

                bodyContent += new String(body.toByteArray(), StandardCharsets.ISO_8859_1);
                this.http_request.setBody(bodyContent);

                body.reset();

                continue;

            }

            body.write(character); // body = }

            i += 1;

        }

        return this.http_request.getBody();

    }

    public static void main(String[] args) {

        System.out.println("This message came from HTTP Parser !");

    }

}
