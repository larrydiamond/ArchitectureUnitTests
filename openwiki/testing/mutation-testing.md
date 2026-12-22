---
type: testing
title: Mutation Testing with PIT
description: How PIT mutation testing is configured and enforced for ArchitectureUnitTests, how it runs in CI, how to read its reports, and why the score covers the runner, the custom rule logic and the rules tree code but not the declarative rule definitions.
tags: [testing, pitest, mutation-testing, ci, quality-gate]
sources:
  - id: openwiki-source-7a80b79a6fb3618cbfab08a2
    resource: repo://.github/workflows/build.yml
  - id: openwiki-source-18fdeaac7d12c7b7f20e3a74
    resource: repo://build.gradle
  - id: openwiki-source-340a47dea971929d3117d18b
    resource: repo://src/main/java/com/ldiamond/archunittest/ArchitectureRule.java
  - id: openwiki-source-b689dec9efff60172d53fbbb
    resource: repo://src/main/java/com/ldiamond/archunittest/ArchitectureUnitTest.java
generated: { by: "claude-code", at: "2026-12-22T01:59:17.461Z" }
verified:
  - by: openwiki/0.8.0
    at: 2026-12-22T01:59:17.461Z
---

# Mutation Testing with PIT

Mutation testing makes small changes ("mutants") to the compiled production code, such as flipping a condition, removing a call or returning `null`, and reruns the tests. A mutant the tests catch is **killed**; one they don't is a **survivor**. Survivors point to behaviour no test checks.

## Configuration

The build applies the `info.solidsoft.pitest` Gradle plugin (1.19.0). Its `pitest { }` block in `build.gradle` sets:

| Setting | Value | Effect |
|---|---|---|
| `pitestVersion` | `1.30.2` | PIT engine version |
| `junit5PluginVersion` | `1.2.3` | Lets PIT run the JUnit Jupiter tests |
| `targetClasses` | `com.ldiamond.archunittest.*` | Mutates every production class: the runner, the rule enum and the rules tree classes |
| `targetTests` | `com.ldiamond.archunittest.*` | All three test classes |
| `threads` | `Runtime.runtime.availableProcessors()` | One worker per CPU core |
| `outputFormats` | `HTML`, `XML` | Human report plus `mutations.xml` for tooling |
| `timestampedReports` | `false` | Reports go to the same folder on every run |
| `exportLineCoverage` | `true` | Also writes `linecoverage.xml` |
| `mutationThreshold` | `85` | Fails if fewer than 85% of mutants are killed |
| `coverageThreshold` | `95` | Fails if PIT's line coverage is below 95% |
| `testStrengthThreshold` | `85` | Fails if fewer than 85% of *covered* mutants are killed |

A comment in the block records the figures at the time the floors were set (mutation score 88%, line coverage 98%, test strength 88%). The floors sit a little below those, so a real drop fails the run.

PIT isn't part of `build`, but it runs in CI (below). The plugin version in use calls a Gradle API that Gradle 9 deprecates, which shows up as "Deprecated Gradle features were used". The upstream fix is listed for plugin release 1.20.0.

## Running it

```bash
./gradlew pitest
```

Reports are written to `build/reports/pitest/`:

- `index.html` — per-class summary with drill-down to source lines marked killed or survived
- `mutations.xml` — one `<mutation>` element per mutant with `status`, `mutatedMethod`, `lineNumber`, `mutator` and `killingTest`

### In CI

The `mutation` job in `.github/workflows/build.yml` runs `./gradlew pitest` with JDK 25 on pushes to `main` and on pull requests, after the `build` job succeeds. It always uploads `build/reports/pitest/` as the `pitest-report` artifact, including when the thresholds fail, so you can open the HTML report from the workflow run. See [Build, CI, and Release](../operations/build-and-release.md#continuous-integration).

## What the score does and doesn't measure

PIT can only mutate code that runs as ordinary methods after the class has loaded. In this library that means:

- `ArchitectureUnitTest.testArchitecture`: the exclusion check, the `check` call, the empty-failures branch and the message building;
- the hand-written rule logic: the primitive-boolean predicate, the `check` method of `beCalledByAnyMethodInTheSameClass()`, the self-injection check, and the type-use annotation predicate used for JSpecify;
- the metadata accessors on `ArchitectureRule` and `RuleCategory`;
- the rules tree code: `RuleTree`, `RuleTreeNode` and `RuleTreeReport`, which make up most of the mutants.

The rule definitions themselves are built entirely in enum constant initializers with ArchUnit's DSL. That code runs once, while the class loads, before PIT injects mutants, so PIT generates **no** mutants for them. A high score says the runner, the custom extensions and the report code are well tested. It says nothing about whether each declarative rule is proven to fire. That gap is tracked in [Known Rule Issues and Gaps](../rules/known-issues.md#rules-with-no-test-proving-they-fire).

### Expected survivors

Mutants in code that only runs during enum initialization can't be killed: the mutated method takes effect only in a JVM where it is called again, and the factories are called once, while the class loads. Expect survivors such as:

- `beCalledByAnyMethodInTheSameClass()`, `methodsAnnotatedWithShouldNotBeCalledInsideSameClass()` and `annotatedWithAnyOf()` returning `null`;
- the lambdas in `annotatedWithAnyOf()` that OR the annotation predicates together and throw when none are given. Both proxy rules call it, but only during enum initialization.

To keep these out of the score you could add their methods to `excludedMethods` in the `pitest` block. Other survivors in `RuleTreeReport` (for example a removed `forEach` over a rule's tags in the HTML) are ordinary test gaps that a more specific assertion would kill.

## Testing declarative rules

The rule-level equivalent of a mutation test is a fixture package that violates the rule, plus a test asserting the rule's message. Breaking or deleting the rule then fails that test. See [Test Suite and Fixture Packages](test-suite.md) and [Adding a New Rule](../workflows/adding-a-rule.md).

## Related

- [Custom Conditions and Predicates](../rules/custom-conditions.md)
- [Test Suite and Fixture Packages](test-suite.md)
- [Build, CI, and Release](../operations/build-and-release.md)
