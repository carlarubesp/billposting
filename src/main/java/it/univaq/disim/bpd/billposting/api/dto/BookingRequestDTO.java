package it.univaq.disim.bpd.billposting.api.dto;

import java.util.List;
import java.util.Map;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

public class BookingRequestDTO {

    @NotBlank(message = "Username is required")
    private String username;

    @NotEmpty(message = "At least one city is required")
    private List<String> cities;

    @NotEmpty(message = "Max prices are required")
    private Map<String, Double> maxPrices;

    @NotBlank(message = "Poster format is required")
    private String posterFormat;

    private String strategy = "expensive";

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getCities() {
        return cities;
    }

    public void setCities(List<String> cities) {
        this.cities = cities;
    }

    public Map<String, Double> getMaxPrices() {
        return maxPrices;
    }

    public void setMaxPrices(Map<String, Double> maxPrices) {
        this.maxPrices = maxPrices;
    }

    public String getPosterFormat() {
        return posterFormat;
    }

    public void setPosterFormat(String posterFormat) {
        this.posterFormat = posterFormat;
    }

    public String getStrategy() {
        return strategy;
    }

    public void setStrategy(String strategy) {
        this.strategy = strategy;
    }
}
