# 保持默认配置，如需混淆请在此补充规则
# Retrofit / Gson 模型保留
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.mentalhealth.app.model.** { *; }
-keep class com.mentalhealth.app.network.** { *; }
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-dontwarn org.jetbrains.annotations.**
