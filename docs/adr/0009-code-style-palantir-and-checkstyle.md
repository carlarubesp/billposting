# 0009. Code style: Palantir Java Format and Checkstyle in warning mode

- Status: Accepted
- Date: 2026-12-11
- Deciders: Carla Rubio Espiñeira

## Context and problem statement

The code had no enforced style: indentation, line breaks and import order
depended on the editor. Style differences make diffs noisy and turn reviews
into formatting discussions. There was also no automatic check for common
mistakes (unused imports, empty blocks, field injection).

The formatter and the linter both need a recent JDK, while the application
still runs on Java 8 until phase 1.

## Decision drivers

- One style applied automatically, never discussed in review.
- Close to the current code and to IntelliJ's defaults, so the first
  formatting diff stays small.
- Lint that helps without blocking work while the existing warnings are fixed.
- The Java 8 build keeps working.

## Considered options

1. Palantir Java Format through Spotless, plus Checkstyle.
2. Google Java Format through Spotless, plus Checkstyle.
3. No formatter; only an `.editorconfig`.

## Decision outcome

Chosen option: **Palantir Java Format (Spotless) and a short Checkstyle
configuration that only warns**, because Palantir keeps 4-space indentation
and a 120-column limit, like the existing code and IntelliJ, while Google
Java Format uses 2 spaces and would rewrite every line.

Both run in `verify` inside the `code-quality` Maven profile, active on JDK
21 or later. Spotless fails the build if a file is not formatted. Checkstyle
reports warnings only (`failOnViolation=false`) and has no layout rules, so
it never contradicts the formatter.

### Consequences

- Good: `./mvnw spotless:apply` fixes formatting; reviews only look at content.
- Good: Checkstyle shows the existing problems (11 warnings when introduced:
  5 star imports, 6 field injections) without blocking the build.
- Bad: one large formatting commit; `git blame` needs
  `.git-blame-ignore-revs` to skip it.
- Bad: on Java 8 the profile is skipped, so formatting and lint are only
  checked with JDK 21 (locally and in CI).
- Bad: warnings that never fail the build tend to be ignored; Checkstyle must
  be switched to failing once the warnings are fixed.

## Pros and cons of the options

### Google Java Format

- Good: the most widely used Java formatter.
- Bad: 2-space indentation and 100 columns; the first diff would touch almost
  every line and the result looks unlike IntelliJ's default.

### No formatter, only `.editorconfig`

- Good: nothing to run.
- Bad: covers indentation and line endings only; line breaks and import order
  still vary.

## Links

- [Palantir Java Format](https://github.com/palantir/palantir-java-format)
- [Spotless](https://github.com/diffplug/spotless)
- [Checkstyle](https://checkstyle.org/)
- `config/checkstyle/checkstyle.xml`
