# Keep Media3 / ExoPlayer classes intact if minification is ever enabled
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Keep Credential Manager / Google ID classes intact if minification is ever enabled
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
