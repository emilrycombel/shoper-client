package pl.er.shoper.client.pagination;

@FunctionalInterface
public interface PageFetcher<T> {

    PageResult<T> fetch(int page);
}
