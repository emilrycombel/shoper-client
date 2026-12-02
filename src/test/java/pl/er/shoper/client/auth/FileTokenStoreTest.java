package pl.er.shoper.client.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class FileTokenStoreTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldStoreAndLoadToken() {
        var store = new FileTokenStore(tempDir.resolve("token.json"));
        var token = new StoredToken("abc123", Instant.now().plusSeconds(3600));

        store.store(token);
        var loaded = store.load();

        assertTrue(loaded.isPresent());
        assertEquals("abc123", loaded.get().accessToken());
    }

    @Test
    void shouldReturnEmptyWhenNoFile() {
        var store = new FileTokenStore(tempDir.resolve("nonexistent.json"));
        assertTrue(store.load().isEmpty());
    }

    @Test
    void shouldClearToken() {
        var store = new FileTokenStore(tempDir.resolve("token.json"));
        store.store(new StoredToken("abc123", Instant.now().plusSeconds(3600)));
        store.clear();
        assertTrue(store.load().isEmpty());
    }

    @Test
    void shouldPreserveExpiry() {
        var store = new FileTokenStore(tempDir.resolve("token.json"));
        var expiresAt = Instant.parse("2030-01-01T00:00:00Z");
        store.store(new StoredToken("token", expiresAt));

        var loaded = store.load().orElseThrow();
        assertEquals(expiresAt, loaded.expiresAt());
    }
}
