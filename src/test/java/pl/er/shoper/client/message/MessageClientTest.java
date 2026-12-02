package pl.er.shoper.client.message;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class MessageClientTest {

    private MockRestServiceServer server;
    private MessageClient client;

    @BeforeEach
    void setUp() {
        var builder = RestClient.builder().baseUrl("https://shop.example.com");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new MessageClient(builder.build(), 50);
    }

    @Test
    void shouldFetchMessageById() {
        server.expect(requestTo("https://shop.example.com/webapi/rest/messages/5"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"message_id": 5, "subject": "Hello", "body": "World", "sender": "admin"}
                        """, MediaType.APPLICATION_JSON));

        var message = client.get(5);
        assertEquals(5L, message.messageId());
        assertEquals("Hello", message.subject());
        server.verify();
    }

    @Test
    void shouldSendMessage() {
        server.expect(requestTo("https://shop.example.com/webapi/rest/messages"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        client.send(new SendMessageRequest("Test", "Content", "user@example.com"));
        server.verify();
    }
}
