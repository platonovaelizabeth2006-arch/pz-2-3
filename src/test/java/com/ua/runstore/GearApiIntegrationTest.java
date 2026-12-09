package com.ua.runstore;

import com.jayway.jsonpath.JsonPath;
import com.ua.runstore.repository.GearRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class GearApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GearRepository repository;

    @BeforeEach
    void clearState() {
        repository.deleteAll();
    }

    private long givenGear(String title, String category, String price) throws Exception {
        String body = """
                {
                  "title": "%s",
                  "brand": "TestBrand",
                  "category": "%s",
                  "price": %s,
                  "description": "Опис товару у PostgreSQL",
                  "previewImageUrl": "/images/test.jpg",
                  "galleryUrls": ["/images/test-1.jpg", "/images/test-2.jpg"],
                  "specifications": [
                    {"title": "Вага", "value": "200 г"},
                    {"title": "Матеріал", "value": "Синтетика"}
                  ]
                }
                """.formatted(title, category, price);

        MvcResult result = mockMvc.perform(post("/api/gear")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    @Test
    void crudAndOrderedCollections_persistedInPostgres() throws Exception {
        long id = givenGear("Garmin Forerunner 55", "GPS-годинники", "8499.00");

        mockMvc.perform(get("/api/gear/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Garmin Forerunner 55"))
                .andExpect(jsonPath("$.category").value("GPS-годинники"))
                .andExpect(jsonPath("$.galleryUrls[0]").value("/images/test-1.jpg"))
                .andExpect(jsonPath("$.galleryUrls[1]").value("/images/test-2.jpg"))
                .andExpect(jsonPath("$.specifications[0].title").value("Вага"))
                .andExpect(jsonPath("$.specifications[1].title").value("Матеріал"));

        mockMvc.perform(delete("/api/gear/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/gear/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchFiltersAndCategories_workAgainstPostgres() throws Exception {
        givenGear("Garmin Forerunner 55", "GPS-годинники", "8499.00");
        givenGear("ASICS Novablast 4", "Бігові кросівки", "6290.00");
        givenGear("Salomon Pulse Belt", "Аксесуари", "1350.00");

        mockMvc.perform(get("/api/gear/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0]").value("GPS-годинники"));

        // Точний підрядок та діапазон цін
        mockMvc.perform(get("/api/gear")
                        .param("minPrice", "6000")
                        .param("maxPrice", "9000")
                        .param("q", "forerunner"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Garmin Forerunner 55"));

        // Межа LIKE: одруківка не знаходить результат
        mockMvc.perform(get("/api/gear").param("q", "гармин"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
