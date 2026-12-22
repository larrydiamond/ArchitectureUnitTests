---
type: guide
title: Quickstart
description: Orientation for the ArchitectureUnitTests repository — what the library does, how consumers call it, how to build, test and browse the rules, and which wiki page to read for each task.
tags: [quickstart, overview, navigation]
sources:
  - id: openwiki-source-18fdeaac7d12c7b7f20e3a74
    resource: repo://build.gradle
  - id: openwiki-source-23775c3de52f3ab95a13cb8b
    resource: repo://README.md
  - id: openwiki-source-b689dec9efff60172d53fbbb
    resource: repo://src/main/java/com/ldiamond/archunittest/ArchitectureUnitTest.java
generated: { by: "claude-code", at: "2026-12-22T01:59:17.461Z" }
verified:
  - by: openwiki/0.8.0
    at: 2026-12-22T01:59:17.461Z
---

# Quickstart

**ArchitectureUnitTests** (`com.ldiamond:architectureunittests`) is a Java 17+ library that bundles 44 opinionated [ArchUnit](https://www.archunit.org) rules. The latest release shown in the README is 5.1.0; `main` builds `6.0.0_snapshot`. A consumer project adds it as a test dependency and runs every rule with one call:

```java
@Test
public void runArchitectureTests() {
    ArchitectureUnitTest.testArchitecture("com.example.myproject");
}
```

To skip rules that don't fit a project, pass the enum constants to exclude:

```java
ArchitectureUnitTest.testArchitecture(
    List.of(ArchitectureRule.USE_ARRAYLIST_INSTEAD_OF_VECTOR),
    "com.example.myproject");
```

If any rule is violated, the test fails with one `AssertionError` listing every violation.

## Repository map

| Path | What's there |
|---|---|
| `src/main/java/com/ldiamond/archunittest/ArchitectureRule.java` | The enum holding every rule with its category, since-version and tags, plus the hand-written ArchUnit extensions |
| `src/main/java/com/ldiamond/archunittest/ArchitectureUnitTest.java` | The static `testArchitecture` facade |
| `src/main/java/com/ldiamond/archunittest/RuleCategory.java`, `RuleTag.java` | Rule metadata enums |
| `src/main/java/com/ldiamond/archunittest/RuleTree*.java` + `src/main/resources/…/rules-tree-template.html` | The browsable rules tree (HTML/JSON) |
| `src/test/java/com/ldiamond/archunittest/Test*.java` | The three test classes |
| `src/test/java/com/ldiamond/archunittest/<topic>/{good,bad}/…` | Fixture packages that pass or break specific rules |
| `build.gradle`, `settings.gradle`, `gradle.properties` | Build: JDK 25 toolchain, Java 17 bytecode, coverage and PIT gates, on-demand OpenRewrite, Sonar, the `centralBundle` Maven Central bundle |
| `.github/workflows/build.yml` | CI: build + Sonar, tests on JDK 17/21, PIT |
| `calm.json` | FINOS CALM model of the architecture; `AGENTS.md` says when to update it |
| `README.md`, `CHANGELOG.md` | User docs with the rule table ("Since" versions), and release notes |

## Everyday commands

```bash
./gradlew build              # compile, tests, coverage gate, jars
./gradlew test -PtestJdk=17  # tests on another JDK
./gradlew pitest             # mutation testing -> build/reports/pitest/
./gradlew rulesTree          # browsable rules -> build/reports/rules-tree/index.html
```

## Where to read next

| I want to… | Read |
|---|---|
| Understand how the library is put together, and its external systems | [Architecture Overview](architecture/overview.md) |
| Know exactly what happens inside `testArchitecture` | [Rule Runner and Failure Aggregation](architecture/rule-runner.md) |
| Understand rule categories, tags, versions and the generated rules tree | [Rule Metadata and the Rules Tree Report](architecture/rule-metadata-and-tree.md) |
| Look up what a rule checks | [Rule Catalog](rules/rule-catalog.md) |
| Understand the Spring proxy self-call rule or the JSpecify `@Nullable` check | [Custom Conditions and Predicates](rules/custom-conditions.md) |
| Know which rules have wrong messages or no test | [Known Rule Issues and Gaps](rules/known-issues.md) |
| Add or change a rule | [Adding a New Rule](workflows/adding-a-rule.md) |
| Understand the fixture-based tests and their exact-length assertions | [Test Suite and Fixture Packages](testing/test-suite.md) |
| Run or interpret mutation testing | [Mutation Testing with PIT](testing/mutation-testing.md) |
| Build, run CI, use OpenRewrite or publish a release | [Build, CI, and Release](operations/build-and-release.md) |

## Things that surprise newcomers

- Rules are **opt-out**: upgrading the library turns on any new rules automatically. Rule names are public API, because consumers type them to exclude rules.
- Each test runs **all** rules, so fixture code must follow every rule except the one it targets.
- Every rule must declare a category, a since-version and tags, or `TestRuleTree` fails.
- `build` fails if line or branch coverage drops below 98% / 90%, even when every test passes.
- OpenRewrite tasks only exist when you name them (`./gradlew rewriteRun`); they aren't listed by `./gradlew tasks`.
- Releases go to Maven Central by uploading the signed zip from `./gradlew centralBundle` to the Publisher Portal. The task signs with the local `gpg` and refuses snapshot versions, so it fails on the current `6.0.0_snapshot` until a release version is set.
