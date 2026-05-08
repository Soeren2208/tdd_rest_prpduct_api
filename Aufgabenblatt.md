# Aufgabenblatt: TDD mit Spring Boot REST

> **Thema:** Einen REST-Controller testgetrieben mit Unit-Tests und Slice-Tests entwickeln  
> **Zeit:** 90 Minuten

---

## Überblick

Du entwickelst eine kleine REST-API für Produkte testgetrieben. Die API hat drei Endpunkte:

| Methode | Pfad                  | Beschreibung            |
|---------|-----------------------|-------------------------|
| GET     | `/api/products`       | Alle Produkte abrufen   |
| GET     | `/api/products/{id}`  | Produkt nach ID abrufen |
| POST    | `/api/products`       | Neues Produkt anlegen   |

---

## Was ist schon vorhanden?

Das Projekt enthält bereits **fertig testgetrieben entwickelten Code**, den du direkt nutzen kannst:

| Klasse / Interface        | Beschreibung                                                   |
|---------------------------|----------------------------------------------------------------|
| `ProductDto`              | Record mit `id`, `name`, `price`                               |
| `ProductService`          | Interface mit `findAll()`, `findById()`, `create()`            |
| `ProductServiceImpl`      | Implementierung mit ArrayList (keine Datenbank nötig)          |
| `ProductNotFoundException`| Wird geworfen, wenn ein Produkt nicht gefunden wird → HTTP 404 |
| `ProductServiceTest`      | Vollständige Tests für den Service (lies sie zur Orientierung!) |

**Deine Aufgabe:** Den `ProductController` testgetrieben entwickeln – zuerst mit Unit-Tests, dann mit Slice-Tests.

---

## Vorbereitung (ca. 5 Min)

1. Öffne das Projekt in IntelliJ IDEA
2. Führe alle Tests aus – alle sollten grün sein
3. Lies das **Informationsblatt zu Slice-Tests** (`Slice-Tests-Informationsblatt.md`)
4. Mach dich kurz mit `ProductService` und `ProductServiceTest` vertraut

---

## Phase 1: Controller Unit-Test mit Mockito (ca. 20 Min)

Öffne: `ProductControllerTest.java` und `ProductController.java`

Der Unit-Test prüft die **Logik** des Controllers als reines Java-Objekt.  
Der `ProductService` wird mit Mockito gemockt – es läuft kein Spring-Kontext.

### Aufgabe 1.1 – `getAllProducts()`

**Red:** Schreibe in `ProductControllerTest` einen Test für `getAllProducts()`:
- Mocke `service.findAll()` so, dass es eine Liste mit einem Testprodukt zurückgibt
- Rufe `controller.getAllProducts()` auf
- Prüfe, dass die zurückgegebene Liste das Testprodukt enthält
- **Führe den Test aus – er soll fehlschlagen**

**Green:** Implementiere `getAllProducts()` in `ProductController`:
- Delegiere an `service.findAll()` und gib das Ergebnis zurück
- **Führe den Test aus – er soll jetzt grün sein**

---

### Aufgabe 1.2 – `getProductById()`

**Red:** Schreibe einen Test für `getProductById(1L)`:
- Mocke `service.findById(1L)` mit einem Testprodukt
- Prüfe, dass der Controller dasselbe Produkt zurückgibt

**Green:** Implementiere `getProductById()` im Controller

---

### Aufgabe 1.3 – `createProduct()`

**Red:** Schreibe einen Test für `createProduct(dto)`:
- Der Rückgabetyp ist `ResponseEntity<ProductDto>`
- Mocke `service.create(dto)` mit einem gespeicherten Produkt (mit gesetzter ID)
- Prüfe: HTTP-Status **201 Created** im `ResponseEntity`
- Prüfe: Das Produkt im Body stimmt mit dem Mock-Ergebnis überein

**Green:** Implementiere `createProduct()` im Controller:
- Erstelle das Produkt über den Service
- Gib `ResponseEntity.status(HttpStatus.CREATED).body(saved)` zurück

---

### Kurze Reflexion nach Phase 1 (~2 Min)

Überlege kurz: Was testet dieser Unit-Test **nicht**?

<details>
<summary>Hinweis anzeigen</summary>

- Ob die URL `/api/products` korrekt gemappt ist
- Ob der richtige HTTP-Status-Code zurückgegeben wird
- Ob das Objekt korrekt als JSON serialisiert wird
- Ob ein fehlerhafter Request einen `404`-Fehler auslöst

</details>

---

## Phase 2: Controller Slice-Test mit `@WebMvcTest` (ca. 35 Min)

Öffne: `ProductControllerSliceTest.java`  
Lies zuerst das **Informationsblatt** falls du es noch nicht getan hast!

Der Slice-Test startet den Spring-Web-Layer und simuliert echte HTTP-Anfragen  
mit `MockMvc`. Der `ProductService` wird per `@MockitoBean` gemockt.

---

### Aufgabe 2.1 – `GET /api/products`

**Red:** Schreibe den Slice-Test:
```java
when(service.findAll()).thenReturn(List.of(new ProductDto(1L, "Stift", 1.50)));

mockMvc.perform(get("/api/products"))
       .andExpect(status().isOk())
       .andExpect(jsonPath("$[0].name").value("Stift"));
```
Führe den Test aus → er schlägt fehl, weil kein HTTP-Mapping existiert.

**Green:** Ergänze `@GetMapping` über `getAllProducts()` im Controller.  
Führe den Test erneut aus → grün.

---

### Aufgabe 2.2 – `GET /api/products/{id}` – Erfolgsfall

**Red:** Schreibe den Slice-Test für `GET /api/products/1`:
- Mocke `service.findById(1L)` mit einem Testprodukt
- Prüfe: HTTP 200, Name und Preis im JSON korrekt

**Green:** Ergänze `@GetMapping("/{id}")` und `@PathVariable Long id` im Controller

---

### Aufgabe 2.3 – `GET /api/products/{id}` – Fehlerfall 404

**Red:** Schreibe den Slice-Test für eine unbekannte ID:
- Lass `service.findById(99L)` eine `ProductNotFoundException` werfen
- Prüfe: HTTP 404

> Tipp: `ProductNotFoundException` ist bereits mit `@ResponseStatus(NOT_FOUND)`  
> annotiert – Spring wandelt sie automatisch in einen 404 um.

**Green:** Kein Code-Änderung nötig, wenn Phase 2.2 korrekt implementiert ist – der Test sollte bereits grün werden.

---

### Aufgabe 2.4 – `POST /api/products`

**Red:** Schreibe den Slice-Test für das Anlegen eines Produkts:
- Mocke `service.create(any())` mit einem gespeicherten Produkt (mit ID)
- Sende einen POST-Request mit dem Produkt-DTO als JSON-Body:
  ```java
  mockMvc.perform(post("/api/products")
             .contentType(MediaType.APPLICATION_JSON)
             .content(objectMapper.writeValueAsString(dto)))
  ```
- Prüfe: HTTP 201, `id` im JSON-Body gesetzt

**Green:** Ergänze `@PostMapping` und `@RequestBody` im Controller

---

### Abschluss-Reflexion (ca. 10 Min)

Diskutiert in der Gruppe:

1. **Was hat der Slice-Test gefunden, den der Unit-Test übersehen hätte?**
   - Fehlendes `@GetMapping` → Unit-Test merkt das nicht
   - Falscher HTTP-Status → Unit-Test prüft keinen HTTP-Status
   - Falscher JSON-Feldname → Unit-Test prüft keine Serialisierung

2. **Was testet `@WebMvcTest` immer noch nicht?**
   - Das Zusammenspiel mit dem echten Service
   - Datenbankoperationen
   - Das Verhalten der gesamten Anwendung von außen

3. **Was wäre die nächste Teststufe?**
   - `@SpringBootTest` mit echtem HTTP-Client (z. B. `TestRestTemplate` oder `WebTestClient`)

---

## Hilfreiche Annotationen im Überblick

| Annotation          | Wo                    | Bedeutung                                    |
|---------------------|-----------------------|----------------------------------------------|
| `@GetMapping`        | Controller-Methode    | HTTP GET                                     |
| `@GetMapping("/{id}")` | Controller-Methode  | HTTP GET mit Pfad-Variable                   |
| `@PostMapping`       | Controller-Methode    | HTTP POST                                    |
| `@PathVariable`      | Methodenparameter     | Wert aus der URL (`/products/{id}`)          |
| `@RequestBody`       | Methodenparameter     | JSON-Body → Java-Objekt                      |
| `@ResponseStatus`    | Exception-Klasse      | HTTP-Status bei dieser Exception             |
