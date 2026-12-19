# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Architecture Decision Records for the decisions taken in the course
  delivery, documented retroactively (`docs/adr/`).
- Contribution guide (`CONTRIBUTING.md`): workflow, commit messages, tests,
  ADRs and versioning.
- Pull request and issue templates (task and bug report).
- This changelog.
- WireMock mocks of user-service, zones-service and the SOAP posting-service
  (`mocks/`), started with `docker compose up` on the original ports. The
  posting-service mock keeps each booking with the WireMock state extension,
  so confirmations bill the reserved zones and unknown requests fail as in
  the original.
- Maven Wrapper (`mvnw`, `mvnw.cmd`) pinned to Maven 3.9.16, with the
  checksums of the Maven distribution and of the wrapper jar.
- Formatting with Palantir Java Format (Spotless) and linting with
  Checkstyle in warning mode, run by `./mvnw verify` on JDK 21 or later.
- `.git-blame-ignore-revs`, so `git blame` skips the reformatting commit.

### Changed

- The external services no longer need the course jars or Java 8: the README
  starts them with Docker Compose.
- The build no longer needs a local Maven installation: README and
  CONTRIBUTING use `./mvnw`.
- All Java sources reformatted with Palantir Java Format (no behaviour change).

## [0.1.0] - 2026-12-06

Final project for *Business Process Development* (Università degli Studi
dell'Aquila), as delivered in June 2026.

### Added

- BPMN process for booking public billposting spaces, run by Camunda 7
  embedded in Spring Boot.
- `POST /api/request` to request availability and `POST /api/decision` to
  confirm or cancel, correlated by `requestId`.
- HTTP connectors for user-service and zones-service, and SOAP connectors for
  the posting service, with envelopes from FreeMarker templates.
- Zone selection with two strategies, `expensive` and `cheap`.
- A receipt file for each confirmed request.
- Global error handling with HTTP status codes.
- Postman collection.

[Unreleased]: https://github.com/carlarubesp/billposting/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/carlarubesp/billposting/releases/tag/v0.1.0
