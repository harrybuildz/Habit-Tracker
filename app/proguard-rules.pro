# ── Room ──────────────────────────────────────────────────────────────────────
# Keep entities, DAOs, and the database class. Room's annotation processing
# happens at compile time via KSP, but the generated implementation classes
# reference these types by name at runtime.
-keep class com.habittracker.app.data.local.** { *; }

# ── Domain model ──────────────────────────────────────────────────────────────
# Keep all fields so the class is safe to serialize (Gson/Moshi/kotlinx) when
# a remote backend is added later, without requiring a ProGuard update.
-keep class com.habittracker.app.data.model.** { *; }

# ── Repository implementations ────────────────────────────────────────────────
# Hilt resolves bindings by type at runtime; stripping implementation classes
# would cause DI failures.
-keep class com.habittracker.app.data.repository.** { *; }

# ── Hilt & Dagger ─────────────────────────────────────────────────────────────
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# ── Kotlin coroutines ─────────────────────────────────────────────────────────
# R8 can incorrectly remove coroutine state-machine classes.
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}

# ── Strip verbose logging from release builds ─────────────────────────────────
# Removes debug/verbose/info Log calls at the bytecode level; their string
# arguments are also removed, preventing accidental log leakage in production.
-assumenosideeffects class android.util.Log {
    public static int  d(...);
    public static int  v(...);
    public static int  i(...);
}
