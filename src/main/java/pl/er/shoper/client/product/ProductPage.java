package pl.er.shoper.client.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductPage(
        @JsonProperty("list") List<Product> products,
        @JsonProperty("count") int count,
        @JsonProperty("pages") int pages,
        @JsonProperty("page") int page
) {}
