package data_access;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import entity.Location;
import use_case.RemoteServiceException;

/**
 * Finds cities with the Open-Meteo geocoding API. No API key is needed.
 * See https://open-meteo.com/en/docs/geocoding-api
 */
public class OpenMeteoGeocodingDataAccessObject {

    private static final String BASE_URL = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String ENCODING = "UTF-8";

    private final HttpClient httpClient;

    /**
     * Creates the data access object.
     * @param httpClient the client used to read the web page
     */
    public OpenMeteoGeocodingDataAccessObject(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    /**
     * Looks for cities whose name starts with the given text.
     * @param query the text the user typed
     * @param limit how many cities to ask for
     * @return the cities that were found, never null
     * @throws RemoteServiceException if the service fails or the answer cannot be read
     */
    public List<Location> search(String query, int limit) throws RemoteServiceException {
        final String json = this.httpClient.get(buildUrl(query, limit));

        try {
            final JSONObject answer = new JSONObject(json);
            if (!answer.has("results")) {
                return Collections.emptyList();
            }

            final JSONArray results = answer.getJSONArray("results");
            final List<Location> locations = new ArrayList<>();
            for (int index = 0; index < results.length(); index++) {
                final JSONObject item = results.getJSONObject(index);
                locations.add(new Location(
                        item.optLong("id", 0L),
                        item.getString("name"),
                        item.optString("admin1", ""),
                        item.optString("country", ""),
                        item.getDouble("latitude"),
                        item.getDouble("longitude"),
                        item.optLong("population", 0L)));
            }
            return locations;
        }
        catch (JSONException | IllegalArgumentException problem) {
            throw new RemoteServiceException("Could not read the city lookup answer", problem);
        }
    }

    /**
     * Builds the address of the lookup.
     * @param query the text the user typed
     * @param limit how many cities to ask for
     * @return the address to read
     */
    String buildUrl(String query, int limit) {
        try {
            final String encoded = URLEncoder.encode(query, ENCODING).replace("+", "%20");
            return BASE_URL + "?name=" + encoded + "&count=" + limit + "&language=en&format=json";
        }
        catch (UnsupportedEncodingException impossible) {
            throw new IllegalStateException("UTF-8 is always available", impossible);
        }
    }
}
