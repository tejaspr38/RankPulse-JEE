# Room & Kotlin Serialization
-keep class com.vajrajee.app.data.local.entity.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
