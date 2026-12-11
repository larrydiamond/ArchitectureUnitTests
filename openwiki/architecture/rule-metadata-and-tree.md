---
type: architecture
title: Rule Metadata and the Rules Tree Report
description: How every ArchitectureRule carries a category, since-version and tags; how RuleTree builds category, tag and version views from that metadata; and how RuleTreeReport and the rulesTree Gradle task render them as a self-contained HTML page and JSON.
tags: [rules-tree, metadata, report, categories, tags, documentation]
verified:
  - by: openwiki/0.8.0
    at: 2026-12-11T00:10:59.877Z
sources:
  - id: openwiki-source-18fdeaac7d12c7b7f20e3a74
    resource: repo://build.gradle
  - id: openwiki-source-5dfbec51b06d906a562db667
    resource: repo://src/main/java/com/ldiamond/archunittest/RuleCategory.java
  - id: openwiki-source-9d7b1c5531587eda6063d658
    resource: repo://src/main/java/com/ldiamond/archunittest/RuleTree.java
  - id: openwiki-source-458d9a779d20e4d559f391f8
    resource: repo://src/main/java/com/ldiamond/archunittest/RuleTreeNode.java
  - id: openwiki-source-95e29f3c6bb0463a45f584d5
    resource: repo://src/main/java/com/ldiamond/archunittest/RuleTreeReport.java
  - id: openwiki-source-7c63231bb5ffdbe72df06298
    resource: repo://src/main/resources/com/ldiamond/archunittest/rules-tree-template.html
  - id: openwiki-source-d366f2a458028df30cbd3d0f
    resource: repo://src/test/java/com/ldiamond/archunittest/TestRuleTree.java
generated: { by: "claude-code", at: "2026-12-11T00:10:59.877Z" }
---

# Rule Metadata and the Rules Tree Report

With 43 rules, a flat README table is hard to browse. Each rule therefore carries metadata, and a small subsystem turns that metadata into navigable trees, rendered as an HTML page and as JSON. The metadata is declared on the rule itself, so a new rule shows up in every view without touching any report code.

## The metadata

Every `ArchitectureRule` constant passes three things to the enum constructor after its `ArchRule`:

```java
USE_ARRAYLIST_INSTEAD_OF_VECTOR(noClasses().should().callConstructor(Vector.class)...,
        RuleCategory.SYNCHRONIZED_LEGACY_CLASSES, "1.0.0",
        RuleTag.PERFORMANCE, RuleTag.CONCURRENCY, RuleTag.COLLECTIONS),
```

| Accessor | Type | Meaning |
|---|---|---|
| `getCategory()` | `RuleCategory` | Exactly one category: where the rule lives in the primary tree |
| `getSince()` | `String` | The library version that introduced the rule, as `major.minor.patch` |
| `getTags()` | `Set<RuleTag>` | Any number of cross-cutting labels. Stored in an `EnumSet` and wrapped as unmodifiable, so iteration follows `RuleTag` declaration order regardless of the order the constant lists them |

### `RuleCategory`: a hierarchy

`RuleCategory` is an enum of 20 categories. Each has an optional parent (`getParent()` returns `Optional<RuleCategory>`), a human label and a one-line description. `getPath()` walks up the parents and returns the chain from the top-level category down to this one. The six top-level categories are:

| Top level | Children |
|---|---|
| General coding practices | ArchUnit general coding rules, Naming conventions, Null safety |
| Performance & concurrency | Synchronized legacy classes, Sorted collections, Threading |
| Spring | Layering (→ By package name, By stereotype annotation), Web endpoints, Proxy pitfalls |
| Persistence & API boundaries | JPA entities in REST responses |
| Testing | JUnit 5 |
| Third-party libraries | Google Guava, Apache Commons |

Spring layering is the only three-level branch.

### `RuleTag`: flat labels

`RuleTag` is a flat enum of 25 labels, each with a display label, for example `SPRING`, `JPA`, `JAKARTA`, `JAVAX`, `JSPECIFY`, `PERFORMANCE`, `NAMING`, `NULL_SAFETY`, `LAYERING`, `PROXIES`, `DEPRECATED_APIS` and `DESIGN`. Tags answer cross-cutting questions that one category can't, such as "which rules only matter for the legacy `javax.*` namespace?".

## Building the trees: `RuleTree`

`RuleTree` is a static utility with three view builders. Each takes any `Collection<ArchitectureRule>` and returns a root `RuleTreeNode`:

| Method | Shape | Each rule appears |
|---|---|---|
| `byCategory(rules)` | Categories nested by parent, with rules as leaves under their own category | exactly once |
| `byTag(rules)` | One group per tag, in `RuleTag` order | once per tag it has |
| `bySince(rules)` | One group per version, labelled "Since x.y.z", newest first | exactly once |

Details that matter:

- **Input order and duplicates don't matter.** Every builder sorts the input with `distinct().sorted()`, so rules always appear in enum declaration order.
- **Only used branches are built.** `byCategory` first collects every category on the path of an included rule, so a subset of rules produces only the branches it needs, with no empty groups. `byTag` skips tags no included rule has. An empty input gives roots with no children.
- **Versions sort numerically.** `RuleTree.VERSION_ORDER` compares dotted versions part by part as integers (missing parts count as 0), so `10.0.0` sorts after `9.0.0`. `bySince` uses it reversed.
- **Child order in the category tree:** sub-categories first (in `RuleCategory` declaration order), then the category's own rules.

### `RuleTreeNode`

An immutable node with a `Kind` (`ROOT`, `GROUP` or `RULE`), an `id`, a `label`, a `description`, an unmodifiable child list, an optional `ArchitectureRule` (present only on `RULE` leaves), and a `ruleCount`. The count is computed once at construction: 1 for a leaf, otherwise the sum of the children's counts. A leaf's id and label are the rule's enum name, and its description is the ArchUnit rule description (`rule.getRule().getDescription()`). Nodes are created only through package-private factories (`root`, `group`, `leaf`).

## Rendering: `RuleTreeReport`

`RuleTreeReport.views(rules)` builds the three trees into an ordered map (`category`, `tag`, `since`). Two renderers use it:

- **`toHtml(rules, version)`** fills the `rules-tree-template.html` classpath resource. It replaces `{{VERSION}}`, `{{SUMMARY}}` ("N rules · N categories · N tags"), `{{TAGS}}` (a filter button per used tag) and `{{VIEWS}}` (one `<section>` per view of nested `<details>` elements). A missing template throws `IllegalStateException("Missing resource …")`.
- **`toJson(rules)`** writes `{"ruleCount": n, "views": {"category": …, "tag": …, "since": …}}`. Each node has `kind`, `id`, `label`, `description` and `ruleCount`. Rule leaves add `category`, `categoryPath`, `since` and `tags`; groups add `children`. The output is hand-built, not produced by a JSON library.

Each rule entry in the HTML splits the ArchUnit description at `", because "` into **Checks** (the condition) and **Why** (the `because` text). It also shows the category path, the since-version, the tags, and a copyable exclusion snippet:

```java
ArchitectureUnitTest.testArchitecture(
    List.of(ArchitectureRule.SOME_RULE),
    "com.example.myproject");
```

**Escaping.** `html()` escapes `& < > " '` for element content and attributes. `json()` escapes quotes, backslashes and control characters, and also escapes `<` as `<` so the JSON stays safe if it's inlined into HTML.

### The generated page

The page is self-contained, with inline CSS and JavaScript and no external requests. In the browser it offers:

- **View buttons** (Category / Tag / Version). The chosen view is remembered in `localStorage` under `rulesTree.view`.
- **A filter box** and **tag buttons**. A rule stays visible only if it contains every search term and has every selected tag; groups with no visible rules are hidden.
- **Expand all / collapse all.**
- **Permalinks.** Opening `#RULE_NAME` (or following a "Link to this rule" anchor) expands the groups above that rule and reveals it.
- **Copy buttons** for the exclusion snippet.

Without JavaScript all views are shown one after another.

## Generating it

```bash
./gradlew rulesTree
```

The `rulesTree` task (group `documentation`) runs `RuleTreeReport.main` on the main runtime classpath with two arguments: the output directory `build/reports/rules-tree` and the project version. It writes `index.html` and `rules-tree.json` and logs the page's `file://` URL. `main` falls back to `build/reports/rules-tree` and an empty version when the arguments are missing. The task isn't part of `build`.

The same output is available in code: `RuleTreeReport.writeTo(dir, rules, version)`, `toHtml`, `toJson`, or the `RuleTree` builders directly. The CHANGELOG lists these classes as part of the library's stable public API.

## Invariants enforced by tests

`TestRuleTree` and `TestRuleTreeReport` keep the metadata honest. A new rule or category fails the build if it breaks any of these:

- every rule has a category, a since-version matching `\d+\.\d+\.\d+`, and at least one tag;
- every `RuleCategory` and every `RuleTag` is used by at least one rule, and every category and tag has a non-blank label (categories also need a description);
- a category is declared after its parent;
- the category tree contains every rule exactly once, under its category path, with no empty groups;
- the tag tree lists each rule once per tag;
- the version tree is newest first. The test pins the exact list of versions, so the first rule with a new since-version means updating `sinceTreeIsNewestFirst`;
- the HTML has every view and every rule in each view, and the JSON rule counts match the trees.

## Related

- [Architecture Overview](overview.md)
- [Rule Catalog](../rules/rule-catalog.md) — the rules grouped by these categories
- [Adding a New Rule](../workflows/adding-a-rule.md) — choosing a category, version and tags
