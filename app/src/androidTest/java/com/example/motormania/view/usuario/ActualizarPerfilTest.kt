package com.example.motormania.view.usuario

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.motormania.model.UsuarioUiState
import com.example.motormania.viewmodel.UsuarioViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ActualizarPerfilTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var viewModel: UsuarioViewModel
    private lateinit var mockNavController: NavHostController
    private lateinit var estadoFlow: MutableStateFlow<UsuarioUiState>

    @Before
    fun setUp() {
        mockNavController = mockk(relaxed = true)
        viewModel = mockk(relaxed = true)
        estadoFlow = MutableStateFlow(UsuarioUiState())

        every { viewModel.estado } returns estadoFlow
        every { viewModel.validarFormulario() } returns true
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun setContent() {
        composeRule.setContent {
            ActualizarPerfil(
                navController = mockNavController,
                viewModel = viewModel
            )
        }
    }

    @Test
    fun muestraElTituloDelScaffold() {
        setContent()
        composeRule.onNodeWithText("MotorMania - Perfil").assertIsDisplayed()
    }

    @Test
    fun muestraElTituloDelFormulario() {
        setContent()

        composeRule.onAllNodesWithText("Actualizar Perfil").assertCountEquals(2)
    }

    @Test
    fun muestraLosCamposDelFormulario() {
        setContent()
        composeRule.onNodeWithText("Nombre:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Apellido:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Nickname:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Fecha Nacimiento (ej: dd/mm/yyyy):").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Correo (no editable):").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Clave:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Dirección:").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun muestraElCheckboxDePromociones() {
        setContent()
        composeRule.onNodeWithText("¿Quieres que te mandemos promociones?")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraElBotonActualizarPerfil() {
        setContent()

        composeRule.onAllNodesWithText("Actualizar Perfil").assertCountEquals(2)
    }

    @Test
    fun muestraElItemDeNavegacionVolver() {
        setContent()
        composeRule.onNodeWithText("Volver").assertIsDisplayed()
    }

    @Test
    fun elCampoCorreoEstaVisibleYMarcadoComoNoEditable() {
        setContent()

        composeRule.onNodeWithText("Correo (no editable):")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun escribirEnNombreLlamaAOnNombreChange() {
        setContent()
        composeRule.onNodeWithText("Nombre:").performTextInput("Juan")
        verify { viewModel.onNombreChange("Juan") }
    }

    @Test
    fun escribirEnApellidoLlamaAOnApellidoChange() {
        setContent()
        composeRule.onNodeWithText("Apellido:").performScrollTo().performTextInput("Pérez")
        verify { viewModel.onApellidoChange("Pérez") }
    }

    @Test
    fun escribirEnNicknameLlamaAOnNicknameChange() {
        setContent()
        composeRule.onNodeWithText("Nickname:").performScrollTo().performTextInput("juanp")
        verify { viewModel.onNicknameChange("juanp") }
    }

    @Test
    fun escribirEnFechaNacimientoLlamaAOnFechaNacimientoChange() {
        setContent()
        composeRule.onNodeWithText("Fecha Nacimiento (ej: dd/mm/yyyy):")
            .performScrollTo()
            .performTextInput("01/01/1990")
        verify { viewModel.onFechaNacimientoChange("01/01/1990") }
    }

    @Test
    fun escribirEnClaveLlamaAOnClaveChange() {
        setContent()
        composeRule.onNodeWithText("Clave:").performScrollTo().performTextInput("123456")
        verify { viewModel.onClaveChange("123456") }
    }

    @Test
    fun escribirEnDireccionLlamaAOnDireccionChange() {
        setContent()
        composeRule.onNodeWithText("Dirección:").performScrollTo().performTextInput("Av. Siempre Viva 123")
        verify { viewModel.onDireccionChange("Av. Siempre Viva 123") }
    }

    @Test
    fun clicEnCheckboxLlamaAOnPromociones() {
        setContent()
        composeRule.onNode(isToggleable())
            .performScrollTo()
            .performClick()
        verify { viewModel.onPromociones(any()) }
    }

    @Test
    fun clicEnActualizarPerfilConFormularioValidoLlamaAActualizarUsuario() {
        every { viewModel.validarFormulario() } returns true
        setContent()

        composeRule.onNode(hasText("Actualizar Perfil") and hasClickAction())
            .performScrollTo()
            .performClick()

        verify { viewModel.validarFormulario() }
        verify { viewModel.actualizarUsuario() }
    }

    @Test
    fun clicEnActualizarPerfilConFormularioInvalidoNoLlamaAActualizarUsuario() {
        every { viewModel.validarFormulario() } returns false
        setContent()

        composeRule.onNode(hasText("Actualizar Perfil") and hasClickAction())
            .performScrollTo()
            .performClick()

        verify { viewModel.validarFormulario() }
        verify(exactly = 0) { viewModel.actualizarUsuario() }
    }

    @Test
    fun muestraAlertaDePerfilActualizadoCuandoGuardadoExitosamenteEsTrue() {
        estadoFlow.value = UsuarioUiState(guardadoExitosamente = true)
        setContent()

        composeRule.onNodeWithText("¡Perfil actualizado!").assertIsDisplayed()
        composeRule.onNodeWithText("El perfil se ha actualizado exitosamente.").assertIsDisplayed()
    }

    @Test
    fun clicEnAceptarDeAlertaPerfilActualizadoNavegaYResetea() {
        estadoFlow.value = UsuarioUiState(guardadoExitosamente = true)
        setContent()

        composeRule.onNodeWithText("Aceptar").performClick()

        verify { viewModel.onUpdateGuardadoExitoso(false) }
        verify { mockNavController.navigate("inicio") }
        verify { viewModel.limpiarCampos() }
    }

    @Test
    fun noMuestraAlertaDePerfilActualizadoCuandoGuardadoExitosamenteEsFalse() {
        estadoFlow.value = UsuarioUiState(guardadoExitosamente = false)
        setContent()

        composeRule.onAllNodesWithText("¡Perfil actualizado!").assertCountEquals(0)
    }

    @Test
    fun clicEnIconoHomeNavegaAInicio() {
        setContent()

        composeRule.onNodeWithContentDescription("Inicio").performClick()

        verify {
            mockNavController.navigate("inicio", any<NavOptionsBuilder.() -> Unit>())
        }
    }

    @Test
    fun clicEnIconoCerrarSesionNavegaAInicioSesion() {
        setContent()

        composeRule.onNodeWithContentDescription("Cerrar sesión").performClick()

        verify {
            mockNavController.navigate("inicio-sesion", any<NavOptionsBuilder.() -> Unit>())
        }
    }

    @Test
    fun clicEnVolverNavegaAInicio() {
        setContent()
        composeRule.onNodeWithText("Volver").performClick()
        verify { mockNavController.navigate("inicio") }
    }

    @Test
    fun alEntrarLlamaACargarDesdeSesion() {
        setContent()
        verify { viewModel.cargarDesdeSesion() }
    }
}