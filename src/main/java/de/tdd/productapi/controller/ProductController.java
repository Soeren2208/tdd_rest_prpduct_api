package de.tdd.productapi.controller;

import de.tdd.productapi.dto.ProductDto;
import de.tdd.productapi.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST-Controller für Produkte.
 *
 * Phase 1 (Unit-Test): Implementiere die Methoden so, dass deine Unit-Tests in
 * ProductControllerTest grün werden. Der Service wird mit Mockito gemockt –
 * HTTP-Annotationen sind für Unit-Tests nicht nötig, aber du kannst sie schon
 * ergänzen.
 *
 * Phase 2 (Slice-Test): Ergänze die fehlenden HTTP-Annotationen (@GetMapping,
 * @PostMapping, @PathVariable, @RequestBody), damit deine @WebMvcTest-Tests
 * in ProductControllerSliceTest grün werden.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // -------------------------------------------------------------------------
    // Aufgabe 1.1 / 2.1 – Alle Produkte zurückgeben
    // HTTP-Methode: GET   Pfad: /api/products
    // Tipp Phase 2: @GetMapping ergänzen
    // -------------------------------------------------------------------------
    public List<ProductDto> getAllProducts() {
        // TODO: implementieren
        return null;
    }

    // -------------------------------------------------------------------------
    // Aufgabe 1.2 / 2.2 + 2.3 – Produkt nach ID zurückgeben
    // HTTP-Methode: GET   Pfad: /api/products/{id}
    // Tipp Phase 2: @GetMapping("/{id}") und @PathVariable ergänzen
    // Wirft ProductNotFoundException, wenn das Produkt nicht existiert → 404
    // -------------------------------------------------------------------------
    public ProductDto getProductById(Long id) {
        // TODO: implementieren
        return null;
    }

    // -------------------------------------------------------------------------
    // Aufgabe 1.3 / 2.4 – Neues Produkt anlegen
    // HTTP-Methode: POST  Pfad: /api/products
    // Tipp Phase 2: @PostMapping und @RequestBody ergänzen
    // Rückgabe: ResponseEntity mit HTTP 201 Created
    // -------------------------------------------------------------------------
    public ResponseEntity<ProductDto> createProduct(ProductDto dto) {
        // TODO: implementieren
        return null;
    }
}
