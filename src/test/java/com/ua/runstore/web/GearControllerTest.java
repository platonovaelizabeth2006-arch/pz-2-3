package com.ua.runstore.web;

import com.ua.runstore.exception.GearNotFoundException;
import com.ua.runstore.service.GearService;
import com.ua.runstore.web.dto.GearCardDto;
import com.ua.runstore.web.dto.GearDetailDto;
import com.ua.runstore.web.dto.SpecItemDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GearController.class)
class GearControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GearService gearService;

    @Test
    void list_returnsCardsJson() throws Exception {
        when(gearService.findAll(null, null, null, null)).thenReturn(List.of(
                new GearCardDto(1L, "Garmin Forerunner 55", "Garmin", new BigDecimal("8499.00"), "/img.jpg")
        ));

        mockMvc.perform(get("/api/gear"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Garmin Forerunner 55"));
    }

    @Test
    void categories_returnsUniqueSortedCategories() throws Exception {
        when(gearService.findCategories()).thenReturn(List.of("GPS-годинники", "Бігові кросівки"));

        mockMvc.perform(get("/api/gear/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0]").value("GPS-годинники"));
    }

    @Test
    void getOne_whenNotFound_returns404ErrorResponse() throws Exception {
        when(gearService.findById(999L)).thenThrow(new GearNotFoundException(999L));

        mockMvc.perform(get("/api/gear/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void create_withValidBody_returns201() throws Exception {
        when(gearService.create(any())).thenReturn(new GearDetailDto(
                1L, "Garmin Forerunner 55", "Garmin", "GPS-годинники",
                new BigDecimal("8499.00"), "GPS", List.of(), List.of(new SpecItemDto("Вага", "37 г"))
        ));

        String validJson = """
                {
                  "title": "Garmin Forerunner 55",
                  "brand": "Garmin",
                  "category": "GPS-годинники",
                  "price": 8499.00
                }
                """;

        mockMvc.perform(post("/api/gear")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_withInvalidBody_returns400() throws Exception {
        mockMvc.perform(post("/api/gear")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"category\":\"\",\"price\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
