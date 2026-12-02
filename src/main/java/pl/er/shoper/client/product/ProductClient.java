package pl.er.shoper.client.product;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import pl.er.shoper.client.pagination.PageResult;
import pl.er.shoper.client.pagination.PagedStream;

import java.util.List;
import java.util.stream.Stream;

public class ProductClient {

    private static final Logger log = LogManager.getLogger(ProductClient.class);
    private final RestClient restClient;
    private final int defaultPageSize;

    public ProductClient(RestClient restClient, int defaultPageSize) {
        this.restClient = restClient;
        this.defaultPageSize = defaultPageSize;
    }

    public Stream<Product> list() {
        return list(new ProductFilter());
    }

    public Stream<Product> list(ProductFilter filter) {
        log.debug("Listing products with filter");
        return PagedStream.create(page -> fetchPage(filter, page));
    }

    public Product get(long id) {
        log.debug("Fetching product: {}", id);
        return restClient.get()
                .uri("/webapi/rest/products/{id}", id)
                .retrieve()
                .body(Product.class);
    }

    public Product create(CreateProductRequest request) {
        log.debug("Creating product");
        return restClient.post()
                .uri("/webapi/rest/products")
                .body(request)
                .retrieve()
                .body(Product.class);
    }

    private PageResult<Product> fetchPage(ProductFilter filter, int page) {
        var uriBuilder = UriComponentsBuilder.fromPath("/webapi/rest/products")
                .queryParam("page", page)
                .queryParam("limit", defaultPageSize)
                .queryParams(filter.toQueryParams());

        ProductPage result = restClient.get()
                .uri(uriBuilder.build().toUriString())
                .retrieve()
                .body(ProductPage.class);

        if (result == null) {
            return new PageResult<>(List.of(), 0);
        }
        return new PageResult<>(result.products(), result.pages());
    }
}
