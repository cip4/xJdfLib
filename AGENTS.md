# AGENTS.md

Guidance for AI coding agents working on xJdfLib, the CIP4 Java library for generating and parsing XJDF/XJMF documents.

## Project facts

- Java 25 toolchain, Gradle 9.9.1 via the wrapper. Do not change the toolchain without a reason; CI builds on JDK 25.
- Library, test and code-generation versions live in `gradle/libs.versions.toml`. Use the `libs.*` accessors instead of
  hard-coded coordinates.
- JAXB schema classes are generated at build time by `xjc` from
  `src/main/resources/org/cip4/lib/xjdf/schema/jdfschema_2_x.xsd` using
  `src/main/resources/org/cip4/lib/xjdf/binding.xjb`. Output goes to `src/generated`.
  Never edit `src/generated`; change the XSD or `binding.xjb` instead.
  The `xjc` task runs the XJC driver as a `JavaExec` task with `-noDate`, so generated sources are reproducible.
  After generation, `build.gradle` moves the package javadoc from the binding into the generated
  `schema/package-info.java`, because javadoc ignores `package.html` when `package-info.java` exists.
- Handwritten code lives in `src/main/java/org/cip4/lib/xjdf`, tests in `src/test/java`.
- The value types carry `com.fasterxml.jackson.annotation` annotations for JSON. That package is shared by Jackson 2 and
  Jackson 3, so the annotations serve both. `jackson-annotations` is `compileOnlyApi` (like the JetBrains annotations)
  and the library must not depend on `jackson-databind` or use its annotations (their package differs between
  Jackson 2 and 3).
- Version comes from `-PprojectVersion`, otherwise it defaults to `2.3.x-DEV`.
- `gradle/deploy.gradle` is legacy, unapplied, and not part of the build.

## Build and test commands

```powershell
.\gradlew.bat build                     # compile, xjc, test, jars
.\gradlew.bat test                      # tests only
.\gradlew.bat test --tests "org.cip4.lib.xjdf.type.*"   # one package
.\gradlew.bat compileJava               # quick compile including xjc
.\gradlew.bat javadoc                   # API docs, validated by doclint
```

Always run `.\gradlew.bat test` (or at least the affected package) before reporting a task as done. There is no separate lint or typecheck task.

Public API Javadoc is enforced: the `javadoc` task enables doclint (without the `missing` group, so undocumented private fields do not fail) and excludes the generated `schema` package. New public API needs Javadoc and working `{@link}` references.

External Javadoc links (Java SE, Jakarta XML Binding) are only added when `CI` is set or `-PjavadocLinks` is passed,
because javadoc fails when a `-link` target is unreachable and builds must work offline.

### Known build side effect

The `updateSchema` task downloads the XSDs from `https://schema.cip4.org` during Gradle configuration, on every invocation, and rewrites the tracked
`src/main/resources/org/cip4/lib/xjdf/schema/jdfschema_2_x.xsd`.
This behaviour is intentional and must not be "fixed" without approval. If the host is unreachable, the existing
schemas are kept and a warning is logged. After running Gradle, revert the unrelated change:

```powershell
git checkout -- src/main/resources/org/cip4/lib/xjdf/schema/jdfschema_2_x.xsd
```

Never commit that file unless the schema update is the point of the change.

## The `type` package

`org.cip4.lib.xjdf.type` contains immutable value objects that also act as JAXB `XmlAdapter`s.

- Leaf types (`XYPair`, `Matrix`, `Shape`, `Rectangle`, `DateTime`, `Duration`, `URI`, `IDREF`,
  `IntegerList`, `NMTokens`, `DoubleAdapter`) are `final`. Keep them final.
- New types extend `AbstractXJdfType<ValueType, BoundType>` or `AbstractList<T>`.
- All types must be `Serializable`: the generated schema classes are serializable and hold these values.
- Equality is string-based in `AbstractXJdfType`. Do not add float precision to `toString()`.
- Parse whitespace-separated values with the package-private `XmlValues` helper and throw
  `IllegalArgumentException` for bad input. Do not throw raw `NumberFormatException` or `ArrayIndexOutOfBoundsException`.
- Marshal numeric XML values with `Locale.US` and fixed precision.
- To bind a new XSD simple type, add an `xjc:javaType` entry to `binding.xjb` and implement the adapter.
  This changes generated getter types, so treat it as a breaking change.

## Conventions

- Group id `org.cip4.lib.xjdf`; public API in `org.cip4.lib.xjdf`.
- Tests use JUnit 5 (Jupiter), including `junit-jupiter-params`, junit-pioneer and Mockito.
  Prefer parameterized tests, round-trip tests and explicit invalid-input tests.
  Assertions use JUnit `Assertions` (no Hamcrest).
- Keep public API changes backwards compatible unless the change is explicitly a breaking release.
  Return `null` for absent values where the existing API does so; do not switch to `Optional` in public signatures.
- Library exceptions are unchecked and extend `org.cip4.lib.xjdf.exception.XJdfException`. Do not introduce new
  checked exceptions in public signatures; keep the existing `throws` clauses and `@throws` Javadoc as
  documentation.
- Do not add comments to code unless they explain non-obvious behaviour.
- Do not reintroduce Codecov, dependabot, or references to reusable workflows in `cip4/.github`.

## Documentation

- `README.md` is for users and implementers of the library; keep it free of build, PR and release rules.
- `CONTRIBUTING.md` covers building, schema generation, pull requests and releases for developers and maintainers.
- Build, PR and release rules live in `CONTRIBUTING.md` and in this file; change both together.

## Pull requests

- The release notes are generated from PR titles (`--generate-notes` in `publish.yml`); the description is not included.
- One topic per PR. Write the title as the release note line for library users: English, no trailing period,
  about 80 characters at most, public API names in backticks.
- Prefix incompatible public API or behaviour changes with `BREAKING:`. No other prefixes.
- Fill the description using `.github/pull_request_template.md`: Summary, Breaking changes with migration notes, Tests.
- The rules for humans are in `CONTRIBUTING.md`, section "Pull requests"; keep both in sync.

## CI

- `.github/workflows/pull-request.yml` runs `gradlew test` on Ubuntu and Windows.
- `.github/workflows/publish.yml` publishes snapshots on pushes to `main` and releases on `X.Y.Z` tag pushes.
  It uses the composite action `.github/actions/setup` and requires the secrets
  `SIGNING_KEY`, `SIGNING_KEY_ID`, `SIGNING_PASSWORD`, `OSSRH_USERNAME`, `OSSRH_PASSWORD`.
- The dependency graph is submitted only from pushes to `main` (not from release tags) and only contains the
  library's own dependencies (`compileClasspath`/`runtimeClasspath`), not the code generation or build classpath.
- CodeQL runs through GitHub "Default setup"; there is no CodeQL workflow file.
