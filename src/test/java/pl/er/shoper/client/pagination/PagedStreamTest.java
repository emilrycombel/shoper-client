package pl.er.shoper.client.pagination;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PagedStreamTest {

    @Test
    void shouldReturnAllItemsAcrossMultiplePages() {
        try (var stream = PagedStream.<String>create(page -> switch (page) {
            case 1 -> new PageResult<>(List.of("a", "b"), 3);
            case 2 -> new PageResult<>(List.of("c", "d"), 3);
            case 3 -> new PageResult<>(List.of("e"), 3);
            default -> new PageResult<>(List.of(), 3);
        })) {
            assertEquals(List.of("a", "b", "c", "d", "e"), stream.toList());
        }
    }

    @Test
    void shouldHandleEmptyResult() {
        try (var stream = PagedStream.<String>create(page ->
                new PageResult<>(List.of(), 0))) {
            assertEquals(List.of(), stream.toList());
        }
    }

    @Test
    void shouldHandleSinglePage() {
        try (var stream = PagedStream.<String>create(page -> switch (page) {
            case 1 -> new PageResult<>(List.of("x", "y"), 1);
            default -> new PageResult<>(List.of(), 1);
        })) {
            assertEquals(List.of("x", "y"), stream.toList());
        }
    }

    @Test
    void shouldSupportStreamOperations() {
        try (var stream = PagedStream.<Integer>create(page -> switch (page) {
            case 1 -> new PageResult<>(List.of(1, 2, 3), 2);
            case 2 -> new PageResult<>(List.of(4, 5, 6), 2);
            default -> new PageResult<>(List.of(), 2);
        })) {
            var evens = stream.filter(n -> n % 2 == 0).toList();
            assertEquals(List.of(2, 4, 6), evens);
        }
    }

    @Test
    void shouldPropagateExceptions() {
        try (var stream = PagedStream.<String>create(page -> {
            throw new RuntimeException("fetch error");
        })) {
            assertThrows(RuntimeException.class, stream::toList);
        }
    }
}
