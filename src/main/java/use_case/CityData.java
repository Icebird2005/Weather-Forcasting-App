package use_case;

import entity.Location;

/**
 * A city as the layers outside the use cases see it: plain data, not an entity.
 * <p>
 * Entities never cross into the interface adapter layer, so the controllers,
 * the presenters and the view models pass this around instead of {@link Location}.
 */
public class CityData {

    private final String name;
    private final String region;
    private final String country;
    private final double latitude;
    private final double longitude;

    /**
     * Creates the plain data.
     * @param name the city name
     * @param region the state or province; may be empty
     * @param country the country; may be empty
     * @param latitude the latitude
     * @param longitude the longitude
     */
    public CityData(String name, String region, String country, double latitude, double longitude) {
        this.name = name;
        this.region = region == null ? "" : region;
        this.country = country == null ? "" : country;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * Makes the plain data out of an entity.
     * @param location the city entity
     * @return the same city as plain data
     */
    public static CityData of(Location location) {
        return new CityData(location.getName(), location.getRegion(), location.getCountry(),
                location.getLatitude(), location.getLongitude());
    }

    /**
     * Makes an entity out of the plain data, for a data access object to use.
     * @return the city entity
     */
    public Location toLocation() {
        return new Location(this.name, this.region, this.country, this.latitude, this.longitude);
    }

    public String getName() {
        return this.name;
    }

    public String getRegion() {
        return this.region;
    }

    public String getCountry() {
        return this.country;
    }

    public double getLatitude() {
        return this.latitude;
    }

    public double getLongitude() {
        return this.longitude;
    }

    /**
     * Returns the name to show to the user, for example "Toronto - Ontario, Canada".
     * @return the name to show
     */
    public String displayName() {
        final StringBuilder text = new StringBuilder(this.name);
        if (!this.region.isEmpty()) {
            text.append(" - ").append(this.region);
        }
        if (!this.country.isEmpty()) {
            text.append(", ").append(this.country);
        }
        return text.toString();
    }
}
