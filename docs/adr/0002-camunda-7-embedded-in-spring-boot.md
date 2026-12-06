# 0002. Camunda 7 embedded in Spring Boot

- Status: Accepted (documented retroactively on 2026-12-06; decided for v0.1.0)
- Date: 2026-06
- Deciders: Carla Rubio Espiñeira

## Context and problem statement

The billposting service must orchestrate three external services (user data,
zones and a SOAP posting service) and wait for a decision from the user
between two API calls. The course required the BPMN process to run "through
the Camunda platform embedded into a Spring Boot project".

The question is which engine runs the process and where it lives relative to
the application that exposes the API.

## Decision drivers

- Course requirement: Camunda embedded in Spring Boot.
- One deployable unit: the API and the process engine start together with `mvn spring-boot:run`.
- Java 8, required to run the course services and the JavaScript tasks.
- Cockpit available to inspect running instances during development.

## Considered options

1. Camunda 7.19 embedded in Spring Boot 2.7 (`camunda-bpm-spring-boot-starter`), H2 in memory.
2. Camunda 7 as a standalone server (Camunda Run), the application talking to it over REST.
3. Camunda 8 (Zeebe) with job workers.

## Decision outcome

Chosen option: **Camunda 7.19 embedded in Spring Boot 2.7.18, on Java 8, with
an in-memory H2 database**, because it is what the course required and taught,
and it keeps the engine, the REST API and the Cockpit in one process.

### Consequences

- Good: one process to start; controllers call `RuntimeService` directly
  (`startProcessInstanceByMessage`, `createMessageCorrelation`) with no
  network hop.
- Good: Cockpit at `/camunda` shows every instance and variable.
- Good: everything up to the `Wait for Decision` event runs in the same
  transaction as the HTTP request, so `BillpostingController` can read
  `requestId`, `selectedZonesResponse` and `totalPrice` right after starting
  the instance.
- Bad: that last point is also a hidden contract: the controller only works
  while the process has no asynchronous continuation before the wait event.
  Adding `asyncBefore`, a retry or a timer breaks the response.
- Bad: tied to Java 8. The connector output scripts and the *Print
  Cancellation* task are JavaScript, which needs the Nashorn engine; Nashorn
  was removed from the JDK in Java 15.
- Bad: the stack no longer receives updates. Spring Boot 2.7 is out of open
  source support, and Camunda 7 Community Edition gets no new releases since
  October 2025. The Spring Boot starter of Camunda 7.20 and later targets
  Spring Boot 3, which needs Java 17.
- Bad: H2 in memory loses every pending request when the application
  restarts.

## Pros and cons of the options

### Camunda 7 as a standalone server

- Good: the engine survives application restarts and can be shared.
- Bad: not allowed by the course; adds a REST client between the API and the engine.

### Camunda 8

- Good: the actively developed product; scales horizontally.
- Bad: not allowed by the course; the engine runs as a separate cluster,
  JavaDelegates become job workers and expressions move to FEEL.

## Links

- Course assignment, "Project Requirements" (course material, not in this repository).
- Camunda announcement of the end of life of Camunda 7 Community Edition (October 2025).
