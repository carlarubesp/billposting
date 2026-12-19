# Architecture Decision Records

This folder records the significant architectural decisions of the project:
what was decided, why, and which alternatives were rejected.

The format follows [MADR](https://adr.github.io/madr/). Start a new record by
copying [`template.md`](template.md) to `NNNN-short-title.md` with the next
free number.

ADR-0002 to ADR-0007 record the decisions taken for the course delivery
(v0.1.0, June 2026). They were documented retroactively on 2026-12-06, with
the costs visible in the code at that point.

## Status values

- **Proposed**: under discussion, not yet applied.
- **Accepted**: decided; the code follows it (or will, in the phase it belongs to).
- **Superseded by ADR-NNNN**: replaced by a later decision. Old records are
  never deleted or rewritten; a new record supersedes them.
- **Deprecated**: no longer relevant, with no replacement.

## Index

| ADR | Title | Status |
|---|---|---|
| [0001](0001-record-architecture-decisions.md) | Record architecture decisions | Accepted |
| [0002](0002-camunda-7-embedded-in-spring-boot.md) | Camunda 7 embedded in Spring Boot | Accepted |
| [0003](0003-rest-facade-over-soap-services.md) | REST facade over the SOAP posting service | Accepted |
| [0004](0004-connectors-with-freemarker-templates.md) | Camunda Connect HTTP and SOAP connectors with FreeMarker envelope templates | Accepted |
| [0005](0005-message-correlation-by-request-id.md) | Message correlation by `requestId` | Accepted |
| [0006](0006-zone-selection-service.md) | Zone selection as a strategy in a dedicated service | Accepted |
| [0007](0007-generated-domain-pojos.md) | Domain POJOs generated with jsonschema2pojo | Accepted |
| [0008](0008-wiremock-mocks-for-external-services.md) | WireMock mocks for the external services | Accepted |
| [0009](0009-code-style-palantir-and-checkstyle.md) | Code style: Palantir Java Format and Checkstyle in warning mode | Accepted |
