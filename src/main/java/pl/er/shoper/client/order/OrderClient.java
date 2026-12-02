package pl.er.shoper.client.order;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import pl.er.shoper.client.pagination.PageResult;
import pl.er.shoper.client.pagination.PagedStream;

import java.util.List;
import java.util.stream.Stream;

public class OrderClient {

    private static final Logger log = LogManager.getLogger(OrderClient.class);
    private final RestClient restClient;
    private final int defaultPageSize;

    public OrderClient(RestClient restClient, int defaultPageSize) {
        this.restClient = restClient;
        this.defaultPageSize = defaultPageSize;
    }

    public Stream<Order> list() {
        return list(new OrderFilter());
    }

    public Stream<Order> list(OrderFilter filter) {
        log.debug("Listing orders with filter");
        return PagedStream.create(page -> fetchPage(filter, page));
    }

    public Order get(long id) {
        log.debug("Fetching order: {}", id);
        return restClient.get()
                .uri("/webapi/rest/orders/{id}", id)
                .retrieve()
                .body(Order.class);
    }

    private PageResult<Order> fetchPage(OrderFilter filter, int page) {
        var uriBuilder = UriComponentsBuilder.fromPath("/webapi/rest/orders")
                .queryParam("page", page)
                .queryParam("limit", defaultPageSize)
                .queryParams(filter.toQueryParams());

        OrderPage result = restClient.get()
                .uri(uriBuilder.build().toUriString())
                .retrieve()
                .body(OrderPage.class);

        if (result == null) {
            return new PageResult<>(List.of(), 0);
        }
        return new PageResult<>(result.orders(), result.pages());
    }
}
