package pl.er.shoper.client.product;

import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

public class ProductFilter {

    private Long categoryId;
    private Long producerId;
    private String ean;
    private String code;
    private Integer active;

    public ProductFilter categoryId(Long categoryId) {
        this.categoryId = categoryId;
        return this;
    }

    public ProductFilter producerId(Long producerId) {
        this.producerId = producerId;
        return this;
    }

    public ProductFilter ean(String ean) {
        this.ean = ean;
        return this;
    }

    public ProductFilter code(String code) {
        this.code = code;
        return this;
    }

    public ProductFilter active(Integer active) {
        this.active = active;
        return this;
    }

    public MultiValueMap<String, String> toQueryParams() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        if (categoryId != null) params.add("filters[category_id]", categoryId.toString());
        if (producerId != null) params.add("filters[producer_id]", producerId.toString());
        if (ean != null) params.add("filters[stock.ean]", ean);
        if (code != null) params.add("filters[code]", code);
        if (active != null) params.add("filters[translations.active]", active.toString());
        return params;
    }
}
