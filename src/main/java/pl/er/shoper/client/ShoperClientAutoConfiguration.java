package pl.er.shoper.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;
import pl.er.shoper.client.auth.*;
import pl.er.shoper.client.competition.CompetitionClient;
import pl.er.shoper.client.http.ShoperRestClientFactory;
import pl.er.shoper.client.message.MessageClient;
import pl.er.shoper.client.offer.OfferClient;
import pl.er.shoper.client.order.OrderClient;
import pl.er.shoper.client.product.ProductClient;

@AutoConfiguration
@EnableConfigurationProperties(ShoperClientProperties.class)
public class ShoperClientAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public TokenStore tokenStore() {
        return new InMemoryTokenStore();
    }

    @Bean
    @ConditionalOnMissingBean
    public AuthService authService(ShoperClientProperties properties, TokenStore tokenStore) {
        var authClient = ShoperRestClientFactory.createAuthClient(properties.baseUrl());
        return new AuthService(authClient, properties.username(), properties.password(), tokenStore);
    }

    @Bean
    @ConditionalOnMissingBean
    public ShoperAuthenticator shoperAuthenticator(AuthService authService) {
        return new ShoperAuthenticator(authService);
    }

    @Bean
    @ConditionalOnMissingBean(name = "shoperRestClient")
    public RestClient shoperRestClient(ShoperClientProperties properties,
                                       ShoperAuthenticator authenticator,
                                       ObjectMapper objectMapper) {
        return ShoperRestClientFactory.create(properties.baseUrl(), authenticator, objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public ProductClient productClient(RestClient shoperRestClient, ShoperClientProperties properties) {
        return new ProductClient(shoperRestClient, properties.pageSize());
    }

    @Bean
    @ConditionalOnMissingBean
    public OfferClient offerClient(RestClient shoperRestClient, ShoperClientProperties properties) {
        return new OfferClient(shoperRestClient, properties.pageSize());
    }

    @Bean
    @ConditionalOnMissingBean
    public OrderClient orderClient(RestClient shoperRestClient, ShoperClientProperties properties) {
        return new OrderClient(shoperRestClient, properties.pageSize());
    }

    @Bean
    @ConditionalOnMissingBean
    public MessageClient messageClient(RestClient shoperRestClient, ShoperClientProperties properties) {
        return new MessageClient(shoperRestClient, properties.pageSize());
    }

    @Bean
    @ConditionalOnMissingBean
    public CompetitionClient competitionClient(RestClient shoperRestClient, ShoperClientProperties properties) {
        return new CompetitionClient(shoperRestClient, properties.pageSize());
    }

    @Bean
    @ConditionalOnMissingBean
    public ShoperClient shoperClient(ProductClient productClient, OfferClient offerClient,
                                     OrderClient orderClient, MessageClient messageClient,
                                     CompetitionClient competitionClient) {
        return new ShoperClient(productClient, offerClient, orderClient, messageClient, competitionClient);
    }
}
