package pl.er.shoper.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import pl.er.shoper.client.auth.*;
import pl.er.shoper.client.competition.CompetitionClient;
import pl.er.shoper.client.http.ShoperRestClientFactory;
import pl.er.shoper.client.message.MessageClient;
import pl.er.shoper.client.offer.OfferClient;
import pl.er.shoper.client.order.OrderClient;
import pl.er.shoper.client.product.ProductClient;

public class ShoperClientBuilder {

    private String baseUrl;
    private String username;
    private String password;
    private TokenStore tokenStore;
    private int pageSize = 50;

    public ShoperClientBuilder baseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
        return this;
    }

    public ShoperClientBuilder credentials(String username, String password) {
        this.username = username;
        this.password = password;
        return this;
    }

    public ShoperClientBuilder tokenStore(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
        return this;
    }

    public ShoperClientBuilder pageSize(int pageSize) {
        this.pageSize = pageSize;
        return this;
    }

    public ShoperClient build() {
        if (baseUrl == null || username == null || password == null) {
            throw new IllegalStateException("baseUrl, username and password are required");
        }
        TokenStore resolvedStore = tokenStore != null ? tokenStore : new InMemoryTokenStore();
        var objectMapper = new ObjectMapper();

        var authClient = ShoperRestClientFactory.createAuthClient(baseUrl);
        var authService = new AuthService(authClient, username, password, resolvedStore);
        var authenticator = new ShoperAuthenticator(authService);
        var restClient = ShoperRestClientFactory.create(baseUrl, authenticator, objectMapper);

        return new ShoperClient(
                new ProductClient(restClient, pageSize),
                new OfferClient(restClient, pageSize),
                new OrderClient(restClient, pageSize),
                new MessageClient(restClient, pageSize),
                new CompetitionClient(restClient, pageSize)
        );
    }
}
