package pl.er.shoper.client.offer;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OfferStockUpdate(
        @JsonProperty("stock") int stock
) {}
