package pl.er.shoper.client.competition;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class CompetitionClientTest {

    private MockRestServiceServer server;
    private CompetitionClient client;

    @BeforeEach
    void setUp() {
        var builder = RestClient.builder().baseUrl("https://shop.example.com");
        server = MockRestServiceServer.bindTo(builder).ignoreExpectOrder(true).build();
        client = new CompetitionClient(builder.build(), 50);
    }

    @Test
    void shouldFetchCompetitionByEan() {
        server.expect(ExpectedCount.between(1, 3),
                        requestTo("https://shop.example.com/webapi/rest/competition-offers?page=1&limit=50&filters%5Bean%5D=1234567890123"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"count": 2, "pages": 1, "page": 1, "list": [
                            {"offer_id": 1, "seller": "Shop A", "ean": "1234567890123", "price": 29.99},
                            {"offer_id": 2, "seller": "Shop B", "ean": "1234567890123", "price": 34.99}
                        ]}
                        """, MediaType.APPLICATION_JSON));

        server.expect(ExpectedCount.between(0, 2), anything())
                .andRespond(withSuccess("""
                        {"count": 2, "pages": 1, "page": 1, "list": []}
                        """, MediaType.APPLICATION_JSON));

        var offers = client.listByEan("1234567890123").toList();
        assertEquals(2, offers.size());
        assertEquals("Shop A", offers.getFirst().seller());
        assertEquals(new BigDecimal("29.99"), offers.getFirst().price());
    }
}
