package pl.er.shoper.client.pagination;

import java.util.List;

public record PageResult<T>(List<T> items, int totalPages) {
}
