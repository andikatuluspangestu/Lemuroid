# MIDlets are loaded at runtime and call the MIDP API by name.
-keep class javax.microedition.** { *; }
-keep class com.swordfish.lemuroid.j2me.** { *; }
-dontwarn com.android.tools.r8.**
# D8 finds parts of itself by name (service providers), so it cannot be shrunk or renamed.
-keep class com.android.tools.r8.** { *; }
