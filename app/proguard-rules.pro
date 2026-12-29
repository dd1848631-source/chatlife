# Keep rules for ChatVibe Release builds (safe even if isMinifyEnabled is turned on later)

# Preserve ZegoCloud SDK classes & native callbacks
-keep class **.zego.** { *; }
-keep class im.zego.** { *; }
-dontwarn im.zego.**

# Preserve kotlinx.serialization metadata & generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keep,includedescriptorclasses class com.example.**$$serializer { *; }
-keepclassmembers class com.example.** {
    *** Companion;
}

# Preserve Room database & entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Preserve AndroidX Media3 / ExoPlayer classes referenced via reflection
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Keep BuildConfig fields
-keep class com.example.BuildConfig { *; }

# Keep source file and line numbers for readable crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
