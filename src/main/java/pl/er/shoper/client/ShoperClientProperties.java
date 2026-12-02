package pl.er.shoper.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "shoper.api")
public record ShoperClientProperties(
        String baseUrl,
        String username,
        String password,
        int pageSize
) {
    public ShoperClientProperties {
        if (pageSize <= 0) {
            pageSize = 50;
        }
    }
}
