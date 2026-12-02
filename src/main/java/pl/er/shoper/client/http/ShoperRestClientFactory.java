package pl.er.shoper.client.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import pl.er.shoper.client.auth.ShoperAuthenticator;
import pl.er.shoper.client.exception.ShoperResponseErrorHandler;

import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

public class ShoperRestClientFactory {

    private ShoperRestClientFactory() {}

    public static RestClient createAuthClient(String baseUrl) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(new JdkClientHttpRequestFactory())
                .build();
    }

    public static RestClient create(String baseUrl, ShoperAuthenticator authenticator, ObjectMapper objectMapper) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(new JdkClientHttpRequestFactory())
                .requestInterceptor(authenticator)
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .defaultStatusHandler(new ShoperResponseErrorHandler(objectMapper))
                .build();
    }
}
