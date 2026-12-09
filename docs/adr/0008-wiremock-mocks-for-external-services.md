# 0008. WireMock mocks for the external services

- Status: Accepted
- Date: 2026-12-06
- Deciders: Carla Rubio Espiñeira

## Context and problem statement

The application needs three external services: user-service and
zones-service (JSON over HTTP) and the posting service (SOAP). In the course
they were jars from the course material: they cannot be published, and the
posting service only works on Java 8 (it fails on Java 21 because JAXB is
missing). Without them, nobody can run the project from this repository, and
there is nothing to run tests against.

The posting service is stateful: it remembers each availability request, so
that the confirmation bills the reserved zones and an unknown request ID is
rejected.

## Decision drivers

- Open source and free (the deciding criterion).
- Run with `docker compose up`, with no Java 8 on the machine.
- Same contract as the originals, including errors and the posting service's
  memory between calls, so characterization tests mean something.
- Little code to maintain.

## Considered options

1. WireMock with the state extension (`wiremock-state-extension`), configured
   with JSON mappings.
2. Own mock services written in Spring Boot.
3. Run the course jars in a Java 8 container.

## Decision outcome

Chosen option: **WireMock 3.13.2 with `wiremock-state-extension` 0.8.2**, both
Apache 2.0, because it is open source and free, needs no code (the behaviour
is declared in JSON mappings with response templates), handles SOAP through
XPath matching, and the state extension reproduces the posting service's
memory between calls.

### Consequences

- Good: `docker compose up` starts the three services on the original ports;
  the application does not change.
- Good: compared with the original jars over 207 cases, the mocks return the
  same status codes, content types and bodies, except for the float rounding
  of the amount due (see [`mocks/README.md`](../../mocks/README.md)).
- Bad: the posting-service mock repeats the zone data (IDs, cities, prices)
  in its mappings, so the zones are defined in two places.
- Bad: the logic lives in XPath and Handlebars expressions, which are harder to
  read and debug than Java. WireMock's `xPath` helper rejects long expressions,
  so the amount due is computed in three parts (one per city).
- Bad: the posting-service mock needs its own image (WireMock plus the
  extension jar), built locally.

## Pros and cons of the options

### Own mock services in Spring Boot

- Good: plain Java, full control, easy to debug.
- Bad: three small applications to write, build and keep up to date, and a
  SOAP endpoint to implement.

### Course jars in a Java 8 container

- Good: exactly the original behaviour.
- Bad: the jars are course material and cannot be published; the project
  would still not run from the repository.

## Links

- [WireMock](https://wiremock.org/)
- [wiremock-state-extension](https://github.com/wiremock/wiremock-state-extension)
- [`mocks/README.md`](../../mocks/README.md)
