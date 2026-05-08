package de.tdd.productapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.tdd.productapi.dto.ProductDto;
import de.tdd.productapi.exception.ProductNotFoundException;
import de.tdd.productapi.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Phase 2: Slice-Test für den ProductController mit @WebMvcTest.
 *
 * @WebMvcTest startet nur den Web-Layer (DispatcherServlet, Controller,
 * Filter, ...). Service und Repository werden NICHT gestartet.
 *
 * @MockitoBean bindet einen Mockito-Mock in den Spring-Kontext ein
 * (Ersatz für @MockBean, das seit Spring Boot 3.4 als veraltet gilt).
 *
 * MockMvc simuliert echte HTTP-Anfragen, ohne einen Server zu starten.
 * So werden HTTP-Status, URL-Mapping und JSON-Serialisierung getestet –
 * Dinge, die ein Unit-Test nicht prüft.
 *
 * Workflow (TDD):
 *  1. Test schreiben → schlägt fehl, weil kein HTTP-Mapping existiert (red)
 *  2. HTTP-Annotationen im Controller ergänzen → Test wird grün (green)
 */
@WebMvcTest(ProductController.class)
class ProductControllerSliceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // @MockitoBean ersetzt den echten Service durch einen Mock im Spring-Kontext
    @MockitoBean
    private ProductService service;

    // -------------------------------------------------------------------------
    // Aufgabe 2.1 – GET /api/products → HTTP 200, JSON-Array
    // Prüfe: status().isOk() und jsonPath("$[0].name").value(...)
    // -------------------------------------------------------------------------
    @Test
    void getAllProducts_returns200WithJsonArray() throws Exception {
        // TODO: Schreibe deinen Test hier
    }

    // -------------------------------------------------------------------------
    // Aufgabe 2.2 – GET /api/products/{id} → HTTP 200, JSON-Objekt
    // Prüfe: status().isOk() und Felder name, price im JSON
    // -------------------------------------------------------------------------
    @Test
    void getProductById_whenFound_returns200() throws Exception {
        // TODO: Schreibe deinen Test hier
    }

    // -------------------------------------------------------------------------
    // Aufgabe 2.3 – GET /api/products/{id} → HTTP 404 bei unbekannter ID
    // Hinweis: Lass service.findById(99L) eine ProductNotFoundException werfen
    // -------------------------------------------------------------------------
    @Test
    void getProductById_whenNotFound_returns404() throws Exception {
        // TODO: Schreibe deinen Test hier
    }

    // -------------------------------------------------------------------------
    // Aufgabe 2.4 – POST /api/products → HTTP 201, Produkt im JSON-Body
    // Hinweis: Sende das DTO als JSON-Body mit .contentType(MediaType.APPLICATION_JSON)
    //          und .content(objectMapper.writeValueAsString(dto))
    // Prüfe: status().isCreated() und jsonPath("$.id").value(...)
    // -------------------------------------------------------------------------
    @Test
    void createProduct_returns201WithCreatedProduct() throws Exception {
        // TODO: Schreibe deinen Test hier
    }
}
