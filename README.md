# Smart Campus API

A RESTful web service built with JAX-RS (Jersey) and Grizzly HTTP Server for managing
Rooms and Sensors across a university campus.

---

## API Design Overview

The Smart Campus API follows REST architectural principles. It is organised around
two primary resources: Rooms and Sensors. Sensors are linked to Rooms via a roomId
foreign key. Sensor Readings are managed as a sub-resource of Sensors. All data is
stored in-memory using HashMaps and ArrayLists. The API base path is /api/v1.

---

## How To Build and Run

### Requirements
- Java 21
- IntelliJ IDEA
- Maven (bundled with IntelliJ)

### Steps
1. Clone the repository:
   git clone https://github.com/YOUR_USERNAME/smart-campus-api.git

2. Open the project in IntelliJ IDEA

3. Wait for Maven to download all dependencies automatically

4. Open src/main/java/com/smartcampus/Main.java

5. Right click inside Main.java and select "Run Main.main()"

6. The server will start at: http://localhost:8080/api/v1

---

## Sample curl Commands

### 1. Get API Discovery Endpoint
curl -X GET http://localhost:8080/api/v1

### 2. Create a Room
curl -X POST http://localhost:8080/api/v1/rooms \
-H "Content-Type: application/json" \
-d "{\"id\":\"LIB-301\",\"name\":\"Library Quiet Study\",\"capacity\":50}"

### 3. Create a Sensor
curl -X POST http://localhost:8080/api/v1/sensors \
-H "Content-Type: application/json" \
-d "{\"id\":\"TEMP-001\",\"type\":\"Temperature\",\"status\":\"ACTIVE\",\"currentValue\":0.0,\"roomId\":\"LIB-301\"}"

### 4. Add a Reading to a Sensor
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
-H "Content-Type: application/json" \
-d "{\"value\":23.5}"

### 5. Get All Sensors Filtered by Type
curl -X GET "http://localhost:8080/api/v1/sensors?type=Temperature"

### 6. Delete a Room
curl -X DELETE http://localhost:8080/api/v1/rooms/LIB-301

### 7. Get All Readings for a Sensor
curl -X GET http://localhost:8080/api/v1/sensors/TEMP-001/readings

---

## Report — Answers to Coursework Questions

### Part 1 — Service Architecture & Setup

**Question: Explain the default lifecycle of a JAX-RS Resource class and how it impacts
managing in-memory data structures.**

JAX-RS creates a new resource class instance per request by default. This means instance
variables are lost after each request. To persist data across requests, data structures
must be declared as static, since static variables belong to the class itself and survive
for the lifetime of the server.

**Question: Why is HATEOAS considered a hallmark of advanced RESTful design?**

HATEOAS embeds links to related resources directly inside API responses, making the API
self-describing. Clients can navigate the API by following these links rather than
hardcoding URLs or relying on external documentation, reducing coupling between client
and server.

---

### Part 2 — Room Management

**Question: What are the implications of returning only IDs versus full room objects?**

Returning only IDs produces smaller responses but forces clients to make additional
requests for details, increasing round trips. Returning full objects increases payload
size but gives clients everything they need in one request, which is preferable when
full details are frequently needed.

**Question: Is the DELETE operation idempotent in your implementation?**

Yes. The first DELETE removes the room and returns 200. Subsequent DELETE requests for
the same room return 404 since it no longer exists. The server state remains the same
after both calls — the room is gone — satisfying the definition of idempotency.

---

### Part 3 — Sensor Operations & Linking

**Question: What happens if a client sends data in a different format to an endpoint
annotated with @Consumes(MediaType.APPLICATION_JSON)?**

JAX-RS automatically rejects the request before it reaches the resource method and
returns HTTP 415 Unsupported Media Type. No custom code is needed as the runtime
enforces the content type contract defined by @Consumes.

**Question: Why is @QueryParam superior to path-based filtering for collections?**

Query parameters are the REST convention for optional filtering. Using ?type=CO2 keeps
the base URL /api/v1/sensors consistent and handles both filtered and unfiltered
requests in one method. Embedding the filter in the path implies it is a distinct
resource, which is semantically incorrect.

---

### Part 4 — Deep Nesting with Sub-Resources

**Question: Discuss the architectural benefits of the Sub-Resource Locator pattern.**

The pattern separates concerns by giving each resource its own dedicated class.
SensorResource handles sensor logic and delegates reading logic to SensorReadingResource.
This keeps classes focused, easier to maintain, and avoids one bloated controller
handling every nested path.

---

### Part 5 — Error Handling & Logging

**Question: Why is HTTP 422 more semantically accurate than 404 for a missing referenced
resource inside a valid payload?**

404 means the endpoint URL was not found. When the URL is valid but the roomId inside
the request body does not exist, the problem is with the payload content not the URL.
422 Unprocessable Entity accurately signals that the request was understood but
semantically invalid due to the missing reference.

**Question: What are the cybersecurity risks of exposing Java stack traces to clients?**

Stack traces reveal class names, method names, library versions, and internal structure.
Attackers can use this to identify known vulnerabilities in specific library versions or
map the application architecture. The global exception mapper prevents this by logging
errors server-side and returning only a generic 500 message to the client.

**Question: Why use JAX-RS filters for logging instead of manual Logger statements?**

Filters centralise logging in one place, guaranteeing every request and response is
logged without relying on developers remembering to add statements to every method.
This follows the DRY principle, keeps resource methods clean, and makes logging easier
to maintain and modify.