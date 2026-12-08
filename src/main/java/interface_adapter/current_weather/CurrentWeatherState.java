package interface_adapter.current_weather;

import entity.Location;

/**
 * What the current weather card shows.
 */
public class CurrentWeatherState {

    private Location location;
    private String cityText = "";
    private String temperatureText = "";
    private String feelsLikeText = "";
    private String conditionText = "";
    private String humidityText = "";
    private String windText = "";
    private String errorMessage = "";

    public String getCityText() {
        return this.cityText;
    }

    public void setCityText(String cityText) {
        this.cityText = cityText;
    }

    public String getTemperatureText() {
        return this.temperatureText;
    }

    public void setTemperatureText(String temperatureText) {
        this.temperatureText = temperatureText;
    }

    public String getFeelsLikeText() {
        return this.feelsLikeText;
    }

    public void setFeelsLikeText(String feelsLikeText) {
        this.feelsLikeText = feelsLikeText;
    }

    public String getConditionText() {
        return this.conditionText;
    }

    public void setConditionText(String conditionText) {
        this.conditionText = conditionText;
    }

    public String getHumidityText() {
        return this.humidityText;
    }

    public void setHumidityText(String humidityText) {
        this.humidityText = humidityText;
    }

    public String getWindText() {
        return this.windText;
    }

    public void setWindText(String windText) {
        this.windText = windText;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * The city this card is showing, or null when it is showing nothing.
     * @return the city on the card
     */
    public Location getLocation() {
        return this.location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }
}
