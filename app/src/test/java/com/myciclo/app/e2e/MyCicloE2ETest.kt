package com.myciclo.app.e2e

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.myciclo.app.MainActivity
import com.myciclo.app.data.AppDatabase
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Pruebas E2E (Critical User Journeys) con Robolectric + Compose UI Test.
 * Verifican el flujo completo desde AuthScreen hasta Registro EVA, Bitácora, Calendario y Carrusel de Guías.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class MyCicloE2ETest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    private val cleanupRule = object : ExternalResource() {
        override fun before() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            AppDatabase.reiniciarParaPruebas()
            context.getSharedPreferences("myciclo_prefs", Context.MODE_PRIVATE).edit().clear().commit()
            context.getSharedPreferences("secure_auth_session", Context.MODE_PRIVATE).edit().clear().commit()
            context.deleteDatabase("myciclo.db")
        }

        override fun after() {
            AppDatabase.reiniciarParaPruebas()
        }
    }

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(cleanupRule).around(composeRule)

    @Test
    fun cuj_accesoLocal_navegacionCompleta_yCarruselDeGuias() {
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("auth_mode_segmented").fetchSemanticsNodes().isNotEmpty()
        }

        // 1. Pantalla de inicio de sesión moderna
        composeRule.onNodeWithTag("auth_mode_segmented").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_email_input").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_password_input").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_local_mode_button").performScrollTo().assertIsDisplayed()

        // 2. Entrar en modo privado local
        composeRule.onNodeWithTag("auth_local_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // 3. Verificar pestañas de navegación principal y vista inicial Mi Ciclo
        composeRule.onNodeWithTag("nav_ciclo").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_bitacora").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_aprende").assertIsDisplayed()
        composeRule.onNodeWithText("Mi Ciclo").assertIsDisplayed()

        // 4. Ir a Aprende y verificar carrusel de guía rápida + carrusel FAQ + buscador
        composeRule.onNodeWithTag("nav_aprende").performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("guia_pasos_carousel").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("guia_pasos_carousel").assertIsDisplayed()
        composeRule.onNodeWithText("Paso 1 de 4").assertIsDisplayed()
        composeRule.onNodeWithText("Toma la muestra").assertIsDisplayed()
        composeRule.onNodeWithTag("faq_carousel").assertIsDisplayed()

        // 5. Buscar en el catálogo de guías
        composeRule.onNodeWithTag("guias_search_input").performScrollTo().performTextInput("anticonceptivo")
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("¿EVA es un método anticonceptivo?").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("¿EVA es un método anticonceptivo?")[0].assertIsDisplayed()
    }

    @Test
    fun cuj_registrarObservacionDesdeFab_verificarEnBitacoraYCalendario() {
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("auth_local_mode_button").fetchSemanticsNodes().isNotEmpty()
        }

        // Entrar en modo local
        composeRule.onNodeWithTag("auth_local_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Abrir hoja modal de registro desde el FAB
        composeRule.onNodeWithTag("fab_nuevo_registro").performClick()
        composeRule.waitForIdle()

        // Seleccionar patrón EVA Alto y escribir nota dentro del ModalBottomSheet
        composeRule.onNodeWithTag("nivel_alto_card")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNodeWithTag("sheet_notas_input")
            .performScrollTo()
            .performTextInput("Helecho definido E2E")
        composeRule.onNodeWithTag("sheet_guardar_button")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("sheet_guardar_button").fetchSemanticsNodes().isEmpty()
        }

        // Ir a Bitácora y verificar que la observación persistió en Room
        composeRule.onNodeWithTag("nav_bitacora").performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Helecho definido E2E").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Helecho definido E2E").assertIsDisplayed()

        // Volver a Mi Ciclo y verificar cálculo del día del ciclo + botón de exportar resumen
        composeRule.onNodeWithTag("nav_ciclo").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Mi Ciclo").assertIsDisplayed()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Día 1 del ciclo").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("cycle_day_title").assertIsDisplayed()
        composeRule.onNodeWithTag("cycle_day_title").assertTextEquals("Día 1 del ciclo")
        composeRule.onNodeWithTag("export_cycle_summary_button").assertIsDisplayed()
    }

    @Test
    fun cuj_ajustesNotificaciones_yCambioACuentaDesdeModoLocal() {
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("auth_local_mode_button").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("auth_local_mode_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Ir a Ajustes desde el ícono superior
        composeRule.onNodeWithTag("nav_ajustes_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Ajustes").assertIsDisplayed()
        composeRule.onNodeWithText("Recordatorio Diario EVA").assertIsDisplayed()
        composeRule.onNodeWithText("Cuenta y privacidad").assertIsDisplayed()

        // Volver a la pantalla de autenticación desde Cuenta y privacidad
        composeRule.onNodeWithText("Ir a Inicio de sesión / Crear cuenta")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("auth_mode_segmented").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("auth_mode_segmented").assertIsDisplayed()
    }

    @Test
    fun cuj_validacionDominiosCorreo_enAuthScreen() {
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("auth_email_input").fetchSemanticsNodes().isNotEmpty()
        }

        // Correo con dominio no permitido muestra error inmediatamente y bloquea el envío
        composeRule.onNodeWithTag("auth_email_input").performTextInput("usuaria@yahoo.com")
        composeRule.onNodeWithTag("auth_password_input").performTextInput("ClaveSegura123")
        composeRule.onNodeWithTag("auth_submit_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("auth_status_banner").assertIsDisplayed()
        composeRule.onAllNodesWithText(
            "Solo se permiten correos @gmail.com, @outlook.com, @hotmail.com o @duocuc.cl."
        )[0].assertIsDisplayed()
    }
}
