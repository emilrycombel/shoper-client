package pl.er.shoper.client.offer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OfferFilterTest {

    @Test
    void shouldBuildEmptyParams() {
        var params = new OfferFilter().toQueryParams();
        assertTrue(params.isEmpty());
    }

    @Test
    void shouldBuildEanFilter() {
        var params = new OfferFilter().ean("9876543210123").toQueryParams();
        assertEquals("9876543210123", params.getFirst("filters[ean]"));
    }

    @Test
    void shouldBuildActiveFilter() {
        var params = new OfferFilter().active(1).toQueryParams();
        assertEquals("1", params.getFirst("filters[active]"));
    }

    @Test
    void shouldBuildCombinedFilter() {
        var params = new OfferFilter()
                .productId(42L)
                .status("active")
                .ean("1234567890123")
                .toQueryParams();
        assertEquals("42", params.getFirst("filters[product_id]"));
        assertEquals("active", params.getFirst("filters[status]"));
        assertEquals("1234567890123", params.getFirst("filters[ean]"));
        assertEquals(3, params.size());
    }
}
