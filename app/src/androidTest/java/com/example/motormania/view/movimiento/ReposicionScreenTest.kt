package com.example.motormania.view.movimiento

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.motormania.model.ReposicionErrores
import com.example.motormania.model.ReposicionUiState
import com.example.motormania.viewmodel.ProductoViewModel
import com.example.motormania.viewmodel.ReposicionViewModel
import io.mockk.coEvery
import io.mockk.coVerify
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
class ReposicionScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var viewModel: ReposicionViewModel
    private lateinit var productoViewModel: ProductoViewModel
    private lateinit var mockNavController: NavHostController
    private lateinit var estadoFlow: MutableStateFlow<ReposicionUiState>

    @Before
    fun setUp() {
        mockNavController = mockk(relaxed = true)
        viewModel = mockk(relaxed = true)
        productoViewModel = mockk(relaxed = true)
        estadoFlow = MutableStateFlow(ReposicionUiState())

        every { viewModel.estado } returns estadoFlow
        coEvery { viewModel.validarFormulario() } returns true
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun setContent() {
        composeRule.setContent {
            ReposicionScreen(
                navController = mockNavController,
                viewModel = viewModel,
                productoViewModel = productoViewModel
            )
        }
    }

    @Test
    fun muestraElTituloDelScaffold() {
        setContent()
        composeRule.onNodeWithText("MotorMania - Movimientos").assertIsDisplayed()
    }

    @Test
    fun muestraElTituloDelFormulario() {
        setContent()
        composeRule.onNodeWithText("Registro Reposición").assertIsDisplayed()
    }

    @Test
    fun muestraLosCuatroCamposDelFormulario() {
        setContent()
        composeRule.onNodeWithText("Código (ej: 123):").assertIsDisplayed()
        composeRule.onNodeWithText("Usuario (ej: 123):").assertIsDisplayed()
        composeRule.onNodeWithText("Producto (ej: 123):").assertIsDisplayed()
        composeRule.onNodeWithText("Cantidad:").assertIsDisplayed()
    }

    @Test
    fun muestraElBotonCrearReposicion() {
        setContent()
        composeRule.onNodeWithText("Crear Reposición").assertIsDisplayed()
    }

    @Test
    fun muestraLosTresItemsDeNavegacion() {
        setContent()
        composeRule.onNodeWithText("Movimientos").assertIsDisplayed()
        composeRule.onNodeWithText("Agregar").assertIsDisplayed()
        composeRule.onNodeWithText("Editar").assertIsDisplayed()
    }

    @Test
    fun escribirEnCodigoLlamaAOnCodigoChange() {
        setContent()
        composeRule.onNodeWithText("Código (ej: 123):").performTextInput("1")
        verify { viewModel.onCodigoChange("1") }
    }

    @Test
    fun escribirEnUsuarioLlamaAOnUsuarioChange() {
        setContent()
        composeRule.onNodeWithText("Usuario (ej: 123):").performTextInput("10")
        verify { viewModel.onUsuarioChange("10") }
    }

    @Test
    fun escribirEnProductoLlamaAOnProductoChange() {
        setContent()
        composeRule.onNodeWithText("Producto (ej: 123):").performTextInput("5")
        verify { viewModel.onProductoChange("5") }
    }

    @Test
    fun escribirEnCantidadLlamaAOnCantidadChange() {
        setContent()
        composeRule.onNodeWithText("Cantidad:").performTextInput("3")
        verify { viewModel.onCantidadChange("3") }
    }

    @Test
    fun muestraErrorDeCodigoCuandoExiste() {
        estadoFlow.value = ReposicionUiState(
            errores = ReposicionErrores(codigo = "Código no válido")
        )
        setContent()
        composeRule.onNodeWithText("Código no válido").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeUsuarioCuandoExiste() {
        estadoFlow.value = ReposicionUiState(
            errores = ReposicionErrores(usuario = "Usuario no válido")
        )
        setContent()
        composeRule.onNodeWithText("Usuario no válido").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeProductoCuandoExiste() {
        estadoFlow.value = ReposicionUiState(
            errores = ReposicionErrores(producto = "Producto no encontrado")
        )
        setContent()
        composeRule.onNodeWithText("Producto no encontrado").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeCantidadCuandoExiste() {
        estadoFlow.value = ReposicionUiState(
            errores = ReposicionErrores(cantidad = "Debe ser una cantidad válida")
        )
        setContent()
        composeRule.onNodeWithText("Debe ser una cantidad válida").assertIsDisplayed()
    }

    @Test
    fun clicEnCrearReposicionConFormularioValidoLlamaAGuardar() {
        coEvery { viewModel.validarFormulario() } returns true
        setContent()

        composeRule.onNodeWithText("Crear Reposición").performClick()
        composeRule.waitForIdle()

        coVerify { viewModel.validarFormulario() }
        verify { viewModel.guardar() }
    }

    @Test
    fun clicEnCrearReposicionConFormularioInvalidoNoLlamaAGuardar() {
        coEvery { viewModel.validarFormulario() } returns false
        setContent()

        composeRule.onNodeWithText("Crear Reposición").performClick()
        composeRule.waitForIdle()

        coVerify { viewModel.validarFormulario() }
        verify(exactly = 0) { viewModel.guardar() }
    }

    @Test
    fun muestraAlertaDeReposicionGuardadaCuandoGuardadoExitosamenteEsTrue() {
        estadoFlow.value = ReposicionUiState(guardadoExitosamente = true)
        setContent()

        composeRule.onNodeWithText("¡Reposición guardada!").assertIsDisplayed()
        composeRule.onNodeWithText("La reposición se ha guardado exitosamente.").assertIsDisplayed()
    }

    @Test
    fun clicEnAceptarDeAlertaReposicionGuardadaNavegaYResetea() {
        estadoFlow.value = ReposicionUiState(guardadoExitosamente = true)
        setContent()

        composeRule.onNodeWithText("Aceptar").performClick()

        verify { viewModel.onUpdateGuardadoExitoso(false) }
        verify { mockNavController.navigate("lista-movimientos") }
        verify { viewModel.limpiarCampos() }
    }

    @Test
    fun noMuestraAlertaDeReposicionGuardadaCuandoGuardadoExitosamenteEsFalse() {
        estadoFlow.value = ReposicionUiState(guardadoExitosamente = false)
        setContent()

        composeRule.onAllNodesWithText("¡Reposición guardada!").assertCountEquals(0)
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
    fun clicEnMovimientosNavegaAListaMovimientos() {
        setContent()
        composeRule.onNodeWithText("Movimientos").performClick()
        verify { mockNavController.navigate("lista-movimientos") }
    }

    @Test
    fun clicEnAgregarNavegaARegistrarMovimiento() {
        setContent()
        composeRule.onNodeWithText("Agregar").performClick()
        verify { mockNavController.navigate("registrar-movimiento") }
    }

    @Test
    fun clicEnEditarNavegaAListaMovimientosEditar() {
        setContent()
        composeRule.onNodeWithText("Editar").performClick()
        verify { mockNavController.navigate("lista-movimientos-editar") }
    }

    @Test
    fun alEntrarLlamaAProductoViewModelObtenerProductos() {
        setContent()
        verify { productoViewModel.obtenerProductos() }
    }
}