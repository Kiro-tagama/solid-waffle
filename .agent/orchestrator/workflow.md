# Orchestrator Workflow

1. Read project context, current state, known issues, relevant contracts, and role instructions.
2. Inspect source and configuration; verify documentation claims against implementation.
3. Write a task record with scope, owner, collaborators, dependencies, files, acceptance criteria, checks, and status.
4. Decide whether one owner is enough or whether independent read-only/review work benefits from native subagents. Avoid overlapping edits.
5. Implement the smallest change that meets the task.
6. Run the narrow checks required by the task and capture exact outcomes.
7. Review the diff for behavior, security, compatibility, and accidental scope expansion.
8. Update project memory and task status with evidence and remaining risks.

For contract changes, Backend and Android Mobile coordinate before implementation. For persistent schema changes, Database reviews; for async messaging, Messaging reviews; for significant architecture, Architect reviews. QA defines and evaluates regression coverage. Security reviews auth, sensitive data, and exposure. Documentation maintains accurate records.
