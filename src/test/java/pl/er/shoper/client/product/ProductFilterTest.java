package pl.er.shoper.client.product;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductFilterTest {

    @Test
    void shouldBuildEmptyParams() {
        var params = new ProductFilter().toQueryParams();
        assertTrue(params.isEmpty());
    }

    @Test
    void shouldBuildCategoryFilter() {
        var params = new ProductFilter().categoryId(5L).toQueryParams();
        assertEquals("5", params.getFirst("filters[category_id]"));
    }

    @Test
    void shouldBuildEanFilter() {
        var params = new ProductFilter().ean("1234567890123").toQueryParams();
        assertEquals("1234567890123", params.getFirst("filters[stock.ean]"));
    }

    @Test
    void shouldBuildCombinedFilter() {
        var params = new ProductFilter()
                .categoryId(10L)
                .active(1)
                .toQueryParams();
        assertEquals("10", params.getFirst("filters[category_id]"));
        assertEquals("1", params.getFirst("filters[translations.active]"));
        assertEquals(2, params.size());
    }
}
