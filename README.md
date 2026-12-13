# SafeMate

Scam-detection thesis project. Monorepo for every SafeMate app and service.

| Folder | Project | Type | Status |
|---|---|---|---|
| `apps/SMD` | SafeMate Back Office | Spring Boot 4.2, Java 21, Thymeleaf, Postgres | active |
| `apps/SMB` | SafeMate Bot | Telegram bot (planned, may use Spring Boot) | placeholder (`guide.txt` only) |
| `apps/SMM` | SafeMate Mobile | Flutter | placeholder (`guide.txt` only) |
| `apps/SMW` | SafeMate Web | Svelte | placeholder (`guide.txt` only) |
| `services/SML` | SafeMate ML API (OCR) | FastAPI, Python 3.13 | active |
| `deploy/` | Docker Compose (dev `compose.yml`, QA `qa/`), Postgres init scripts `db/init/` | — | — |
| `docs/` | Shared docs (`models.md`, archived `services-README.md`) | — | — |

SMA (SafeMate API, Spring Boot) is planned but has no code yet.

## Before the first run

No `.env` files. Settings live outside the repo, all `chmod 600`:

- `~/.safemate/smd.config` (template `apps/SMD/smd.config.example`)
- `~/.safemate/sml.config` (template `services/SML/sml.config.example`)
- `~/.safemate/secrets/*` database passwords (see `deploy/qa/README.txt` §1.3)

All setting names are listed in `deploy/.env.example`.
OCR weights go in `services/SML/models/` (see `docs/models.md`).

## Run

**Everything in Docker** (Postgres 127.0.0.1:5432, SML 127.0.0.1:8000, SMD http://127.0.0.1:8080):

```bash
cd deploy
docker compose up -d --build
```

**SMD** (Back Office) locally, with DB + SML in Docker:

```bash
(cd deploy && docker compose up -d postgres sml)
cd apps/SMD
./gradlew bootRun          # needs JDK 21
./gradlew test             # needs the dev Postgres
```

**SML** (OCR API) locally:

```bash
cd services/SML
python3.13 -m venv .venv && . .venv/bin/activate
pip install -r requirements-dev.txt
(cd ../../deploy && docker compose up -d postgres sml-migrate)
uvicorn app.main:app --port 8000
pytest
```

**QA server**: see `deploy/qa/README.txt` (`docker compose -f deploy/qa/compose.yml up -d --build`).

**SMB / SMM / SMW**: no code yet.

Per-project rules: `apps/SMD/CLAUDE.md`, `services/SML/Claude.md`.
