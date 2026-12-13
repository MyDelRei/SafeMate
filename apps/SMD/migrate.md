# migrate.md — SMD structure migration

> Goal: move SMD from the current **Modulith api/web/service/domain/infra/config** layout to the team's agreed
> **common + feature module (controller/service/model/dto/dao)** layout.
>
> **Status (2026-12-11): Phases 0–9 done** on branch `refactor/module-structure` (not committed, not pushed).
> D1–D10 taken as proposed (recorded in CLAUDE.md §4). `./gradlew test`: 163 / 0 failed / 4 skipped, same as baseline.
> Deviations: `SmlTokenAuth`, `SmlResponseMapper` and `FileSystemImageStorage` stay `public` because their module's
> `config/` builds them (noted in the exposed folders' package-info). `ImageDimensions` and `SmlAttempt` are package-private.
> Also done: every module lists `"common"` in `allowedDependencies`; one comment standard (`docs/guide/modular-guide.txt` §7).
>
> **This is a move-only refactor.** No behavior change, no logic change, no new features, no DB change.
> Every phase must end with the same test result as before: **163 tests, 0 failed, 4 skipped**.

---

## 1. Target structure (agreed)

```
src/main/java/com/aub/smd/
├── SmdApplication.java
├── common/                      # shared by every module
│   ├── connector/               # outbound HTTP (RestConnector + auth)
│   ├── exception/               # GlobalExceptionHandler + shared exceptions
│   └── config/                  # app-wide startup/config classes            (★ addition, see §3)
│
└── <module>/                    # one folder per feature
    ├── controller/              # everything that touches HTTP: controllers, advices, filters
    ├── service/                 # business logic, the only layer controllers call
    ├── model/                   # JPA entities, repositories, enums stored in DB
    ├── dto/                     # requests, responses, view models, plain value objects
    ├── dao/                     # ONLY when calling PostgreSQL functions (JdbcTemplate etc.)
    ├── exception/               # module-specific exceptions                (★ optional, see §3)
    └── config/                  # @Configuration / @ConfigurationProperties (★ optional, see §3)
```

The root package stays **`com.aub.smd`** (the leader's example `com.yourteam.app` is a placeholder).

### What each folder may contain

| Folder | Contains | Must NOT contain |
|---|---|---|
| `controller/` | `@Controller`, `@ControllerAdvice` for this module, servlet filters | Business rules, repository calls |
| `service/` | `@Service`, helpers, mappers, jobs | HTTP types (`HttpServletRequest`, `Model`) |
| `model/` | `@Entity` (`*Entity`), `*Repository`, DB enums | Logic beyond getters/setters |
| `dto/` | `record`s: requests, responses, view models, value objects | JPA annotations |
| `dao/` | Classes calling PG functions / native SQL | Anything Spring Data can do |
| `exception/` | Exceptions thrown by this module | Handlers (those go in `controller/` or `common/exception/`) |
| `config/` | `@Configuration`, `*Properties` | Business logic |

### Dependency rules

```
controller → service → model | dao
     └──────→ dto ←──────┘
```
1. Controllers call **services only** (never a repository or DAO directly).
2. Another module may use **only `service/` and `dto/`** of a module (never its `model/`, `dao/`, `config/`).
3. `common/` depends on **no feature module**.
4. Templates receive **DTOs**, not entities (check during migration; fix later if any page receives an entity — note it, don't change it in this refactor).

---

## 2. Spring Modulith — keep it

Keep `ModularityTests` (`ApplicationModules.verify()`): it is what stops rule 2 from being broken silently.

With the new layout, Modulith treats sub-packages (`service/`, `dto/`…) as **internal**. Expose the allowed ones explicitly:

```java
// <module>/service/package-info.java
@org.springframework.modulith.NamedInterface("service")
package com.aub.smd.storage.service;
```
```java
// <module>/dto/package-info.java
@org.springframework.modulith.NamedInterface("dto")
package com.aub.smd.storage.dto;
```
```java
// <module>/package-info.java
@org.springframework.modulith.ApplicationModule(
    displayName = "OCR",
    allowedDependencies = { "storage::service", "storage::dto", "sml::service", "sml::dto", "common" }
)
package com.aub.smd.ocr;
```
`common` is an **OPEN** module (`type = ApplicationModule.Type.OPEN`), same as `shared` today.

Only modules that are used by others need the `@NamedInterface` files: **storage**, **sml**.

---

## 3. Decisions to confirm with the leader

The agreed example doesn't show these. The real code needs them. Proposed answers:

| # | Question | Proposal |
|---|---|---|
| D1 | Where do app-wide config/startup classes go (`ClockConfig`, `RequiredSettings`…)? | `common/config/` |
| D2 | Where do module `@Configuration` / `*Properties` go? | `<module>/config/`, only when the module has some |
| D3 | Where do module exceptions go? | `<module>/exception/`, only when needed (like `dao/`) |
| D4 | Rename `RestAuth` → `AuthConfig` to match the agreed name? | Yes (Phase 1) |
| D5 | Rename entities to `*Entity` (`OcrUpload` → `OcrUploadEntity`, `BoUser` → `BoUserEntity`…)? | Yes, but in a **separate phase** (Phase 8) |
| D6 | Rename `ReportExecutor` → `ReportDao` (it calls PG functions = `dao/`)? | Yes |
| D7 | Servlet filters and `@ControllerAdvice` — `controller/`? | Yes: `controller/` = "anything that handles HTTP" |
| D8 | Rename module `rest` → part of `common/connector`? | Yes (it has no business logic) |
| D9 | Move templates `shared/` → `common/`? | Yes, for consistency (Phase 7) |
| D10 | SML DTOs when the scam model arrives: one flat `sml/dto/` with `Ocr*` and `Scam*` prefixes? | Yes, flat with prefixes; split only if > ~15 files |

**Do not start Phase 1 until D1–D10 are answered.** Record the answers in CLAUDE.md §4.

---

## 4. File mapping (current → new)

`(R)` = renamed. Everything else keeps its class name.

### 4.1 `shared` + `rest` → `common`

| Current | New |
|---|---|
| `shared/config/ClockConfig` | `common/config/ClockConfig` |
| `shared/config/RequiredSettings` | `common/config/RequiredSettings` |
| `shared/config/MissingSettingsFailureAnalyzer` | `common/config/MissingSettingsFailureAnalyzer` |
| `rest/api/RestConnector` | `common/connector/RestConnector` |
| `rest/api/RestConnectorFactory` | `common/connector/RestConnectorFactory` |
| `rest/api/RestConnectorSettings` | `common/connector/RestConnectorSettings` |
| `rest/api/RestRequest` | `common/connector/RestRequest` |
| `rest/api/RestResponse` | `common/connector/RestResponse` |
| `rest/api/RestAuth` | `common/connector/AuthConfig` (R) |
| `rest/api/RestAuthException` | `common/connector/RestAuthException` |
| `rest/api/RestTransportException` | `common/connector/RestTransportException` |
| — (new) | `common/exception/GlobalExceptionHandler` — **empty shell only** in this migration (see §6) |

⚠ **`META-INF/spring.factories`** lists `RequiredSettings` and `MissingSettingsFailureAnalyzer` by full class name. **Update it in the same commit**, or the app starts without the settings check and nothing fails loudly.

### 4.2 `storage`

| Current | New |
|---|---|
| `api/ImageValidator` | `storage/service/ImageValidator` |
| `api/ImageStorage` (interface) | `storage/service/ImageStorage` |
| `infra/FileSystemImageStorage` | `storage/service/FileSystemImageStorage` |
| `infra/ImageDimensions` | `storage/service/ImageDimensions` |
| `api/ImageFormat` | `storage/dto/ImageFormat` |
| `api/ImageInfo` | `storage/dto/ImageInfo` |
| `api/InvalidImageException` | `storage/exception/InvalidImageException` |
| `api/StorageException` | `storage/exception/StorageException` |
| `api/StoredFileNotFoundException` | `storage/exception/StoredFileNotFoundException` |
| `config/StorageConfig` | `storage/config/StorageConfig` |
| `config/StorageProperties` | `storage/config/StorageProperties` |

Note: `ocr` uses storage's exceptions → expose `storage/exception` as a `@NamedInterface("exception")` too, and add `storage::exception` to `ocr`'s allowed dependencies.

### 4.3 `sml`

| Current | New |
|---|---|
| `api/SmlClient` | `sml/service/SmlClient` |
| `infra/SmlTokenAuth` | `sml/service/SmlTokenAuth` |
| `infra/SmlResponseMapper` | `sml/service/SmlResponseMapper` |
| `infra/SmlAttempt` | `sml/service/SmlAttempt` |
| `api/OcrRequest` | `sml/dto/OcrRequest` |
| `api/OcrResponse` | `sml/dto/OcrResponse` |
| `api/OcrError` | `sml/dto/OcrError` |
| `api/OcrResult` | `sml/dto/OcrResult` |
| `config/SmlClientConfig` | `sml/config/SmlClientConfig` |
| `config/SmlProperties` | `sml/config/SmlProperties` |

⚠ `SmlAttempt` and `SmlResponseMapper` were `infra` (private). After the move they sit in `service/`, which is now exposed. Make them **package-private** (no `public`) so other modules still can't use them.

### 4.4 `ocr`

| Current | New |
|---|---|
| `web/OcrController` | `ocr/controller/OcrController` |
| `web/OcrUploadLimitAdvice` | `ocr/controller/OcrUploadLimitAdvice` |
| `web/OcrResultView` | `ocr/dto/OcrResultView` |
| `service/OcrService` | `ocr/service/OcrService` |
| `service/OcrFormat` | `ocr/service/OcrFormat` |
| `service/OcrImage` | `ocr/dto/OcrImage` |
| `service/OcrUploadRejectedException` | `ocr/exception/OcrUploadRejectedException` |
| `domain/OcrUpload` | `ocr/model/OcrUpload` → `OcrUploadEntity` (R, Phase 8) |
| `domain/OcrUploadRepository` | `ocr/model/OcrUploadRepository` |
| `domain/OcrStatus` | `ocr/model/OcrStatus` |
| `domain/OcrSource` | `ocr/model/OcrSource` |

### 4.5 `report`

| Current | New |
|---|---|
| `web/ReportController` | `report/controller/ReportController` |
| `service/ReportService` | `report/service/ReportService` |
| `service/ReportCatalog` | `report/service/ReportCatalog` |
| `service/ReportFormat` | `report/service/ReportFormat` |
| `service/ReportDefinition` | `report/dto/ReportDefinition` |
| `service/ReportRequest` | `report/dto/ReportRequest` |
| `service/ReportPage` | `report/dto/ReportPage` |
| `domain/ReportEntity` | `report/model/ReportEntity` |
| `domain/ReportColumnEntity` | `report/model/ReportColumnEntity` |
| `domain/ReportParamEntity` | `report/model/ReportParamEntity` |
| `domain/ReportEntityRepository` | `report/model/ReportEntityRepository` |
| `infra/ReportExecutor` | `report/dao/ReportDao` (R) |
| `infra/ReportUnavailableException` | `report/exception/ReportUnavailableException` |
| `config/ReportProperties` | `report/config/ReportProperties` |

### 4.6 `auth`

| Current | New |
|---|---|
| `config/SecurityConfig` | `auth/config/SecurityConfig` |
| `config/AuthProperties` | `auth/config/AuthProperties` |
| `web/LoginController` | `auth/controller/LoginController` |
| `web/ActivityFilter` | `auth/controller/ActivityFilter` |
| `web/CurrentUserAdvice` | `auth/controller/CurrentUserAdvice` |
| `web/CurrentUser` | `auth/dto/CurrentUser` |
| `service/AdminBootstrap` | `auth/service/AdminBootstrap` |
| `service/BoUserDetailsService` | `auth/service/BoUserDetailsService` |
| `service/BoAuthService` | `auth/service/BoAuthService` |
| `service/SessionExpiryJob` | `auth/service/SessionExpiryJob` |
| `service/AuthSession` | `auth/service/AuthSession` |
| `domain/BoUser`, `BoSession`, `BoActivity`, `BoAuthEvent` | `auth/model/…` → `*Entity` (R, Phase 8) |
| `domain/*Repository` | `auth/model/*Repository` |
| `domain/BoRole`, `BoUserStatus` | `auth/model/…` |
| `domain/ClientInfo` | `auth/dto/ClientInfo` |

### 4.7 `dashboard`, `scam`

| Current | New |
|---|---|
| `dashboard/web/DashboardController` | `dashboard/controller/DashboardController` |
| `scam/web/ScamController` | `scam/controller/ScamController` |

### 4.8 Resources (no Java)

| Item | Action |
|---|---|
| `db/migration/**` | **Do not move or edit.** Flyway already applied V1–V3; checksums must stay identical. |
| `templates/shared/*` | → `templates/common/*` (D9); update every `th:replace` / `th:insert` path |
| `templates/<module>/*` | Unchanged |
| `META-INF/spring.factories` | Update class names (Phase 1) |
| `application.yml` | Check `logging.level.com.aub.smd.*` keys and any class names |

### 4.9 Tests

Test packages mirror the code. Move each test **in the same phase** as the class it tests.
`ModularityTests` and `SmdApplicationTests` stay in the root test package.

---

## 5. Phases (one commit each)

Work on a branch: `git switch -c refactor/module-structure`.

| Phase | Scope | Done when |
|---|---|---|
| 0 | Baseline: `docker compose up -d`, `./gradlew clean test` → record result. Answer D1–D10. | 163 / 0 failed / 4 skipped |
| 1 | `shared` + `rest` → `common` (§4.1), `spring.factories`, `AuthConfig` rename | Tests green, app starts, missing-setting check still stops startup |
| 2 | `storage` (§4.2) + `@NamedInterface` files | Tests green, Modulith verify green |
| 3 | `sml` (§4.3) + package-private internals | Tests green |
| 4 | `ocr` (§4.4) | Tests green, manual OCR upload works |
| 5 | `report` (§4.5), `ReportDao` rename | Tests green, report page works |
| 6 | `auth` (§4.6) | Tests green, login/logout/lockout work |
| 7 | `dashboard`, `scam`, templates `shared` → `common` | All pages render |
| 8 | Entity renames to `*Entity` (D5) | Tests green; JPQL updated (see §6) |
| 9 | Docs: CLAUDE.md §4/§12, `docs/guide/modular-guide.txt`, `docs/context-continue.md` | All three list the same modules and folders |

After **every** phase:
```bash
./gradlew clean test
./gradlew bootRun     # open /login, /ml/ocr, /reports
```

---

## 6. Rules and traps

1. **Move with the IDE's "Move class/package" refactoring or `git mv`**, not copy + delete. Git keeps the file history.
2. **No logic edits.** If something looks wrong, write it in §8 "Follow-ups", don't fix it here.
3. **Search for old package names as text** after each phase — the compiler doesn't check strings:
   ```bash
   grep -rn "com.aub.smd.shared\|com.aub.smd.rest\|\.api\.\|\.infra\.\|\.web\.\|\.domain\." src/
   ```
   Places that hide class names: `spring.factories`, `application.yml`, `@ComponentScan`, `@EntityScan`, test `@Import`, log config.
4. **Entity renames (Phase 8):** renaming `OcrUpload` → `OcrUploadEntity` also changes the JPA **entity name** used in JPQL (`select u from OcrUpload u`).
   Either update every JPQL query, or keep the old name with `@Entity(name = "OcrUpload")`. **Proposal: update the JPQL** — one name everywhere.
   `@Table(name = "ocr_upload")` must stay, so the DB is untouched.
5. **`GlobalExceptionHandler`** is created as an empty shell in Phase 1. Module advices (`OcrUploadLimitAdvice`) stay in their module — they render module pages. Moving error handling into it is a separate task (§8).
6. **Migration version numbers** are global across modules. Next free number: **V4**. Rule: claim it in the team chat before creating the file; first come, first served.
7. **Never move `error.html`** — Spring Boot needs it at the templates root.

---

## 7. Checklist for each moved class

- [ ] Moved with refactoring / `git mv`
- [ ] Package line updated
- [ ] Visibility correct (`public` only if another module or package needs it)
- [ ] Its test moved to the mirrored package
- [ ] No text references to the old package left (`grep`)
- [ ] `./gradlew test` green

---

## 8. Follow-ups (after the migration, separate tasks)

- Move shared error handling into `common/exception/GlobalExceptionHandler`.
- Check that no template receives an entity directly (rule §1-4).
- Apply the same structure to SML (Python) — separate `migrate.md` for SML.
- Decide when `sml/dto/` should split into `ocr/` and `scam/` sub-packages (D10).
- Found during the migration (not changed, rule §6.2):
  - `ocr/dto/OcrResultView` carries `OcrUploadEntity` to the page (rule §1-4) and uses `ocr/service/OcrFormat` (dto → service).
  - `auth/model/*Entity` use `auth/dto/ClientInfo` (model → dto).