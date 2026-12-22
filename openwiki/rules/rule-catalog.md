---
type: reference
title: Rule Catalog
description: All 44 ArchitectureRule constants grouped by their RuleCategory, with how each group matches code, the version that introduced it, and the conventions every rule follows.
tags: [rules, catalog, archunit, spring, jpa]
sources:
  - id: openwiki-source-23775c3de52f3ab95a13cb8b
    resource: repo://README.md
  - id: openwiki-source-340a47dea971929d3117d18b
    resource: repo://src/main/java/com/ldiamond/archunittest/ArchitectureRule.java
  - id: openwiki-source-5dfbec51b06d906a562db667
    resource: repo://src/main/java/com/ldiamond/archunittest/RuleCategory.java
generated: { by: "claude-code", at: "2026-12-22T01:59:17.461Z" }
verified:
  - by: openwiki/0.8.0
    at: 2026-12-22T01:59:17.461Z
---

# Rule Catalog

`ArchitectureRule` declares 44 constants. Each wraps one ArchUnit `ArchRule` and declares a category, the version that introduced it, and tags (see [Rule Metadata and the Rules Tree Report](../architecture/rule-metadata-and-tree.md)). The README's "What architecture tests do we have today?" table lists every constant with a one-line description and "(Since x.y)". `./gradlew rulesTree` generates a browsable version of this catalog. This page groups the rules by category and explains how they match.

## By category

### General coding practices

| Category | Constants | Matching approach | Since |
|---|---|---|---|
| ArchUnit general coding rules | `ARCHUNIT_ASSERTIONS_SHOULD_HAVE_DETAIL_MESSAGE`, `ARCHUNIT_DEPRECATED_API_SHOULD_NOT_BE_USED`, `ARCHUNIT_NO_CLASSES_SHOULD_USE_FIELD_INJECTION`, `ARCHUNIT_NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING`, `ARCHUNIT_NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS`, `ARCHUNIT_NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS`, `ARCHUNIT_NO_CLASSES_SHOULD_USE_JODATIME` | Re-exports of ArchUnit's `GeneralCodingRules` constants | 1.0.0 |
| Naming conventions | `INTERFACES_SHOULD_NOT_END_IN_IMPL`, `IS_METHODS_RETURN_PRIMITIVE_BOOLEAN`, `RENAME_IS_FIELDS`, `RESTATE_ISNOT_METHODS_AS_POSITIVE` | Name patterns (`*Impl`, `is[A-Z][a-zA-Z]+`, `isNot[A-Z][a-zA-Z]+`) | 1.0.0 |
| Null safety | `OPTIONAL_NOT_NULLABLE` (jakarta), `OPTIONAL_NOT_NULLABLE_JAVAX`, `OPTIONAL_NOT_NULLABLE_JSPECIFY`, `OPTIONAL_NOT_NULLABLE_SPRING` | Methods annotated `@Nullable` must not return `java.util.Optional` | 1.0.0; Spring 6.0.0 |

### Performance & concurrency

| Category | Constants | Matching approach | Since |
|---|---|---|---|
| Synchronized legacy classes | `USE_ARRAYLIST_INSTEAD_OF_VECTOR`, `USE_HASHMAP_INSTEAD_OF_HASHTABLE`, `USE_STRINGBUILDER_INSTEAD_OF_STRINGBUFFER` | `noClasses().should().callConstructor(X.class)` | 1.0.0 |
| Sorted collections | `USE_CONCURRENTSKIPLISTSET_INSTEAD_OF_TREESET`, `USE_CONCURRENTSKIPLISTMAP_INSTEAD_OF_TREEMAP` | same | 1.0.0 |
| Threading | `USE_EXECUTORSERVICE_INSTEAD_OF_THREADGROUP` | same | 1.0.0 |

### Spring

| Category | Constants | Matching approach | Since |
|---|---|---|---|
| Layering › By package name | `SPRING_BOOT_SERVICES_SHOULD_NOT_CALL_CONTROLLERS`, `SPRING_BOOT_REPOSITORIES_SHOULD_NOT_CALL_CONTROLLERS`, `SPRING_BOOT_REPOSITORIES_SHOULD_NOT_CALL_SERVICES` | Classes in `..service..`/`..repository..` must not depend on `..controller..`/`..service..` | 2.0.0 |
| Layering › By stereotype annotation | `SPRING_BOOT_SERVICES_SHOULD_NOT_CALL_CONTROLLER_METHODS`, `SPRING_BOOT_REPOSITORIES_SHOULD_NOT_CALL_CONTROLLER_METHODS`, `SPRING_BOOT_REPOSITORIES_SHOULD_NOT_CALL_SERVICE_METHODS` | `@Service`/`@Repository` classes must not depend on `@Controller`/`@Service` classes | 2.0.0 |
| Web endpoints | `SPRING_BOOT_REQUESTMAPPING_CONTROLLER`, `SPRING_BOOT_GETMAPPING_CONTROLLER`, `SPRING_BOOT_POSTMAPPING_CONTROLLER` | Mapping-annotated methods must be declared in a `@RestController` **or** `@Controller` class | 4.0.0 |
| Proxy pitfalls | `METHODS_WITH_THE_ASYNC_ANNOTATION_MUST_BE_PUBLIC`, `SPRING_PROXIED_METHODS_SHOULD_NOT_BE_CALLED_INSIDE_SAME_CLASS`, `SPRING_PROXIED_METHODS_MUST_NOT_BE_PRIVATE_FINAL_OR_STATIC` | `@Async` methods must be public; methods with any of nine proxied annotations must not be called from the same class; methods with any of 22 proxied annotations must not be `private`, `final` or `static` | 5.1.0, 6.0.0 |

### Persistence & API boundaries

| Category | Constants | Matching approach | Since |
|---|---|---|---|
| JPA entities in REST responses | `JPA_COUPLING_RESTFUL_{GET,POST,REQUEST}_MAPPINGS` and their `_JAVAX` variants (6) | Methods with `@GetMapping`/`@PostMapping`/`@RequestMapping` must not return a type annotated with `jakarta.persistence.Entity` (or `javax.persistence.Entity`) | GET/REQUEST 2.0.0; POST 4.0.0 |

### Testing

| Category | Constants | Matching approach | Since |
|---|---|---|---|
| JUnit 5 | `JUNIT5_TESTS_CANT_BE_STATIC`, `JUNIT5_TESTS_CANT_BE_PRIVATE` | `@org.junit.jupiter.api.Test` methods must not be static or private | 4.0.0 / 4.0.2 |

### Third-party libraries

| Category | Constants | Matching approach | Since |
|---|---|---|---|
| Google Guava | `PREFER_CAFFEINE_OVER_GUAVA_CACHING`, `GUAVA_EVENTBUS_SHOULD_NOT_BE_USED` | No dependency on `com.google.common.cache` / `com.google.common.eventbus` | 5.0.0 |
| Apache Commons | `DO_NOT_CONSTRUCT_APACHE_COMMONS_LANG3_TUPLE_CLASSES` | No dependency on `org.apache.commons.lang3.tuple` | 5.1.0 |

## Group notes

**ArchUnit general coding rules.** These wrap the matching `GeneralCodingRules` constants, so their behaviour and messages come from the ArchUnit version the library is built against (pinned, currently 1.5.1). Only the field-injection rule adds `allowEmptyShould(true)`.

**Naming.** `RESTATE_ISNOT_METHODS_AS_POSITIVE` is written as "no methods should have name matching `isNot[A-Z][a-zA-Z]+`", so any `isNotX` method is a violation. ArchUnit matches the whole name, so `isNothing` and `isNotA1` aren't flagged. `RENAME_IS_FIELDS` applies to fields of every type, not just booleans. `IS_METHODS_RETURN_PRIMITIVE_BOOLEAN` uses a custom predicate (see [Custom Conditions](custom-conditions.md#primitive-boolean-predicate)).

**Null safety.** The four rules differ only in which `@Nullable` they recognise: `jakarta.annotation`, `javax.annotation`, `org.jspecify.annotations` or `org.springframework.lang` (which Spring 7 deprecates in favour of JSpecify). JSpecify's annotation is a type-use annotation, so that rule reads it by reflection; see [Custom Conditions](custom-conditions.md#type-use-annotation-predicate-jspecify-nullable).

**Performance & concurrency.** The `because` text gives the reason: the synchronized legacy classes are slower than their unsynchronized replacements, and the project prefers skip lists over balanced trees. These rules check only constructor calls, not field or parameter types.

**Spring layering.** The two sets overlap on purpose: one works for projects that organize packages by layer, the other for projects that use stereotype annotations. Both sets run unless excluded.

**Spring proxy pitfalls.** These catch code that compiles but where Spring's proxy-based behaviour (transactions, caching, async, method security) quietly doesn't apply. `SPRING_PROXIED_METHODS_SHOULD_NOT_BE_CALLED_INSIDE_SAME_CLASS` replaced the earlier separate `@Cacheable` and `@Transactional` rules, and allows calls through a self-injected reference. `SPRING_PROXIED_METHODS_MUST_NOT_BE_PRIVATE_FINAL_OR_STATIC` catches annotated methods the CGLIB proxy can't override, across a wider list that includes retry, method-security and Micrometer annotations; a private `@Async` method is reported by both it and the `@Async` rule. See [Custom Conditions and Predicates](custom-conditions.md).

**JPA ↔ REST coupling.** The aim is to stop database table layouts from defining API response shapes; endpoints should return DTOs. Only `@GetMapping`, `@PostMapping` and `@RequestMapping` are covered; `@PutMapping`, `@DeleteMapping` and `@PatchMapping` aren't.

**JUnit.** JUnit 5 silently skips static and private `@Test` methods. These rules turn that silent skip into a failure.

## Conventions shared by the rules

- **Empty matches.** Most rules end with `.allowEmptyShould(true)`, so a project with no Spring controllers, no JPA entities and so on passes those rules. The ArchUnit built-ins (except field injection) and the six collection rules leave it off. Those start with `noClasses()` and no filter, so they only "match nothing" if no classes were imported.
- **`because` text.** Newer rules start the `because` text with their own enum name, for example `"JPA_COUPLING_RESTFUL_GET_MAPPINGS REST response types …"`. That puts the exact constant to exclude in the failure message. Older rules use plain-English reasons only. The rules tree report shows the `because` text as "Why".
- **String-named types.** Framework annotations and packages are referenced by fully qualified strings so the library doesn't need those frameworks at runtime.
- **Enum order is report order.** Violations appear in the combined failure message in declaration order (see [Rule Runner](../architecture/rule-runner.md)), and every rules tree view lists rules in that order too.

## Related

- [Rule Metadata and the Rules Tree Report](../architecture/rule-metadata-and-tree.md)
- [Known Rule Issues and Gaps](known-issues.md) — defects and untested rules
- [Adding a New Rule](../workflows/adding-a-rule.md)
