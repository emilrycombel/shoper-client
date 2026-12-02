package pl.er.shoper.client.message;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import pl.er.shoper.client.pagination.PageResult;
import pl.er.shoper.client.pagination.PagedStream;

import java.util.List;
import java.util.stream.Stream;

public class MessageClient {

    private static final Logger log = LogManager.getLogger(MessageClient.class);
    private final RestClient restClient;
    private final int defaultPageSize;

    public MessageClient(RestClient restClient, int defaultPageSize) {
        this.restClient = restClient;
        this.defaultPageSize = defaultPageSize;
    }

    public Stream<Message> list() {
        log.debug("Listing messages");
        return PagedStream.create(page -> fetchPage(page));
    }

    public Message get(long id) {
        log.debug("Fetching message: {}", id);
        return restClient.get()
                .uri("/webapi/rest/messages/{id}", id)
                .retrieve()
                .body(Message.class);
    }

    public void send(SendMessageRequest request) {
        log.debug("Sending message");
        restClient.post()
                .uri("/webapi/rest/messages")
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    private PageResult<Message> fetchPage(int page) {
        var uriBuilder = UriComponentsBuilder.fromPath("/webapi/rest/messages")
                .queryParam("page", page)
                .queryParam("limit", defaultPageSize);

        MessagePage result = restClient.get()
                .uri(uriBuilder.build().toUriString())
                .retrieve()
                .body(MessagePage.class);

        if (result == null) {
            return new PageResult<>(List.of(), 0);
        }
        return new PageResult<>(result.messages(), result.pages());
    }
}
