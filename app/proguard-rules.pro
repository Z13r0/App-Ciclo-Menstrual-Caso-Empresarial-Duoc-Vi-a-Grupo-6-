# Reglas ProGuard / R8 para release de myCiclo

# Mantener modelos de Gson / Retrofit (AuthApi, ContenidoApi, SupabaseApi, ClimaApi)
# si se obfuscan los nombres de los campos, gson no encuentra las claves del
# json y deja todo en null sin avisar
-keepclassmembers class com.myciclo.app.auth.** { *; }
-keepclassmembers class com.myciclo.app.contenido.** { *; }
-keepclassmembers class com.myciclo.app.clima.** { *; }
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
