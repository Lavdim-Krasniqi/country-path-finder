# Country Path Finder

A Spring Boot service that calculates the shortest land route between two countries.

## Requirements

- Java 21
- Maven 3.6+

## Build

```bash
mvn clean package
```

## Run

```bash
mvn spring-boot:run
```

Or run the JAR directly after building:

```bash
java -jar target/country-path-finder-1.0.0.jar
```

The application starts on port `8080`. On startup, it loads country data from the [mledoze/countries](https://raw.githubusercontent.com/mledoze/countries/master/countries.json) dataset and builds a border graph.

## API

### GET /routing/{origin}/{destination}

Returns the shortest land route between two countries identified by their `cca3` codes.

**Success (200)**

```
GET /routing/CZE/ITA
```

```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

**No land route (400)**

```
GET /routing/CZE/JPN
```

```json
{
  "error": "No land route found from CZE to JPN"
}
```

**Unknown country (400)**

```
GET /routing/CZE/XXX
```

```json
{
  "error": "Country not found: XXX"
}
```

## API Documentation

Once the application is running, interactive API documentation is available via Swagger UI:

- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- OpenAPI JSON spec: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## Tests

```bash
mvn test
```

The project has three layers of tests:

- `RoutingServiceTest` — unit tests for the BFS routing logic, no Spring context loaded
- `RoutingControllerTest` — web layer slice tests using `@WebMvcTest` and `MockMvc`
- `RoutingIntegrationTest` — full stack integration tests using `@SpringBootTest` with a real servlet container and `WebTestClient`

## Algorithm

BFS (Breadth-First Search) over a country border graph. BFS guarantees the shortest path and runs in O(V + E) where V is the number of countries and E is the total number of border relationships (~250 countries, ~700 borders). The graph is built once at startup and held in memory.

## Tech Stack

- Java 21
- Spring Boot 3.2.5
- Spring WebFlux (`WebClient` for fetching country data, `WebTestClient` for integration tests)
- Maven
