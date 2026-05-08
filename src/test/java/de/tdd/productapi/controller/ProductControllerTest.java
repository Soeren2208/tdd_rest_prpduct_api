package de.tdd.productapi.controller;

import de.tdd.productapi.dto.ProductDto;
import de.tdd.productapi.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Phase 1: Unit-Test für den ProductController.
 *
 * Hier wird der Controller als gewöhnliches Java-Objekt getestet.
 * Der ProductService wird mit Mockito gemockt (kein Spring-Kontext nötig).
 *
 * Workflow (TDD):
 *  1. Test schreiben → schlägt fehl (red)
 *  2. Methode in ProductController implementieren → Test wird grün (green)
 *  3. Ggf. refaktorieren (refactor)
 */
@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService service;

    @InjectMocks
    private ProductController controller;

    // -------------------------------------------------------------------------
    // Aufgabe 1.1 – getAllProducts()
    // Prüfe: Gibt controller.getAllProducts() genau das zurück, was
    //        service.findAll() liefert?
    // -------------------------------------------------------------------------
    @Test
    void getAllProducts_returnsListFromService() {
        // TODO: Schreibe deinen Test hier
    }

    // -------------------------------------------------------------------------
    // Aufgabe 1.2 – getProductById() – Erfolgsfall
    // Prüfe: Gibt controller.getProductById(1L) das gemockte Produkt zurück?
    // -------------------------------------------------------------------------
    @Test
    void getProductById_whenFound_returnsProduct() {
        // TODO: Schreibe deinen Test hier
    }

    // -------------------------------------------------------------------------
    // Aufgabe 1.3 – createProduct()
    // Prüfe: Hat die ResponseEntity den Status 201 Created?
    //        Enthält der Body das gespeicherte Produkt?
    // Hinweis: Der Rückgabetyp von createProduct() ist ResponseEntity<ProductDto>
    // -------------------------------------------------------------------------
    @Test
    void createProduct_returns201WithCreatedProduct() {
        // TODO: Schreibe deinen Test hier
    }
}
