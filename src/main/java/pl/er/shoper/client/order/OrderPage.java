package pl.er.shoper.client.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderPage(
        @JsonProperty("list") List<Order> orders,
        @JsonProperty("count") int count,
        @JsonProperty("pages") int pages,
        @JsonProperty("page") int page
) {}
