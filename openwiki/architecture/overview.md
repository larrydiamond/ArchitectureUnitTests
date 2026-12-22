---
type: architecture
title: Architecture Overview
description: How the ArchitectureUnitTests library is put together — the ArchitectureRule enum and its metadata, the testArchitecture facade, the rules tree report, the external systems modelled in calm.json, and the design choices behind them.
tags: [architecture, overview, archunit, calm]
verified:
  - by: openwiki/0.8.0
    at: 2026-12-22T01:59:17.461Z
sources:
  - id: openwiki-source-8037e2358a2c4f9b2c722a11
    resource: repo://AGENTS.md
  - id: openwiki-source-18fdeaac7d12c7b7f20e3a74
    resource: repo://build.gradle
  - id: openwiki-source-5332caa67e8393f94a11deae
    resource: repo://calm.json
  - id: openwiki-source-23775c3de52f3ab95a13cb8b
    resource: repo://README.md
  - id: openwiki-source-340a47dea971929d3117d18b
    resource: repo://src/main/java/com/ldiamond/archunittest/ArchitectureRule.java
  - id: openwiki-source-b689dec9efff60172d53fbbb
    resource: repo://src/main/java/com/ldiamond/archunittest/ArchitectureUnitTest.java
generated: { by: "claude-code", at: "2026-12-22T01:59:17.461Z" }
---

# Architecture Overview

ArchitectureUnitTests (Maven coordinates `com.ldiamond:architectureunittests`) is a small Java library that packages an opinionated, "reasonable common sense" set of [ArchUnit](https://www.archunit.org) rules so a project can run all of them with one call from a unit test. The project's stated purpose is to solve ArchUnit's "last mile": ArchUnit provides the rule DSL, and this library chooses which rules to run.

## Components

All production code is in the `com.ldiamond.archunittest` package:

| Class | Role |
|---|---|
| `ArchitectureRule` (enum) | The rule registry. Each of the 44 constants wraps one ArchUnit `ArchRule` (`getRule()`) and declares metadata: a `RuleCategory` (`getCategory()`), the library version that introduced it (`getSince()`, e.g. `"5.1.0"`), and an unmodifiable set of `RuleTag`s (`getTags()`). It also holds the hand-written ArchUnit extensions (see [Custom Conditions and Predicates](../rules/custom-conditions.md)). |
| `ArchitectureUnitTest` | The facade consumers call. A private constructor and two static `testArchitecture` overloads that import classes and check every rule that isn't excluded. |
| `RuleCategory`, `RuleTag` | Enums describing the rule metadata: a category hierarchy (each category has an optional parent) and flat cross-cutting labels. |
| `RuleTree`, `RuleTreeNode`, `RuleTreeReport` | Build navigable views of the rules (by category, by tag, by version) and render them as a self-contained HTML page and JSON. Used by the `rulesTree` Gradle task. See [Rule Metadata and the Rules Tree Report](rule-metadata-and-tree.md). |

There is no configuration file, no service loader, and no runtime state beyond the arguments of a single call. Consumers add the library as a **test** dependency (the README recommends `testImplementation`). The library itself declares `com.tngtech.archunit:archunit-junit5` as its only `implementation` dependency, pinned to an exact version (currently 1.5.1) because the version is copied into the published POM. ArchUnit therefore comes along transitively.

## How a consumer uses it

```java
@Test
public void runArchitectureTests() {
    ArchitectureUnitTest.testArchitecture("com.example.myproject");
}
```

1. The consumer passes one or more package names (and optionally a `Collection<ArchitectureRule>` of exclusions).
2. `testArchitecture` imports those packages with ArchUnit's `ClassFileImporter`.
3. Every `ArchitectureRule` constant not in the exclusion collection is checked.
4. All violations are combined into one `AssertionError`, which fails the consumer's JUnit test.

Steps 3–4 are covered in detail in [Rule Runner and Failure Aggregation](rule-runner.md).

## External systems (the CALM model)

`calm.json` at the repository root describes this architecture in [CALM](https://calm.finos.org), the open-source FINOS specification for machine-readable, version-controlled architecture models (schema release 1.3). It models:

- the library, composed of three components: the `ArchitectureUnitTest` entry point, the `ArchitectureRule` catalog, and the rules tree report generator, plus two generated data assets: the rules tree report and the Maven Central bundle (the signed zip built by the `centralBundle` Gradle task);
- **consumer project test suites**, which call the entry point in-process and download the library from Maven Central;
- **ArchUnit**, used by both the entry point (class import) and the rule catalog (rule definitions);
- **Maven Central**, which releases reach by uploading the Maven Central bundle to the Publisher Portal over HTTPS, plus **GitHub Actions CI** and **SonarQube Cloud**;
- the **maintainer** as the actor who develops and publishes the library, builds and uploads the Maven Central bundle, and reads the report.

`AGENTS.md` requires that any change that alters this architecture (a new public entry point, external system or connection) updates `calm.json` in the same commit and is validated with `npx @finos/calm-cli validate -a calm.json`. Adding or editing a rule doesn't count as an architecture change.

## Design choices

- **Rules are enum constants.** Because the enum is iterated with `values()`, adding a constant automatically includes the rule in every consumer's run after they upgrade, and in the rules tree. The README describes this as intentional: projects pick up new rules simply by upgrading the library version.
- **Opt-out, not opt-in.** Every rule is on by default; consumers disable rules by passing the enum constants to exclude. Exclusion is the only customization point. This makes the constant names a public API: the CHANGELOG treats removing or renaming one as a breaking change.
- **Metadata lives on the rule.** Category, since-version and tags are constructor arguments of each constant, so the documentation views can't drift from the rule set. Tests enforce that every rule has a category, a `x.y.z` since-version and at least one tag.
- **Rules are built at class-load time.** Each constant's `ArchRule` is constructed by ArchUnit's fluent DSL inside the enum constructor argument, so rule definitions are declarative values rather than executable methods. This has consequences for testing — see [Mutation Testing with PIT](../testing/mutation-testing.md).
- **Framework-aware without framework dependencies.** Spring, JPA, Guava and other framework rules reference annotations and packages by fully qualified **string** names (for example `"org.springframework.stereotype.Service"`), so the library doesn't need those frameworks on its classpath. Rules that refer to JDK types (such as `java.util.Vector.class` or `java.util.Optional.class`) use class literals.
- **Empty matches are tolerated.** Most rules call `allowEmptyShould(true)`, so a rule whose "that" clause matches nothing (for example, Spring rules in a non-Spring project) passes instead of failing.
- **Java 17 compatible.** The library is built with JDK 25 but compiled with `--release 17`, and CI re-runs the tests on JDK 17 and 21 (see [Build, CI, and Release](../operations/build-and-release.md)).

## Where to go next

- [Rule Catalog](../rules/rule-catalog.md) — every rule grouped by category.
- [Rule Metadata and the Rules Tree Report](rule-metadata-and-tree.md) — categories, tags and the generated report.
- [Custom Conditions and Predicates](../rules/custom-conditions.md) — the hand-written ArchUnit extensions.
- [Build, CI, and Release](../operations/build-and-release.md) — how the jar is built, checked and bundled for Maven Central.
