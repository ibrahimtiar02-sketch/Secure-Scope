# Secure Scope Phase 1 ProGuard rules
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class com.securescope.core.database.entity.** { *; }
-keep class com.securescope.domain.models.** { *; }
