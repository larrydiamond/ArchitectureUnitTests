## CALM architecture model

`calm.json` describes this project's architecture in [CALM](https://calm.finos.org) (Common Architecture Language Model), the open-source FINOS specification for writing software architectures as standardized, version-controlled, machine-readable JSON. Keep it in step with the code: a change that alters the architecture is not finished until `calm.json` reflects it, in the same commit.

Update `calm.json` when a change:

- adds, removes or renames a component that other code or people use, such as a public entry point (`ArchitectureUnitTest`, `RuleTreeReport`) or a Gradle task that produces something (`rulesTree`)
- adds or removes an external system the project talks to, such as a runtime dependency (ArchUnit), a repository it publishes to (Maven Central/OSSRH), or a CI service (GitHub Actions, SonarQube)
- changes how those pieces connect, for example a new interface, protocol or data flow between them
- changes something a node or relationship already describes, such as its name, description, Maven coordinates or major version

Don't update it for changes that leave the architecture as it was: adding or editing a rule in `ArchitectureRule`, tests, refactoring, or dependency version bumps.

When editing it:

- Follow the schema named in `$schema` (currently CALM 1.3). Don't change the schema version unless asked.
- Keep `unique-id` values stable, kebab-case and descriptive. Other documents may refer to them, so rename one only when the thing itself is renamed.
- Describe the architecture as it is in the code now, not as planned. Use `description` fields for the "why", not implementation detail.
- Validate before committing, and fix any errors:

  ```
  npx @finos/calm-cli validate -a calm.json -f pretty
  ```

  Warnings that existed before your change may remain; don't introduce new ones. A node that no relationship references produces a warning, so connect new nodes.

<!-- OPENWIKI:START -->

## OpenWiki

This repository has a generated `openwiki/` evidence index. It is optional just-in-time context, not required startup reading.

- Do not enumerate, preload, or search wikis at task start. Use retrieval when the user asks for it, when unfamiliar architecture or dependency behavior materially affects the task, or when source inspection leaves an important uncertainty. Stop once the question is grounded.
- When those conditions apply and OpenWiki retrieval tools are available, use `openwiki_search` for just-in-time context and `openwiki_read` for the relevant complete sections. If search returns `workspace_required`, ask which listed workspace to use and retry with its ID.
- Use `openwiki_list_workspaces` or `openwiki_list_wikis` when workspace membership itself needs to be discovered.
- If the retrieval tools are unavailable, read `openwiki/quickstart.md` and follow its links to the relevant pages.
- Treat source code and tests as authoritative. A brief's unknowns and review items are verification gaps, not automatic requirements.
- Prefer the narrowest quiet validation that proves the changed behavior. Preserve complete failure output.

Use the repository's documented maintenance process to refresh generated pages after source changes. Check its configuration and completed runs before relying on automatic updates. Do not hand-edit generated OpenWiki pages unless explicitly asked; prefer updating source code/docs and letting OpenWiki regenerate.

<!-- OPENWIKI:END -->
