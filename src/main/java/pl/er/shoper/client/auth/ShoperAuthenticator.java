package pl.er.shoper.client.auth;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;

public class ShoperAuthenticator implements ClientHttpRequestInterceptor {

    private final AuthService authService;

    public ShoperAuthenticator(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        if (!request.getURI().getPath().endsWith("/auth")) {
            var token = authService.getValidToken();
            request.getHeaders().setBearerAuth(token);
        }
        return execution.execute(request, body);
    }
}
