# Keep kotlinx.serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.hectorzaga.personaltrove.data.**$$serializer { *; }
-keepclassmembers class com.hectorzaga.personaltrove.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.hectorzaga.personaltrove.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
