import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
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

        this.status = this.input.readLine;

        if (this.status == null) {

            System.out.println("The Client closed the connection without sending any request !");

        } else {

            this.http_request.setMethod(this.status.split(" ")[0]);
            this.http_request.setPath(this.status.split(" ")[1]);
            this.http_request.setVersion(this.status.split(" ")[2]);

        }

        return this.http_request.getMethod() + " " + this.http_request.getPath() + " " + this.http_request.getVersion();

    }

    public String headers_parser() throws IOException {

        String header;
        while ((header = this.input.readLine()) != null && !header.isEmpty()) {

            this.http_request.setHeaders(header.split(": ")[0], header.split(": ")[1]);

            if (header.split(": ")[0].equals("Content-Length")) {

                this.content_length = Integer.parseInt(header.split(": ")[1]);

            }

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
