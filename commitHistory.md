# Commit History Plan

This file lists the planned local commits for this repository. Each entry includes a human-style commit message and the files/directories to include.

## Commit 1 — chore: add .gitignore and commit history plan
- Message: "chore: add .gitignore and commit history plan"
- Files: `.gitignore`, `commitHistory.md`
- Rationale: Add repository ignores first so subsequent commits don't include build artifacts. Add this plan so reviewers can see the commit grouping.

## Commit 2 — feat(api-gateway): add API Gateway service skeleton and config
- Message: "feat(api-gateway): add API Gateway service skeleton and basic configuration"
- Files: `api-gateway/` (pom.xml, mvnw, mvnw.cmd, `src/main/java`, `src/main/resources`)
- Rationale: Gateway is a central piece; keep it in a focused commit.

## Commit 3 — feat(eureka): add Eureka discovery service
- Message: "feat(eureka): add Eureka discovery service"
- Files: `eureka-service/`
- Rationale: Service discovery is separate and can be reviewed independently.

## Commit 4 — feat(issue-service): add Issue service
- Message: "feat(issue-service): add Issue service module"
- Files: `issue-service/`

## Commit 5 — feat(project-service): add Project service
- Message: "feat(project-service): add Project service module"
- Files: `project-service/`

## Commit 6 — feat(user-service): add User service and CI/Docker files
- Message: "feat(user-service): add User service with CI and Docker files"
- Files: `user-service/` (Dockerfile, buildspec.yml, src, resources)

## Commit 7 — docs: add documentation, Q&A notes, and resume
- Message: "docs: add documentation, Q&A notes, and resume"
- Files: `Readme Docs/`, all `QnA-Part*.md`, `readme.md`, `resume.tex`, `QuestionBasedOnResume.md`

---

Notes:
- Files/dirs not to commit are listed in `.gitignore` to avoid accidentally adding build artifacts (e.g. `target/`, compiled classes, logs).
- After these local commits are created, run `git log --oneline --graph --all` to verify history and then push to a remote when ready.
