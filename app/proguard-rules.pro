# OrbDock R8 / ProGuard optimization rules for lightweight release APKs

-keepattributes LineNumberTable,SourceFile

-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
}

-dontwarn java.lang.invoke.*
-dontwarn org.lsposed.hiddenapibypass.**
-dontwarn rikka.shizuku.**

-keep class **.R$string
-keepclassmembers class **.R$bool {
    <fields>;
}
-keepclassmembers class **.R$integer {
    <fields>;
}

# Keep OrbDock preference fragments & activities instantiated via reflection
-keep class com.farmerbb.taskbar.fragment.** { *; }
-keep class com.farmerbb.taskbar.activity.ModularPopupActivity { *; }
-keep class com.farmerbb.taskbar.activity.SolutionDialogActivity { *; }
-keep class com.farmerbb.taskbar.helper.LanguageHelper { *; }
-keep class com.farmerbb.taskbar.helper.FontSizeHelper { *; }
-keep class com.farmerbb.taskbar.helper.ModularToolsHelper { *; }
-keep class com.farmerbb.taskbar.helper.SolutionHelper { *; }
-keep class com.farmerbb.taskbar.widget.AssistiveStudioPreview { *; }
