package com.jimmy.countrypathfinder.controller;

import com.jimmy.countrypathfinder.model.RouteResponse;
import com.jimmy.countrypathfinder.service.RoutingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/routing")
@Tag(name = "Routing", description = "Land route calculation between countries")
public class RoutingController {

    private final RoutingService routingService;

    public RoutingController(RoutingService routingService) {
        this.routingService = routingService;
    }

    @Operation(
            summary = "Find shortest land route",
            description = "Returns the shortest land route between two countries as a list of cca3 country codes. " +
                          "Returns HTTP 400 if no land route exists or if a country code is unknown."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Route found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RouteResponse.class),
                            examples = @ExampleObject(value = "{\"route\": [\"CZE\", \"AUT\", \"ITA\"]}")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "No land route exists or unknown country code",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"error\": \"No land route found from CZE to JPN\"}")
                    )
            )
    })
    @GetMapping("/{origin}/{destination}")
    public ResponseEntity<RouteResponse> getRoute(
            @Parameter(description = "Origin country cca3 code", example = "CZE") @PathVariable String origin,
            @Parameter(description = "Destination country cca3 code", example = "ITA") @PathVariable String destination) {
        List<String> route = routingService.findRoute(origin, destination);
        return ResponseEntity.ok(new RouteResponse(route));
    }
}
