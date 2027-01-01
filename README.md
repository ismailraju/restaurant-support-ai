# Restaurant Support AI

A learning Spring Boot project that exposes an AI-powered restaurant support assistant. It uses **Spring AI** with **Ollama** (`qwen2.5:3b`) to answer customer questions, and calls backend "tools" (Java methods) to fetch real data from an H2 database and public APIs instead of guessing.

> Built as a hands-on demo of Spring AI tool/function calling: the model decides *when* to call a tool, Spring executes the Java method, and the model uses the result to produce a structured response.

## What it can do

- **Order lookup** - fetch an order by order ID (status, restaurant, amount, refund eligibility, customer ID).
- **Customer lookup** - fetch customer details (name, age, status) by customer ID.
- **Order -> customer chaining** - answer "who placed order X?" by calling the order tool first, then the customer-details tool with the returned `customerId`.
- **Meal/recipe search** - search meals by main ingredient via [TheMealDB](https://www.themealdb.com/api.php) (returns up to 5 matches).
- **Restaurant search** - find restaurants in Dhaka (optionally by name/brand) via the [Overpass (OpenStreetMap)](https://overpass-api.de/) API.
- **Structured responses** - the assistant returns a validated JSON schema (`intent`, `answer`, `requiresHuman`, `confidence`).

## Tech stack

| Layer | Technology |
|---|---|
| Language / Build | Java 21, Gradle (wrapper) |
| Framework | Spring Boot 4.2.1 (WebMVC, Validation, Actuator) |
| AI | Spring AI 2.1.0 (`spring-ai-starter-model-ollama`) |
| LLM runtime | [Ollama](https://ollama.com/) (local) |
| Model | `qwen2.5:3b` (configurable) |
| Database | H2 in-memory + Spring Data JPA / Hibernate |
| External APIs | TheMealDB (meals), Overpass API / OpenStreetMap (restaurants) |
| Other | Lombok, Jakarta Validation |

## Architecture / workflow

### Spring AI tool-calling concept

This project follows the standard Spring AI tool-calling flow (the model asks to call a tool, Spring executes the Java method, and the result is sent back to the model):

![Spring AI tool calling flow](https://docs.spring.io/spring-ai/reference/1.0/_images/tools/tool-calling-01.jpg)

*Image source: [Spring AI Reference - Tool Calling](https://docs.spring.io/spring-ai/reference/1.0/api/tools.html).*

Another reference view (Spring AI tool calling flow):

![Spring AI tool search tool calling flow](https://raw.githubusercontent.com/spring-io/spring-io-static/refs/heads/main/blog/tzolov/20260615/spring-ai-tool-search-tool-calling-flow.png)

*Image source: Spring AI blog assets (`spring-io/spring-io-static`).*

### High-level flow (Spring AI + Spring + Ollama + tools)

```mermaid
flowchart TD
    A["Client / curl"] -->|"POST /api/v1/assistant/chat<br/>ChatRequest: message"| B["AssistantController"]
    B --> C["AssistantService"]

    C --> D["ChatClient.prompt()<br/>Spring AI"]
    D --> E["System prompt + user message<br/>AiConfig"]
    D --> F["Registered tools<br/>MealTools, RestaurantTools,<br/>OrderTools, CustomerDetailsTools"]

    D -->|"chat request + tool schemas"| G["Ollama REST API<br/>http://localhost:11434"]
    G --> H["qwen2.5:3b model"]

    H -->|"tool call request"| I{"Tool needed?"}
    I -- Yes --> J["Spring AI invokes @Tool method"]
    J --> K["MealTools.searchMeals"]
    J --> L["RestaurantTools.searchRestaurants"]
    J --> M["OrderTools.getOrderStatus"]
    J --> N["CustomerDetailsTools.getCustomerDetails"]

    K --> O["MealApiClient -> TheMealDB API"]
    L --> P["RestaurantApiClient -> Overpass API"]
    M --> Q["OrderService -> H2 / customer_order"]
    N --> R["CustomerDetailsService -> H2 / customer_details"]

    O --> S["Tool result"]
    P --> S
    Q --> S
    R --> S
    S -->|"tool result message"| G
    H -->|"may chain another tool call"| I

    I -- "No / final answer" --> T["Structured ChatResponse<br/>intent, answer, requiresHuman, confidence"]
    T --> U["Jakarta Validator"]
    U -->|valid| V["JSON response to client"]
    U -->|invalid| W["Error / exception handled"]
```

### Sequence diagram (API call -> Spring AI -> Ollama -> tool -> response)

```mermaid
sequenceDiagram
    autonumber
    actor User as Client
    participant API as AssistantController<br/>(Spring WebMVC)
    participant SVC as AssistantService
    participant CC as ChatClient<br/>(Spring AI)
    participant LLM as Ollama (qwen2.5:3b)
    participant TOOL as @Tool (e.g. OrderTools)
    participant DB as H2 / External API

    User->>API: POST /api/v1/assistant/chat {"message": "..."}
    API->>SVC: chat(message)
    SVC->>CC: prompt().user(message).tools(...).call()
    CC->>LLM: Prompt + system rules + tool schemas

    loop Tool-calling (0..n times)
        LLM-->>CC: Request tool call (name + args)
        CC->>TOOL: Invoke Java @Tool method
        TOOL->>DB: Query DB / call external API
        DB-->>TOOL: Data
        TOOL-->>CC: Tool result (String)
        CC->>LLM: Tool result
    end

    LLM-->>CC: Final structured response
    CC-->>SVC: ChatResponse (intent, answer, requiresHuman, confidence)
    SVC->>SVC: Validate ChatResponse (Jakarta Validator)
    SVC-->>API: ChatResponse
    API-->>User: 200 OK JSON
```

### Example: "who placed order 1003?" (multi-tool chain)

```mermaid
sequenceDiagram
    autonumber
    actor User as Client
    participant LLM as Ollama (qwen2.5:3b)
    participant OT as OrderTools
    participant CT as CustomerDetailsTools
    participant H2 as H2 Database

    User->>LLM: "what is the customer name for order 1003?"
    LLM->>OT: getOrderStatus(orderId=1003)
    OT->>H2: findById(1003)
    H2-->>OT: order (customerId=102, restaurant=Tasty Treat, ...)
    OT-->>LLM: "Order ID: 1003, Customer ID: 102, ..."
    LLM->>CT: getCustomerDetails(customerId=102)
    CT->>H2: findByCustomerId(102)
    H2-->>CT: customer (name=Lyana, age=2, status=Enabled)
    CT-->>LLM: "Customer ID: 102, Name: Lyana, ..."
    LLM-->>User: answer: "Lyana placed order 1003."
```

## Project structure

```text
src/main/java/com/smile/restaurant_support_ai/
Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ RestaurantSupportAiApplication.java      # Spring Boot entry point
Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ config/
Ã¢â€â€š   Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ AiConfig.java                        # ChatClient bean + system prompt + advisor
Ã¢â€â€š   Ã¢â€â€Ã¢â€â‚¬Ã¢â€â‚¬ RestClientConfig.java                # RestClient bean (TheMealDB)
Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ controller/
Ã¢â€â€š   Ã¢â€â€Ã¢â€â‚¬Ã¢â€â‚¬ AssistantController.java              # POST /api/v1/assistant/chat
Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ service/
Ã¢â€â€š   Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ AssistantService.java                # Prompt + tools + structured/validated response
Ã¢â€â€š   Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ OrderService.java                    # Order lookup (by id)
Ã¢â€â€š   Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ CustomerDetailsService.java          # Customer lookup (by customerId)
Ã¢â€â€š   Ã¢â€â€Ã¢â€â‚¬Ã¢â€â‚¬ MealService.java                     # Meal search
Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ tools/                                   # Spring AI @Tool definitions (model-callable)
Ã¢â€â€š   Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ OrderTools.java
Ã¢â€â€š   Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ CustomerDetailsTools.java
Ã¢â€â€š   Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ MealTools.java
Ã¢â€â€š   Ã¢â€â€Ã¢â€â‚¬Ã¢â€â‚¬ RestaurantTools.java
Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ client/
Ã¢â€â€š   Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ MealApiClient.java                   # https://www.themealdb.com/api/json/v1/1
Ã¢â€â€š   Ã¢â€â€Ã¢â€â‚¬Ã¢â€â‚¬ RestaurantApiClient.java             # https://overpass-api.de/api/interpreter
Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ entity/                                  # JPA entities (H2)
Ã¢â€â€š   Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ CustomerOrder.java
Ã¢â€â€š   Ã¢â€â€Ã¢â€â‚¬Ã¢â€â‚¬ CustomerDetails.java
Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ repository/                              # Spring Data JPA repositories
Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ dto/
Ã¢â€â€š   Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ ChatRequest.java                     # { message }
│   ├── ChatResponse.java                    # { intent, answer, requiresHuman, confidence }
Ã¢â€â€Ã¢â€â‚¬Ã¢â€â‚¬ exception/
    Ã¢â€â€Ã¢â€â‚¬Ã¢â€â‚¬ GlobalExceptionHandler.java          # 400/500 error responses

src/main/resources/
Ã¢â€Å“Ã¢â€â‚¬Ã¢â€â‚¬ application.yaml                         # port, Ollama, datasource, H2, actuator
Ã¢â€â€Ã¢â€â‚¬Ã¢â€â‚¬ data.sql                                 # seed orders + customers
```

## Prerequisites

- **Java 21** (the Gradle toolchain is configured for 21)
- **Ollama** installed and running locally: <https://ollama.com/>
- The model pulled locally:

```bash
ollama pull qwen2.5:3b
```

Verify Ollama is up and the model is available:

```bash
curl http://localhost:11434/api/tags
```

## Configuration

Key settings live in `src/main/resources/application.yaml`:

```yaml
server:
  port: 8095

spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: qwen2.5:3b
          temperature: 0.2
```

- Change `model` to any Ollama model you have pulled (tool-calling + structured output quality depends heavily on the model).
- The app uses an **H2 in-memory** database (`jdbc:h2:mem:restaurantdb`) seeded from `data.sql` on startup.

## Run locally

```bash
# 1) Start Ollama (if not already running) and ensure the model exists
ollama pull qwen2.5:3b

# 2) Run the app (Windows)
.\gradlew.bat bootRun

# (macOS/Linux)
./gradlew bootRun
```

The app starts on **http://localhost:8095**.

Health check:

```bash
curl http://localhost:8095/actuator/health
# {"status":"UP", ...}
```

## API usage

### Chat endpoint

`POST /api/v1/assistant/chat`

**Request**

```bash
curl --location "http://localhost:8095/api/v1/assistant/chat" \
  --header "Content-Type: application/json" \
  --data '{
    "message": "what is the restaurant name for order 1003"
  }'
```

**Response (shape)**

```json
{
  "intent": "ORDER_STATUS",
  "answer": "The restaurant name for order 1003 is Tasty Treat.",
  "requiresHuman": false,
  "confidence": 0.98
}
```

> The exact `intent`/wording/confidence depends on the model; the structure is validated (`intent`, `answer`, `requiresHuman`, `confidence`).

### More example prompts

```bash
# Order status
curl -s http://localhost:8095/api/v1/assistant/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"What is the status of order 1001?"}'

# Multi-tool: order -> customer name
curl -s http://localhost:8095/api/v1/assistant/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Who placed order 1003?"}'

# Meal search (calls TheMealDB, by ingredient)
curl -s http://localhost:8095/api/v1/assistant/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"What meals can I make with chicken?"}'

# Restaurant search (calls Overpass/OSM, Dhaka area)
curl -s http://localhost:8095/api/v1/assistant/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Find KFC restaurants in Dhaka"}'
```

### Validation / error responses

- Empty/invalid message -> `400`:
  ```json
  { "error": "INVALID_REQUEST", "message": "Please provide a valid message." }
  ```
- Processing/LLM/tool failure -> `500`:
  ```json
  { "error": "ASSISTANT_ERROR", "message": "Sorry, I cannot process your request right now." }
  ```

## Seeded data (H2)

Loaded from `src/main/resources/data.sql` on startup:

**customer_order**

| id   | customer_id | restaurant_name | status    | total_amount | refund_eligible |
|------|-------------|-----------------|-----------|--------------|-----------------|
| 1001 | 101         | Kacchi Bhai     | PREPARING | 450.00       | false           |
| 1002 | 101         | Sultan Dine     | DELIVERED | 650.00       | true            |
| 1003 | 102         | Tasty Treat     | DELIVERED | 600.00       | true            |

**customer_details**

| customer_id | name  | age | status  |
|-------------|-------|-----|---------|
| 101         | Raju  | 32  | Enabled |
| 102         | Lyana | 2   | Enabled |

H2 console is enabled in config (default path `/h2-console`, JDBC URL `jdbc:h2:mem:restaurantdb`, user `sa`, empty password).

## AI tools (function calling)

| Tool method | Description | Source |
|---|---|---|
| `OrderTools.getOrderStatus(orderId)` | Order info by order ID (includes `customerId`, restaurant, status, amount, refund) | H2 (`customer_order`) |
| `CustomerDetailsTools.getCustomerDetails(customerId)` | Customer name/age/status by `customerId` | H2 (`customer_details`) |
| `MealTools.searchMeals(ingredient)` | Find meals by main ingredient (up to 5; id/name/image) | TheMealDB public API (`filter.php`) |
| `RestaurantTools.searchRestaurants(restaurantName)` | Restaurants in Dhaka, optional name/brand filter (compact result) | Overpass / OpenStreetMap |

The system prompt (`AiConfig`) instructs the model to use tools (never invent data) and to chain **order -> customer details** when a question needs a customer's name for an order.

## Notes & troubleshooting

- **"ASSISTANT_ERROR" / 500**: the global handler masks the real exception. Check the app console/log for the stack trace. Common causes:
  - Ollama not running or `qwen2.5:3b` not pulled (`ollama pull qwen2.5:3b`).
  - The model returning tool/JSON output that can't be mapped to `ChatResponse` (small models can be unreliable for tool-calling + structured output). Try a more capable tool-calling model and update `application.yaml`.
- **Slow first response**: the model may be loading into memory; subsequent calls are faster.
- **Restaurant/meal tools** depend on external public APIs (network required).
- **Learning project**: no auth, in-memory DB resets on restart, and the assistant is scoped to demo data/behavior. Do not expose as-is to untrusted traffic.

## Build & test

```bash
# Run tests
.\gradlew.bat test

# Build
.\gradlew.bat build
```

## License

No license specified yet. Add a `LICENSE` file before distributing (e.g. MIT) if you plan to open-source it.





