package com.myciclo.app.clima

// coordenadas de vina del mar. la app esta pensada para la usuaria en su ciudad,
// asi no hay que pedirle permiso de ubicacion solo para esto.
private const val LAT = -33.0245
private const val LON = -71.5518

// lo que guardamos en el registro. las dos como texto porque el resto de la
// tabla tambien es texto, y vacio significa que no se pudo consultar.
data class Clima(
    val temperatura: String,
    val humedad: String
)

val SIN_CLIMA = Clima("", "")

class ClimaRepository(private val api: ClimaApi = ClimaClient.api) {

    // si no hay internet o la api falla devolvemos vacio, nunca una excepcion:
    // el clima es un dato de apoyo y no puede impedir que se guarde la
    // observacion del dia
    suspend fun obtenerActual(): Clima {
        return try {
            val r = api.obtenerClima(LAT, LON)
            val t = r.current?.temperature_2m
            val h = r.current?.relative_humidity_2m
            if (t == null || h == null) SIN_CLIMA else Clima(formatearTemp(t), h.toString())
        } catch (_: Exception) {
            SIN_CLIMA
        }
    }

    companion object {
        // un decimal, con punto, para que no dependa del idioma del telefono
        fun formatearTemp(valor: Double): String =
            String.format(java.util.Locale.US, "%.1f", valor)

        // texto listo para mostrar; vacio si no alcanzamos a consultar la api
        fun describir(temperatura: String, humedad: String): String = when {
            temperatura.isBlank() && humedad.isBlank() -> ""
            humedad.isBlank() -> "$temperatura °C"
            temperatura.isBlank() -> "$humedad % de humedad"
            else -> "$temperatura °C  ·  $humedad % de humedad"
        }
    }
}
