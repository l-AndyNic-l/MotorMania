package com.example.motormania.view.login

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.motormania.model.UsuarioErrores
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
class RegistroScreenTest {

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
            RegistroScreen(navController = mockNavController, viewModel = viewModel)
        }
    }

    @Test
    fun muestraElTituloDeLaPantalla() {
        setContent()
        composeRule.onNodeWithText("Registro Usuario").assertIsDisplayed()
    }

    @Test
    fun muestraTodosLosCamposDelFormulario() {
        setContent()
        composeRule.onNodeWithText("Nombre:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Apellido:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Nickname:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Fecha Nacimiento (ej: dd/mm/yyyy):").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Correo:").performScrollTo().assertIsDisplayed()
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
    fun muestraElBotonRegistrar() {
        setContent()
        composeRule.onNodeWithText("Registrar")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraElBotonIniciaSesion() {
        setContent()
        composeRule.onNodeWithText("Inicia Sesión")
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
        composeRule.onNodeWithText("Apellido:").performTextInput("Pérez")
        verify { viewModel.onApellidoChange("Pérez") }
    }

    @Test
    fun escribirEnNicknameLlamaAOnNicknameChange() {
        setContent()
        composeRule.onNodeWithText("Nickname:").performTextInput("juanp")
        verify { viewModel.onNicknameChange("juanp") }
    }

    @Test
    fun escribirEnCorreoLlamaAOnCorreoChange() {
        setContent()
        composeRule.onNodeWithText("Correo:").performTextInput("juan@motormania.com")
        verify { viewModel.onCorreoChange("juan@motormania.com") }
    }

    @Test
    fun escribirEnClaveLlamaAOnClaveChange() {
        setContent()
        composeRule.onNodeWithText("Clave:").performTextInput("123456")
        verify { viewModel.onClaveChange("123456") }
    }

    @Test
    fun escribirEnDireccionLlamaAOnDireccionChange() {
        setContent()
        composeRule.onNodeWithText("Dirección:").performTextInput("Av. Siempre Viva 123")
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
    fun clicEnIniciaSesionNavegaAInicioSesion() {
        setContent()
        composeRule.onNodeWithText("Inicia Sesión")
            .performScrollTo()
            .performClick()
        verify(exactly = 1) { mockNavController.navigate("inicio-sesion") }
    }

    @Test
    fun clicEnRegistrarConFormularioValidoLlamaAGuardar() {
        every { viewModel.validarFormulario() } returns true
        setContent()
        composeRule.onNodeWithText("Registrar")
            .performScrollTo()
            .performClick()
        verify { viewModel.validarFormulario() }
        verify { viewModel.guardar(any()) }
    }

    @Test
    fun clicEnRegistrarConFormularioInvalidoNoLlamaAGuardar() {
        every { viewModel.validarFormulario() } returns false
        setContent()
        composeRule.onNodeWithText("Registrar")
            .performScrollTo()
            .performClick()
        verify { viewModel.validarFormulario() }
        verify(exactly = 0) { viewModel.guardar(any()) }
        verify(exactly = 0) { mockNavController.navigate("inicio") }
    }

    @Test
    fun muestraErrorDeNombreCuandoExiste() {
        estadoFlow.value = UsuarioUiState(
            errores = UsuarioErrores(nombre = "Campo obligatorio")
        )
        setContent()
        composeRule.onNodeWithText("Campo obligatorio").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeApellidoCuandoExiste() {
        estadoFlow.value = UsuarioUiState(
            errores = UsuarioErrores(apellido = "Campo obligatorio")
        )
        setContent()
        composeRule.onNodeWithText("Campo obligatorio").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeNicknameCuandoExiste() {
        estadoFlow.value = UsuarioUiState(
            errores = UsuarioErrores(nickname = "Debe tener al menos 3 caracteres")
        )
        setContent()
        composeRule.onNodeWithText("Debe tener al menos 3 caracteres").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeFechaNacimientoCuandoExiste() {
        estadoFlow.value = UsuarioUiState(
            errores = UsuarioErrores(fechaNacimiento = "Campo obligatorio")
        )
        setContent()
        composeRule.onNodeWithText("Campo obligatorio").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeCorreoCuandoExiste() {
        estadoFlow.value = UsuarioUiState(
            errores = UsuarioErrores(correo = "Correo inválido")
        )
        setContent()
        composeRule.onNodeWithText("Correo inválido").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeClaveCuandoExiste() {
        estadoFlow.value = UsuarioUiState(
            errores = UsuarioErrores(clave = "Debe tener al menos 6 caracteres")
        )
        setContent()
        composeRule.onNodeWithText("Debe tener al menos 6 caracteres").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeDireccionCuandoExiste() {
        estadoFlow.value = UsuarioUiState(
            errores = UsuarioErrores(direccion = "Campo obligatorio")
        )
        setContent()
        composeRule.onNodeWithText("Campo obligatorio").assertIsDisplayed()
    }

    @Test
    fun muestraMultiplesErroresALaVez() {
        estadoFlow.value = UsuarioUiState(
            errores = UsuarioErrores(
                nombre = "Campo obligatorio",
                apellido = "Campo obligatorio",
                correo = "Correo inválido"
            )
        )
        setContent()

        composeRule.onAllNodesWithText("Campo obligatorio")
            .assertCountEquals(2)

        composeRule.onNodeWithText("Correo inválido").assertIsDisplayed()
    }

    @Test
    fun alEntrarLimpiaLosCampos() {
        setContent()
        verify { viewModel.limpiarCampos() }
    }
}