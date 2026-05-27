package com.jimmy.countrypathfinder.loader;

import com.jimmy.countrypathfinder.model.Country;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class CountryDataLoader implements CountryLoader {

    private static final Logger log = LoggerFactory.getLogger(CountryDataLoader.class);

    @Value("${countries.data.url:https://raw.githubusercontent.com/mledoze/countries/master/countries.json}")
    private String countriesDataUrl;

    private final WebClient webClient;

    public CountryDataLoader(WebClient webClient) {
        this.webClient = webClient;
    }

    public Country[] loadCountries() {
        log.info("Loading country data from {}", countriesDataUrl);
        Country[] countries = webClient.get()
                .uri(countriesDataUrl)
                .retrieve()
                .bodyToMono(Country[].class)
                .block();
        log.info("Loaded {} countries", countries != null ? countries.length : 0);
        return countries;
    }
}
