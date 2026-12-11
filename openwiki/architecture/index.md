# Files

- [Architecture Overview](overview.md) - How the ArchitectureUnitTests library is put together — the ArchitectureRule enum and its metadata, the testArchitecture facade, the rules tree report, the external systems modelled in calm.json, and the design choices behind them.
- [Rule Metadata and the Rules Tree Report](rule-metadata-and-tree.md) - How every ArchitectureRule carries a category, since-version and tags; how RuleTree builds category, tag and version views from that metadata; and how RuleTreeReport and the rulesTree Gradle task render them as a self-contained HTML page and JSON.
- [Rule Runner and Failure Aggregation](rule-runner.md) - Control flow of ArchitectureUnitTest.testArchitecture — importing classes, skipping excluded rules, checking each rule, and combining every violation into one AssertionError.
