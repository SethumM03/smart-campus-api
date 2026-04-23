# 5COSC022W Client-Server Architectures Coursework

## Smart Campus Sensor & Room Management API

**Student Name:** Sethum Thisak Munasinghe  
**Student ID:** 20240605/w2120057  
**Module:** 5COSC022W Client-Server Architectures  
**Coursework Title:** Smart Campus Sensor & Room Management API

---

# 1. Overview

This project implements a RESTful Smart Campus API using **JAX-RS** in Java. The API manages campus **Rooms**, **Sensors**, and **SensorReadings** through a resource-oriented design. The system is intended for a smart campus environment where facilities managers and automated building systems need to access room metadata, sensor registrations, and historical readings.

The implementation uses:

- **JAX-RS (Jersey)**
- **Maven**
- **Embedded Grizzly HTTP server**
- **JSON request/response bodies**
- **In-memory data structures only** (`ConcurrentHashMap`, `ArrayList`, synchronized lists)

No database is used. This was a deliberate design choice to comply with the coursework requirements and to keep the implementation focused on REST architecture, JAX-RS resource design, resource nesting, exception mapping, and API logging.

---

# 2. API Design Summary

The API is versioned under:

`/api/v1`

Main resources:

- `/api/v1`
- `/api/v1/rooms`
- `/api/v1/sensors`
- `/api/v1/sensors/{sensorId}/readings`

The design follows RESTful principles:

- resources are exposed using nouns
- HTTP methods express the action
- nested readings are modeled as a sub-resource of sensors
- appropriate HTTP status codes are returned
- JSON is used as the exchange format
- errors are returned as structured JSON rather than raw stack traces

---

# 3. Data Models

## Room

Represents a physical room on campus.

Fields:

- `id`
- `name`
- `capacity`
- `sensorIds`

## Sensor

Represents a sensor deployed in a room.

Fields:

- `id`
- `type`
- `status`
- `currentValue`
- `roomId`

## SensorReading

Represents a historical measurement taken by a sensor.

Fields:

- `id`
- `timestamp`
- `value`

---

# 4. Project Structure

```text
src/main/java/com/smartcampus/api
├── Main.java
├── SmartCampusApplication.java
├── exception
├── filter
├── mapper
├── model
├── resource
├── service
└── store

src/main/resources
└── logging.properties
```

---

# 5. How to Build and Run

Requirements

- Java 11
- Maven
- NetBeans or any Java IDE

Run in NetBeans

1. Open the Maven project in NetBeans.
2. Wait for Maven dependencies to finish loading.
3. Right-click the project.
4. Click Clean and Build.
5. Click Run.

Run using terminal

```bash
mvn clean compile
mvn exec:java
```

When the server starts successfully, the API runs on:

```text
http://localhost:8080/api/v1
```

---

# 6. Sample curl Commands

## 6.1 Discovery endpoint

```bash
curl -X GET http://localhost:8080/api/v1
```

## 6.2 Create a room

```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "id": "LIB-301",
    "name": "Library Quiet Study",
    "capacity": 40
  }'
```

## 6.3 Get all rooms

```bash
curl -X GET http://localhost:8080/api/v1/rooms
```

## 6.4 Get one room

```bash
curl -X GET http://localhost:8080/api/v1/rooms/LIB-301
```

## 6.5 Create a valid sensor

```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "TEMP-001",
    "type": "Temperature",
    "status": "ACTIVE",
    "currentValue": 22.5,
    "roomId": "LIB-301"
  }'
```

## 6.6 Filter sensors by type

```bash
curl -X GET "http://localhost:8080/api/v1/sensors?type=Temperature"
```

## 6.7 Add a reading

```bash
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{
    "value": 24.7
  }'
```

## 6.8 Get readings for a sensor

```bash
curl -X GET http://localhost:8080/api/v1/sensors/TEMP-001/readings
```

## 6.9 Create an invalid sensor with a missing room

```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "CO2-001",
    "type": "CO2",
    "status": "ACTIVE",
    "currentValue": 420.0,
    "roomId": "BAD-ROOM"
  }'
```

## 6.10 Try deleting a room with linked sensors

```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

---

# 7. Report Answers

## Part 1: Service Architecture & Setup

### 1. Project & Application Configuration

Question: In your report, explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton? Elaborate on how this architectural decision impacts the way you manage and synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions.

Answer: By default, the resource class created in JAX-RS is considered to have the request scope, which implies that a new object is instantiated for each request received. Such a design principle is useful since it helps to avoid any unintentional sharing of information between different client-side requests. Unfortunately, resource instances' fields cannot store information used throughout all the application sessions.

In this particular task, in-memory data structures such as maps and lists are utilized to provide some features within the app. Storing the data within the resource instances could have caused its disappearance after each request had been processed. Therefore, an auxiliary class called DataStore is created to hold the required data.

Since the shared collection is used by multiple users and can be read simultaneously by various requests, its thread safety should be guaranteed. To achieve this goal, I used the ConcurrentHashMap for storing information in maps and implemented the synchronized approach for manipulating mutable lists.

### 2. The ”Discovery” Endpoint

Question: Why is the provision of ”Hypermedia” (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)? How does this approach benefit client developers compared to static documentation?

Answer: The relevance of Hypermedia for REST APIs, typically tied to HATEOAS, lies in the ability of the server to direct the client through linking and navigating information in the response. As opposed to making the client hard-code each route from the external documentations, the server can make available all of its resources and their corresponding actions via the response itself.

There are multiple reasons why client developers will benefit from this approach. Firstly, the API becomes self-explanatory. Secondly, it is loosely coupled, as the client follows the link instead of knowing the URLs. Lastly, it becomes easier to maintain as certain changes in routes do not require any client-side changes.

In this project, the discovery endpoint provides metadata and links for other endpoints like /api/v1/rooms and /api/v1/sensors.

## Part 2: Room Management

### 1) RoomResource Implementation

Question: When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects? Consider network bandwidth and client side processing.

Answer: Returning only the ID of the rooms is helpful in that it will cut down on the amount of information returned. It will also save network resources since there may be too many rooms that the server might want to return only their IDs without extra information.

On the other hand, returning full object representations is helpful in cases where the client wants to use the information about the rooms immediately. The client doesn’t have to call other API resources to get more information since the whole object has been provided at once.

In this case, returning full object representations would be appropriate since it provides useful information such as the name of the room, its capacity, and IDs of sensors linked to the room.

### 2) RoomDeletion & Safety Logic

Question: Is the DELETE operation idempotent in your implementation? Provide a detailed justification by describing what happens if a client mistakenly sends the exact same DELETE request for a room multiple times.

Answer: Indeed, the DELETE method is considered to be an idempotent action in the REST context. The term "idempotence" implies that sending an identical request several times would result in the identical state of the server after receiving only one single request.

In case a client successfully deletes an empty room, it will be eliminated from the system. However, if a similar delete request is made a second time, then it will result in the same state, which is the deletion of the room since it is no longer present in the system. Although the second request might return another code like 404 Not Found, what matters is that it does not generate any further side effects on top of the previous action.

Consequently, the fact that multiple delete actions might return various HTTP responses after the very first successful deletion does not change the essence of the idempotency of the delete request.

## Part 3: Sensor Operations & Linking

### 1) Sensor Resource & Integrity

Question: We explicitly use the @Consumes (MediaType.APPLICATION_JSON) annotation on the POST method. Explain the technical consequences if a client attempts to send data in a different format, such as text/plain or application/xml. How does JAX-RS handle this mismatch?

Answer: For creating sensors using the POST operation, the following annotation @Consumes(MediaType.APPLICATION_JSON) is used for indicating the consumption of JSON data by the JAX-RS. In other words, if another content-type (such as "text/plain" or "application/xml") is sent from the client-side, then the system won't be able to find the appropriate method or provider for dealing with the request data.

Therefore, it is expected that a 415 HTTP status code will occur in such cases. Actually, this situation can be considered beneficial for both parties. On one hand, it informs the user about his or her error. On the other hand, the server makes sure that only the supported format will be used for processing the request.

### 2) Filtered Retrieval & Search

Question: You implemented this filtering using @QueryParam. Contrast this with an alternative design where the type is part of the URL path (e.g., /api/vl/sensors/type/CO2). Why is the query parameter approach generally considered superior for filtering and searching collections?

Answer: A query parameter like /api/v1/sensors?type=CO2 is preferred for filtering since the main resource is actually the same collection, i.e., sensors. The difference now lies only in which particular sub-set within this collection is filtered out using this parameter. This is consistent with the REST design paradigm as filtering is just another form of resource collection.

On the other hand, the URI /api/v1/sensors/type/CO2 treats filtering as an entirely different resource hierarchy, which is much more rigid and difficult to scale further. If multiple filters are required, it would become increasingly difficult to implement a solution based on paths, but it is easier to achieve using query parameters, like ?type=CO2&status=ACTIVE.

In conclusion, query parameters are much more expressive and scalable compared to path parameters when applied for filtering or searching purposes.

## Part 4: Deep Nesting with Sub

### 1) The Sub-Resource Locator Pattern

Question: Discuss the architectural benefits of the Sub-Resource Locator pattern. How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path (e.g., sensors/{id}/readings/{rid}) in one massive controller class

Answer: Subresource Locator enables better modularization of large APIs. Rather than having all nested routes defined in a huge controller class, subresource class is responsible for handling particular nested routes in a particular context.

For instance, in this coursework, reading of sensors falls under particular sensors, hence the routing of the path /sensors/{sensorId}/readings should be defined in the SensorReadingResource. By doing so, code becomes cleaner since the functionality is separated into the particular context rather than having a single large resource controller file containing everything.

Another advantage of this is that it makes code more maintainable as any addition of functionality will not affect the whole controller but only the specific part. In addition, the subresource class is aware of the parent class context hence easier in working with the parent resource class.

## Part 5: Advanced Error Handling, Exception Mapping & Logging

### 1) Dependency Validation

Question: Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload?

Answer: However, in this scenario, HTTP 422 Unprocessable Entity would be a better choice in semantics compared to 404 Not Found because although the client made a successful request by accessing the right endpoint and provided the correct structure of JSON payload, there is a semantic issue in the data being sent.

In general, 404 Not Found should only be used where the URI itself is not pointing to any accessible resource. In this particular scenario, the URI /api/v1/sensors exists and is a valid endpoint as well. The issue here is actually the invalid information provided by the client about an inexistent room id.

### 2) The Global Safety Net (500)

Question: From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers. What specific information could an attacker gather from such a trace?

Answer: Exposing raw Java stack traces to external API consumers is dangerous because it reveals internal implementation details about the application. For example, an attacker may learn:

- package names
- class names
- method names
- library/framework details
- file paths
- internal logic flow
- possible weak points in validation or exception handling

The contents of the error messages give an attacker an opportunity to identify the specific technology stack of the application and then develop more specific attack vectors for that technology. In addition, these types of errors can make the application look unprofessional and/or insecure. To avoid this problem, the project has utilized an implementation of global ExceptionMapper that will return a simple generic 500 Internal Server Error JSON response instead of exposing sensitive internal details to clients.

### 3) API Request & Response Logging Filters

Question: Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than manually inserting Logger.info() statements inside every single resource method?

Answer: Filters in JAX-RS are more suitable for concerns such as logging since this approach helps in putting everything in one spot and not having to replicate it all over each resource's methods. When it comes to writing down all these logging procedures manually, then it can be seen that it becomes repetitive, hard to maintain, and easy to miss.

The ContainerRequestFilter and ContainerResponseFilter guarantees logging of every request and response, making sure that there is consistency in logging.
