package com.jimmy.countrypathfinder.service;

import com.jimmy.countrypathfinder.exception.NoRouteFoundException;
import com.jimmy.countrypathfinder.loader.CountryLoader;
import com.jimmy.countrypathfinder.model.Country;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RoutingServiceTest {

    private RoutingService routingService;

    @BeforeEach
    void setup() {
        CountryLoader mockLoader = mock(CountryLoader.class);
        when(mockLoader.loadCountries()).thenReturn(testCountries());
        routingService = new RoutingService(mockLoader);
        routingService.init();
    }

    @Test
    void findRoute_sameCountry_returnsSingleElement() {
        List<String> route = routingService.findRoute("CZE", "CZE");
        assertThat(route).containsExactly("CZE");
    }

    @Test
    void findRoute_directNeighbors_returnsTwoElements() {
        List<String> route = routingService.findRoute("CZE", "AUT");
        assertThat(route).containsExactly("CZE", "AUT");
    }

    @Test
    void findRoute_twoHops_returnsShortest() {
        // CZE -> AUT -> ITA
        List<String> route = routingService.findRoute("CZE", "ITA");
        assertThat(route).startsWith("CZE").endsWith("ITA").hasSize(3);
        assertThat(route.get(1)).isEqualTo("AUT");
    }

    @Test
    void findRoute_multipleHops_findsPath() {
        // CZE -> AUT -> CHE -> FRA
        List<String> route = routingService.findRoute("CZE", "FRA");
        assertThat(route).first().isEqualTo("CZE");
        assertThat(route).last().isEqualTo("FRA");
        assertThat(route.size()).isGreaterThan(2);
    }

    @Test
    void findRoute_islandCountry_throwsNoRouteFoundException() {
        assertThatThrownBy(() -> routingService.findRoute("CZE", "JPN"))
                .isInstanceOf(NoRouteFoundException.class)
                .hasMessageContaining("No land route");
    }

    @Test
    void findRoute_unknownOrigin_throwsNoRouteFoundException() {
        assertThatThrownBy(() -> routingService.findRoute("XXX", "ITA"))
                .isInstanceOf(NoRouteFoundException.class)
                .hasMessageContaining("XXX");
    }

    @Test
    void findRoute_unknownDestination_throwsNoRouteFoundException() {
        assertThatThrownBy(() -> routingService.findRoute("CZE", "XXX"))
                .isInstanceOf(NoRouteFoundException.class)
                .hasMessageContaining("XXX");
    }

    @Test
    void findRoute_bothIslands_throwsNoRouteFoundException() {
        assertThatThrownBy(() -> routingService.findRoute("JPN", "NZL"))
                .isInstanceOf(NoRouteFoundException.class);
    }

    private Country[] testCountries() {
        return new Country[]{
                country("CZE", "AUT", "DEU", "POL", "SVK"),
                country("AUT", "CZE", "DEU", "HUN", "ITA", "LIE", "SVK", "SVN", "CHE"),
                country("ITA", "AUT", "FRA", "SMR", "SVN", "VAT", "CHE"),
                country("DEU", "AUT", "BEL", "CZE", "DNK", "FRA", "LUX", "NLD", "POL", "CHE"),
                country("FRA", "AND", "BEL", "DEU", "ITA", "LUX", "MCO", "ESP", "CHE"),
                country("CHE", "AUT", "FRA", "ITA", "LIE", "DEU"),
                country("POL", "BLR", "CZE", "DEU", "LTU", "RUS", "SVK", "UKR"),
                country("SVK", "AUT", "CZE", "HUN", "POL", "UKR"),
                country("HUN", "AUT", "HRV", "ROU", "SRB", "SVK", "SVN", "UKR"),
                country("JPN", Collections.emptyList()),
                country("NZL", Collections.emptyList()),
        };
    }

    private Country country(String cca3, String... borders) {
        return new Country(cca3, borders.length > 0 ? List.of(borders) : Collections.emptyList());
    }

    private Country country(String cca3, List<String> borders) {
        return new Country(cca3, borders);
    }
}
