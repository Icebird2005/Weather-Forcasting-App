package interface_adapter.tomorrow_forecast;

/**
 * What the tomorrow card shows.
 */
public class TomorrowForecastState {

    private String dayText = "";
    private String temperatureText = "";
    private String conditionText = "";
    private String precipitationText = "";
    private String windText = "";
    private String adviceText = "";
    private String errorMessage = "";

    public String getDayText() {
        return this.dayText;
    }

    public void setDayText(String dayText) {
        this.dayText = dayText;
    }

    public String getTemperatureText() {
        return this.temperatureText;
    }

    public void setTemperatureText(String temperatureText) {
        this.temperatureText = temperatureText;
    }

    public String getConditionText() {
        return this.conditionText;
    }

    public void setConditionText(String conditionText) {
        this.conditionText = conditionText;
    }

    public String getPrecipitationText() {
        return this.precipitationText;
    }

    public void setPrecipitationText(String precipitationText) {
        this.precipitationText = precipitationText;
    }

    public String getWindText() {
        return this.windText;
    }

    public void setWindText(String windText) {
        this.windText = windText;
    }

    public String getAdviceText() {
        return this.adviceText;
    }

    public void setAdviceText(String adviceText) {
        this.adviceText = adviceText;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
