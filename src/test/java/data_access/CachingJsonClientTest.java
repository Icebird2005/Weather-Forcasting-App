package data_access;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CachingJsonClientTest {

    private static final long TEN_MINUTES = 10L * 60L * 1000L;
    private static final String ADDRESS = "https://example.test/weather";

    @Test
    void testTheSameAddressIsOnlyAskedOnce() throws RemoteServiceException {
        final CountingClient counting = new CountingClient("body");
        final CachingJsonClient client = new CachingJsonClient(counting);

        assertEquals("body", client.get(ADDRESS));
        assertEquals("body", client.get(ADDRESS));

        assertEquals(1, counting.getCalls());
        assertEquals(1, client.getSavedCalls());
    }

    @Test
    void testTheAnswerIsAskedAgainAfterTenMinutes() throws RemoteServiceException {
        final CountingClient counting = new CountingClient("body");
        final MutableClock clock = new MutableClock();
        final CachingJsonClient client = new CachingJsonClient(counting, clock);

        client.get(ADDRESS);
        clock.add(TEN_MINUTES + 1L);
        client.get(ADDRESS);

        assertEquals(2, counting.getCalls());
    }

    @Test
    void testTheOldAnswerIsUsedWhenTheServiceFails() throws RemoteServiceException {
        final CountingClient counting = new CountingClient("body");
        final MutableClock clock = new MutableClock();
        final CachingJsonClient client = new CachingJsonClient(counting, clock);

        client.get(ADDRESS);
        clock.add(TEN_MINUTES + 1L);
        counting.setFailing(true);

        assertEquals("body", client.get(ADDRESS));
    }

    @Test
    void testAFailureWithoutAnOldAnswerIsReported() {
        final CountingClient counting = new CountingClient("body");
        counting.setFailing(true);
        final CachingJsonClient client = new CachingJsonClient(counting);

        assertThrows(RemoteServiceException.class, () -> client.get(ADDRESS));
    }

    /**
     * A client that counts how often it was asked.
     */
    private static final class CountingClient implements HttpClient {

        private final String answer;
        private int calls;
        private boolean failing;

        private CountingClient(String answer) {
            this.answer = answer;
        }

        @Override
        public String get(String url) throws RemoteServiceException {
            this.calls++;
            if (this.failing) {
                throw new RemoteServiceException("The service is down");
            }
            return this.answer;
        }

        private int getCalls() {
            return this.calls;
        }

        private void setFailing(boolean failing) {
            this.failing = failing;
        }
    }

    /**
     * A clock that only moves when a test moves it.
     */
    private static final class MutableClock extends Clock {

        private long millis = 1000000L;

        private void add(long amount) {
            this.millis = this.millis + amount;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public long millis() {
            return this.millis;
        }

        @Override
        public Instant instant() {
            return Instant.ofEpochMilli(this.millis);
        }
    }
}
