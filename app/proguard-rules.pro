# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Compose - keep composable functions and related metadata
-keep class androidx.compose.** { *; }
-keep interface androidx.compose.** { *; }
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}
-keep class androidx.compose.ui.platform.ViewCompositionStrategy { *; }

# Compose runtime - keep snapshot and state APIs
-keep class androidx.compose.runtime.** { *; }
-keep interface androidx.compose.runtime.** { *; }

# Compose Material3
-keep class androidx.compose.material3.** { *; }
-keep interface androidx.compose.material3.** { *; }

# Firebase
-keep class com.google.firebase.** { *; }
-keep interface com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keep interface com.google.android.gms.** { *; }

# Firebase Auth
-keep class com.google.firebase.auth.** { *; }
-keep interface com.google.firebase.auth.** { *; }

# Firebase Firestore
-keep class com.google.firebase.firestore.** { *; }
-keep interface com.google.firebase.firestore.** { *; }

# Gson (used by Firestore for serialization)
-keep class com.google.gson.** { *; }

# Kotlin coroutines
-keep class kotlinx.coroutines.** { *; }
-keep interface kotlinx.coroutines.** { *; }

# AndroidX
-keep class androidx.** { *; }
-keep interface androidx.** { *; }

# WebView security - keep WebViewClient and WebChromeClient
-keep class android.webkit.WebViewClient { *; }
-keep class android.webkit.WebChromeClient { *; }
-keep class android.webkit.WebSettings { *; }

# Keep R class
-keep class com.example.R { *; }
-keep class com.example.R$* { *; }

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Preserve line numbers for crash reporting
-keepattributes SourceFile,LineNumberTable

# Keep app entry points
-keep class com.example.MainActivity { *; }

# Keep model classes for Firestore serialization
-keep class com.example.data.model.** { *; }
-keep class com.example.data.templates.** { *; }

# Keep ViewModels
-keep class com.example.ui.viewmodel.** { *; }

# Keep Repository
-keep class com.example.data.repository.** { *; }
