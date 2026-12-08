package data_access;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import entity.Location;
import use_case.RemoteServiceException;

/**
 * The second step of the city search: common short names.
 * It turns "nyc" into "new york" and then looks that up in the local list.
 */
public class AliasSuggestionHandler extends SuggestionHandler {

    private final Map<String, String> aliases;
    private final CityIndex index;

    /**
     * Creates the step with the built in short names.
     * @param index the city list that comes with the app
     */
    public AliasSuggestionHandler(CityIndex index) {
        this(index, defaultAliases());
    }

    /**
     * Creates the step with the given short names. Tests use this.
     * @param index the city list that comes with the app
     * @param aliases short name to city name
     */
    public AliasSuggestionHandler(CityIndex index, Map<String, String> aliases) {
        this.index = index;
        this.aliases = aliases;
    }

    @Override
    public Optional<List<Location>> handle(String query, int limit) throws RemoteServiceException {
        final String cityName = this.aliases.get(query.trim().toLowerCase(Locale.ENGLISH));
        final Optional<List<Location>> answer;
        if (cityName == null) {
            answer = askNext(query, limit);
        }
        else {
            final List<Location> found = this.index.startingWith(cityName, limit);
            if (found.isEmpty()) {
                answer = askNext(query, limit);
            }
            else {
                answer = Optional.of(found);
            }
        }
        return answer;
    }

    private static Map<String, String> defaultAliases() {
        final Map<String, String> aliases = new HashMap<>();
        aliases.put("nyc", "new york");
        aliases.put("sf", "san francisco");
        aliases.put("philly", "philadelphia");
        aliases.put("vegas", "las vegas");
        aliases.put("dc", "washington");
        aliases.put("hk", "hong kong");
        return aliases;
    }
}
