-repackageclasses ''
-allowaccessmodification

# Diakses lewat refleksi (getField), Gson, atau Kryo.
-keep class * extends io.nekohasekai.sagernet.fmt.AbstractBean { *; }
-keep class io.nekohasekai.sagernet.fmt.AbstractBean { *; }
-keep class moe.matsuri.nb4a.SingBoxOptions { *; }
-keep class moe.matsuri.nb4a.SingBoxOptions$* { *; }
-keep class * extends moe.matsuri.nb4a.SingBoxOptions$SingBoxOption { *; }
-keep class io.nekohasekai.sagernet.fmt.v2ray.VmessQRCode { *; }
-keep class io.nekohasekai.sagernet.fmt.ConnectionOptions { *; }
-keepclassmembers class * implements android.os.Parcelable { public static ** CREATOR; }
# JNI: dicari dengan nama dari kode C.
-keepclasseswithmembers class * { native <methods>; }
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# Clean Kotlin
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    static void checkParameterIsNotNull(java.lang.Object, java.lang.String);
    static void checkExpressionValueIsNotNull(java.lang.Object, java.lang.String);
    static void checkNotNullExpressionValue(java.lang.Object, java.lang.String);
    static void checkReturnedValueIsNotNull(java.lang.Object, java.lang.String, java.lang.String);
    static void checkReturnedValueIsNotNull(java.lang.Object, java.lang.String);
    static void checkFieldIsNotNull(java.lang.Object, java.lang.String, java.lang.String);
    static void checkFieldIsNotNull(java.lang.Object, java.lang.String);
    static void checkNotNull(java.lang.Object);
    static void checkNotNull(java.lang.Object, java.lang.String);
    static void checkNotNullParameter(java.lang.Object, java.lang.String);
    static void throwUninitializedPropertyAccessException(java.lang.String);
}

# ini4j
-keep public class org.ini4j.spi.** { <init>(); }

# SnakeYaml
-keep class org.yaml.snakeyaml.** { *; }

-dontobfuscate
-keepattributes SourceFile

-dontwarn java.beans.BeanInfo
-dontwarn java.beans.FeatureDescriptor
-dontwarn java.beans.IntrospectionException
-dontwarn java.beans.Introspector
-dontwarn java.beans.PropertyDescriptor
-dontwarn java.beans.Transient
-dontwarn java.beans.VetoableChangeListener
-dontwarn java.beans.VetoableChangeSupport
-dontwarn org.apache.harmony.xnet.provider.jsse.SSLParametersImpl
-dontwarn org.bouncycastle.jce.provider.BouncyCastleProvider
-dontwarn org.bouncycastle.jsse.BCSSLParameters
-dontwarn org.bouncycastle.jsse.BCSSLSocket
-dontwarn org.bouncycastle.jsse.provider.BouncyCastleJsseProvider
-dontwarn org.openjsse.javax.net.ssl.SSLParameters
-dontwarn org.openjsse.javax.net.ssl.SSLSocket
-dontwarn org.openjsse.net.ssl.OpenJSSE
-dontwarn java.beans.PropertyVetoException

-keep class io.nekohasekai.sagernet.update.CoreState { *; }
