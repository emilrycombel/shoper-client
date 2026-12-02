package pl.er.shoper.client.order;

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

class OrderClientTest {

    private MockRestServiceServer server;
    private OrderClient client;

    @BeforeEach
    void setUp() {
        var builder = RestClient.builder().baseUrl("https://shop.example.com");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new OrderClient(builder.build(), 50);
    }

    @Test
    void shouldFetchOrderById() {
        server.expect(requestTo("https://shop.example.com/webapi/rest/orders/100"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"order_id": 100, "status_id": 2, "sum": 199.99, "email": "test@example.com"}
                        """, MediaType.APPLICATION_JSON));

        var order = client.get(100);
        assertEquals(100L, order.orderId());
        assertEquals(2, order.statusId());
        assertEquals(new BigDecimal("199.99"), order.sum());
        server.verify();
    }
}
