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
# --- release shrinking keeps (no obfuscation; these survive minification) ---
-dontobfuscate
-dontwarn

# JS engine bridge: kotlin-reflect reads @JSDocs annotations at runtime
-keepclassmembers class com.tsutsen.platformplayer.api.media.platforms.js.JSClient {
    @com.tsutsen.platformplayer.api.media.platforms.js.JSDocs <methods>;
}
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# WebView JS interfaces
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# kotlinx-serialization plugin generates its own keeps for @Serializable;
# keep serializers reachable via reflection just in case
-keep class kotlinx.serialization.** { *; }
# The reified encode/decode helpers look generated serializers up
# reflectively. R8 stripped the (private) theme-export envelope's serializer
# in release ("Serializer for class 'ThemeTransferEnvelope' is not found"),
# so keep every generated serializer + Companion field reachable.
-keep class **$$serializer { *; }
-keepclassmembers class ** {
    public static ** Companion;
}

# Javet V8: called via JNI/reflection from native — R8 must not strip or rename
-keep class com.caoccao.javet.** { *; }
-dontwarn com.caoccao.javet.**

# Javet injects @V8Function/@V8Function-called members reflectively from JS —
# R8 must keep every annotated member on every class, not just javet's own.
-keepclassmembers class * {
    @com.caoccao.javet.annotations.V8Function <methods>;
    @com.caoccao.javet.annotations.V8Getter <methods>;
    @com.caoccao.javet.annotations.V8Setter <methods>;
}
-keepclasseswithmembers class * {
    @com.caoccao.javet.annotations.V8Function <methods>;
}
# App-side bridge packages are bound into the JS global object by name
-keep class com.tsutsen.platformplayer.engine.** { *; }
-keep class com.tsutsen.platformplayer.api.media.platforms.js.** { *; }

# protobuf-lite runtime builds its schema by reflecting over the generated
# message classes' declared fields (MessageSchema.reflectField ->
# Class.getDeclaredField). R8 can't see those reflective reads and stripped
# the fields, so playback died with
#   NoSuchFieldException: No field deviceMake_ ... sabr.proto.ClientInfo
#   -> ExoPlaybackException "Unexpected runtime error"
-keep class * extends com.google.protobuf.GeneratedMessageLite { *; }
-keep class * extends com.google.protobuf.GeneratedMessageLite$Builder { *; }
-keep class com.google.protobuf.** { *; }
# SABR innertube protos (generated into build/ from app/src/main/proto/sabr)
-keep class com.tsutsen.platformplayer.sabr.proto.** { *; }

# Room: generated database implementations are loaded reflectively by name
# (Class.forName(cls.name + "_Impl") in RoomDatabase$Builder.build) — without
# a keep rule R8 strips them and every Room DB outside the Hilt graph fails
# to open at runtime ("Cannot find implementation for ...$DB"). Seen live:
# DBSubscriptionCache$DB_Impl missing -> "All subs" feed permanently empty.
-keep class com.tsutsen.platformplayer.stores.db.types.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
