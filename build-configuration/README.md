# Build Configuration Notes

- **Physical Gradle Modules:** `:app` only for Phase 1. Logical layers (`app/`, `core/`, `domain/`) are strictly separated by package boundaries. Physical Gradle modules will be introduced in later phases only when justified by implementation requirements.
- **No Unnecessary Dependencies:** Uses only maintained AndroidX, Kotlin Coroutines, Compose BOM, Room, DataStore, DocumentFile, and JUnit. No Hilt, no Retrofit, no OkHttp, no native libraries, and no INTERNET permission in Phase 1.
- **Offline-First & Read-Only:** Android Storage Access Framework (SAF) is used exclusively for user-selected read-only project access.
