# Secure Scope — Phase 1 Architecture

- **Version:** 1.0.0 – Foundation Specification
- **Principle:** Evidence Before Claims.
- **Physical Gradle Module:** `:app` (single module with strict package boundaries: `app/`, `core/`, `domain/`).
- **Offline-First & Zero Network:** No `INTERNET` permission in `AndroidManifest.xml` during Phase 1.
- **Read-Only SAF Access:** Projects are selected strictly via Android Storage Access Framework (`OpenDocumentTree` / `OpenDocument`). Only read permissions are requested; `ReadOnlyGuard` blocks non-`r` modes and non-`content://` schemes.
- **No Fake Scanners:** `AppContainer.registeredScanners` is intentionally empty in Phase 1. `AuditEngineCoordinator` returns `ScannerExecutionStatus.NOT_RUN` when invoked.
- **Schema Export & Migration Readiness:** Room database `secure_scope_local.db` is at version `1` with `exportSchema = true` and `MIGRATIONS` hook prepared for future non-destructive upgrades.
- **Privacy:** `allowBackup="false"`, database/sharedpref/file excluded from cloud backup and device transfer, and `SecureLogger` redacts secrets and optional paths.
