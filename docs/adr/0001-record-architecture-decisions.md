# 0001. Record architecture decisions

- Status: Accepted
- Date: 2026-12-06
- Deciders: Carla Rubio Espiñeira

## Context and problem statement

Version 0.1.0 was built as the final project of the *Business Process
Development* course. Its design rationale lives in the "Design Decisions"
section of the README, which states what was chosen but not which
alternatives were considered or what each choice costs.

The revamp towards v1.0.0 will change the engine, the BPMN model and the way
external services are reached. Without a record, the reasoning behind the
original design is lost, and later changes risk undoing a decision without
knowing why it was made.

## Decision drivers

- Make the reasoning behind the architecture reviewable by anyone reading the repository.
- Keep each decision small, dated and immutable, so its history can be followed.
- Low overhead: writing a record must take minutes, not hours.

## Considered options

1. Architecture Decision Records (ADRs) in the repository, MADR format.
2. Extend the "Design Decisions" section of the README.
3. Keep decisions in pull request descriptions only.

## Decision outcome

Chosen option: **ADRs in `docs/adr/`, MADR format**, because each decision
becomes a small versioned file that travels with the code, is reviewed in the
same pull request as the change it justifies, and keeps its history when
superseded.

The decisions taken for v0.1.0 are recorded retroactively (ADR-0002 to
ADR-0007), with the date they were taken and the costs visible in the code
today.

### Consequences

- Good: every significant change can point to the record that justifies it.
- Good: superseded records stay, so the evolution of the design is visible.
- Bad: records must be kept in sync; a pull request that contradicts an
  accepted ADR must also add a superseding one.

## Pros and cons of the options

### README section

- Good: one place to read, already exists.
- Bad: the README describes the current system and is rewritten over time,
  so the history of each decision is lost.

### Pull request descriptions only

- Good: no extra files.
- Bad: hard to find later and not available offline with the code.

## Links

- [MADR](https://adr.github.io/madr/)
- Michael Nygard, "Documenting Architecture Decisions" (2011)
