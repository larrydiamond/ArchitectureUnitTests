---
type: workflow
title: Adding a New Rule
description: Step-by-step guide to adding an ArchitectureRule — the enum constant with its category, since-version and tags, fixture packages, positive and negative tests, README and CHANGELOG entries, and when calm.json needs updating.
tags: [workflow, contributing, rules, testing]
sources:
  - id: openwiki-source-ca6cb4b1a14fd7969dfae3ec
    resource: repo://CHANGELOG.md
  - id: openwiki-source-23775c3de52f3ab95a13cb8b
    resource: repo://README.md
  - id: openwiki-source-340a47dea971929d3117d18b
    resource: repo://src/main/java/com/ldiamond/archunittest/ArchitectureRule.java
  - id: openwiki-source-b689dec9efff60172d53fbbb
    resource: repo://src/main/java/com/ldiamond/archunittest/ArchitectureUnitTest.java
  - id: openwiki-source-45eba8eb3e6ce8ae2a83d897
    resource: repo://src/test/java/com/ldiamond/archunittest/commonslang3tuple/bad/BadTupleUsage.java
  - id: openwiki-source-b0dfb93f95c1bacc72ad8368
    resource: repo://src/test/java/com/ldiamond/archunittest/springproxiedmodifiers/bad/BadProxiedModifiers.java
  - id: openwiki-source-2e9f8da6848eaf286c587815
    resource: repo://src/test/java/com/ldiamond/archunittest/TestArchitectureUnitTest.java
  - id: openwiki-source-d366f2a458028df30cbd3d0f
    resource: repo://src/test/java/com/ldiamond/archunittest/TestRuleTree.java
generated: { by: "claude-code", at: "2026-12-22T02:06:47.633Z" }
verified:
  - by: openwiki/0.8.0
    at: 2026-12-22T02:06:47.633Z
---

# Adding a New Rule

New rules are this project's main extension point, and the README actively asks for them ("**WE WANT YOUR GREAT ArchRules**"). Recent rules (the Spring proxy rule, `@Async`, commons-lang3 tuples, the Spring `@Nullable` Optional rule) follow the same pattern. A typical rule touches `ArchitectureRule.java`, `TestArchitectureUnitTest.java`, a pair of fixture packages, `README.md`, `CHANGELOG.md`, and sometimes `build.gradle` and `TestRuleTree.java`.

## 1. Add the enum constant

Add a constant to `src/main/java/com/ldiamond/archunittest/ArchitectureRule.java`, before the terminating `;`. When appending at the end, move the `;` so the previous last constant now ends with `,`.

```java
/**
 * One-line description of what the rule prevents and why.
 */
MY_NEW_RULE(noClasses().should().dependOnClassesThat().resideInAPackage("com.example.bad")
        .allowEmptyShould(true)
        .because("MY_NEW_RULE Explanation users will read when the rule fails"),
        RuleCategory.SOME_CATEGORY, "6.0.0", RuleTag.SOME_TAG, RuleTag.OTHER_TAG),
```

Conventions:

- **Name**: `UPPER_SNAKE_CASE`, describing the desired state (`…_SHOULD_NOT_…`, `PREFER_…`, `USE_X_INSTEAD_OF_Y`). Once released, the name is public API: consumers type it to exclude the rule, and the CHANGELOG treats removing or renaming one as breaking.
- **`because` text**: start with the constant's own name so the failure message tells users exactly what to exclude. The text also becomes the "Why" in the rules tree report. Copy-pasting from a neighbouring rule has caused wrong messages before (see [Known Rule Issues](../rules/known-issues.md#copy-pasted-because-messages)).
- **`allowEmptyShould(true)`**: add it whenever the rule starts with a filter (`that()…`) that may match nothing in a given project, such as framework-specific rules.
- **Framework types by string**: refer to Spring, JPA or other optional framework annotations and packages by fully qualified string, not class literal, so the library doesn't need those frameworks at runtime.
- **Order**: new constants usually go at the end. Enum order decides where violations appear in the combined failure message and in the rules tree.
- **Custom logic**: if the DSL can't express the rule, add a package-private static factory that returns an `ArchCondition` or `DescribedPredicate`, like `beCalledByAnyMethodInTheSameClass()` or `haveReturnTypeUseAnnotatedWith()` (see [Custom Conditions](../rules/custom-conditions.md)). If it's a new Spring proxied annotation, just add its name to `SPRING_PROXIED_METHODS_SHOULD_NOT_BE_CALLED_INSIDE_SAME_CLASS` instead of a new rule.

### Metadata

The three arguments after the `ArchRule` are required; `TestRuleTree` fails the build without them.

- **Category**: pick the most specific existing `RuleCategory`. Add a new one only for a genuinely new group, and declare it *after* its parent with a non-blank label and description. Every category must end up used by at least one rule.
- **Since**: the version the rule will ship in, as `major.minor.patch` (the build is currently at `6.0.0`; a rule that misses that release ships in the next version, so use that). If yours is the first rule with that version, also add it to the expected list in `TestRuleTree.sinceTreeIsNewestFirst`.
- **Tags**: at least one `RuleTag`. Use the namespace tags (`JAKARTA`, `JAVAX`, `JSPECIFY`) when a rule exists in several variants. A new tag must be used by some rule.

The rule is picked up automatically: `testArchitecture` iterates `ArchitectureRule.values()`, and the rules tree reads the same enum, so there's no registry to update.

## 2. Create fixture packages

Under `src/test/java/com/ldiamond/archunittest/<topic>/`, add:

- `bad/`: the smallest class that violates the new rule (exactly once, to keep assertions simple)
- `good/`: the recommended alternative, which must pass **every** rule

Both fixtures must follow all the *other* rules too. No `System.out`, generic exceptions, `isX` fields, `Vector` and so on, or the exact-message assertions break. If a fixture needs a framework, add it to `build.gradle` as `testImplementation` or `testCompileOnly`, never `implementation`. A fixture that uses a deprecated API on purpose (like Spring's `@Nullable`) can carry `@SuppressWarnings("deprecation")` to keep the compiler quiet.

## 3. Add tests

In `TestArchitectureUnitTest.java`, add a pair:

```java
@Test void testMyNewRuleFailsRuleset() { // negative test for MY_NEW_RULE
    AssertionError ae = assertThrowsExactly(AssertionError.class, () ->
        ArchitectureUnitTest.testArchitecture("com.ldiamond.archunittest.<topic>.bad"));
    assertTrue(ae.toString().contains("… because MY_NEW_RULE … was violated (1 times):"));
}

@Test void testMyNewRuleDoesNotFailRuleset() { // positive test for MY_NEW_RULE
    assertDoesNotThrow(() -> ArchitectureUnitTest.testArchitecture("com.ldiamond.archunittest.<topic>.good"));
}
```

Older tests also assert the exact `ae.toString().length()` with two accepted values (LF and CRLF). That's the strongest check, since it also proves no other rule fired. Run the test once and read the actual length from the failure message `"Actual length: …"`. When several variant rules share one fixture package, check each with `rule.getRule().check(classes)` instead, as the Optional rules do.

Hand-written conditions or predicates also need direct tests of their branches. The JaCoCo gate (98% lines, 90% branches) and PIT (85% mutation score) fail the build otherwise.

Then run the **whole** suite: a new rule can fire on existing fixtures and change their expected lengths.

```bash
./gradlew check    # tests, metadata invariants and coverage gate
./gradlew pitest   # if you added procedural logic (custom conditions/predicates)
./gradlew rulesTree  # optional: see where the rule lands in the report
```

## 4. Document and version

- Add a row to the README table "What architecture tests do we have today?" with the constant name, a description and `(Since x.y)`.
- Add an entry under `## [Unreleased]` → `### Added` in `CHANGELOG.md`. Mark removals or renames as **Breaking**.
- New rules are on by default for every consumer who upgrades, so the CHANGELOG entry matters. A consumer whose code violates a new rule will see their architecture test fail until they fix the code or exclude the rule.
- At release time, bump `version` in `build.gradle` and the version in the README's Maven/Gradle snippets. See [Build, CI, and Release](../operations/build-and-release.md#publishing).
- `calm.json` doesn't need updating for a new rule. It changes only when the architecture changes, such as a new public entry point or external system (see `AGENTS.md`).

## Related

- [Rule Catalog](../rules/rule-catalog.md)
- [Rule Metadata and the Rules Tree Report](../architecture/rule-metadata-and-tree.md)
- [Test Suite and Fixture Packages](../testing/test-suite.md)
