# Development life cycle

| Phase | What happens | Output | Gate to move on |
|---|---|---|---|
| 1. Requirements | User stories, acceptance criteria, offline and security needs | Backlog | Criteria are testable |
| 2. Design | Modules and data, UI, API contract | Design notes in the README or the pull request | Reviewed by a lead |
| 3. Development | Short branches, small pull requests | Code and tests | Review and CI pass |
| 4. Testing | Unit, DAO and UI tests; manual checks on small and large screens, dark mode, large text | Test notes | No open high bugs |
| 5. Release | Version bump, signed bundle, internal then closed then staged rollout | AAB and release notes | QA sign-off |
| 6. Maintenance | Crash and ANR watch, dependency pull requests, yearly target SDK update | Fix releases | Monthly review |

## Branches and versions

- `main` always builds. Work on `feature/<name>` or `fix/<name>` and merge by pull request.
- `versionName` is MAJOR.MINOR.PATCH; `versionCode` rises with every upload.
- Environments: `dev`, `staging`, `prod` flavours, each its own Firebase app.

## Definition of done

- Acceptance criteria met and reviewed
- Tests for new logic; CI green
- No secrets in git
- Text in `strings.xml`, content descriptions present
- Docs updated
