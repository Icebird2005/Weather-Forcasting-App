package data_access;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;

import use_case.RemoteServiceException;

/**
 * A client that remembers the last answers for a while. Asking for the same
 * city twice does not go to the internet twice.
 * <p>
 * It has the same method as the client it wraps, so nothing above it knows the
 * difference. It also hands back an old answer when the internet is down,
 * which is better than showing nothing.
 */
public class CachingJsonClient implements HttpClient {

    private static final long KEEP_MILLIS = 10L * 60L * 1000L;
    private static final int MAX_ANSWERS = 50;

    private final HttpClient client;
    private final Clock clock;
    private final Map<String, Answer> answers =
            new LinkedHashMap<String, Answer>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Answer> eldest) {
                    return size() > MAX_ANSWERS;
                }
            };

    private int savedCalls;

    /**
     * Creates the client.
     * @param client the client that really goes to the internet
     */
    public CachingJsonClient(HttpClient client) {
        this(client, Clock.systemUTC());
    }

    /**
     * Creates the client with a clock. Tests use this.
     * @param client the client that really goes to the internet
     * @param clock the clock used to age the answers
     */
    CachingJsonClient(HttpClient client, Clock clock) {
        this.client = client;
        this.clock = clock;
    }

    @Override
    public String get(String url) throws RemoteServiceException {
        final Answer remembered = this.answers.get(url);
        if (remembered != null && !remembered.isOld(this.clock)) {
            this.savedCalls++;
            return remembered.getBody();
        }

        String body;
        try {
            body = this.client.get(url);
        }
        catch (RemoteServiceException problem) {
            if (remembered == null) {
                throw problem;
            }
            this.savedCalls++;
            return remembered.getBody();
        }

        this.answers.put(url, new Answer(body, this.clock.millis()));
        return body;
    }

    /**
     * How many answers came from memory instead of the internet.
     * @return the number of saved calls
     */
    public int getSavedCalls() {
        return this.savedCalls;
    }

    /**
     * One remembered answer.
     */
    private static final class Answer {

        private final String body;
        private final long savedAt;

        private Answer(String body, long savedAt) {
            this.body = body;
            this.savedAt = savedAt;
        }

        private String getBody() {
            return this.body;
        }

        private boolean isOld(Clock clock) {
            return clock.millis() - this.savedAt > KEEP_MILLIS;
        }
    }
}
