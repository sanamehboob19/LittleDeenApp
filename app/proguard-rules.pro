
# ==========================================
# DEENTUBE KIDS - R8 / PROGUARD RULES
# ==========================================

# Keep source line information for crash reports
-keepattributes SourceFile,LineNumberTable

# Keep runtime annotations and generic signatures
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses,EnclosingMethod

# ==========================================
# YOUTUBE PLAYER
# ==========================================

# Keep JavaScript interface methods used by WebView
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Preserve WebView JavaScript bridge annotations
-keepattributes JavascriptInterface

# ==========================================
# FIREBASE CLOUD MESSAGING
# ==========================================

# Preserve your custom Firebase messaging service
# Replace with your actual package and class name
-keep class YOUR.PACKAGE.NAME.YourFirebaseMessagingService {
    public <init>();
}

# ==========================================
# GSON / REFLECTION
# ==========================================

# Keep fields annotated with Gson serialization annotations
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# ==========================================
# ROOM DATABASE
# ==========================================

# Room generates implementation classes.
# Its library consumer rules should handle required preservation.

# ==========================================
# HILT / DAGGER
# ==========================================

# Hilt and Dagger provide their own consumer rules.

# ==========================================
# END
# ==========================================
