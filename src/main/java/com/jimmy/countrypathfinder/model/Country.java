package com.jimmy.countrypathfinder.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Country {

    @JsonProperty("cca3")
    private String cca3;

    @JsonProperty("borders")
    private List<String> borders;

    public Country() {}

    public Country(String cca3, List<String> borders) {
        this.cca3 = cca3;
        this.borders = borders;
    }

    public String getCca3() {
        return cca3;
    }

    public List<String> getBorders() {
        return borders != null ? borders : Collections.emptyList();
    }
}
