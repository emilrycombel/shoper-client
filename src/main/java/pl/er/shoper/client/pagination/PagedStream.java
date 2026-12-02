package pl.er.shoper.client.pagination;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public final class PagedStream<T> {

    private static final Logger log = LogManager.getLogger(PagedStream.class);
    private static final int PREFETCH_AHEAD = 2;

    private final PageFetcher<T> fetcher;
    private final ExecutorService executor;

    private PagedStream(PageFetcher<T> fetcher) {
        this.fetcher = fetcher;
        this.executor = Executors.newVirtualThreadPerTaskExecutor();
    }

    /**
     * Creates a lazy {@link Stream} that paginates through results, prefetching pages ahead.
     *
     * <p>The returned stream <strong>must be closed</strong> (e.g. via try-with-resources)
     * to shut down the internal executor used for prefetching.
     */
    public static <T> Stream<T> create(PageFetcher<T> fetcher) {
        PagedStream<T> paged = new PagedStream<>(fetcher);
        Iterator<T> iterator = paged.iterator();
        Spliterator<T> spliterator = Spliterators.spliteratorUnknownSize(iterator, Spliterator.ORDERED);
        return StreamSupport.stream(spliterator, false)
                .onClose(paged::shutdown);
    }

    private void shutdown() {
        executor.shutdown();
    }

    private Iterator<T> iterator() {
        return new PrefetchingIterator();
    }

    private class PrefetchingIterator implements Iterator<T> {

        private final BlockingQueue<CompletableFuture<PageResult<T>>> buffer =
                new ArrayBlockingQueue<>(PREFETCH_AHEAD + 1);
        private List<T> currentItems = List.of();
        private int indexInPage = 0;
        private int nextPage = 1;
        private int totalPages = -1;
        private boolean exhausted = false;

        PrefetchingIterator() {
            prefetchPages();
        }

        private void prefetchPages() {
            int pagesToPrefetch = PREFETCH_AHEAD + 1 - buffer.size();
            for (int i = 0; i < pagesToPrefetch; i++) {
                if (totalPages >= 0 && nextPage > totalPages) {
                    break;
                }
                int pageToFetch = nextPage++;
                CompletableFuture<PageResult<T>> future = CompletableFuture.supplyAsync(
                        () -> {
                            log.debug("Fetching page {}", pageToFetch);
                            return fetcher.fetch(pageToFetch);
                        },
                        executor
                );
                buffer.offer(future);
            }
        }

        @Override
        public boolean hasNext() {
            if (exhausted) {
                return false;
            }
            if (indexInPage < currentItems.size()) {
                return true;
            }
            return loadNextPage();
        }

        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            return currentItems.get(indexInPage++);
        }

        private boolean loadNextPage() {
            while (!buffer.isEmpty()) {
                try {
                    CompletableFuture<PageResult<T>> future = buffer.poll();
                    if (future == null) {
                        break;
                    }
                    PageResult<T> result = future.join();
                    totalPages = result.totalPages();
                    currentItems = result.items();
                    indexInPage = 0;

                    prefetchPages();

                    if (!currentItems.isEmpty()) {
                        return true;
                    }
                } catch (Exception e) {
                    exhausted = true;
                    if (e.getCause() instanceof RuntimeException re) {
                        throw re;
                    }
                    throw new RuntimeException("Failed to fetch page", e);
                }
            }
            exhausted = true;
            return false;
        }
    }
}
