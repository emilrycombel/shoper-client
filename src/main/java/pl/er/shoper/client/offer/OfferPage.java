package pl.er.shoper.client.offer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OfferPage(
        @JsonProperty("list") List<Offer> offers,
        @JsonProperty("count") int count,
        @JsonProperty("pages") int pages,
        @JsonProperty("page") int page
) {}
