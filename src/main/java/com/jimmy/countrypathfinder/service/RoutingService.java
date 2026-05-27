package com.jimmy.countrypathfinder.service;

import com.jimmy.countrypathfinder.exception.NoRouteFoundException;
import com.jimmy.countrypathfinder.loader.CountryLoader;
import com.jimmy.countrypathfinder.model.Country;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RoutingService {

    private static final Logger log = LoggerFactory.getLogger(RoutingService.class);

    private final CountryLoader countryLoader;
    private Map<String, Set<String>> borderGraph;

    public RoutingService(CountryLoader countryLoader) {
        this.countryLoader = countryLoader;
    }

    @PostConstruct
    void init() {
        Country[] countries = countryLoader.loadCountries();
        borderGraph = buildGraph(countries);
        log.info("Border graph built with {} countries", borderGraph.size());
    }

    private Map<String, Set<String>> buildGraph(Country[] countries) {
        if (countries == null) return new HashMap<>();
        Map<String, Set<String>> graph = new HashMap<>(countries.length * 2);
        for (Country country : countries) {
            if (country.getCca3() != null) {
                graph.put(country.getCca3(), new HashSet<>(country.getBorders()));
            }
        }
        return graph;
    }

    public List<String> findRoute(String origin, String destination) {
        if (!borderGraph.containsKey(origin)) {
            throw new NoRouteFoundException("Country not found: " + origin);
        }
        if (!borderGraph.containsKey(destination)) {
            throw new NoRouteFoundException("Country not found: " + destination);
        }
        if (origin.equals(destination)) {
            return Collections.singletonList(origin);
        }
        return bfs(origin, destination);
    }

    //Breadth First Search Algorithm
    private List<String> bfs(String origin, String destination) {
        Map<String, String> parent = new HashMap<>();
        Queue<String> queue = new ArrayDeque<>();

        queue.add(origin);
        parent.put(origin, null);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            for (String neighbor : borderGraph.getOrDefault(current, Collections.emptySet())) {
                if (!borderGraph.containsKey(neighbor) || parent.containsKey(neighbor)) {
                    continue;
                }
                parent.put(neighbor, current);
                if (neighbor.equals(destination)) {
                    return reconstructPath(parent, destination);
                }
                queue.add(neighbor);
            }
        }

        throw new NoRouteFoundException("No land route found from " + origin + " to " + destination);
    }

    private List<String> reconstructPath(Map<String, String> parent, String destination) {
        LinkedList<String> path = new LinkedList<>();
        String current = destination;
        while (current != null) {
            path.addFirst(current);
            current = parent.get(current);
        }
        return path;
    }
}
