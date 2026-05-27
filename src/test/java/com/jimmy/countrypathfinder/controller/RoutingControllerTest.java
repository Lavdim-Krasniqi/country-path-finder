package com.jimmy.countrypathfinder.controller;

import com.jimmy.countrypathfinder.exception.GlobalExceptionHandler;
import com.jimmy.countrypathfinder.exception.NoRouteFoundException;
import com.jimmy.countrypathfinder.service.RoutingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoutingController.class)
@Import(GlobalExceptionHandler.class)
class RoutingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RoutingService routingService;

    @Test
    void getRoute_validRoute_returnsOkWithRoute() throws Exception {
        when(routingService.findRoute("CZE", "ITA")).thenReturn(List.of("CZE", "AUT", "ITA"));

        mockMvc.perform(get("/routing/CZE/ITA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route", hasSize(3)))
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"))
                .andExpect(jsonPath("$.route[2]").value("ITA"));
    }

    @Test
    void getRoute_sameCountry_returnsOkWithSingleElement() throws Exception {
        when(routingService.findRoute("CZE", "CZE")).thenReturn(List.of("CZE"));

        mockMvc.perform(get("/routing/CZE/CZE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route", hasSize(1)))
                .andExpect(jsonPath("$.route[0]").value("CZE"));
    }

    @Test
    void getRoute_noLandRoute_returns400() throws Exception {
        when(routingService.findRoute("CZE", "JPN"))
                .thenThrow(new NoRouteFoundException("No land route found from CZE to JPN"));

        mockMvc.perform(get("/routing/CZE/JPN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void getRoute_unknownCountry_returns400() throws Exception {
        when(routingService.findRoute("CZE", "XXX"))
                .thenThrow(new NoRouteFoundException("Country not found: XXX"));

        mockMvc.perform(get("/routing/CZE/XXX"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Country not found: XXX"));
    }

    @Test
    void getRoute_contentTypeIsJson() throws Exception {
        when(routingService.findRoute("CZE", "ITA")).thenReturn(List.of("CZE", "AUT", "ITA"));

        mockMvc.perform(get("/routing/CZE/ITA"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));
    }
}
