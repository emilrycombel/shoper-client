package pl.er.shoper.client.offer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import pl.er.shoper.client.pagination.PageResult;
import pl.er.shoper.client.pagination.PagedStream;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class OfferClient {

    private static final Logger log = LogManager.getLogger(OfferClient.class);
    private final RestClient restClient;
    private final int defaultPageSize;

    public OfferClient(RestClient restClient, int defaultPageSize) {
        this.restClient = restClient;
        this.defaultPageSize = defaultPageSize;
    }

    public Stream<Offer> list() {
        return list(new OfferFilter());
    }

    public Stream<Offer> list(OfferFilter filter) {
        log.debug("Listing offers with filter");
        return PagedStream.create(page -> fetchPage(filter, page));
    }

    public Offer get(long id) {
        log.debug("Fetching offer: {}", id);
        return restClient.get()
                .uri("/webapi/rest/offers/{id}", id)
                .retrieve()
                .body(Offer.class);
    }

    public void create(CreateOfferRequest request) {
        log.debug("Creating offer");
        restClient.post()
                .uri("/webapi/rest/offers")
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public void update(long id, UpdateOfferRequest request) {
        log.debug("Updating offer {}", id);
        restClient.put()
                .uri("/webapi/rest/offers/{id}", id)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public void updateStock(long id, int quantity) {
        log.debug("Updating stock for offer {} to {}", id, quantity);
        restClient.put()
                .uri("/webapi/rest/offers/{id}", id)
                .body(new OfferStockUpdate(quantity))
                .retrieve()
                .toBodilessEntity();
    }

    public void updatePrice(long id, BigDecimal price) {
        log.debug("Updating price for offer {} to {}", id, price);
        restClient.put()
                .uri("/webapi/rest/offers/{id}", id)
                .body(new OfferPriceUpdate(price))
                .retrieve()
                .toBodilessEntity();
    }

    public void deactivate(long id) {
        log.debug("Deactivating offer {}", id);
        restClient.put()
                .uri("/webapi/rest/offers/{id}", id)
                .body(Map.of("active", 0))
                .retrieve()
                .toBodilessEntity();
    }

    private PageResult<Offer> fetchPage(OfferFilter filter, int page) {
        var uriBuilder = UriComponentsBuilder.fromPath("/webapi/rest/offers")
                .queryParam("page", page)
                .queryParam("limit", defaultPageSize)
                .queryParams(filter.toQueryParams());

        OfferPage result = restClient.get()
                .uri(uriBuilder.build().toUriString())
                .retrieve()
                .body(OfferPage.class);

        if (result == null) {
            return new PageResult<>(List.of(), 0);
        }
        return new PageResult<>(result.offers(), result.pages());
    }
}
