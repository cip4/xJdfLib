# Developing xJdfLib

This guide is for developers and maintainers of xJdfLib. For using the library in your own project, see
[README.md](README.md).

## Build and test

Build and test with the Gradle wrapper (JDK 25):

```bash
./gradlew build     # compile, generate schema classes, test, create jars
./gradlew test      # run the tests
./gradlew javadoc   # generate the API documentation in build/docs/javadoc
./gradlew test --tests "org.cip4.lib.xjdf.type.*"
```

On Windows use `gradlew.bat` instead of `./gradlew`.

## Generated schema classes

JAXB classes are generated at build time from `jdfschema_2_x.xsd` and `binding.xjb` into `src/generated`; never edit
them by hand. To change the generated classes, change the XSD or `binding.xjb` instead. A new `xjc:javaType` entry in
`binding.xjb` changes generated getter types and is therefore a breaking change.

The `updateSchema` Gradle task downloads the XSDs from `https://schema.cip4.org` on every Gradle invocation and may
rewrite the tracked schema file. This is intentional; if the change is not part of your work, revert it after
running Gradle:

```bash
git checkout -- src/main/resources/org/cip4/lib/xjdf/schema/jdfschema_2_x.xsd
```

Never commit that file unless the schema update is the point of the change.

## Pull requests

Each merged pull request becomes one line in the GitHub release notes, generated from its title. Therefore:

- **One topic per pull request.** Split unrelated changes into separate pull requests.
- **The title is the release note.** Describe the effect for library users, not the work done. English, no
  trailing period, about 80 characters at most. Put public API names in backticks.
- **Prefix incompatible changes with `BREAKING:`**, e.g. removed or renamed public API, changed exception types,
  or changed generated getter types after a `binding.xjb` change.

| Good | Poor |
|---|---|
| `Update XJDF schema to 2.x.162 and bind its new enumerations` | `update README.md` |
| `BREAKING: All exceptions are unchecked and extend XJdfException` | `make exceptions unchecked.` |
| `Build and require Java 25` | `improved ci process` |

The description follows the [pull request template](.github/pull_request_template.md): *Summary*, *Breaking
changes* with migration notes (what to use instead), and *Tests*. The description is not part of the release
notes; for breaking releases maintainers copy the migration notes into the release text.

## Release a version

Pushing a `X.Y.Z` tag builds, publishes to the Central Maven Repository and creates a GitHub release:

```bash
git tag -a 2.3.25 -m "Release 2.3.25"
git push origin 2.3.25
```

The GitHub release text is generated from the pull request titles (see [Pull requests](#pull-requests)). Publication
to Maven Central can take up to two hours. To withdraw a broken release:

```bash
git tag -d 2.3.25
git push origin :refs/tags/2.3.25
```

## AI coding agents

Rules for AI coding agents working on the repository are in [AGENTS.md](AGENTS.md).
