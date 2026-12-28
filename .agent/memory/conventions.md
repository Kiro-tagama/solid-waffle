# Conventions

## Engineering workflow

- Inspect implementation and config before proposing changes.
- Preserve contracts and persisted data; coordinate Backend and Android for cross-boundary work.
- Keep changes focused and proportional. Prefer characterization before refactoring unclear behavior.
- Do not claim a build/test passed unless the command was run and the result recorded.
- Mark claims as **Implemented and validated**, **Implemented, not validated**, **Planned**, **In progress**, or **Deprecated**.

## Repository observations

- Backend services use TypeScript, Express, service-local `package.json` and `tsconfig.json` files.
- Android uses Kotlin/Compose in package `com.example.solidwaffleapp`; API models use Gson through Retrofit.
- Root `.gitignore` currently ignores package lockfiles. Do not add lockfile changes without discussing repository install conventions.
- Existing code and source-defined route mounts take precedence over READMEs.

## Validation

- Use the narrowest relevant service build/test command from repository `AGENTS.md`.
- `tsc --noCheck` is transpilation only and does not satisfy type-check validation.
- Android example arithmetic/context tests are scaffolding, not product regression coverage.
