# Informationsblatt: Slice-Tests mit `@WebMvcTest`

---

## 1. Warum reicht ein Unit-Test für den Controller nicht aus?

Ein Unit-Test prüft die **Logik** einer Klasse als reines Java-Objekt:

```java
// Unit-Test: Methode wird direkt aufgerufen
List<TodoDto> result = controller.getAllTodos();
assertThat(result).hasSize(1);
```

Was dieser Test **nicht** prüft:

| Thema                    | Warum nicht geprüft                                  |
|--------------------------|------------------------------------------------------|
| HTTP-Methode (GET/POST)  | Die Methode wird direkt aufgerufen, nicht per HTTP   |
| URL-Mapping (`/api/todos`) | Kein HTTP-Request, kein DispatcherServlet          |
| HTTP-Statuscode (200, 201, 404) | `ResponseEntity` kann man "lügen" lassen     |
| JSON-Serialisierung      | Kein Jackson-Aufruf im Unit-Test                    |
| Fehlerbehandlung         | Spring-Mechanismen laufen nicht                      |

Ein **Slice-Test** schließt diese Lücken, ohne die gesamte Anwendung zu starten.

---

## 2. Was ist ein Slice-Test?

Spring Boot kann **gezielt einzelne Schichten** der Anwendung für Tests hochfahren.  
Jede solche „Scheibe" heißt **Slice**.

| Annotation           | Gestartete Schicht        | Typischer Einsatz                    |
|----------------------|---------------------------|--------------------------------------|
| `@WebMvcTest`        | Web-Layer (MVC)           | Controller, Filter, JSON-Mapping     |
| `@DataJpaTest`       | Persistence-Layer (JPA)   | Repositories mit Test-Datenbank      |
| `@JsonTest`          | Jackson-Konfiguration     | Serialisierung/Deserialisierung       |

Bei `@WebMvcTest` wird gestartet:
- `DispatcherServlet` (Spring MVC-Kern)
- Alle `@Controller`, `@ControllerAdvice`, `@JsonComponent` im Kontext
- `MockMvc` – ein Test-HTTP-Client ohne echten Netzwerk-Port

**Nicht gestartet:**
- `@Service`, `@Repository`, `@Component`
- Datenbank-Verbindungen
- Gesamter Spring-Kontext

---

## 3. Aufbau eines `@WebMvcTest`-Tests am Beispiel: Todo-API

### 3.1 Produktiv-Code (zur Orientierung)

```java
// TodoDto.java
public record TodoDto(Long id, String title, boolean done) {}

// TodoNotFoundException.java
@ResponseStatus(HttpStatus.NOT_FOUND)
public class TodoNotFoundException extends RuntimeException {
    public TodoNotFoundException(Long id) {
        super("Todo " + id + " nicht gefunden");
    }
}

// TodoController.java
@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    public List<TodoDto> getAllTodos() {
        return todoService.findAll();
    }

    @GetMapping("/{id}")
    public TodoDto getTodoById(@PathVariable Long id) {
        return todoService.findById(id);   // wirft TodoNotFoundException → 404
    }

    @PostMapping
    public ResponseEntity<TodoDto> createTodo(@RequestBody TodoDto dto) {
        TodoDto saved = todoService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
```

---

### 3.2 Slice-Test

```java
@WebMvcTest(TodoController.class)           // (1) Nur Web-Layer starten
class TodoControllerSliceTest {

    @Autowired
    private MockMvc mockMvc;                // (2) HTTP-Test-Client

    @Autowired
    private ObjectMapper objectMapper;      // (3) JSON ↔ Java

    @MockitoBean                            // (4) Mock im Spring-Kontext
    private TodoService todoService;

    // --- GET /api/todos → 200 + JSON-Array -----------------------------------

    @Test
    void getAllTodos_returns200WithJsonArray() throws Exception {
        // Arrange: Mock konfigurieren
        when(todoService.findAll())
                .thenReturn(List.of(new TodoDto(1L, "Einkaufen", false)));

        // Act + Assert: HTTP-Request simulieren und Ergebnis prüfen
        mockMvc.perform(get("/api/todos"))
               .andExpect(status().isOk())                      // HTTP 200?
               .andExpect(jsonPath("$").isArray())              // Array?
               .andExpect(jsonPath("$[0].id").value(1))         // Feld id?
               .andExpect(jsonPath("$[0].title").value("Einkaufen"))
               .andExpect(jsonPath("$[0].done").value(false));
    }

    // --- GET /api/todos/{id} → 200 + JSON-Objekt ----------------------------

    @Test
    void getTodoById_whenFound_returns200() throws Exception {
        when(todoService.findById(1L))
                .thenReturn(new TodoDto(1L, "Lernen", false));

        mockMvc.perform(get("/api/todos/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.title").value("Lernen"));
    }

    // --- GET /api/todos/{id} → 404 bei unbekannter ID -----------------------

    @Test
    void getTodoById_whenNotFound_returns404() throws Exception {
        when(todoService.findById(99L))
                .thenThrow(new TodoNotFoundException(99L));

        mockMvc.perform(get("/api/todos/99"))
               .andExpect(status().isNotFound());   // HTTP 404
    }

    // --- POST /api/todos → 201 + angelegtes Objekt im Body ------------------

    @Test
    void createTodo_returns201WithCreatedTodo() throws Exception {
        var dto   = new TodoDto(null, "Sport", false);   // ohne ID (noch nicht gespeichert)
        var saved = new TodoDto(5L,   "Sport", false);   // mit ID  (aus dem Service)

        when(todoService.create(any())).thenReturn(saved);

        mockMvc.perform(post("/api/todos")
                       .contentType(MediaType.APPLICATION_JSON)
                       .content(objectMapper.writeValueAsString(dto)))  // DTO → JSON
               .andExpect(status().isCreated())                          // HTTP 201
               .andExpect(jsonPath("$.id").value(5))
               .andExpect(jsonPath("$.title").value("Sport"));
    }
}
```

---

## 4. Schlüssel-Konzepte im Vergleich

| Konzept            | Unit-Test                  | Slice-Test (`@WebMvcTest`)                   |
|--------------------|----------------------------|----------------------------------------------|
| Service-Mock       | `@Mock` (Mockito)          | `@MockitoBean` (Spring-Kontext)              |
| Controller-Instanz | `@InjectMocks` (Mockito)   | Automatisch von Spring erstellt              |
| HTTP-Request       | Direkter Methodenaufruf    | `mockMvc.perform(get(...))` / `post(...)`    |
| Status-Prüfung     | Nicht möglich              | `.andExpect(status().isOk())`                |
| JSON-Prüfung       | Nicht möglich              | `.andExpect(jsonPath("$.name").value(...))`  |
| Spring-Kontext     | Keiner                     | Nur Web-Layer                                |

---

## 5. Wichtige MockMvc-Methoden im Überblick

```java
// --- Requests ausführen ---
mockMvc.perform(get("/api/todos"))
mockMvc.perform(get("/api/todos/{id}", 1L))
mockMvc.perform(post("/api/todos")
           .contentType(MediaType.APPLICATION_JSON)
           .content(objectMapper.writeValueAsString(dto)))

// --- Antwort prüfen ---
.andExpect(status().isOk())            // 200
.andExpect(status().isCreated())       // 201
.andExpect(status().isNotFound())      // 404
.andExpect(status().isBadRequest())    // 400

// --- JSON mit JsonPath prüfen ---
.andExpect(jsonPath("$.name").value("Stift"))    // Feld in Objekt
.andExpect(jsonPath("$[0].name").value("Stift")) // Erstes Element im Array
.andExpect(jsonPath("$").isArray())              // Ist es ein Array?
.andExpect(jsonPath("$.id").isNumber())          // Ist das Feld eine Zahl?
```

---

## 6. `@MockitoBean` vs. `@Mock`

| | `@Mock` (Mockito) | `@MockitoBean` (Spring) |
|---|---|---|
| **Kontext** | Kein Spring-Kontext | Spring-Applikationskontext |
| **Verwendung** | Unit-Tests | `@WebMvcTest`, `@SpringBootTest` |
| **Einbindung** | `@InjectMocks` / Konstruktor | Automatisch durch Spring |
| **Import** | `org.mockito.Mock` | `org.springframework.test.context.bean.override.mockito.MockitoBean` |

> `@MockitoBean` ersetzt seit Spring Boot 3.4 das ältere `@MockBean`.  
> Beide Annotationen bewirken dasselbe; `@MockBean` gilt als veraltet (deprecated).

---

## 7. Warum `@ResponseStatus` auf der Exception?

```java
@ResponseStatus(HttpStatus.NOT_FOUND)   // Spring wandelt diese Exception → HTTP 404
public class TodoNotFoundException extends RuntimeException { ... }
```

Spring Boot registriert automatisch einen `ResponseStatusExceptionResolver`.  
Wenn eine mit `@ResponseStatus` annotierte Exception unkontrolliert aus einer  
Controller-Methode herauskommt, setzt Spring den entsprechenden HTTP-Status.

Dies funktioniert sowohl im echten Server als auch in `@WebMvcTest`-Tests.
