# Quality Gates

- **Scope:** change addresses the recorded problem without unrelated refactoring.
- **Compatibility:** endpoints, payloads, authentication, and persisted data are preserved or an explicit migration/compatibility plan is reviewed.
- **Build:** the narrow relevant build passes; a transpile-only command is not a type-check result.
- **Tests:** relevant regression tests pass when requested/required; tests exercise behavior rather than only scaffolding.
- **Security:** secrets are not committed; auth and input boundaries are reviewed for affected flows.
- **Operations:** configuration and startup assumptions are documented and checked where applicable.
- **Review:** inspect the final diff and record known limitations.
- **Memory:** update only facts changed or newly evidenced; distinguish unvalidated from validated.

If a gate cannot run, report why and leave the task unvalidated or partially complete.
