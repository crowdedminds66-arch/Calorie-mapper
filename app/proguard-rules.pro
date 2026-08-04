-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.caloriemapper.data.model.** { *; }
-dontwarn kotlinx.serialization.**
