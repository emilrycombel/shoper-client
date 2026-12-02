package pl.er.shoper.client.order;

import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

public class OrderFilter {

    private Integer statusId;
    private String email;
    private String dateFrom;
    private String dateTo;

    public OrderFilter statusId(Integer statusId) {
        this.statusId = statusId;
        return this;
    }

    public OrderFilter email(String email) {
        this.email = email;
        return this;
    }

    public OrderFilter dateFrom(String dateFrom) {
        this.dateFrom = dateFrom;
        return this;
    }

    public OrderFilter dateTo(String dateTo) {
        this.dateTo = dateTo;
        return this;
    }

    public MultiValueMap<String, String> toQueryParams() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        if (statusId != null) params.add("filters[status_id]", statusId.toString());
        if (email != null) params.add("filters[email]", email);
        if (dateFrom != null) params.add("filters[date][gte]", dateFrom);
        if (dateTo != null) params.add("filters[date][lte]", dateTo);
        return params;
    }
}
