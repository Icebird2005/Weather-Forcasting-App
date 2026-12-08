package entity;

import java.util.Objects;

/**
 * A city that the user can look at. A Location never changes after it is made.
 */
public class Location {

    private static final double MIN_LATITUDE = -90.0;
    private static final double MAX_LATITUDE = 90.0;
    private static final double MIN_LONGITUDE = -180.0;
    private static final double MAX_LONGITUDE = 180.0;

    private final String name;
    private final String region;
    private final String country;
    private final double latitude;
    private final double longitude;
    private final long population;

    /**
     * Creates a Location.
     * @param name the city name, for example "Toronto"
     * @param region the state or province, for example "Ontario"; may be empty
     * @param country the country name, for example "Canada"; may be empty
     * @param latitude the latitude, between -90 and 90
     * @param longitude the longitude, between -180 and 180
     * @throws IllegalArgumentException if the name is empty or the coordinates are out of range
     */
    public Location(String name, String region, String country, double latitude, double longitude) {
        this(name, region, country, latitude, longitude, 0L);
    }

    /**
     * Creates a Location that also knows how many people live there. The bigger
     * cities are shown first in the search list.
     * @param name the city name, for example "Toronto"
     * @param region the state or province, for example "Ontario"; may be empty
     * @param country the country name, for example "Canada"; may be empty
     * @param latitude the latitude, between -90 and 90
     * @param longitude the longitude, between -180 and 180
     * @param population how many people live there, or 0 if it is not known
     * @throws IllegalArgumentException if the name is empty or the coordinates are out of range
     */
    public Location(String name, String region, String country, double latitude, double longitude,
                    long population) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("City name cannot be empty");
        }
        if (latitude < MIN_LATITUDE || latitude > MAX_LATITUDE) {
            throw new IllegalArgumentException("Latitude is out of range: " + latitude);
        }
        if (longitude < MIN_LONGITUDE || longitude > MAX_LONGITUDE) {
            throw new IllegalArgumentException("Longitude is out of range: " + longitude);
        }
        this.name = name.trim();
        this.region = region == null ? "" : region.trim();
        this.country = country == null ? "" : country.trim();
        this.latitude = latitude;
        this.longitude = longitude;
        this.population = Math.max(0L, population);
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

    public long getPopulation() {
        return this.population;
    }

    /**
     * Returns the name to show to the user, for example "Toronto - Ontario, Canada".
     * The parts that are empty are left out.
     * @return the name to show
     */
    public String displayName() {
        final StringBuilder text = new StringBuilder(name);
        if (!region.isEmpty()) {
            text.append(" - ").append(region);
        }
        if (!country.isEmpty()) {
            text.append(", ").append(country);
        }
        return text.toString();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Location)) {
            return false;
        }
        final Location that = (Location) other;
        return Double.compare(latitude, that.latitude) == 0
                && Double.compare(longitude, that.longitude) == 0
                && name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, latitude, longitude);
    }

    @Override
    public String toString() {
        return "Location{" + displayName() + "}";
    }
}
