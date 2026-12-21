# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Preserve core entry points and IME service
-keep class com.magway.keyboard.MagwayKeyboardApp { *; }
-keep class com.magway.keyboard.MainActivity { *; }
-keep class com.magway.keyboard.keyboard.MagwayInputMethodService { *; }

# Preserve Room database, entities, and DAOs
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class com.magway.keyboard.data.** { *; }
-keep @androidx.room.Dao interface com.magway.keyboard.data.** { *; }

# Preserve DataStore protobuf / preferences helpers
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Preserve line numbers for readable crash reports when minification is enabled
-keepattributes SourceFile,LineNumberTable
