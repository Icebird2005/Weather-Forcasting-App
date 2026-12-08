package data_access;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NavigableMap;
import java.util.TreeMap;

import entity.Location;

/**
 * The list of cities that ships with the app. It answers a name prefix without
 * using the network.
 */
public class CityIndex {

    private final NavigableMap<String, List<Location>> byName;

    /**
     * Creates the index. The order of the list is kept, so pass the cities
     * biggest first if you want the best known city first.
     * @param cities the cities to put in the index
     */
    public CityIndex(List<Location> cities) {
        this.byName = new TreeMap<>();
        for (Location city : cities) {
            final String key = normalize(city.getName());
            List<Location> group = this.byName.get(key);
            if (group == null) {
                group = new ArrayList<>();
                this.byName.put(key, group);
            }
            group.add(city);
        }
    }

    /**
     * Finds cities whose name starts with the given text.
     * @param prefix what the user typed
     * @param limit the most cities to return
     * @return the cities, in the order they were given to the index
     */
    public List<Location> startingWith(String prefix, int limit) {
        final List<Location> found = new ArrayList<>();
        final String key = normalize(prefix);
        if (key.isEmpty()) {
            return found;
        }

        for (List<Location> group : this.byName.subMap(key, key + Character.MAX_VALUE).values()) {
            for (Location city : group) {
                found.add(city);
                if (found.size() == limit) {
                    return found;
                }
            }
        }
        return found;
    }

    /**
     * Makes a name easy to compare: no accents, no capitals, no extra spaces.
     * @param text the text to change
     * @return the text to compare with
     */
    static String normalize(String text) {
        final String withoutAccents = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return withoutAccents.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ENGLISH);
    }
}
