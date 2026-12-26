# OrbDock R8 / ProGuard optimization rules for lightweight & crash-free release APKs

-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod

# Reflection-safe keeps for Android components & dynamic Dark theme activities
-keep class com.farmerbb.taskbar.activity.** { *; }
-keep class com.farmerbb.taskbar.service.** { *; }
-keep class com.farmerbb.taskbar.receiver.** { *; }
-keep class com.farmerbb.taskbar.backup.** { *; }
-keep class com.farmerbb.taskbar.fragment.** { *; }
-keep class com.farmerbb.taskbar.widget.** { *; }
-keep class com.farmerbb.taskbar.helper.** { *; }
-keep class com.farmerbb.taskbar.ui.** { *; }

# Keep Serializable models intact for Intent/Bundle & backup serialization
-keepnames class com.farmerbb.taskbar.util.** implements java.io.Serializable
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Keep R fields looked up dynamically via reflection (U.getDefaultPrefResID, IconPack, TaskbarController)
-keep class **.R$string
-keepclassmembers class **.R$bool {
    <fields>;
}
-keepclassmembers class **.R$integer {
    <fields>;
}
-keepclassmembers class **.R$drawable {
    <fields>;
}

# Third-party libraries using reflection / JNI / AIDL
-keep class com.mikepenz.iconics.** { *; }
-keep class com.mikepenz.foundation_typeface_library.** { *; }
-keep class rikka.shizuku.** { *; }
-keep class moe.banana.** { *; }
-keep class org.lsposed.hiddenapibypass.** { *; }
-keep class com.twofortyfouram.** { *; }

-dontwarn java.lang.invoke.*
-dontwarn org.lsposed.hiddenapibypass.**
-dontwarn rikka.shizuku.**
-dontwarn sun.misc.Unsafe
-dontwarn dalvik.system.VMRuntime
-dontwarn org.junit.**
