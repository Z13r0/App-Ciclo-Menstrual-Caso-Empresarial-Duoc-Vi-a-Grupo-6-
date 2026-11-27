package com.myciclo.app.clima

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// api externa open-meteo: entrega el clima actual sin pedir clave ni registro.
// la usamos porque el manual de EVA dice que la muestra tiene que secarse por
// completo antes de mirarla, y la temperatura y la humedad del ambiente cambian
// cuanto demora en secar y que tan marcado sale el helecho. guardar esos dos
// datos junto a la observacion explica despues por que un patron salio mas o
// menos nitido.

// solo pedimos los dos campos que usamos, para que la respuesta sea chica
data class ClimaActual(
    val temperature_2m: Double?,
    val relative_humidity_2m: Int?
)

data class ClimaRespuesta(
    val current: ClimaActual?
)

interface ClimaApi {
    @GET("v1/forecast")
    suspend fun obtenerClima(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") campos: String = "temperature_2m,relative_humidity_2m",
        @Query("timezone") zona: String = "America/Santiago"
    ): ClimaRespuesta
}

object ClimaClient {
    private const val BASE_URL = "https://api.open-meteo.com/"

    val api: ClimaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClimaApi::class.java)
    }
}
