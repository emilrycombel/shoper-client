package pl.er.shoper.client.competition;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import pl.er.shoper.client.pagination.PageResult;
import pl.er.shoper.client.pagination.PagedStream;

import java.util.List;
import java.util.stream.Stream;

public class CompetitionClient {

    private static final Logger log = LogManager.getLogger(CompetitionClient.class);
    private final RestClient restClient;
    private final int defaultPageSize;

    public CompetitionClient(RestClient restClient, int defaultPageSize) {
        this.restClient = restClient;
        this.defaultPageSize = defaultPageSize;
    }

    public Stream<CompetitionOffer> listByEan(String ean) {
        log.debug("Fetching competition offers for EAN: {}", ean);
        return PagedStream.create(page -> fetchPage(ean, page));
    }

    private PageResult<CompetitionOffer> fetchPage(String ean, int page) {
        var uriBuilder = UriComponentsBuilder.fromPath("/webapi/rest/competition-offers")
                .queryParam("page", page)
                .queryParam("limit", defaultPageSize)
                .queryParam("filters[ean]", ean);

        CompetitionPage result = restClient.get()
                .uri(uriBuilder.build().toUriString())
                .retrieve()
                .body(CompetitionPage.class);

        if (result == null) {
            return new PageResult<>(List.of(), 0);
        }
        return new PageResult<>(result.offers(), result.pages());
    }
}
