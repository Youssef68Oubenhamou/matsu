import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HttpResponse {

    private String[] status;
    private Map<String, String> headers;
    private String body;

    // Status-Line = HTTP-Version SP Status-Code SP Reason-Phrase CRLF
    public HttpResponse() {

        this.body = "{\r\n" +
                "   \"type\": https://example.com,\r\n" +
                "   \"title\": Bad Request,\r\n" +
                "   \"status\": 400,\r\n" +
                "   \"detail\": \"One or more validation errors occurred.\",\r\n" +
                "   \"errors\": {\n" +
                "       \"email\": [\"The email field must be a valid email address.\"],\n" +
                "       \"age\": [\"The age field must be a positive integer.\"]\n" +
                "   }\r\n" +
                "}";
        this.status = new String[] {"HTTP/1.1", "201", "Created"};
        this.headers = new HashMap<>(Map.of(
//            "Server", "Matsu",
//            "Date", "" + ZonedDateTime.now(ZoneId.of("GMT")).format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss z", Locale.ENGLISH)),
            "Content-Type", "application/json",
            "Content-Length", "" + this.body.getBytes(StandardCharsets.UTF_8).length,
            "Connection", "open"
        ));

    }

    public String[] getStatus() {

        return this.status;

    }
    public void setStatus(String httpVersion, String statusCode, String reasonPhrase) {

        this.status[0] = httpVersion;
        this.status[1] = statusCode;
        this.status[2] = reasonPhrase;

    }

    public Map<String, String> getHeaders() {

        return this.headers;

    }

    public void setHeaders(String newKey, String newValue) {

        this.headers.put(newKey, newValue);

    }

    public String getBody() {

        return this.body;

    }
    public void setBody(String newBody) {

        this.body = newBody;
        this.headers.put("Content-Length", this.body.getBytes(StandardCharsets.UTF_8).length + "");

    }

    public static void main(String[] args) {

        System.out.println("Hello from the HTTP Response Class!");

    }

}
