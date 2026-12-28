# Solid Waffle Agent System

This directory contains the versioned working agreement and evidence-based project memory for the Solid Waffle engineering team.

## Operating rules

1. Read the relevant files in `memory/` and the role file in `agents/` before changing code.
2. Treat repository implementation as truth. Mark claims as implemented, unvalidated, planned, in progress, or deprecated.
3. Preserve public behavior and data. Do not make destructive migrations or silently change contracts.
4. Keep changes focused. Cross-service/API changes require joint Backend and Android review; significant architecture changes require Architect review.
5. Record a task in `tasks/active.md` before substantial work and move it to `completed.md` only after acceptance criteria and evidence are recorded.
6. Run only requested or necessary narrow checks. Report exact commands, results, and unrun checks.
7. Review the diff and update relevant memory/docs after a change. If a check fails, record the failure instead of claiming success.

## Available agent roles

The ten role definitions in `agents/` are task specializations for the Orchestrator. They are not ten persistent processes. The Orchestrator assigns only the roles needed for a task, sequentially or through native subagents when available and explicitly useful. Agents must not edit overlapping files concurrently without an agreed ownership boundary.

## First execution status

The initial audit and engineering foundation are documented in `memory/` and `tasks/`. Product code was not changed during the audit. No builds or tests were run; current implementation claims are therefore not build-validated.
