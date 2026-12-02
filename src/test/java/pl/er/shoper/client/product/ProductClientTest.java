package pl.er.shoper.client.product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class ProductClientTest {

    private MockRestServiceServer server;
    private ProductClient client;

    @BeforeEach
    void setUp() {
        var builder = RestClient.builder().baseUrl("https://shop.example.com");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new ProductClient(builder.build(), 50);
    }

    @Test
    void shouldFetchProductById() {
        server.expect(requestTo("https://shop.example.com/webapi/rest/products/42"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"product_id": 42, "code": "SKU-001", "ean": "1234567890123"}
                        """, MediaType.APPLICATION_JSON));

        var product = client.get(42);
        assertEquals(42L, product.productId());
        assertEquals("SKU-001", product.code());
        server.verify();
    }

    @Test
    void shouldCreateProduct() {
        server.expect(requestTo("https://shop.example.com/webapi/rest/products"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {"product_id": 99, "code": "NEW-001"}
                        """, MediaType.APPLICATION_JSON));

        var request = new CreateProductRequest("NEW-001", "9876543210123", 1L, 5L, 1L, 1L, null, null);
        var product = client.create(request);
        assertEquals(99L, product.productId());
        server.verify();
    }
}
