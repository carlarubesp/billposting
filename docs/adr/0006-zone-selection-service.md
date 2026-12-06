# 0006. Zone selection as a strategy in a dedicated service

- Status: Accepted (documented retroactively on 2026-12-06; decided for v0.1.0)
- Date: 2026-06
- Deciders: Carla Rubio Espiñeira

## Context and problem statement

For each city, the process must choose zones whose total price stays within
the user's maximum. The assignment describes one rule (take the most
expensive zones first until the maximum is reached) and, as an extra, asks for
several selection strategies chosen by the user.

The question is where the selection logic lives and how a strategy is chosen.

## Decision drivers

- Selection logic testable without the engine or the HTTP layer.
- Adding a strategy should not change the controller or the BPMN.
- The user chooses the strategy in the request.

## Considered options

1. A Spring service (`ZoneSelectionService`) called from a JavaDelegate
   (`SelectZonesDelegate`), with the strategy passed as a request field.
2. The selection written as a script task or expression inside the BPMN.
3. The selection inside the REST controller, before starting the process.

## Decision outcome

Chosen option: **a dedicated `ZoneSelectionService` called from
`SelectZonesDelegate`**, because it keeps the rule out of both the API and the
diagram, and lets the client pick a strategy (`expensive`, the default, or
`cheap`) without changing the controller.

### Consequences

- Good: the rule is plain Java with no Camunda types, so it can be unit tested
  on its own (no tests exist yet).
- Good: the diagram shows one *Select Zones* task, independent of the rule.
- Bad: the strategies are not pluggable yet. They are an `if` on a string
  inside `selectZones`; a new strategy means editing that method, not adding a
  class.
- Bad: an unknown strategy name silently falls back to `expensive` instead of
  being rejected.
- Bad: a city with no entry in `maxPrices` gets a maximum of 0
  (`getOrDefault(city, 0.0)`), and a city that does not exist in the zone
  list gets no zones. Both return an empty selection without an error, and
  the process still asks the posting service for availability.
- Bad: the delegate exchanges data with the process as JSON strings
  (`allZonesResponse`, `selectedZonesResponse`) parsed and written with
  Jackson, so the types are only checked at runtime.

## Pros and cons of the options

### Script task or expression in the BPMN

- Good: everything visible in the diagram.
- Bad: logic in JavaScript strings, hard to test, and one more Nashorn dependency.

### Selection in the controller

- Good: simple, no delegate.
- Bad: business logic in the API layer; the process would no longer cover the whole scenario.

## Links

- `src/main/java/it/univaq/disim/bpd/billposting/service/ZoneSelectionService.java`
- `src/main/java/it/univaq/disim/bpd/billposting/delegate/SelectZonesDelegate.java`
- README, "Design Decisions": Zone Selection Strategy.
