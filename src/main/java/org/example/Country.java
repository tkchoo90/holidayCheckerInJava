package org.example;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

// Ignores any JSON fields that aren't defined in this class
@JsonIgnoreProperties(ignoreUnknown = true)
public class Country {
    @JsonProperty("countryCode")
    String countryCode;

    @JsonProperty("name")
    String name;

    public Country() {
    }

    public Country(String countryCode, String name) {

        this.countryCode = countryCode;

        this.name = name;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
