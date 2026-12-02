package pl.er.shoper.client.exception;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResponseErrorHandler;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public class ShoperResponseErrorHandler implements ResponseErrorHandler {

    private static final Logger log = LogManager.getLogger(ShoperResponseErrorHandler.class);
    private final ObjectMapper objectMapper;

    public ShoperResponseErrorHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean hasError(ClientHttpResponse response) throws IOException {
        return response.getStatusCode().isError();
    }

    @Override
    public void handleError(URI url, HttpMethod method, ClientHttpResponse response) throws IOException {
        int statusCode = response.getStatusCode().value();
        String body = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);

        String errorCode = "UNKNOWN";
        String message = body;

        try {
            JsonNode node = objectMapper.readTree(body);
            if (node.has("error")) {
                errorCode = node.get("error").asText();
            }
            if (node.has("error_description")) {
                message = node.get("error_description").asText();
            }
        } catch (Exception ignored) {
        }

        log.error("Shoper API error {} for {} {}: {}", statusCode, method, url, message);
        throw new ShoperApiException(statusCode, errorCode, message);
    }
}
