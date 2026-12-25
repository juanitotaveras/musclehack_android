# For more details on Proguard, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Required by Gson to create objects from Json.
-keep class com.musclehack.targetedHypertrophyTraining.premium.PagerContents { *; }
-keep class com.musclehack.targetedHypertrophyTraining.premium.PagerContents$Item { *; }

# Preserve source file and line number info for stack traces.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Crashlytics
-keepattributes *Annotation*
-keep public class * extends java.lang.Exception
