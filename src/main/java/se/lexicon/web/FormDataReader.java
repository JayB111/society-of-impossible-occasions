package se.lexicon.web;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class FormDataReader {
    //Read information submitted through an HTML form
    public static Map<String, String> readForm(HttpExchange exchange)
            throws IOException {
        //Limit the size of submitted form data
        byte[] body;

        try (var input = exchange.getRequestBody()) {
            body = input.readNBytes(16385);
        }
        if (body.length > 16384) {
            throw new IllegalArgumentException(
                    "Your correspondence is a little too lengthy."
            );
        }
        String formData = new String(
                body, StandardCharsets.UTF_8
        );
        return parseFormData(formData);
    }
    //Convert submitted information into key-value pairs
    public static Map<String, String> parseFormData(String formData) {
        Map<String, String> values = new HashMap<>();
        if (formData == null || formData.isBlank()) {
            return values;
        }
        String[] pairs = formData.split("&");
        for (String pair : pairs) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(
                    parts[0], StandardCharsets.UTF_8
            );
            String value = parts.length > 1
                    ? URLDecoder.decode(
                    parts[1], StandardCharsets.UTF_8
            )
                    : "";
            values.put(key, value);
        }
        return values;
    }
}