# 0007. Domain POJOs generated with jsonschema2pojo

- Status: Accepted (documented retroactively on 2026-12-06; decided for v0.1.0)
- Date: 2026-06
- Deciders: Carla Rubio Espiñeira

## Context and problem statement

The process works with three domain objects: the user returned by
user-service, the zones returned by zones-service and the bill returned by the
posting service. Their Java classes must match the external payloads exactly,
or parsing fails or loses fields.

The question is how these classes are written.

## Decision drivers

- Exact match with the JSON returned by user-service and zones-service.
- Little hand-written boilerplate.
- One consistent style for the three classes.

## Considered options

1. Generate `User` and `Zone` once with jsonschema2pojo from the service
   responses and commit them; write `Bill` by hand in the same style.
2. Write all three classes by hand.
3. Generate the classes at build time with the jsonschema2pojo Maven plugin.

## Decision outcome

Chosen option: **generate `User` and `Zone` with jsonschema2pojo and write
`Bill` by hand following the same schema style**, because the generated
classes match the external JSON field by field, and a single style
(`@JsonProperty`, `@JsonPropertyOrder`, `Serializable`) keeps the model
consistent.

### Consequences

- Good: `User` and `Zone` map the service responses without manual mapping
  code; Spin and Jackson bind them directly.
- Good: the three classes are `Serializable`, so they can be stored as
  process variables.
- Bad: the generation is not reproducible. The JSON schemas or sample
  responses used as input are not in the repository and the build has no
  generation step, so a change in a service means regenerating by hand.
- Bad: `Bill` has JSON annotations but comes from SOAP XML; it is filled field
  by field in `BillpostingService.parseBill`, so the annotations are not used
  to parse it.
- Bad: the generated classes are also part of the public API (`Zone` in
  `BookingResponseDTO`), so the external schema leaks to clients (ADR-0003).

## Pros and cons of the options

### Hand-written classes

- Good: full control, only the fields that are needed.
- Bad: easy to mistype a field name and silently lose data.

### Generation at build time

- Good: reproducible; the schemas live in the repository.
- Bad: needs the schemas, which the course material did not provide; more
  build configuration.

## Links

- `src/main/java/it/univaq/disim/bpd/billposting/model/`
- [jsonschema2pojo](https://www.jsonschema2pojo.org/)
- README, "Note on Domain Models".
