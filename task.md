# TASK: Move SafeMate projects into the new monorepo

## Goal
Copy every project from the two old repos into the new monorepo layout.
The old repos stay untouched. The work is done when every project builds and runs from its new location.

## Paths
| Role | Path |
|---|---|
| Source 1 | `/Users/leangpanhasaovdy/Documents/github/SafeMate-Services` |
| Source 2 | `/Users/leangpanhasaovdy/Documents/github/SafeMate-application` |
| Target (new repo) | `/Users/leangpanhasaovdy/Documents/github/SafeMate` |

## Hard rules
1. **NO git commit, NO git push, NO git add.** Do not run any git command that changes history or the index in any repo. Read-only git commands (`git status`, `git log`, `git branch`) are allowed.
2. **Scan before you act.** Do not copy anything until Step 1 and Step 2 are done and the mapping table is filled in.
3. **Copy, don't move.** The source folders must be exactly the same after the task as before it. Never delete or edit anything in the source folders.
4. **Keep the existing project folder names** (e.g. `SMD`, `SMA`, `SML`). Only the parent folder changes (`apps/` or `services/`). Do not rename packages, modules or classes.
5. **Never copy:** `.git/`, `.env` and other secret files, `build/`, `target/`, `out/`, `.gradle/`, `node_modules/`, `__pycache__/`, `.venv/`/`venv/`, `.idea/`, `.DS_Store`, model weights (`*.pt`, `*.bin`, `*.safetensors`, `*.onnx`), datasets. List anything you skipped in the report.
6. **If something is unclear, stop and ask.** Examples: a folder you can't classify, two projects with the same name, a file in the target that would be overwritten.

---

## Step 1: Scan the sources (read only)
For each source repo:
1. List the top-level folders and files (`ls -la`).
2. Run `git status` and `git branch --show-current`, and report any uncommitted changes. Uncommitted work would still be copied, but the user should know about it.
3. For each project folder, detect:
   - Type: Spring Boot / Spring MVC / FastAPI / mobile (Flutter, React Native, …) / web (React, Vue, …) / bot / other
   - Build file: `build.gradle`, `pom.xml`, `requirements.txt`, `pyproject.toml`, `package.json`, `pubspec.yaml`, …
   - Whether it has a `Dockerfile`, `README.md`, `CLAUDE.md`
   - Language/runtime version (Java version, Python version, Node version)
   - Any **absolute paths or paths pointing outside the project** (e.g. `../SML`, `/Users/...`) in config files, `docker-compose.yml`, build scripts. These will break after the move.
4. Find secret files (`.env*`, `application-*.properties` with passwords, `*.pem`, `*.key`, credentials JSON) and list them. **Do not print their contents.**

## Step 2: Scan the target (read only)
1. List what already exists in `SafeMate/`.
2. Check whether `SafeMate/` is already a git repo (`git status`).
3. Report any files that would clash with the copy.

## Step 3: Build the mapping table and STOP for approval
Fill in this table from the scan, then **wait for the user to confirm it** before copying.

| Source folder | Detected type | Target path | Notes |
|---|---|---|---|
| SafeMate-Services/SMD | Spring Boot (admin) | apps/SMD | |
| SafeMate-Services/SMA | Spring Boot (API) | services/SMA | |
| SafeMate-Services/SML | FastAPI (OCR + model) | services/SML | |
| SafeMate-application/... | (from scan) | apps/... | |

Placement rule:
- Things users or admins open (mobile, web, bot, admin) → `apps/`
- Backend APIs and the ML service → `services/`
- Shared files in the source repo roots (docker-compose, docs, CLAUDE.md, README) → put in the table too, with a proposed target (`deploy/`, `docs/`, root).

## Step 4: Create the target structure
Inside `SafeMate/` create (only if missing):
```
.github/workflows/
apps/
services/
deploy/
docs/
```

## Step 5: Copy
For each row in the approved table, copy with exclusions, e.g.:
```bash
rsync -a \
  --exclude '.git/' --exclude '.env*' --exclude 'build/' --exclude 'target/' \
  --exclude 'out/' --exclude '.gradle/' --exclude 'node_modules/' \
  --exclude '__pycache__/' --exclude '.venv/' --exclude 'venv/' \
  --exclude '.idea/' --exclude '.DS_Store' \
  --exclude '*.pt' --exclude '*.bin' --exclude '*.safetensors' --exclude '*.onnx' \
  "<source>/" "<target>/"
```
Copy one project at a time and check it (Step 6) before the next.

## Step 6: Verify each project
1. **File count check:** compare the number of source files (with the same exclusions) to the number of target files. They must match.
2. **Build check:**
   - Gradle: `./gradlew build -x test` (then `./gradlew test` if it's fast)
   - Maven: `./mvnw package -DskipTests`
   - FastAPI: create a fresh venv, `pip install -r requirements.txt`, then `python -c "import <main module>"` or start uvicorn briefly
   - Node / mobile: `npm install` (or `flutter pub get`), then the project's build command
3. **Path check:** search the copied project for paths that still point to `SafeMate-Services` or `SafeMate-application`, or to old relative paths like `../SML`. List them, and fix only after the user approves.
4. Delete any build output produced by the check (`build/`, `node_modules/`, venv, …) so the target stays clean.

## Step 7: Add the root files (only if missing)
- `.gitignore`: covers everything in Hard rule 5
- `.editorconfig`: UTF-8, LF line endings, 4 spaces for Java/Python, 2 for JS/YAML
- `deploy/.env.example`: variable **names only**, taken from the secret files found in Step 1, values left empty
- `README.md`: a short list of the projects, their folders, and how to run each one

Do **not** write CI workflows yet; that's a separate task.

## Step 8: Final report
Write `MIGRATION_REPORT.md` in the `SafeMate/` root with:
1. The final mapping table (source → target)
2. Build result per project (pass / fail + error summary)
3. Files and folders skipped (excluded items + secret files the user must copy by hand)
4. Broken or old paths found, and what was fixed
5. Uncommitted changes found in the source repos
6. Open questions for the user

## Done when
- [ ] Every project from both sources is in `SafeMate/` under `apps/` or `services/`
- [ ] File counts match for every project
- [ ] Every project builds from its new location
- [ ] No secrets, build output, `.git/` folders or model files in the target
- [ ] Source folders are unchanged
- [ ] No git commits were made
- [ ] `MIGRATION_REPORT.md` is written