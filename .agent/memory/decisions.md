# Decisions

## D-001 — Audit before product refactoring

- **Status:** accepted for initial execution, 2026-12-28.
- **Decision:** establish evidence-based repository memory and a prioritized Sprint before changing product behavior.
- **Reason:** the user explicitly prioritized preservation of behavior and required diagnosis/plan before deep code changes.
- **Consequences:** this foundation changes documentation only; all discovered implementation risks remain open tasks.

## D-002 — Role files are task specializations, not persistent workers

- **Status:** accepted, 2026-12-28.
- **Decision:** store ten role briefs and Orchestrator workflow in `.agent/`; invoke native subagents only for useful independent work.
- **Reason:** the runtime supports native subagents, but persistent agents are not assumed. The initial Backend, Android, and Infrastructure audits had independent read-only boundaries.
- **Consequences:** the Orchestrator retains responsibility for integration and task acceptance; agent availability is session-scoped.
