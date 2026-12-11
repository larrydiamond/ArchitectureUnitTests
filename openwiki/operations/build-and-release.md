---
type: operations
title: Build, CI, and Release
description: How ArchitectureUnitTests is built with Gradle (JDK 25 toolchain, Java 17 bytecode, configuration cache), which quality gates run, how the GitHub Actions jobs are ordered, how on-demand OpenRewrite works, and how releases are published to Maven Central.
tags: [build, gradle, ci, github-actions, release, sonar, openrewrite, calm]
verified:
  - by: openwiki/0.8.0
    at: 2026-12-11T00:10:59.877Z
sources:
  - id: openwiki-source-7a80b79a6fb3618cbfab08a2
    resource: repo://.github/workflows/build.yml
  - id: openwiki-source-18fdeaac7d12c7b7f20e3a74
    resource: repo://build.gradle
  - id: openwiki-source-b68c69ba290f0fee793ec69b
    resource: repo://gradle.properties
generated: { by: "claude-code", at: "2026-12-11T00:10:59.877Z" }
---

# Build, CI, and Release

## Build system

The project builds with **Gradle** through the checked-in wrapper (`./gradlew`). `settings.gradle` names the project `ArchitectureUnitTests` and applies the `foojay-resolver-convention` plugin, so Gradle can download the JDK the toolchain asks for when it isn't installed. `gradle.properties` turns on the **configuration cache** for every build.

Key settings in `build.gradle`:

| Setting | Value / effect |
|---|---|
| `group` / `version` | `com.ldiamond` / `6.0.0_snapshot` on `main`. The README's dependency snippets show the last release (5.1.0). |
| Java | Toolchain **JDK 25**, but every `JavaCompile` task uses `options.release = 17`, so the jar is Java 17 bytecode compiled against the Java 17 API and runs on Java 17+. |
| Main dependency | `com.tngtech.archunit:archunit-junit5:1.5.1` (`implementation`). Pinned on purpose: the version is copied into the published POM, and a dynamic version would appear there as `RELEASE`. |
| Test dependencies | JUnit Jupiter 6.x, plus Spring (context, web, tx), Jakarta Persistence, Jakarta Annotations, JSR-305, Guava and commons-lang3. They're `testImplementation` or `testCompileOnly`, needed only so fixture classes under `src/test` compile. |
| Repositories | Maven Central, plus Spring milestone and snapshot repositories |
| Tests | `useJUnitPlatform()`; `test` is `finalizedBy jacocoTestReport` (XML, CSV, and HTML in `build/jacocoHtml`) |
| Coverage gate | `jacocoTestCoverageVerification` fails below **98% line** or **90% branch** coverage. `check` (and so `build`) depends on it. |
| Artifacts | `withJavadocJar()` and `withSourcesJar()` produce the extra jars Maven Central requires |

### Testing on another JDK

`./gradlew test -PtestJdk=17` runs the tests with a JDK 17 launcher while still compiling with JDK 25. CI uses this to prove the Java 17 bytecode works on every supported Java.

### Common commands

```bash
./gradlew build                   # compile, test, JaCoCo report and coverage gate, jars
./gradlew test -PtestJdk=21       # tests on another JDK
./gradlew pitest                  # mutation testing (see the Mutation Testing page)
./gradlew rulesTree               # HTML/JSON rules tree in build/reports/rules-tree
./gradlew rewriteDryRun           # preview OpenRewrite changes (patch in build/)
./gradlew rewriteRun              # apply the OpenRewrite recipes to the sources
./gradlew dependencyUpdates       # ben-manes report of newer dependency versions
./gradlew useLatestVersions       # rewrite build.gradle to the latest versions
./gradlew dependencyCheckAnalyze  # OWASP dependency vulnerability scan
```

## Code-maintenance plugins

- **OpenRewrite, on demand.** The plugin is declared with `apply false` (pinned to 7.39.0, because 7.40.0+ depends on a `rewrite-bom` that isn't on Maven Central). The build applies it, together with its recipe dependencies and the `rewrite { }` recipe list, only when a requested task name contains `rewrite`. Normal builds and CI therefore never download the recipe libraries. Consequences: the rewrite tasks don't appear in `./gradlew tasks`, and abbreviated names such as `rR` aren't recognised. The recipes cover the ArchUnit 0→1 migration, JUnit assertion cleanups, static-analysis fixes, Guava-to-JDK migrations and `java.util` modernizations.
- **Configuration cache and plugins.** The rewrite and `dependencyCheck` tasks are marked `notCompatibleWithConfigurationCache` because those plugins keep a `Project` reference. They still run, but Gradle prints "problems were found storing the configuration cache" and discards the cache entry. Adding `--no-configuration-cache` avoids the message.
- **Dependency freshness:** `se.patrikerdes.use-latest-versions` and `io.github.ben-manes.versions`.
- **Security:** `org.owasp.dependencycheck`.
- **Mutation testing:** `info.solidsoft.pitest`. See [Mutation Testing with PIT](../testing/mutation-testing.md).
- **Rules tree:** the `rulesTree` task. See [Rule Metadata and the Rules Tree Report](../architecture/rule-metadata-and-tree.md).

## Continuous integration

`.github/workflows/build.yml` (named "SonarQube") runs on pushes to `main` and on pull request open/sync/reopen. Every action is pinned to a commit SHA, and every job uses `gradle/actions/setup-gradle`, which caches Gradle's dependencies between runs.

| Job | Runs | Command |
|---|---|---|
| `build` — Build and analyze (JDK 25) | first | `./gradlew build sonar --info` with the `SONAR_TOKEN` secret. Full git history (`fetch-depth: 0`) for Sonar's new-code analysis; caches `~/.sonar/cache` |
| `test` — Test on JDK 17 and 21 (matrix, `fail-fast: false`) | after `build` | `./gradlew test -PtestJdk=17` (or `=21`), with JDK 25 also installed for compiling |
| `mutation` — PIT | after `build` | `./gradlew pitest`, uploading `build/reports/pitest/` as the `pitest-report` artifact even when it fails |

The `test` and `mutation` jobs declare `needs: build`. They start only after `build` succeeds, rather than four jobs resolving dependencies at the same moment, which had triggered HTTP 429 rate limiting from Maven Central. If `build` fails (including the Sonar step), those jobs are skipped.

The `sonar { }` block targets project `larrydiamond_ArchitectureUnitTests` in organization `larrydiamond-github` on SonarQube Cloud, with SCM integration disabled. The README's quality, coverage and bug badges come from that project. CI doesn't run OpenRewrite or the OWASP check.

## Publishing

`maven-publish` defines a `mavenJava` publication with artifactId `architectureunittests` and full POM metadata (Apache 2.0 license, developer, SCM URLs). There are two repositories:

- `myRepo` — a local directory at `build/repo`, useful for checking the published layout.
- `OSSRH` — Sonatype `s01`. `isReleaseVersion` is `!version.endsWith("SNAPSHOT")`; release versions go to release staging and snapshots to the snapshots repository. Credentials come from the Gradle properties `ossrhUsername`/`ossrhPassword` or the environment variables `OSSRH_USERNAME`/`OSSRH_PASSWORD`.

Two release gotchas:

- **Signing is commented out.** The `signing { ... }` block and the `dependsOn sign...` wiring at the end of `build.gradle` sit inside a block comment marked "only needed when building release version". To cut a release you un-comment it, which uses `useGpgCmd()`. Publishing to Maven Central without it fails, because Central requires signatures.
- **The snapshot check is case-sensitive.** The current version, `6.0.0_snapshot`, is lower case, so `endsWith("SNAPSHOT")` is false and it would be treated as a release version and sent to release staging. Use `-SNAPSHOT` in upper case for snapshot publishing.

Before a release, move the CHANGELOG's `[Unreleased]` section under the new version, and update the README's dependency snippets.

## Architecture model

`calm.json` describes the build-time and run-time connections on this page (CI, SonarQube Cloud, Maven Central, ArchUnit) in FINOS CALM. When a change adds or removes one of these systems or connections, `AGENTS.md` requires updating `calm.json` in the same commit and validating it:

```bash
npx @finos/calm-cli validate -a calm.json -f pretty
```

See [Architecture Overview](../architecture/overview.md#external-systems-the-calm-model).

## Related

- [Mutation Testing with PIT](../testing/mutation-testing.md)
- [Adding a New Rule](../workflows/adding-a-rule.md) — includes the version, README and CHANGELOG steps
