package pl.er.shoper.client.offer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class OfferClientTest {

    private MockRestServiceServer server;
    private OfferClient client;

    @BeforeEach
    void setUp() {
        var builder = RestClient.builder().baseUrl("https://shop.example.com");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new OfferClient(builder.build(), 50);
    }

    @Test
    void shouldFetchOfferById() {
        server.expect(requestTo("https://shop.example.com/webapi/rest/offers/10"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"offer_id": 10, "name": "Test Offer", "price": 29.99, "stock": 50, "active": 1}
                        """, MediaType.APPLICATION_JSON));

        var offer = client.get(10);
        assertEquals(10L, offer.offerId());
        assertEquals("Test Offer", offer.name());
        server.verify();
    }

    @Test
    void shouldUpdateStock() {
        server.expect(requestTo("https://shop.example.com/webapi/rest/offers/10"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        client.updateStock(10, 200);
        server.verify();
    }

    @Test
    void shouldUpdatePrice() {
        server.expect(requestTo("https://shop.example.com/webapi/rest/offers/10"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        client.updatePrice(10, new BigDecimal("49.99"));
        server.verify();
    }

    @Test
    void shouldDeactivateOffer() {
        server.expect(requestTo("https://shop.example.com/webapi/rest/offers/10"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        client.deactivate(10);
        server.verify();
    }
}
