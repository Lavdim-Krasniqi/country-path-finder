package com.jimmy.countrypathfinder;

import com.jimmy.countrypathfinder.loader.CountryDataLoader;
import com.jimmy.countrypathfinder.loader.CountryLoader;
import com.jimmy.countrypathfinder.model.Country;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RoutingIntegrationTest {

    @TestConfiguration
    static class TestConfig {

        @Bean(name = "testCountryLoader")
        @Primary
        CountryLoader countryLoader() {
            CountryLoader loader = mock(CountryLoader.class);
            when(loader.loadCountries()).thenReturn(new Country[]{
                    country("CZE", "AUT", "DEU", "POL", "SVK"),
                    country("AUT", "CZE", "DEU", "HUN", "ITA", "SVN", "CHE"),
                    country("ITA", "AUT", "FRA", "SVN", "CHE"),
                    country("DEU", "AUT", "BEL", "CZE", "DNK", "FRA", "LUX", "NLD", "POL", "CHE"),
                    country("FRA", "AND", "BEL", "DEU", "ITA", "LUX", "MCO", "ESP", "CHE"),
                    country("CHE", "AUT", "FRA", "ITA", "DEU"),
                    country("POL", "BLR", "CZE", "DEU", "LTU", "RUS", "SVK", "UKR"),
                    country("JPN", Collections.emptyList()),
                    country("NZL", Collections.emptyList()),
            });
            return loader;
        }

        private Country country(String cca3, String... borders) {
            return new Country(cca3, List.of(borders));
        }

        private Country country(String cca3, List<String> borders) {
            return new Country(cca3, borders);
        }
    }

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void routing_CZE_to_ITA_returnsOkWithRoute() {
        webTestClient.get().uri("/routing/CZE/ITA")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.route[0]").isEqualTo("CZE")
                .jsonPath("$.route[-1]").isEqualTo("ITA");
    }

    @Test
    void routing_CZE_to_ITA_returnsShortestPath() {
        webTestClient.get().uri("/routing/CZE/ITA")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.route.length()").isEqualTo(3)
                .jsonPath("$.route[0]").isEqualTo("CZE")
                .jsonPath("$.route[1]").isEqualTo("AUT")
                .jsonPath("$.route[2]").isEqualTo("ITA");
    }

    @Test
    void routing_directNeighbors_returnsTwoHops() {
        webTestClient.get().uri("/routing/CZE/AUT")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.route.length()").isEqualTo(2)
                .jsonPath("$.route[0]").isEqualTo("CZE")
                .jsonPath("$.route[1]").isEqualTo("AUT");
    }

    @Test
    void routing_sameCountry_returnsSingleElement() {
        webTestClient.get().uri("/routing/CZE/CZE")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.route.length()").isEqualTo(1)
                .jsonPath("$.route[0]").isEqualTo("CZE");
    }

    @Test
    void routing_multipleHops_startsAndEndsCorrectly() {
        webTestClient.get().uri("/routing/CZE/FRA")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.route[0]").isEqualTo("CZE")
                .jsonPath("$.route[-1]").isEqualTo("FRA");
    }

    @Test
    void routing_islandCountry_returns400WithErrorMessage() {
        webTestClient.get().uri("/routing/CZE/JPN")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.error").exists();
    }

    @Test
    void routing_unknownOrigin_returns400WithErrorMessage() {
        webTestClient.get().uri("/routing/XXX/ITA")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.error").value((String v) -> org.assertj.core.api.Assertions.assertThat(v).contains("XXX"));
    }

    @Test
    void routing_unknownDestination_returns400WithErrorMessage() {
        webTestClient.get().uri("/routing/CZE/XXX")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.error").value((String v) -> org.assertj.core.api.Assertions.assertThat(v).contains("XXX"));
    }

    @Test
    void routing_responseContainsRouteField() {
        webTestClient.get().uri("/routing/CZE/ITA")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.route").exists();
    }
}
