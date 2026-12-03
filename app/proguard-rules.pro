# Reglas ProGuard / R8 para release de myCiclo

# Mantener modelos de Gson / Retrofit (AuthApi, ContenidoApi, SupabaseApi)
-keepclassmembers class com.myciclo.app.auth.** { *; }
-keepclassmembers class com.myciclo.app.contenido.** { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# Retrofit / OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
