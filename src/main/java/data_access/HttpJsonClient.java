package data_access;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.stream.Collectors;

import use_case.RemoteServiceException;

/**
 * Reads the text of a web page.
 * <p>
 * A connection that fails is tried once more before giving up, because most of
 * those failures are a moment of bad wifi rather than a service that is down. A
 * bad status is not tried again: a 404 will still be a 404.
 */
public class HttpJsonClient implements HttpClient {

    private static final int TIMEOUT_MILLIS = 5000;
    private static final int ATTEMPTS = 2;
    private static final long RETRY_DELAY_MILLIS = 250L;

    @Override
    public String get(String url) throws RemoteServiceException {
        IOException lastProblem = null;

        for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
            try {
                return read(url);
            }
            catch (IOException problem) {
                lastProblem = problem;
                if (attempt < ATTEMPTS) {
                    waitBeforeRetry();
                }
            }
        }

        throw new RemoteServiceException("Could not reach the service", lastProblem);
    }

    private static String read(String url) throws IOException, RemoteServiceException {
        final HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(TIMEOUT_MILLIS);
        connection.setReadTimeout(TIMEOUT_MILLIS);

        final int status = connection.getResponseCode();
        if (status != HttpURLConnection.HTTP_OK) {
            throw new RemoteServiceException("The service answered with status " + status);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining());
        }
    }

    private static void waitBeforeRetry() {
        try {
            Thread.sleep(RETRY_DELAY_MILLIS);
        }
        catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
