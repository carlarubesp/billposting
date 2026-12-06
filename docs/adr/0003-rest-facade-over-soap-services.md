# 0003. REST facade over the SOAP posting service

- Status: Accepted (documented retroactively on 2026-12-06; decided for v0.1.0)
- Date: 2026-06
- Deciders: Carla Rubio Espiñeira

## Context and problem statement

The application must expose two endpoints: one to request availability and
one to send the decision. The course allowed either REST or SOAP. Behind
them, two services speak JSON over HTTP (users, zones) and the posting
service speaks SOAP (`availability`, `confirmation`, `cancellation`).

The question is which style the public API uses, and how much of the SOAP
contract reaches the client.

## Decision drivers

- Clients should not have to build SOAP envelopes or parse XML.
- Easy to call and test by hand with Postman or Bruno.
- Meaningful HTTP status codes for wrong input and process faults (an
  explicit point of the assignment).

## Considered options

1. REST/JSON endpoints (`POST /api/request`, `POST /api/decision`) acting as
   an anti-corruption layer over the SOAP service.
2. SOAP endpoints mirroring the posting service.

## Decision outcome

Chosen option: **REST/JSON endpoints in front of the process**, because they
hide the XML of the posting service from the client, are trivial to call from
Postman or Bruno, and map errors to HTTP status codes through
`GlobalExceptionHandler` (400, 404, 422, 500).

### Consequences

- Good: the client sends and receives plain JSON DTOs
  (`BookingRequestDTO`, `BookingResponseDTO`, `DecisionRequestDTO`,
  `DecisionResponseDTO`) with Bean Validation on the input.
- Good: SOAP stays inside the process: envelopes are built from templates and
  parsed by `BillpostingService` (see ADR-0004).
- Bad: the layer is only partly anti-corruption. `BookingResponseDTO` returns
  `Map<String, List<Zone>>`, and `Zone` is the class generated from the
  zones-service schema (ADR-0007), so a change in that external service
  changes the public API.
- Bad: faults from the external services are not told apart. In
  `/api/request`, any engine error (a service that is down, a SOAP fault or
  another response that cannot be parsed) is wrapped in
  `BusinessProcessException` and returned as 422,
  which reads as a client error. In `/api/decision` nothing is wrapped, so
  the same faults fall through to the generic handler as 500.
- Bad: `InvalidInputException` is mapped to 400 but never thrown; wrong but
  well-formed input (an unknown city, a city without a maximum price) is
  accepted and returns an empty selection.
- Bad: both endpoints use `POST` and return 200; there is no resource URL for
  a booking, so its state cannot be read again after the response.

## Pros and cons of the options

### SOAP endpoints

- Good: one style end to end; a WSDL documents the contract.
- Bad: clients must handle envelopes and namespaces; harder to test by hand;
  status codes carry less meaning (faults travel as 500).

## Links

- `src/main/java/it/univaq/disim/bpd/billposting/api/`
- `src/main/java/it/univaq/disim/bpd/billposting/exception/GlobalExceptionHandler.java`
- README, "Design Decisions": REST vs SOAP (Anti-Corruption Layer).
