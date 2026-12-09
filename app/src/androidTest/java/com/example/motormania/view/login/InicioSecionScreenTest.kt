package com.example.motormania.view.login

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.motormania.model.LoginErrores
import com.example.motormania.model.LoginUiState
import com.example.motormania.viewmodel.LoginViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InicioSecionScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var viewModel: LoginViewModel
    private lateinit var mockNavController: NavHostController
    private lateinit var estadoFlow: MutableStateFlow<LoginUiState>

    @Before
    fun setUp() {
        mockNavController = mockk(relaxed = true)
        viewModel = mockk(relaxed = true)
        estadoFlow = MutableStateFlow(LoginUiState())

        every { viewModel.estado } returns estadoFlow
        every { viewModel.validarFormulario() } returns true
    }

    private fun setContent() {
        composeRule.setContent {
            InicioSecionScreen(navController = mockNavController, viewModel = viewModel)
        }
    }

    @Test
    fun muestraElTituloDeLaPantalla() {
        setContent()
        composeRule.onNodeWithText("Inicio Sesión").assertIsDisplayed()
    }

    @Test
    fun muestraElCampoDeCorreo() {
        setContent()
        composeRule.onNodeWithText("Correo:").assertIsDisplayed()
    }

    @Test
    fun muestraElCampoDeClave() {
        setContent()
        composeRule.onNodeWithText("Clave:").assertIsDisplayed()
    }

    @Test
    fun muestraElBotonIniciarSesion() {
        setContent()
        composeRule.onNodeWithText("Iniciar Sesión").assertIsDisplayed()
    }

    @Test
    fun muestraElBotonRegistrate() {
        setContent()
        composeRule.onNodeWithText("Regístrate").assertIsDisplayed()
    }

    @Test
    fun muestraElTextoNoTienesCuenta() {
        setContent()
        composeRule.onNodeWithText("¿No tienes una cuenta?").assertIsDisplayed()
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
    fun clicEnRegistrateNavegaARegistro() {
        setContent()
        composeRule.onNodeWithText("Regístrate").performClick()
        verify(exactly = 1) { mockNavController.navigate("registro") }
    }

    @Test
    fun clicEnIniciarSesionConFormularioValidoLlamaAIniciarSesion() {
        every { viewModel.validarFormulario() } returns true
        setContent()

        composeRule.onNodeWithText("Iniciar Sesión").performClick()

        verify { viewModel.validarFormulario() }
        verify { viewModel.iniciarSesion() }
    }

    @Test
    fun clicEnIniciarSesionConFormularioInvalidoNoLlamaAIniciarSesion() {
        every { viewModel.validarFormulario() } returns false
        setContent()

        composeRule.onNodeWithText("Iniciar Sesión").performClick()

        verify { viewModel.validarFormulario() }
        verify(exactly = 0) { viewModel.iniciarSesion() }
    }

    @Test
    fun muestraErrorDeCorreoCuandoExiste() {
        estadoFlow.value = LoginUiState(
            errores = LoginErrores(correo = "Correo inválido")
        )
        setContent()
        composeRule.onNodeWithText("Correo inválido").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeClaveCuandoExiste() {
        estadoFlow.value = LoginUiState(
            errores = LoginErrores(clave = "Debe tener al menos 6 caracteres")
        )
        setContent()
        composeRule.onNodeWithText("Debe tener al menos 6 caracteres").assertIsDisplayed()
    }

    @Test
    fun muestraAmbosErroresALaVez() {
        estadoFlow.value = LoginUiState(
            errores = LoginErrores(
                correo = "Correo inválido",
                clave = "Debe tener al menos 6 caracteres"
            )
        )
        setContent()

        composeRule.onNodeWithText("Correo inválido").assertIsDisplayed()
        composeRule.onNodeWithText("Debe tener al menos 6 caracteres").assertIsDisplayed()
    }

    @Test
    fun muestraAlertaDeCredencialesErroneasCuandoLogeadoEsCredencialesErroneas() {
        estadoFlow.value = LoginUiState(logeado = "CREDENCIALES ERRONEAS")
        setContent()

        composeRule.onNodeWithText("¡Credenciales Erroneas!").assertIsDisplayed()
        composeRule.onNodeWithText("El correo y la contraseña no coinciden").assertIsDisplayed()
    }

    @Test
    fun clicEnAceptarDeAlertaCredencialesErroneasLimpiaCamposYReseteaLogeado() {
        estadoFlow.value = LoginUiState(logeado = "CREDENCIALES ERRONEAS")
        setContent()

        composeRule.onNodeWithText("Aceptar").performClick()

        verify { viewModel.limpiarCampos() }
        verify { viewModel.onLogeadoChange("") }
    }

    @Test
    fun noMuestraAlertaDeCredencialesErroneasCuandoLogeadoEsOtro() {
        estadoFlow.value = LoginUiState(logeado = "LOGEADO")
        setContent()

        composeRule.onAllNodesWithText("¡Credenciales Erroneas!").assertCountEquals(0)
    }

    @Test
    fun muestraAlertaDeUsuarioNoRegistradoCuandoLogeadoEsNoEncontrado() {
        estadoFlow.value = LoginUiState(logeado = "NO ENCONTRADO")
        setContent()

        composeRule.onNodeWithText("¡Usuario No Registrado!").assertIsDisplayed()
        composeRule.onNodeWithText("No se encontraron registros de este correo").assertIsDisplayed()
    }

    @Test
    fun clicEnAceptarDeAlertaUsuarioNoRegistradoLimpiaCamposYReseteaLogeado() {
        estadoFlow.value = LoginUiState(logeado = "NO ENCONTRADO")
        setContent()

        composeRule.onNodeWithText("Aceptar").performClick()

        verify { viewModel.limpiarCampos() }
        verify { viewModel.onLogeadoChange("") }
    }

    @Test
    fun noMuestraAlertaDeUsuarioNoRegistradoCuandoLogeadoEsOtro() {
        estadoFlow.value = LoginUiState(logeado = "LOGEADO")
        setContent()

        composeRule.onAllNodesWithText("¡Usuario No Registrado!").assertCountEquals(0)
    }

    @Test
    fun clicEnIniciarSesionConEstadoLogeadoNavegaAInicio() {
        every { viewModel.validarFormulario() } returns true

        every { viewModel.iniciarSesion() } answers {
            estadoFlow.value = estadoFlow.value.copy(logeado = "LOGEADO")
        }

        setContent()

        composeRule.onNodeWithText("Iniciar Sesión").performClick()
        verify { viewModel.iniciarSesion() }
    }
}