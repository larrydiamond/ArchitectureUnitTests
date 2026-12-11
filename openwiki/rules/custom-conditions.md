---
type: concept
title: Custom Conditions and Predicates
description: The hand-written ArchUnit extensions in ArchitectureRule — the Spring proxy self-invocation rule builder and its self-injection check, the reflection-based type-use annotation predicate used for JSpecify @Nullable, and the primitive-boolean predicate — with their boundaries and tests.
tags: [archunit, custom-condition, spring, proxy, jspecify, predicate]
verified:
  - by: openwiki/0.8.0
    at: 2026-12-11T00:10:59.877Z
sources:
  - id: openwiki-source-340a47dea971929d3117d18b
    resource: repo://src/main/java/com/ldiamond/archunittest/ArchitectureRule.java
  - id: openwiki-source-080b7c6a5f0b0bedf65d23ae
    resource: repo://src/test/java/com/ldiamond/archunittest/IsReturnsBoolean/IsDoesNotReturnBoolean/Blah.java
  - id: openwiki-source-83e80d41871a60aded4a4299
    resource: repo://src/test/java/com/ldiamond/archunittest/springcache/bad/BadCache.java
  - id: openwiki-source-e50ef1143915d268e5389eed
    resource: repo://src/test/java/com/ldiamond/archunittest/springcache/good/GoodCacheCaller.java
  - id: openwiki-source-2e9f8da6848eaf286c587815
    resource: repo://src/test/java/com/ldiamond/archunittest/TestArchitectureUnitTest.java
generated: { by: "claude-code", at: "2026-12-11T00:10:59.877Z" }
---

# Custom Conditions and Predicates

Almost every rule in `ArchitectureRule` is built only from ArchUnit's fluent DSL. Three rules need logic the DSL doesn't offer, and the code for them is the only hand-written rule logic in the library. The helpers are package-private static methods at the bottom of the enum, so tests can call them directly.

## Spring proxy self-invocation

### Why it exists

Spring applies many annotations by wrapping a bean in a **proxy**: transactions, caching, async execution and method security. The extra behaviour runs only when a call goes *through* the proxy. When a method calls another method of its own class (`this.findAuthorById(id)`), the call never reaches the proxy, so the cache is skipped, no new transaction starts, or the security check doesn't run. The code compiles and runs, but quietly does the wrong thing.

### One rule for all proxied annotations

`SPRING_PROXIED_METHODS_SHOULD_NOT_BE_CALLED_INSIDE_SAME_CLASS` is built by `methodsAnnotatedWithShouldNotBeCalledInsideSameClass(because, annotationClassNames...)`. It covers nine annotations, all named by string so Spring isn't needed at runtime:

`@Transactional`, `@Cacheable`, `@CachePut`, `@CacheEvict`, `@Caching`, `@Async`, `@PreAuthorize`, `@PostAuthorize`, `@Secured`

The builder:

1. turns each name into ArchUnit's `Predicates.annotatedWith(name)` and ORs them together. With no names it throws `IllegalArgumentException("at least one annotation is required")`;
2. relabels the combined predicate as `are annotated with …`, matching the wording of ArchUnit's own `areAnnotatedWith()`;
3. returns `noMethods().that(<annotated>).should(beCalledByAnyMethodInTheSameClass()).allowEmptyShould(true).because(…)`.

Supporting another proxied annotation means adding one more string. This rule replaced the separate `SPRING_CACHEABLE_…` and `SPRING_TRANSACTIONAL_METHODS_SHOULD_NOT_BE_CALLED_INSIDE_SAME_CLASS` rules. The CHANGELOG records that removal as breaking for anyone who excluded the old names.

### The condition: `beCalledByAnyMethodInTheSameClass()`

It returns an `ArchCondition<JavaMethod>` described as "be called by any method in the same class":

1. For the method under test, walk `javaMethod.getCallsOfSelf()`: every call site, among the imported classes, that targets this method.
2. A call counts when its **origin owner** and **target owner** have the same fully qualified name, **and** it isn't made through a self-injected field (see below).
3. For each such call, add a `SimpleConditionEvent` with `satisfied = true` and the message
   `Method <target> is called by <caller> in the same class <owner>`.

Under `noMethods()`, a *satisfied* event (a same-class call was found) is a violation. If no qualifying call exists, no event is produced and the method passes.

### Self-injection is allowed

A common workaround is to inject the bean into itself (for example a `@Lazy` constructor parameter stored in a field `self`) and call `self.method()`, which goes through the proxy. Bytecode doesn't record which object received a call, so `self.sendEmail(id)` and `this.sendEmail(id)` look the same. `isCalledThroughSelfInjectedField` uses a heuristic instead: a call is treated as going through the proxy if, **on the same source line**, the calling method *reads* (`GET`) a field whose type is the owner class itself.

Consequences:

- A plain `this.method()` call is still reported, even in a class that also self-injects (the `mixed` fixture).
- Writing a field, or reading a field of a different type, on the same line doesn't count.
- Reading the self field on a line and calling `this.method()` on that same line would be wrongly accepted. Keep self-calls on their own line.

### Boundaries

- The owner comparison uses class names, so a call from a **nested or inner class** (`Outer$Inner`) counts as a different class and isn't reported, even though it also skips the proxy.
- A recursive call (a method calling itself) has the same origin and target owner, so it **is** reported, unless it goes through a self-injected field.
- Only calls among the imported classes are seen. A call from a class outside the packages passed to `testArchitecture` can't be detected.
- Only annotations on the method itself select it. A class-level `@Transactional` doesn't select the class's methods.
- `METHODS_WITH_THE_ASYNC_ANNOTATION_MUST_BE_PUBLIC` covers a related proxy problem (non-public `@Async` methods) with the built-in `bePublic()` check and doesn't use this condition.

### Tests

| Fixture package | Expectation |
|---|---|
| `springcache.bad`: `BadCache.findAnotherAuthorById` calls the `@Cacheable` `findAuthorById` on itself | fails, 1 violation |
| `springcache.good`: the call comes from another class | passes |
| `springtransactional.bad` / `.good` | same pattern for `@Transactional` |
| `springproxiedselfcall.bad`: `@Async` self-call | fails, 1 violation |
| `springproxiedselfcall.badcacheevict`: `@CacheEvict` self-call | fails, 1 violation |
| `springproxiedselfcall.good`: calls through a self-injected field | passes |
| `springproxiedselfcall.mixed`: one call via the self field, one via `this` | fails, reporting only the `this` call |

The negative tests assert the "is called by … in the same class …" message.

## Type-use annotation predicate (JSpecify `@Nullable`)

`OPTIONAL_NOT_NULLABLE_JSPECIFY` can't use `areAnnotatedWith`. JSpecify's `@Nullable` is a `TYPE_USE` annotation, so on `@Nullable Optional<String> find()` it's attached to the **return type**, not the method, and ArchUnit doesn't import type annotations. The rule uses `haveReturnTypeUseAnnotatedWith("org.jspecify.annotations.Nullable")` instead:

- It's a `DescribedPredicate<JavaMethod>` described as "have return type annotated with @Nullable" (the simple name of the annotation).
- It calls `javaMethod.reflect().getAnnotatedReturnType().getAnnotations()` and matches by annotation class name.
- It works only for annotations with **runtime** retention (JSpecify's are), and only when the scanned class can be loaded by the test's class loader. If reflection throws a `RuntimeException` or `LinkageError` (class not on the classpath, a missing parameter type), the method is treated as **not matching** rather than failing the run.

The other three Optional rules (`jakarta`, `javax`, Spring's `@Nullable`) use declaration annotations and plain `areAnnotatedWith`. All four then require `haveRawReturnType(java.util.Optional.class)` under `noMethods()`.

`testReturnTypeUsePredicate` checks the description and that the predicate matches the JSpecify fixture but not the Spring-annotated one, an unannotated `Optional` method, or a method annotated with JSpecify's `@NonNull`.

## Primitive-boolean predicate

`IS_METHODS_RETURN_PRIMITIVE_BOOLEAN` selects methods whose names match `is[A-Z][a-zA-Z]+` and requires `haveRawReturnType(...)` with an inline `DescribedPredicate<JavaClass>` named "primitive boolean":

```java
return input.isPrimitive() && "boolean".equals(input.getName());
```

Both parts are needed. `isPrimitive()` rejects the boxed `java.lang.Boolean`, which can return `null`. The name check rejects other primitives such as `int isCount()`.

Tests: `IsReturnsBoolean.IsDoesNotReturnBoolean.Blah.isBad()` returns `Boolean` and fails. `IsReturnsBoolean.IsDoesReturnBoolean.Blah.isGood()` returns `boolean` and passes. No fixture currently covers a non-boolean primitive.

## Related

- [Rule Catalog](rule-catalog.md)
- [Mutation Testing with PIT](../testing/mutation-testing.md) — this hand-written logic is what PIT can mutate
