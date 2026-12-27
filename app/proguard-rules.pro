# Kotlinx Serialization
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.northfield.depositlens.**$$serializer { *; }
-keepclassmembers class com.northfield.depositlens.** { *** Companion; }
-keepclasseswithmembers class com.northfield.depositlens.** { kotlinx.serialization.KSerializer serializer(...); }

# Room
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Google Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# AndroidX Credentials & Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class com.google.android.gms.auth.api.** { *; }

# Firebase AI Logic & Firestore DTOs
-keep class com.google.firebase.ai.** { *; }
-keep class com.northfield.depositlens.data.sync.** { *; }

# Glance AppWidget
-keep class com.northfield.depositlens.widget.** { *; }
