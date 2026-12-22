---
type: testing
title: Test Suite and Fixture Packages
description: How ArchitectureUnitTests is tested — fixture packages that break or follow specific rules, positive and negative tests through testArchitecture, exact-length message assertions, direct rule checks, the rule-metadata and report tests, and the JaCoCo coverage gate.
tags: [testing, junit, fixtures, archunit, coverage, jacoco]
sources:
  - id: openwiki-source-18fdeaac7d12c7b7f20e3a74
    resource: repo://build.gradle
  - id: openwiki-source-2e9f8da6848eaf286c587815
    resource: repo://src/test/java/com/ldiamond/archunittest/TestArchitectureUnitTest.java
  - id: openwiki-source-d2bd8a8137fbf46e65cd113f
    resource: repo://src/test/java/com/ldiamond/archunittest/testpackage/ClassWithViolationsUnderTest.java
generated: { by: "claude-code", at: "2026-12-22T01:59:17.461Z" }
verified:
  - by: openwiki/0.8.0
    at: 2026-12-22T01:59:17.461Z
---

# Test Suite and Fixture Packages

There are three test classes in `src/test/java/com/ldiamond/archunittest/`:

| Class | Tests | Covers |
|---|---|---|
| `TestArchitectureUnitTest` | 41 | The rules and the runner, through fixture packages |
| `TestRuleTree` | 12 | Rule metadata invariants and the category, tag and version trees |
| `TestRuleTreeReport` | 11 | HTML/JSON rendering, escaping, and writing the report files |

## Fixture packages

Next to the test classes are small **fixture packages**. Each one contains just enough code to trigger, or deliberately avoid, a particular rule. Fixtures are compiled as ordinary test sources, which is why Spring, JPA, Jakarta Annotations, JSR-305, Guava and commons-lang3 are test-scoped dependencies in `build.gradle`.

Fixtures usually come in pairs named by intent:

| Pattern | Examples |
|---|---|
| `<topic>.bad` / `<topic>.good` | `springasync`, `springcache`, `springtransactional`, `springannotations`, `commonslang3tuple`, `primitiveBooleanIs`, `optionalnullable` |
| descriptive names | `jparest.hasProblem` / `jparest.hasNoProblem`, `restatePositive.hasNegative` / `hasPositive`, `IsReturnsBoolean.IsDoesNotReturnBoolean` / `IsDoesReturnBoolean` |
| one package per scenario | `impl.hasImplInterface`, `impl.doesNotHaveImplInterface`, `impl.doesNotHaveInterfaces`; `springdependencies.allgood`, `servicedependsoncontroller`, `repositorydependsoncontroller`, `repositorydependsonservice`; `springproxiedselfcall.bad`, `badcacheevict`, `good`, `mixed`; `springproxiedmodifiers.bad`, `good` |
| single-file packages | `guavacache`, `guavaeventbus` |
| general violations | `testpackage.ClassWithViolationsUnderTest` creates a `Vector` and a `Hashtable` |
| JUnit fixtures | `invalidjunittests` (a static and a private `@Test`) and `validjunittests` |

`ClassFileImporter.importPackages` also imports **subpackages**. That's why tests always point at the leaf package (`springcache.bad`, never `springcache`), and no test imports the root `com.ldiamond.archunittest` package, which would pull in every fixture at once. The one exception is deliberate: `testReturnTypeUsePredicate` imports `optionalnullable` to look up methods in both its `bad` and `good` subpackages.

## Kinds of tests in `TestArchitectureUnitTest`

**Positive tests** call `testArchitecture("…good")` (newer ones wrap it in `assertDoesNotThrow`) and pass as long as no exception is thrown. Because *every* rule runs, each positive test also shows that none of the 43 rules gives a false positive on that fixture.

**Negative tests** wrap the call in `assertThrowsExactly(AssertionError.class, …)` and then usually check up to three things:

1. `contains(...)` on the full rule header, for example
   `Architecture Violation [Priority: MEDIUM] - Rule '…, because …' was violated (1 times):`
2. `contains(...)` on the specific violation line, including the fixture's source file and line number, for example `(ClassWithViolationsUnderTest.java:26)`
3. the **exact length** of `ae.toString()`, accepting two values (such as `case 865, 867`) to allow for LF vs CRLF line endings

The length check is what pins the result down: it fails if any *other* rule also fires on the fixture, or if a message changes at all. Newer tests (the Spring proxy, `@Async`, Guava and commons-lang3 tuple tests) leave the length check out and assert `contains` on the message and the violation count, usually `was violated (1 times)`. The `springproxiedmodifiers.bad` test expects `was violated (3 times)`, one per forbidden modifier, and passes the full message to each assertion so a failure prints it.

**Direct rule checks.** A few tests bypass the runner and call `rule.getRule().check(classes)` on one rule. `testNullableOptionalFailsRuleset` loops over the four `OPTIONAL_NOT_NULLABLE*` rules against `optionalnullable.bad` and asserts each reports exactly one violation, which a single combined message can't show per rule. `testReturnTypeUsePredicate` calls the package-private `ArchitectureRule.haveReturnTypeUseAnnotatedWith` directly.

### Exclusion tests

Three tests use `testpackage` to cover the exclusion API:

- no exclusions → both the Vector and Hashtable violations
- exclude `USE_ARRAYLIST_INSTEAD_OF_VECTOR` → only the Hashtable violation, with a shorter expected length
- exclude both → passes

## Metadata and report tests

`TestRuleTree` and `TestRuleTreeReport` don't use fixtures. They run against `ArchitectureRule.values()` (or a hand-picked subset) and enforce the metadata rules: every rule has a category, an `x.y.z` since-version and at least one tag; every category and tag is used; and each tree contains the right rules. `sinceTreeIsNewestFirst` pins the exact list of since-versions, so the first rule introduced in a new version requires updating it. `TestRuleTreeReport.writesBothFiles` and `mainWritesToTheGivenDirectory` write the report into a JUnit `@TempDir`. Details are in [Rule Metadata and the Rules Tree Report](../architecture/rule-metadata-and-tree.md#invariants-enforced-by-tests).

## Coverage gate

`./gradlew check` (and so `build`) runs `jacocoTestCoverageVerification`, which fails below **98% line** or **90% branch** coverage of the production code. New production code without tests can therefore fail the build even when every test passes. PIT adds a mutation-score gate on top; see [Mutation Testing with PIT](mutation-testing.md).

## Invariants and gotchas

- **A fixture must break only the rules it targets.** Fixture code also has to follow every other rule. For example, it can't print to `System.out`, throw a generic `Exception`, or name a field `isX`, or else the exact-length assertions fail. When you add a rule, run the whole suite: the new rule may fire on existing fixtures.
- **Messages and line numbers are part of the contract.** Moving a line in a `bad` fixture, upgrading ArchUnit, or editing a `because` string all change the asserted text and lengths.
- **Deprecated fixtures warn at compile time.** The Spring `@Nullable` fixtures use `org.springframework.lang.Nullable`, which Spring 7 deprecates, so `compileTestJava` prints a deprecation note.
- **Test comments name the rule being tested** (`// negative test for X`). Some comments are wrong. The `springannotations` tests say `SPRING_BOOT_REQUESTMAPPING_CONTROLLER` but actually exercise `SPRING_BOOT_GETMAPPING_CONTROLLER`.
- **Coverage of rules is uneven.** 21 rules have no violating fixture; the list is in [Known Rule Issues and Gaps](../rules/known-issues.md#rules-with-no-test-proving-they-fire).

## Running

```bash
./gradlew test                 # also writes a JaCoCo report to build/jacocoHtml
./gradlew test -PtestJdk=17    # same tests on JDK 17
./gradlew check                # tests plus the coverage gate
./gradlew pitest               # mutation testing, see the Mutation Testing page
```

## Related

- [Mutation Testing with PIT](mutation-testing.md)
- [Adding a New Rule](../workflows/adding-a-rule.md)
- [Rule Metadata and the Rules Tree Report](../architecture/rule-metadata-and-tree.md)
