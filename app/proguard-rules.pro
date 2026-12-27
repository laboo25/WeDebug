# WeDebug ProGuard / R8 configuration
# Note: WeDebug uses evaluateJavascript + tagged console.debug bridges
# (zero addJavascriptInterface exposure) and no reflection-based JSON libraries.

# Preserve clean line numbers for crash reports without exposing local source paths.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep WebView / WebChromeClient callbacks safe under aggressive optimization.
-keepclassmembers class * extends android.webkit.WebViewClient {
    public *;
}
-keepclassmembers class * extends android.webkit.WebChromeClient {
    public *;
}
