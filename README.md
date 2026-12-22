# Architecture Unit Tests Easy Access Java Library

[![Maven Central Version](https://img.shields.io/maven-central/v/com.ldiamond/architectureunittests)](https://central.sonatype.com/artifact/com.ldiamond/architectureunittests)
[![GitHub Release](https://img.shields.io/github/v/release/larrydiamond/ArchitectureUnitTests)](https://github.com/larrydiamond/ArchitectureUnitTests/releases)
[![GitHub License](https://img.shields.io/github/license/larrydiamond/architectureunittests)](https://github.com/larrydiamond/ArchitectureUnitTests/blob/main/LICENSE)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=larrydiamond_ArchitectureUnitTests&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=larrydiamond_ArchitectureUnitTests)
[![Bugs](https://sonarcloud.io/api/project_badges/measure?project=larrydiamond_ArchitectureUnitTests&metric=bugs)](https://sonarcloud.io/summary/new_code?id=larrydiamond_ArchitectureUnitTests)
[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=larrydiamond_ArchitectureUnitTests&metric=code_smells)](https://sonarcloud.io/summary/new_code?id=larrydiamond_ArchitectureUnitTests)
[![Technical Debt](https://sonarcloud.io/api/project_badges/measure?project=larrydiamond_ArchitectureUnitTests&metric=sqale_index)](https://sonarcloud.io/summary/new_code?id=larrydiamond_ArchitectureUnitTests)
[![Vulnerabilities](https://sonarcloud.io/api/project_badges/measure?project=larrydiamond_ArchitectureUnitTests&metric=vulnerabilities)](https://sonarcloud.io/summary/new_code?id=larrydiamond_ArchitectureUnitTests)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=larrydiamond_ArchitectureUnitTests&metric=sqale_rating)](https://sonarcloud.io/summary/new_code?id=larrydiamond_ArchitectureUnitTests)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=larrydiamond_ArchitectureUnitTests&metric=reliability_rating)](https://sonarcloud.io/summary/new_code?id=larrydiamond_ArchitectureUnitTests)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=larrydiamond_ArchitectureUnitTests&metric=security_rating)](https://sonarcloud.io/summary/new_code?id=larrydiamond_ArchitectureUnitTests)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=larrydiamond_ArchitectureUnitTests&metric=coverage)](https://sonarcloud.io/summary/new_code?id=larrydiamond_ArchitectureUnitTests)

We love [Archunit](https://www.archunit.org).   They did a great job giving the rest of us the ability to unit test our architecture.   I use this on every project now.   What isn't in the archunit library right now is "the last mile" - they created the tooling to create great architecture unit tests and a number of great samples, but then it's up to all of us to actually figure out what tests we want to run.   This "last mile" is what this library hopes to solve by providing an easy way to execute a list of **reasonable common sense** rules that we hope to expand upon in the future.

By providing a call that applies each of our architecture rules, this provides the ability to add more rules later and projects will just apply them as they upgrade versions of this library.

## Features

- **Opinionated Configuration**: Simplifies the setup process by providing a predefined collection of common architectural tests (we expect to add more over time).
- **Easy Integration**: Seamlessly integrates with your existing Java projects, allowing for quick adoption of architectural tests.
- **Exclusions**: Some projects are going to violate some of these rules, and we provide a quick and easy way to exclude rules that don't work for your project.

## Getting Started

### Installation

The library requires Java 17 or newer.

To use the ArchUnit Easy Access Java Library in your project, include the following dependency in your `pom.xml`:

```xml
<dependency>
    <groupId>com.ldiamond</groupId>
    <artifactId>architectureunittests</artifactId>
    <version>5.1.0</version>
</dependency>
```

or in your `build.gradle`:

```gradle
testImplementation 'com.ldiamond:architectureunittests:5.1.0'
```

or

[https://central.sonatype.com/artifact/com.ldiamond/architectureunittests](https://central.sonatype.com/artifact/com.ldiamond/architectureunittests)

[https://mvnrepository.com/artifact/com.ldiamond/architectureunittests](https://mvnrepository.com/artifact/com.ldiamond/architectureunittests)


### Usage

1. Write the test class

```java
package com.example.myproject;  // change to your package
import org.junit.jupiter.api.Test;
import com.ldiamond.archunittest.ArchitectureUnitTest;

public class ArchitectureUnitTests {

    @Test
    public void runArchitectureTests() {
        ArchitectureUnitTest.testArchitecture("com.example.myproject");  // change to your package
    }
}
```

2. Run your tests:

```
mvn test
```
or
```
gradle test
```

## How to exclude some architecture tests when running

This unit tests will fail if any of the architecture rules are violated.   These tests are reasonable and common sense, but valid exceptions to many of the rules will exist.   If the testArchitecture call fails and you decide that the failing test should be ignored, then modify your code to exclude the offending ArchRules from the test.

1. Write the test class

```java
package com.example.myproject;  // change to your package
import org.junit.jupiter.api.Test;
import com.ldiamond.archunittest.ArchitectureRule;
import com.ldiamond.archunittest.ArchitectureUnitTest;
import java.util.Arrays;

public class ArchitectureUnitTests {

    @Test
    public void runArchitectureTests() {
        ArchitectureUnitTest.testArchitecture(
            Arrays.asList(ArchitectureRule.USE_ARRAYLIST_INSTEAD_OF_VECTOR), 
            "com.example.myproject");  // change to your package
    }
}
```

2. Run your tests:

```
mvn test
```
or
```
gradle test
```

## Fixing violations automatically with FixSilentBugs

Fixes for many of the silent bugs these rules report are now available in
[FixSilentBugsJava](https://github.com/larrydiamond/FixSilentBugsJava), a set of [OpenRewrite](https://docs.openrewrite.org)
recipes published to Maven Central as `com.ldiamond:fixsilentbugsjava`. A silent bug compiles, runs and passes code
review, but quietly does the wrong thing: a test JUnit never runs, or a `@Transactional` that never opens a transaction.
ArchitectureUnitTests finds these bugs, and FixSilentBugs rewrites your code to fix them.

| ArchitectureUnitTests rule | FixSilentBugs recipe |
|---|---|
| `JUNIT5_TESTS_CANT_BE_STATIC` | `JUnit5TestsCantBeStatic` |
| `JUNIT5_TESTS_CANT_BE_PRIVATE` | `JUnit5TestsCantBePrivate` |
| `METHODS_WITH_THE_ASYNC_ANNOTATION_MUST_BE_PUBLIC` | `AsyncMethodsMustBePublic` |
| `SPRING_PROXIED_METHODS_MUST_NOT_BE_PRIVATE_FINAL_OR_STATIC` | `SpringProxiedMethodsMustNotBePrivateFinalOrStatic` (static methods are marked for review, not changed) |
| `SPRING_PROXIED_METHODS_SHOULD_NOT_BE_CALLED_INSIDE_SAME_CLASS` | `SpringProxiedMethodsShouldNotBeCalledInsideSameClass` |
| `OPTIONAL_NOT_NULLABLE`, `OPTIONAL_NOT_NULLABLE_JAVAX`, `OPTIONAL_NOT_NULLABLE_JSPECIFY`, `OPTIONAL_NOT_NULLABLE_SPRING` | `OptionalMethodsShouldNotReturnNull` |

`com.ldiamond.fixsilentbugs.FixSilentBugs` runs all the fixes. You can also run a single recipe or a group, such as
`FixSilentJUnit5Bugs` or `FixSilentSpringProxyBugs`. All recipes are in the `com.ldiamond.fixsilentbugs` package. See the
[FixSilentBugsJava README](https://github.com/larrydiamond/FixSilentBugsJava#readme) for the full list, with before and after examples.

### Running the recipes with Gradle

Add the OpenRewrite plugin and the recipes to your `build.gradle`:

```gradle
plugins {
    id 'org.openrewrite.rewrite' version 'latest.release'
}

repositories {
    mavenCentral()
}

dependencies {
    rewrite 'com.ldiamond:fixsilentbugsjava:1.0.0'
}

rewrite {
    activeRecipe 'com.ldiamond.fixsilentbugs.FixSilentBugs'
}
```

Then preview the changes, or apply them:

```
./gradlew rewriteDryRun
./gradlew rewriteRun
```

### Running the recipes with Maven

No changes to your `pom.xml` are needed:

```
mvn -U org.openrewrite.maven:rewrite-maven-plugin:run \
  -Drewrite.recipeArtifactCoordinates=com.ldiamond:fixsilentbugsjava:1.0.0 \
  -Drewrite.activeRecipes=com.ldiamond.fixsilentbugs.FixSilentBugs
```

Use `dryRun` instead of `run` to preview the changes without applying them.

After applying the recipes, review the diff and run your tests, including `ArchitectureUnitTest.testArchitecture`, to
confirm that the violations are gone.

## What architecture tests do we have today?

### Browse them as a tree

Every rule in `ArchitectureRule` declares a `RuleCategory` (hierarchical), the version that introduced it, and any
number of `RuleTag`s. A navigable tree of the rules is generated from that metadata:

```
./gradlew rulesTree
```

This writes `build/reports/rules-tree/index.html`, a self-contained page with no external dependencies, and
`rules-tree.json`.
The trees are also available programmatically via `RuleTree.byCategory/byTag/bySince(...)` and
`RuleTreeReport.toHtml/toJson(...)`.

### All rules

| How to Exclude                                                | What this rule does                                                                                                                                                                                                                                                                                                                                                                      |
|---------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| ARCHUNIT_ASSERTIONS_SHOULD_HAVE_DETAIL_MESSAGE                | A rule that checks that all AssertionErrors have a detail message (Since 1.0)                                                                                                                                                                                                                                                                                                            |
| ARCHUNIT_DEPRECATED_API_SHOULD_NOT_BE_USED                    | A rule checking that no class accesses Deprecated members (Since 1.0)                                                                                                                                                                                                                                                                                                                    |
| ARCHUNIT_NO_CLASSES_SHOULD_USE_FIELD_INJECTION                | A rule that checks that none of the given classes uses field injection  (Since 1.0)                                                                                                                                                                                                                                                                                                      |
| ARCHUNIT_NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING              | A rule that checks that none of the given classes access Java Util Logging (Since 1.0)                                                                                                                                                                                                                                                                                                   |
| ARCHUNIT_NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS           | A rule that checks that none of the given classes throw generic exceptions like Exception, RuntimeException, or Throwable (Since 1.0)                                                                                                                                                                                                                                                    |
| ARCHUNIT_NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS            | A rule that checks that none of the given classes access the standard streams System.out and System.err (Since 1.0)                                                                                                                                                                                                                                                                      |
| ARCHUNIT_NO_CLASSES_SHOULD_USE_JODATIME                       | A rule that checks that none of the given classes access JodaTime (Since 1.0)                                                                                                                                                                                                                                                                                                            |
| USE_ARRAYLIST_INSTEAD_OF_VECTOR                               | A rule that checks that none of the given classes access Vector (Since 1.0)                                                                                                                                                                                                                                                                                                              |
| USE_HASHMAP_INSTEAD_OF_HASHTABLE                              | A rule that checks that none of the given classes access HashTable (Since 1.0)                                                                                                                                                                                                                                                                                                           |
| USE_STRINGBUILDER_INSTEAD_OF_STRINGBUFFER                     | A rule that checks that none of the given classes access StringBuffer (Since 1.0)                                                                                                                                                                                                                                                                                                        |
| USE_CONCURRENTSKIPLISTSET_INSTEAD_OF_TREESET                  | A rule that checks that none of the given classes access TreeSet (Since 1.0)                                                                                                                                                                                                                                                                                                             |
| USE_CONCURRENTSKIPLISTMAP_INSTEAD_OF_TREEMAP                  | A rule that checks that none of the given classes access TreeMap (Since 1.0)                                                                                                                                                                                                                                                                                                             |
| USE_EXECUTORSERVICE_INSTEAD_OF_THREADGROUP                    | A rule that checks that none of the given classes access ThreadGroup (Since 1.0)                                                                                                                                                                                                                                                                                                         |
| SPRING_BOOT_SERVICES_SHOULD_NOT_CALL_CONTROLLERS              | A rule that checks that Spring Boot Services do not access Spring Boot Controllers (Since 2.0)                                                                                                                                                                                                                                                                                           |
| SPRING_BOOT_REPOSITORIES_SHOULD_NOT_CALL_CONTROLLERS          | A rule that checks that Spring Boot Repositories do not access Spring Boot Controllers (Since 2.0)                                                                                                                                                                                                                                                                                       |
| SPRING_BOOT_REPOSITORIES_SHOULD_NOT_CALL_SERVICES             | A rule that checks that Spring Boot Repositories do not access Spring Boot Services (Since 2.0)                                                                                                                                                                                                                                                                                          |
| INTERFACES_SHOULD_NOT_END_IN_IMPL                             | A rule that ensures that interfaces are not named Impl (Since 1.0)                                                                                                                                                                                                                                                                                                                       |
| JPA_COUPLING_RESTFUL_GET_MAPPINGS                             | This rule prevents inappropriate coupling by preventing instances of JPA classes from being returned from Get restful endpoints.   Database table layouts should not forcibly define the restful return formats, there should be data transfer objects that are returned to the clients (Since 2.0)                                                                                      |
| JPA_COUPLING_RESTFUL_GET_MAPPINGS_JAVAX                       | This rule prevents inappropriate coupling by preventing instances of JPA classes from being returned from Get restful endpoints using the older javax annotation rather than the newer jakarta annotation.   Database table layouts should not forcibly define the restful return formats, there should be data transfer objects that are returned to the clients (Since 2.0)            |
| JPA_COUPLING_RESTFUL_POST_MAPPINGS                            | This rule prevents inappropriate coupling by preventing instances of JPA classes from being returned from Post restful endpoints.   Database table layouts should not forcibly define the restful return formats, there should be data transfer objects that are returned to the clients (Since 4.0)                                                                                     |
| JPA_COUPLING_RESTFUL_POST_MAPPINGS_JAVAX                      | This rule prevents inappropriate coupling by preventing instances of JPA classes from being returned from POST restful endpoints using the older javax annotation rather than the newer jakarta annotation.   Database table layouts should not forcibly define the restful return formats, there should be data transfer objects that are returned to the clients (Since 4.0)           |
| JPA_COUPLING_RESTFUL_REQUEST_MAPPINGS                         | This rule prevents inappropriate coupling by preventing instances of JPA classes from being returned from RequestMapping restful endpoints.   Database table layouts should not forcibly define the restful return formats, there should be data transfer objects that are returned to the clients (Since 2.0)                                                                           |
| JPA_COUPLING_RESTFUL_REQUEST_MAPPINGS_JAVAX                   | This rule prevents inappropriate coupling by preventing instances of JPA classes from being returned from RequestMapping restful endpoints using the older javax annotation rather than the newer jakarta annotation.   Database table layouts should not forcibly define the restful return formats, there should be data transfer objects that are returned to the clients (Since 2.0) |
| SPRING_BOOT_REQUESTMAPPING_CONTROLLER                         | This rule requires that methods annotated with RequestMapping be in a class annotated with Controller, preventing restful methods from being created in the wrong classes (Since 4.0)                                                                                                                                                                                                    |
| SPRING_BOOT_GETMAPPING_CONTROLLER                             | This rule requires that methods annotated with GetMapping be in a class annotated with Controller, preventing restful methods from being created in the wrong classes (Since 4.0)                                                                                                                                                                                                        |
| SPRING_BOOT_POSTMAPPING_CONTROLLER                            | This rule requires that methods annotated with PostMapping be in a class annotated with Controller, preventing restful methods from being created in the wrong classes (Since 4.0)                                                                                                                                                                                                       |
| IS_METHODS_RETURN_PRIMITIVE_BOOLEAN                           | This rule ensures isSomething methods return primitive boolean (Since 1.0)                                                                                                                                                                                                                                                                                                               |
| RENAME_IS_FIELDS                                              | This rule encourages renaming isZZZ fields to be less confusing.   boolean isBlah would have method isIsBlah which is confusing and should be avoided (Since 1.0)                                                                                                                                                                                                                        |
| RESTATE_ISNOT_METHODS_AS_POSITIVE                             | This rule encourages positive boolean methods to avoid confusing if (!isNotSomething()) methods (Since 1.0)                                                                                                                                                                                                                                                                              |
| OPTIONAL_NOT_NULLABLE                                         | This rule encourages returning Optional.empty() rather than NULL (Since 1.0)                                                                                                                                                                                                                                                                                                             |
| OPTIONAL_NOT_NULLABLE_JAVAX                                   | This rule encourages returning Optional.empty() rather than NULL using the older javax annotation rather than the newer jakarta annotation (Since 1.0)                                                                                                                                                                                                                                   |
| OPTIONAL_NOT_NULLABLE_JSPECIFY                                | This rule encourages returning Optional.empty() rather than NULL using the jspecify nullable annotation because [standards](https://xkcd.com/927/) (Since 1.0)                                                                                                                                                                                                                           |
| OPTIONAL_NOT_NULLABLE_SPRING                                  | This rule encourages returning Optional.empty() rather than NULL using the Spring Framework nullable annotation (Since 6.0)                                                                                                                                                                                                                                                              |
| JUNIT5_TESTS_CANT_BE_STATIC                                   | JUnit does not run tests in static methods.   If you see this error, then the method it flagged isnt being run by JUnit (Since 4.0)                                                                                                                                                                                                                                                      |
| JUNIT5_TESTS_CANT_BE_PRIVATE                                  | JUnit does not run tests in private methods.   If you see this error, then the method it flagged isnt being run by JUnit (Since 4.0.2)                                                                                                                                                                                                                                                   |
| PREFER_CAFFEINE_OVER_GUAVA_CACHING                            | Prefer Caffeine over Google Guava caching [Documentation](https://javadoc.io/doc/com.google.guava/guava/latest/com/google/common/cache/CacheBuilder.html) (Since 5.0.0)                                                                                                                                                                                                                  |
| GUAVA_EVENTBUS_SHOULD_NOT_BE_USED                             | Guava discourages the use of their EventBus [Documentation](https://github.com/google/guava/wiki/EventBusExplained) (Since 5.0.0)                                                                                                                                                                                                                                                        |
| SPRING_BOOT_SERVICES_SHOULD_NOT_CALL_CONTROLLER_METHODS       | A rule that checks that Spring Boot Services do not call methods on Spring Boot Controllers (Since 2.0)                                                                                                                                                                                                                                                                                  |
| SPRING_BOOT_REPOSITORIES_SHOULD_NOT_CALL_CONTROLLER_METHODS   | A rule that checks that Spring Boot Repositories do not call methods on Spring Boot Controllers (Since 2.0)                                                                                                                                                                                                                                                                              |
| SPRING_BOOT_REPOSITORIES_SHOULD_NOT_CALL_SERVICE_METHODS      | A rule that checks that Spring Boot Repositories do not call methods on Spring Boot Services (Since 2.0)                                                                                                                                                                                                                                                                                 |
| METHODS_WITH_THE_ASYNC_ANNOTATION_MUST_BE_PUBLIC              | Spring requires Async methods to be public since it creates proxies around them; non-public methods bypass the proxy and won't be executed asynchronously (Since 5.1.0)                                                                                                                                                                                                                  |
| SPRING_PROXIED_METHODS_SHOULD_NOT_BE_CALLED_INSIDE_SAME_CLASS | Calling a method annotated with @Transactional, @Cacheable, @CachePut, @CacheEvict, @Caching, @Async, @PreAuthorize, @PostAuthorize or @Secured from another method in the same class bypasses the Spring proxy, so the annotation has no effect (no transaction, no caching, no async execution...). Calls through a self-injected reference are allowed. (Since 5.1.0)                 |
| SPRING_PROXIED_METHODS_MUST_NOT_BE_PRIVATE_FINAL_OR_STATIC    | Spring proxies cannot override private, final or static methods, so @Transactional, @Async, @Cacheable, @Retryable, @PreAuthorize, @Secured, @RolesAllowed, @Timed and similar annotations on them are silently ignored. A final method also runs on the proxy instance, whose injected fields are null. (Since 6.0.0)                                                                   |
| DO_NOT_CONSTRUCT_APACHE_COMMONS_LANG3_TUPLE_CLASSES           | org.apache.commons.lang3.tuple classes (Pair, Triple, etc) remove the context of what the actual object represents and prevent creating custom methods specific to the business need. Make a real class instead (Since 5.1.0)                                                                                                                                                            |

## Why arent you just freezing rule violations?

Your choice of how to handle violations is up to you.   You may elect to ignore the rule or to freeze violations, but that choice is something your team should discuss.

## Contributing

We welcome contributions from the community to enhance the functionality and usability of this library. If you have any suggestions, bug reports, or feature requests, please open an issue or submit a pull request on GitHub.

No really **WE WANT YOUR GREAT ArchRules**.   This library provides value by preventing bad things from happening to good projects - you can do a lot of good to the Java community by contributing good rules that prevent projects from falling into chaos.

## License

This library is licensed under the Apache 2.0 License. See the [LICENSE](LICENSE) file for details.

This is intentionally the same license as ArchUnit to ease approving this library in your company.

## Contact

For any inquiries or support, feel free to contact us at ldiamond AT ldiamond DOT com.   

This project is not owned by ArchUnit nor do we own ArchUnit.   They don't yet know we exist.   No ownership relationship or management relationship exists.

Thank you again to the ArchUnit team for creating such a great tool.   My preference would be to integrate this work into ArchUnit directly rather than provide a separate library, email me - lets talk.
