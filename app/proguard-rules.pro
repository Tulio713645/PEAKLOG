# Add project specific ProGuard rules here.

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Manter todas as classes de entidades
-keep class com.peaklog.app.data.local.entity.** { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.**

# Jetpack Compose
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }
-keep class androidx.compose.runtime.** { *; }

# Kotlin Metadata
-keep class kotlin.Metadata { *; }

# StateFlow e Flow
-keepclassmembers class kotlinx.coroutines.flow.StateFlow {
    public *;
}

# ViewModels
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Keep annotations
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions

# Remove logs em release
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}
