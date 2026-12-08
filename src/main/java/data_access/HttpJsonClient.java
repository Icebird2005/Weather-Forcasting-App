package data_access;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.stream.Collectors;

import use_case.RemoteServiceException;

/**
 * Reads the text of a web page.
 */
public class HttpJsonClient implements HttpClient {

    private static final int TIMEOUT_MILLIS = 5000;

    @Override
    public String get(String url) throws RemoteServiceException {
        try {
            final HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MILLIS);
            connection.setReadTimeout(TIMEOUT_MILLIS);

            final int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new RemoteServiceException("The service answered with status " + status);
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                return reader.lines().collect(Collectors.joining());
            }
        }
        catch (IOException problem) {
            throw new RemoteServiceException("Could not reach the service", problem);
        }
    }
}
