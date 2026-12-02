package pl.er.shoper.client.offer;

import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

public class OfferFilter {

    private Long productId;
    private String ean;
    private String status;
    private Integer active;

    public OfferFilter productId(Long productId) {
        this.productId = productId;
        return this;
    }

    public OfferFilter ean(String ean) {
        this.ean = ean;
        return this;
    }

    public OfferFilter status(String status) {
        this.status = status;
        return this;
    }

    public OfferFilter active(Integer active) {
        this.active = active;
        return this;
    }

    public MultiValueMap<String, String> toQueryParams() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        if (productId != null) params.add("filters[product_id]", productId.toString());
        if (ean != null) params.add("filters[ean]", ean);
        if (status != null) params.add("filters[status]", status);
        if (active != null) params.add("filters[active]", active.toString());
        return params;
    }
}
