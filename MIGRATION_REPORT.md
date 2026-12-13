# SafeMate monorepo migration report

Date: 2026-12-13. The projects were copied from `SafeMate-Services` and `SafeMate-application` into the
`SafeMate` monorepo. Both source repos were only read; nothing in them changed (see §7).
**No git commit, add, push or stash** was run in any repo.

## 1. Final mapping (source → target)

| Source | Type | Target | Files | Notes |
|---|---|---|---|---|
| `SafeMate-Services/smd` | Spring Boot 4.2 back office (Java 21, Gradle) | `apps/SMD` | 156 (+1 `.gitkeep`) | Folder renamed `smd` → `SMD` only. Java packages (`com.aub.smd`), class names, `rootProject.name = 'smd'` and the Spring app name were not changed. Includes uncommitted work (§5). |
| `SafeMate-Services/SML` | FastAPI OCR / ML (Python 3.13) | `services/SML` | 89 (+2 `.gitkeep`) | |
| `SafeMate-application/SMB` | Telegram bot (placeholder) | `apps/SMB` | 1 (`guide.txt`) | No code yet |
| `SafeMate-application/SMM` | Flutter mobile (placeholder) | `apps/SMM` | 1 (`guide.txt`) | No code yet |
| `SafeMate-application/SMW` | Svelte web (placeholder) | `apps/SMW` | 1 (`guide.txt`) | No code yet |
| `SafeMate-Services/compose.yml` | Dev Docker stack | `deploy/compose.yml` | 1 | Paths fixed (§4) |
| `SafeMate-Services/deploy/qa/` | QA stack + runbook | `deploy/qa/` | 2 | Paths fixed (§4) |
| `SafeMate-Services/db/init/` | Postgres init scripts | `deploy/db/init/` | 2 | Unchanged |
| `SafeMate-Services/README.md` | Docs | `docs/services-README.md` | 1 | Archived; paths updated (§4) |
| `SafeMate-Services/.gitignore`, `SafeMate-application/.gitignore` | Ignore rules | merged into root `.gitignore` | — | |
| `SafeMate-application/README.md` | 1-line note ("developing branch") | not copied | — | Nothing worth keeping |
| SMA | — | — | — | Has no code in any source, so nothing was copied |

**File count check:** for every project, the number of source files (after the same exclusions,
counted with an rsync dry run) matched the number copied: SMD 156 = 156, SML 89 = 89, SMB/SMM/SMW 1 = 1,
`db/init` 2 = 2, `deploy/qa` 2 = 2. `diff -rq` showed every copied file is byte-identical to its source,
before the path fixes.

**New files (not from the sources):** `README.md` (replaces the 10-byte original), `.gitignore`, `.editorconfig`,
`deploy/.env.example`, `docs/models.md`, `MIGRATION_REPORT.md`, and empty `.github/workflows/`.
Placeholders so the compose mounts work: `services/SML/models/.gitkeep`, `services/SML/models/ocr/.gitkeep`,
`apps/SMD/storage/uploads/.gitkeep`. Checked with `git check-ignore` (read-only): the `.gitkeep` files are
tracked, and anything else in those folders is ignored.

## 2. Build result per project

| Project | Check | Result |
|---|---|---|
| `apps/SMD` | `./gradlew build -x test` (JDK 21.0.7, Gradle 9.9.3) | **PASS** (BUILD SUCCESSFUL in 6 s) |
| `apps/SMD` | `./gradlew compileTestJava` | **PASS**. Tests were **not run**: `contextLoads` and the repository tests need the dev Postgres. Run `./gradlew test` with `deploy/compose.yml` `postgres` up. |
| `services/SML` | `python3.13 -m compileall app tests scripts` | **PASS** (exit 0). No `pip install`, as agreed, so imports and pytest were not run. |
| `services/SML` | Dockerfile paths | **OK**. Every `COPY` is relative to the build context (`requirements.txt`, `app/`, `scripts/create_user.py`), all present. |
| `deploy/compose.yml` | `docker compose config` + path check | **OK**. Build contexts `apps/SMD` and `services/SML` (Dockerfile present); mounts `deploy/db/init`, `services/SML/db/migration`, `services/SML/models/ocr`, `apps/SMD/storage/uploads` all exist. |
| `deploy/qa/compose.yml` | `docker compose config` + path check | **OK**. Same build contexts; mounts `deploy/db/init` and `services/SML/db/migration` exist. Weights and uploads are server paths / named volumes, which didn't change. |
| `apps/SMB`, `apps/SMM`, `apps/SMW` | — | Nothing to build (placeholders) |

Build output from the checks (`apps/SMD/build/`, `apps/SMD/.gradle/`, SML `__pycache__/`) was deleted afterwards.
No containers were started, and the QA server and `~/.safemate/` were not touched.

Compose project names didn't change (`safemate-dev`, `safemate`), so the existing Docker volumes (`pgdata`,
`smd-uploads`) keep their names and data after the move.

## 3. Skipped files and folders

Excluded by the agreed rules. None of these are in the target:

| Source item | Files | Size | Reason |
|---|---|---|---|
| `.git/` (both repos) | — | — | VCS history stays in the old repos |
| `SML/.venv/` | 27,812 | 1.0 GB | Virtual env, recreate with `pip install` |
| `SML/models/` (`ocr/…/*.safetensors` ×2, empty `scam/`) | 2 | 109 MB | Model weights. Left out of the copy at first, then **copied locally on request** to `services/SML/models/ocr/7b88e650…/` (SHA-256 matches). Git-ignored, never committed. See `docs/models.md` |
| `smd/storage/uploads/` | 24 | 7.6 MB | **Real user screenshots, must never be copied** |
| `SML/results/` | 11 | 44 KB | **OCR output with real screenshot text, must never be copied** |
| `smd/build/` | 313 | 2.1 MB | Build output |
| `smd/bin/` | 184 | 972 KB | Eclipse/VS Code build output |
| `smd/.gradle/` | 14 | 2.1 MB | Gradle cache |
| `SML/.pytest_cache/`, `SML/.ruff_cache/` | 12 | 68 KB | Tool caches |
| `__pycache__/` (17 folders, outside `.venv`) | — | — | Bytecode |

`.DS_Store`, `.idea/`, `node_modules/`, `target/` and `out/` didn't exist in the sources.

**Secret files you must copy by hand:** none are inside the source repos. The settings and passwords used
by the projects live outside every repo and stay where they are:

- `~/.safemate/smd.config`, `~/.safemate/sml.config`
- `~/.safemate/secrets/postgres_password`, `smd_db_password`, `sml_db_password`, `sml_owner_db_password`,
  `qa_writer_password` (QA)

A new machine needs these created by hand. The names are listed in `deploy/.env.example`, which has
names only and no values.

`smd/src/main/resources/application.yml` was copied because it has only `${...}` placeholders, no values.

## 4. Broken / old paths found and what was fixed

All fixes were approved before they were made. Code didn't need any changes: every path in SMD and SML code
resolves inside its own project (`Path(__file__).parents[...]`, `./models/ocr`, `./storage/uploads`).

Paths changed:

- `smd` → `apps/SMD`
- `SML` → `services/SML`
- `db/init` → `deploy/db/init`
- root `compose.yml` → `deploy/compose.yml`
- `~/SafeMate-Services` → `~/SafeMate`

One extra change, needed for the `.gitkeep` request: `apps/SMD/.gitignore` used to ignore the whole `/storage/`
folder, which makes it impossible for git to keep `storage/uploads/.gitkeep`. That rule now ignores the folder's
contents, so uploads are still ignored but the `.gitkeep` is kept.

**Left on purpose (history, not live paths):**
- `deploy/qa/README.txt` L74: `smd/qa.sh` describes an older QA setup that no longer exists.
- `apps/SMD/docs/context-continue.md` L80, L81, L87: dated log entries ("First commit on `development`…",
  "2026-12-08: Docker restructured…") describe the old repo as it was.
- `apps/SMD/migrate.md`: the uncommitted refactor plan, copied exactly as it is.
- Mentions of `SML/…` *inside* SML (e.g. `app/core/config.py`, `app/core/db.py`, `Dockerfile` comments,
  `sml.config.example` "relative to SML/") mean the project folder itself, which is still named `SML`.

Every changed line, file by file (line numbers: old file → new file):

#### `deploy/compose.yml` (from `SafeMate-Services/compose.yml`), 9 change(s)

| Old | New |
|---|---|
| L1: `` # SafeMate-Services — DEV stack for this Mac: Postgres 17 + SML (OCR API) + SMD (back office). `` | L1: `` # SafeMate — DEV stack for this Mac: Postgres 17 + SML (OCR API) + SMD (back office). `` |
| (none: line added) | L4: `` # Run from deploy/ (or from the repo root with `-f deploy/compose.yml`). Paths below are relative to deploy/. `` |
| L5: `` #   docker compose up -d postgres sml            DB + SML only, then `cd smd && ./gradlew bootRun` `` | L6: `` #   docker compose up -d postgres sml            DB + SML only, then `cd ../apps/SMD && ./gradlew bootRun` `` |
| L46: `` # One-shot: Flyway applies SML/db/migration to sml (and sml_test in dev), as sml_owner, then exits. `` | L47: `` # One-shot: Flyway applies services/SML/db/migration to sml (and sml_test in dev), as sml_owner, then exits. `` |
| L69: `` - ./SML/db/migration:/flyway/sql:ro `` | L70: `` - ../services/SML/db/migration:/flyway/sql:ro `` |
| L75: `` build: ./SML `` | L76: `` build: ../services/SML `` |
| L86: `` - ./SML/models/ocr:/models/ocr:ro   # weights are not in git or the image `` | L87: `` - ../services/SML/models/ocr:/models/ocr:ro   # weights are not in git or the image `` |
| L95: `` build: ./smd `` | L96: `` build: ../apps/SMD `` |
| L105: `` - ./smd/storage/uploads:/data/uploads `` | L106: `` - ../apps/SMD/storage/uploads:/data/uploads `` |

#### `deploy/qa/compose.yml` (from `SafeMate-Services/deploy/qa/compose.yml`), 7 change(s)

| Old | New |
|---|---|
| L1: `` # SafeMate-Services — QA server stack: Postgres 17 + SML (OCR API) + SMD (back office). `` | L1: `` # SafeMate — QA server stack: Postgres 17 + SML (OCR API) + SMD (back office). `` |
| L35: `` - qa_writer_password      # role qa_writer (db/init/02-qa-writer.sh) `` | L35: `` - qa_writer_password      # role qa_writer (deploy/db/init/02-qa-writer.sh) `` |
| L38: `` - ../../db/init:/docker-entrypoint-initdb.d:ro   # runs only when pgdata is empty `` | L38: `` - ../db/init:/docker-entrypoint-initdb.d:ro   # runs only when pgdata is empty `` |
| L53: `` # One-shot: Flyway applies SML/db/migration to the sml database as sml_owner, then exits. `` | L53: `` # One-shot: Flyway applies services/SML/db/migration to the sml database as sml_owner, then exits. `` |
| L73: `` - ../../SML/db/migration:/flyway/sql:ro `` | L73: `` - ../../services/SML/db/migration:/flyway/sql:ro `` |
| L84: `` build: ../../SML `` | L84: `` build: ../../services/SML `` |
| L108: `` build: ../../smd `` | L108: `` build: ../../apps/SMD `` |

#### `deploy/qa/README.txt` (from `SafeMate-Services/deploy/qa/README.txt`), 15 change(s)

| Old | New |
|---|---|
| L1: `` SafeMate-Services — QA server runbook ``<br>L2: `` ====================================== `` | L1: `` SafeMate — QA server runbook ``<br>L2: `` ============================ `` |
| L6: `` sml-migrate  one-shot Flyway: applies SML/db/migration to sml, then exits 0. `` | L6: `` sml-migrate  one-shot Flyway: applies services/SML/db/migration to sml, then exits 0. `` |
| L12: `` from the repo root (~/SafeMate-Services). Shortcut used below: `` | L12: `` from the repo root (~/SafeMate). Shortcut used below: `` |
| L22: `` git clone <repo url> ~/SafeMate-Services && cd ~/SafeMate-Services && git checkout development `` | L22: `` git clone <repo url> ~/SafeMate && cd ~/SafeMate && git checkout development `` |
| L24: `` 1.2 Config files (keys: smd/smd.config.example, SML/sml.config.example) `` | L24: `` 1.2 Config files (keys: apps/SMD/smd.config.example, services/SML/sml.config.example) `` |
| L26: `` cp smd/smd.config.example ~/.safemate/smd.config ``<br>L27: `` cp SML/sml.config.example ~/.safemate/sml.config `` | L26: `` cp apps/SMD/smd.config.example ~/.safemate/smd.config ``<br>L27: `` cp services/SML/sml.config.example ~/.safemate/sml.config `` |
| L45: `` cd ~/SafeMate-Services `` | L45: `` cd ~/SafeMate `` |
| L47: `` IMPORTANT: db/init/ reads these files ONLY when the Postgres volume is empty (first start). `` | L47: `` IMPORTANT: deploy/db/init/ reads these files ONLY when the Postgres volume is empty (first start). `` |
| L54: `` copy the anaksor weights there (same layout as SML/models/ocr on a dev machine), chmod 600 the files. `` | L54: `` copy the anaksor weights there (same layout as services/SML/models/ocr on a dev machine), chmod 600 the files. `` |
| L81: `` cd ~/SafeMate-Services `` | L81: `` cd ~/SafeMate `` |
| L99: `` cd ~/SafeMate-Services `` | L99: `` cd ~/SafeMate `` |
| L173: `` (chmod 600; never paste it in chat, tickets or the command line). Script: db/init/02-qa-writer.sh (idempotent). `` | L173: `` (chmod 600; never paste it in chat, tickets or the command line). Script: deploy/db/init/02-qa-writer.sh (idempotent). `` |
| L186: `` - the first `dcqa up` of a new install (Flyway creates flyway_schema_history after db/init has run, `` | L186: `` - the first `dcqa up` of a new install (Flyway creates flyway_schema_history after deploy/db/init has run, `` |
| L195: `` dcqa exec postgres psql -U postgres -c 'DROP ROLE qa_writer'; delete the secret line in compose.yml. `` | L195: `` dcqa exec postgres psql -U postgres -c 'DROP ROLE qa_writer'; delete the secret line in deploy/qa/compose.yml. `` |
| L201: `` - Never edit an already-applied migration (smd/src/main/resources/db/migration, SML/db/migration). `` | L201: `` - Never edit an already-applied migration (apps/SMD/src/main/resources/db/migration, services/SML/db/migration). `` |

#### `apps/SMD/.gitignore` (from `SafeMate-Services/smd/.gitignore`), 1 change(s)

| Old | New |
|---|---|
| L40: `` /storage/ `` | L40: `` /storage/** ``<br>L41: `` !/storage/**/ ``<br>L42: `` !/storage/**/.gitkeep `` |

#### `apps/SMD/CLAUDE.md` (from `SafeMate-Services/smd/CLAUDE.md`), 5 change(s)

| Old | New |
|---|---|
| L473: `` (SML/Claude.md §7). ``<br>L474: `` - Format `KEY=VALUE` (template: `smd/smd.config.example`), read by Spring Boot (`spring.config.import`) and the `` | L473: `` (services/SML/Claude.md §7). ``<br>L474: `` - Format `KEY=VALUE` (template: `apps/SMD/smd.config.example`), read by Spring Boot (`spring.config.import`) and the `` |
| L476: `` - Docker (root `compose.yml` for dev, `deploy/qa/compose.yml` for QA): the file is mounted read-only at `` | L476: `` - Docker (`deploy/compose.yml` for dev, `deploy/qa/compose.yml` for QA): the file is mounted read-only at `` |
| L479: `` - `DB_PASSWORD` must equal `~/.safemate/secrets/smd_db_password`: `db/init/` creates role `sma` with it when the `` | L479: `` - `DB_PASSWORD` must equal `~/.safemate/secrets/smd_db_password`: `deploy/db/init/` creates role `sma` with it when the `` |
| L488: `` - Local DB: service `postgres` of the root `compose.yml` (Postgres 17, 127.0.0.1:5432), database `sma`, role `sma` `` | L488: `` - Local DB: service `postgres` of `deploy/compose.yml` (Postgres 17, 127.0.0.1:5432), database `sma`, role `sma` `` |
| L535: `` (cd .. && docker compose up -d postgres sml)   # root compose.yml: Postgres (5432) + SML (8000, CPU) `` | L535: `` (cd ../../deploy && docker compose up -d postgres sml)   # deploy/compose.yml: Postgres (5432) + SML (8000, CPU) `` |

#### `apps/SMD/smd.config.example` (from `SafeMate-Services/smd/smd.config.example`), 1 change(s)

| Old | New |
|---|---|
| L2: `` # Format: KEY=VALUE, no spaces around '=', no quotes, comments on their own line. Keys: smd/CLAUDE.md §10. `` | L2: `` # Format: KEY=VALUE, no spaces around '=', no quotes, comments on their own line. Keys: apps/SMD/CLAUDE.md §10. `` |

#### `apps/SMD/docs/context-continue.md` (from `SafeMate-Services/smd/docs/context-continue.md`), 5 change(s)

| Old | New |
|---|---|
| L10: `` Before writing or changing any code in `smd/`, read these files in full, in this order: `` | L10: `` Before writing or changing any code in `apps/SMD/`, read these files in full, in this order: `` |
| L12: `` 1. `smd/CLAUDE.md`: the rules and decisions (section numbers below are its sections, written §) ``<br>L13: `` 2. `smd/docs/guide/modular-guide.txt`: module layout, where every class goes, boundaries ``<br>L14: `` 3. `smd/docs/guide/rest-connector.txt`: the only allowed way to make outbound HTTP calls ``<br>L15: `` 4. `smd/docs/guide/thirdparty-api.txt`: how to connect a new outside API ``<br>L16: `` 5. `smd/docs/guide/getting-started.txt`: machine setup, run, test (read it if you will run anything) `` | L12: `` 1. `apps/SMD/CLAUDE.md`: the rules and decisions (section numbers below are its sections, written §) ``<br>L13: `` 2. `apps/SMD/docs/guide/modular-guide.txt`: module layout, where every class goes, boundaries ``<br>L14: `` 3. `apps/SMD/docs/guide/rest-connector.txt`: the only allowed way to make outbound HTTP calls ``<br>L15: `` 4. `apps/SMD/docs/guide/thirdparty-api.txt`: how to connect a new outside API ``<br>L16: `` 5. `apps/SMD/docs/guide/getting-started.txt`: machine setup, run, test (read it if you will run anything) `` |
| L26: `` - It calls **SML** (our FastAPI ML service, `../SML`) and shows the results. `` | L26: `` - It calls **SML** (our FastAPI ML service, `../../services/SML`) and shows the results. `` |
| L29: `` - Repo: `SafeMate-Services` (one git repo) holds `smd/` (this app) and `SML/` (Python). `` | L29: `` - Repo: `SafeMate` (monorepo) holds `apps/SMD/` (this app) and `services/SML/` (Python). `` |
| L95: `` (cd .. && docker compose up -d postgres) `` | L95: `` (cd ../../deploy && docker compose up -d postgres) `` |

#### `apps/SMD/docs/guide/getting-started.txt` (from `SafeMate-Services/smd/docs/guide/getting-started.txt`), 5 change(s)

| Old | New |
|---|---|
| L12: `` smd/CLAUDE.md             the full rules and decisions (section numbers: §) `` | L12: `` apps/SMD/CLAUDE.md        the full rules and decisions (section numbers: §) `` |
| L21: `` - The SML project next to this one (../SML) if you want OCR to work `` | L21: `` - The SML project in this monorepo (../../services/SML) if you want OCR to work `` |
| L49: `` From the repo root (SafeMate-Services/, file compose.yml). Needs ~/.safemate/secrets/ first `` | L49: `` From the deploy/ folder of the repo (SafeMate/deploy/, file compose.yml). Needs ~/.safemate/secrets/ first `` |
| L80: `` smd/ `` | L80: `` apps/SMD/ `` |
| L83: `` \|-- Dockerfile                    image for compose.yml / deploy/qa/compose.yml (repo root) `` | L83: `` \|-- Dockerfile                    image for deploy/compose.yml / deploy/qa/compose.yml `` |

#### `apps/SMD/docs/guide/modular-guide.txt` (from `SafeMate-Services/smd/docs/guide/modular-guide.txt`), 1 change(s)

| Old | New |
|---|---|
| L5: `` Read getting-started.txt first. The full rules are in smd/CLAUDE.md (section numbers below: §). `` | L5: `` Read getting-started.txt first. The full rules are in apps/SMD/CLAUDE.md (section numbers below: §). `` |

#### `services/SML/Claude.md` (from `SafeMate-Services/SML/Claude.md`), 7 change(s)

| Old | New |
|---|---|
| L129: `` # Roles + databases: ../db/init/ (once, empty Postgres volume). `` | L129: `` # Roles + databases: ../../deploy/db/init/ (once, empty Postgres volume). `` |
| L309: `` It must equal `~/.safemate/secrets/sml_db_password`: `db/init/` creates role `sml_app` with it when the Postgres `` | L309: `` It must equal `~/.safemate/secrets/sml_db_password`: `deploy/db/init/` creates role `sml_app` with it when the Postgres `` |
| L318: `` # ---- SML database (service postgres of the root compose.yml) ---- `` | L318: `` # ---- SML database (service postgres of deploy/compose.yml) ---- `` |
| L367: `` cd .. && docker compose up -d --build postgres sml     # root compose.yml: Postgres + sml-migrate + SML `` | L367: `` cd ../../deploy && docker compose up -d --build postgres sml     # deploy/compose.yml: Postgres + sml-migrate + SML `` |
| L519: `` Roles (created by `../db/init/`): `sml_owner` (LOGIN, owns the databases and every table; used only by Flyway / `` | L519: `` Roles (created by `../../deploy/db/init/`): `sml_owner` (LOGIN, owns the databases and every table; used only by Flyway / `` |
| L530: `` # 2. ~/.safemate/secrets/* (deploy/qa/README.txt §1.3), then from the repo root: `` | L530: `` # 2. ~/.safemate/secrets/* (deploy/qa/README.txt §1.3), then from deploy/: `` |
| L535: `` Docker (root `compose.yml`, service `sml`): mounts `~/.safemate/sml.config` read-only and connects to `` | L535: `` Docker (`deploy/compose.yml`, service `sml`): mounts `~/.safemate/sml.config` read-only and connects to `` |

#### `docs/services-README.md` (from `SafeMate-Services/README.md`), 4 change(s)

| Old | New |
|---|---|
| L1: `` # SafeMate-Services `` | L1: `` # SafeMate-Services (archived README, paths updated to the monorepo layout) `` |
| L7: `` \| `smd/` \| **SMD**: Spring Boot back office (`smd/CLAUDE.md`) \| yes, port 8080 \| ``<br>L8: `` \| `SML/` \| **SML**: ML API, OCR (FastAPI, `SML/Claude.md`) \| yes, internal port 8000 \| ``<br>L9: `` \| `db/init/` \| One-time Postgres roles + databases (`sma`, `sml`), only on an empty volume \| — \| `` | L7: `` \| `apps/SMD/` \| **SMD**: Spring Boot back office (`apps/SMD/CLAUDE.md`) \| yes, port 8080 \| ``<br>L8: `` \| `services/SML/` \| **SML**: ML API, OCR (FastAPI, `services/SML/Claude.md`) \| yes, internal port 8000 \| ``<br>L9: `` \| `deploy/db/init/` \| One-time Postgres roles + databases (`sma`, `sml`), only on an empty volume \| — \| `` |
| L17: `` # once: ~/.safemate/smd.config, ~/.safemate/sml.config (templates: smd/smd.config.example, ``<br>L18: `` #       SML/sml.config.example) and ~/.safemate/secrets/* (deploy/qa/README.txt §1.3), all chmod 600 ``<br>L19: `` docker compose up -d --build        # postgres 127.0.0.1:5432 · sml 127.0.0.1:8000 · smd http://127.0.0.1:8080 ``<br>L20: `` docker compose up -d postgres sml   # only DB + SML, then `cd smd && ./gradlew bootRun` `` | L17: `` # once: ~/.safemate/smd.config, ~/.safemate/sml.config (templates: apps/SMD/smd.config.example, ``<br>L18: `` #       services/SML/sml.config.example) and ~/.safemate/secrets/* (deploy/qa/README.txt §1.3), all chmod 600 ``<br>L19: `` cd deploy && docker compose up -d --build   # postgres 127.0.0.1:5432 · sml 127.0.0.1:8000 · smd http://127.0.0.1:8080 ``<br>L20: `` docker compose up -d postgres sml   # only DB + SML, then `cd ../apps/SMD && ./gradlew bootRun` `` |
| L27: `` - **Never edit an already-applied migration** (`smd/src/main/resources/db/migration/`, `SML/db/migration/`). `` | L27: `` - **Never edit an already-applied migration** (`apps/SMD/src/main/resources/db/migration/`, `services/SML/db/migration/`). `` |


## 5. Uncommitted changes in the source repos

**`SafeMate-Services`**: branch **`refactor/module-structure`**, last commit
**`980cfebdf536531d381633a504dfe57ad2b3caaf4210d6e410755c598de3737d`** ("public access point for QA").
`apps/SMD` was copied from the **working folder**, so it **includes uncommitted work** that is in no commit:

- the `smd` package refactor (`web/`, `api/`, `infra/`, `domain/` → `controller/`, `dto/`, `model/`,
  `service/`, `dao/`, `exception/`; `shared/` → `common/`; `RestAuth` → `AuthConfig`, `ReportExecutor` → `ReportDao`,
  entities → `*Entity`; templates `shared/` → `common/`). Around 120 paths are staged, unstaged or renamed.
- untracked: `smd/migrate.md`, `smd/src/main/java/com/aub/smd/common/exception/` (`GlobalExceptionHandler.java`),
  `common/package-info.java`, and `package-info.java` in `sml/dto`, `sml/service`, `storage/dto`,
  `storage/exception`, `storage/service`.

According to `context-continue.md`, the refactor passed `./gradlew test` (163 tests, 0 failed, 4 skipped) in the old repo.
The manual test (login, OCR, report) is still pending. `SML/` and the root files had no uncommitted changes.

**`SafeMate-application`**: branch `development`, last commit `a8e252e9a92c1272b60377be3f7a8b28bc28344d854b2c2730a0886a5f938242`,
clean (no uncommitted changes).

## 6. Open questions

1. **Run the SMD tests:** `./gradlew test` needs the dev Postgres (`cd deploy && docker compose up -d postgres`).
   Run it once from `apps/SMD` to confirm 163 / 0 failed / 4 skipped, the same as in the old repo.
2. **SML full check:** `pip install -r requirements-dev.txt` (torch, several GB) + `pytest` + one OCR request,
   once the weights are copied into `services/SML/models/ocr/` (see `docs/models.md`).
3. **Old repo refactor:** `smd` in `SafeMate-Services` still has the uncommitted refactor. Commit it there,
   or abandon it, now that the monorepo holds a copy?
4. **QA server:** it still runs from `~/SafeMate-Services`. Moving it to `~/SafeMate` (runbook §1–2) is a
   separate step: the volume names don't change, but take a backup first (runbook §3).
5. **SMA:** add `services/SMA` when it gets code.
6. **CI workflows** (`.github/workflows/` is empty): that's a separate task.
7. `task.md` is still in the repo root, untracked. Keep it, move it to `docs/`, or delete it?

## 7. Proof the sources are unchanged

Before copying, I recorded every file in both source repos (path, size, mtime; `.git/` excluded), plus
`git status --porcelain=v2` and `HEAD`. Checked again after all the work: **file list, sizes and mtimes identical;
git status identical; HEAD identical** for both repos. The target `SafeMate` repo is still at `f47efcd Initial commit`,
and all the new work is uncommitted.
