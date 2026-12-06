# Contributing

This document describes how changes are proposed, reviewed and released.

Some of the tooling it mentions does not exist yet. It is planned for phase 0
of the revamp and marked **(coming soon)** below.

## Workflow

1. **Open an issue** for each planned change, using the *Task* or *Bug report*
   template. The issue holds the technical detail: affected files, process
   elements, API contracts, test cases and acceptance criteria.
2. **Create a branch from `main`**, one per issue:

   | Prefix | Use |
   |---|---|
   | `feat/` | New behaviour |
   | `fix/` | Bug fix |
   | `refactor/` | Internal change with no behaviour change |
   | `docs/` | Documentation only |
   | `test/` | Tests only |
   | `chore/` | Tooling, dependencies, CI, build |

   Example: `fix/decision-race-condition`.
3. **Open a pull request** with the template filled in, and link the issue
   with `Closes #N`. Keep pull requests reviewable in one sitting (as a guide,
   under 400 changed lines).
4. **Merge with squash** once the checks pass. The squash commit title follows
   Conventional Commits.

## Commit messages

[Conventional Commits](https://www.conventionalcommits.org/), in English:

```
<type>(optional scope): <short summary in the imperative>

<body: why the change is needed, not only what it does>
```

Types: `feat`, `fix`, `refactor`, `docs`, `test`, `chore`, `perf`, `ci`.
A breaking change adds `!` after the type (`feat!: …`) and explains it in the body.

## Tests

- **New or changed behaviour is test-driven.** The branch shows it: first a
  `test: …` commit with a failing test that describes the behaviour, then the
  `feat: …` or `fix: …` commit that makes it pass. Refactor afterwards with
  the tests green.
- **Before refactoring untested code, characterize it.** v0.1.0 has no tests.
  Before changing a part of it, write tests that pin down what it does today,
  including known limitations, and keep them green through the refactor. When
  a later change fixes a limitation, its characterization test is updated in
  the same pull request, on purpose.
- **Verify with the system running.** Tests are not enough for a change that
  touches the process or the API: start the application and the external
  services, run the affected requests (see `postman/`) and write in the pull
  request what was run and what came back.

## Architecture decisions

Any change that affects the architecture or a contract (the engine, the BPMN
structure, an external service, the REST API, a message) needs an
[Architecture Decision Record](docs/adr/README.md) in the same pull request.
A change that contradicts an accepted ADR adds a new ADR that supersedes it;
existing ADRs are never rewritten.

## Versioning and releases

The project follows [Semantic Versioning](https://semver.org/).

- `0.x` versions are pre-stable: the REST API and the process may change incompatibly between minor versions.
- `v0.1.0` is the version delivered for the course.
- Each completed roadmap phase is released as the next minor version (`v0.2.0`, `v0.3.0`, …).
- `v1.0.0` marks the first stable release. From then on, incompatible changes bump the major version.

Every release updates [`CHANGELOG.md`](CHANGELOG.md).

## Development setup

Today (v0.1.0) the project needs Java 8 and Maven 3.8 or later, plus the three
course services running locally:

```bash
mvn clean install
mvn spring-boot:run
```

The course services (`user-service.jar`, `zones-service.jar`,
`posting-service.jar`) are course material and are not part of this
repository. See the [README](README.md).

Coming in phase 0:

- **(coming soon)** Maven Wrapper (`./mvnw`), so the build does not depend on
  a locally installed Maven.
- **(coming soon)** Mock services for users, zones and the SOAP posting
  service, started with `docker compose up`, replacing the course jars.
- **(coming soon)** Formatting and lint checks, the same locally and in CI.

## Continuous integration

**(coming soon)** A GitHub Actions workflow will build the project and run the
tests on every pull request and on every push to `main`. Actions will be
pinned to a commit SHA, with the version in a comment.
