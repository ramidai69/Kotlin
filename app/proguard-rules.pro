-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class com.cbe.cbebirrtransfer.kotlin.CbeBirrApp { *; }
-keep class com.cbe.cbebirrtransfer.kotlin.MainActivity { *; }
-keep class com.cbe.cbebirrtransfer.kotlin.nativebridge.** { *; }
-keepclassmembers class com.cbe.cbebirrtransfer.kotlin.nativebridge.UssdAccessibilityService$Listener { *; }
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# OkHttp optional TLS providers
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
