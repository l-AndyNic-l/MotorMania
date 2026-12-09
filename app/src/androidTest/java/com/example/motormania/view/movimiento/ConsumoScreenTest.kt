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
import com.example.motormania.model.ConsumoErrores
import com.example.motormania.model.ConsumoUiState
import com.example.motormania.sesion.getTipoUsuarioOnce
import com.example.motormania.viewmodel.ConsumoViewModel
import com.example.motormania.viewmodel.ProductoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ConsumoScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var viewModel: ConsumoViewModel
    private lateinit var productoViewModel: ProductoViewModel
    private lateinit var mockNavController: NavHostController
    private lateinit var estadoFlow: MutableStateFlow<ConsumoUiState>

    @Before
    fun setUp() {
        mockNavController = mockk(relaxed = true)
        viewModel = mockk(relaxed = true)
        productoViewModel = mockk(relaxed = true)
        estadoFlow = MutableStateFlow(ConsumoUiState())

        every { viewModel.estado } returns estadoFlow
        coEvery { viewModel.validarFormulario() } returns true

        mockkStatic(::getTipoUsuarioOnce)
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun setContent() {
        composeRule.setContent {
            ConsumoScreen(
                navController = mockNavController,
                viewModel = viewModel,
                productoViewModel = productoViewModel
            )
        }
    }

    @Test
    fun muestraIndicadorDeCargaMientrasResuelveElTipoDeUsuario() {
        coEvery { getTipoUsuarioOnce(any()) } coAnswers {
            kotlinx.coroutines.delay(10_000)
            "ADMIN"
        }
        setContent()

        composeRule.onAllNodesWithText("Registro Consumo").assertCountEquals(0)
    }

    @Test
    fun muestraMensajeSinPermisoCuandoTipoUsuarioEsCliente() {
        coEvery { getTipoUsuarioOnce(any()) } returns "CLIENTE"
        setContent()

        composeRule.onNodeWithText("No tienes permiso para acceder a esta pantalla")
            .assertIsDisplayed()
    }

    @Test
    fun muestraBotonVolverAlInicioCuandoNoTienePermiso() {
        coEvery { getTipoUsuarioOnce(any()) } returns "CLIENTE"
        setContent()

        composeRule.onNodeWithText("Volver al inicio").assertIsDisplayed()
    }

    @Test
    fun clicEnVolverAlInicioNavegaAInicio() {
        coEvery { getTipoUsuarioOnce(any()) } returns "CLIENTE"
        setContent()

        composeRule.onNodeWithText("Volver al inicio").performClick()

        verify {
            mockNavController.navigate("inicio", any<NavOptionsBuilder.() -> Unit>())
        }
    }

    @Test
    fun noMuestraElFormularioCuandoNoTienePermiso() {
        coEvery { getTipoUsuarioOnce(any()) } returns "CLIENTE"
        setContent()

        composeRule.onAllNodesWithText("Registro Consumo").assertCountEquals(0)
        composeRule.onAllNodesWithText("Crear Consumo").assertCountEquals(0)
    }

    @Test
    fun adminVeElTituloDelScaffold() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("MotorMania - Movimientos").assertIsDisplayed()
    }

    @Test
    fun adminVeElTituloDelFormulario() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("Registro Consumo").assertIsDisplayed()
    }

    @Test
    fun adminVeLosCuatroCamposDelFormulario() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("Código (ej: 123):").assertIsDisplayed()
        composeRule.onNodeWithText("Usuario (ej: 123):").assertIsDisplayed()
        composeRule.onNodeWithText("Producto (ej: 123):").assertIsDisplayed()
        composeRule.onNodeWithText("Cantidad:").assertIsDisplayed()
    }

    @Test
    fun adminVeElBotonCrearConsumo() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("Crear Consumo").assertIsDisplayed()
    }

    @Test
    fun adminVeLosTresItemsDeNavegacion() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("Movimientos").assertIsDisplayed()
        composeRule.onNodeWithText("Agregar").assertIsDisplayed()
        composeRule.onNodeWithText("Editar").assertIsDisplayed()
    }

    @Test
    fun moderadorVeElFormularioYAgregarPeroNoEditar() {
        coEvery { getTipoUsuarioOnce(any()) } returns "MODERADOR"
        setContent()

        composeRule.onNodeWithText("Registro Consumo").assertIsDisplayed()
        composeRule.onNodeWithText("Agregar").assertIsDisplayed()
        composeRule.onAllNodesWithText("Editar").assertCountEquals(0)
    }

    @Test
    fun escribirEnCodigoLlamaAOnCodigoChange() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("Código (ej: 123):").performTextInput("1")
        verify { viewModel.onCodigoChange("1") }
    }

    @Test
    fun escribirEnUsuarioLlamaAOnUsuarioChange() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("Usuario (ej: 123):").performTextInput("10")
        verify { viewModel.onUsuarioChange("10") }
    }

    @Test
    fun escribirEnProductoLlamaAOnProductoChange() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("Producto (ej: 123):").performTextInput("5")
        verify { viewModel.onProductoChange("5") }
    }

    @Test
    fun escribirEnCantidadLlamaAOnCantidadChange() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("Cantidad:").performTextInput("3")
        verify { viewModel.onCantidadChange("3") }
    }

    @Test
    fun muestraErrorDeCodigoCuandoExiste() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        estadoFlow.value = ConsumoUiState(
            errores = ConsumoErrores(codigo = "Código no válido")
        )
        setContent()

        composeRule.onNodeWithText("Código no válido").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeUsuarioCuandoExiste() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        estadoFlow.value = ConsumoUiState(
            errores = ConsumoErrores(usuario = "Usuario no válido")
        )
        setContent()

        composeRule.onNodeWithText("Usuario no válido").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeProductoCuandoExiste() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        estadoFlow.value = ConsumoUiState(
            errores = ConsumoErrores(producto = "Producto no encontrado")
        )
        setContent()

        composeRule.onNodeWithText("Producto no encontrado").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeCantidadCuandoExiste() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        estadoFlow.value = ConsumoUiState(
            errores = ConsumoErrores(cantidad = "Stock insuficiente")
        )
        setContent()

        composeRule.onNodeWithText("Stock insuficiente").assertIsDisplayed()
    }

    @Test
    fun clicEnCrearConsumoConFormularioValidoLlamaAGuardar() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        coEvery { viewModel.validarFormulario() } returns true
        setContent()

        composeRule.onNodeWithText("Crear Consumo").performClick()
        composeRule.waitForIdle()

        coVerify { viewModel.validarFormulario() }
        verify { viewModel.guardar() }
    }

    @Test
    fun clicEnCrearConsumoConFormularioInvalidoNoLlamaAGuardar() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        coEvery { viewModel.validarFormulario() } returns false
        setContent()

        composeRule.onNodeWithText("Crear Consumo").performClick()
        composeRule.waitForIdle()

        coVerify { viewModel.validarFormulario() }
        verify(exactly = 0) { viewModel.guardar() }
    }

    @Test
    fun muestraAlertaDeConsumoGuardadoCuandoGuardadoExitosamenteEsTrue() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        estadoFlow.value = ConsumoUiState(guardadoExitosamente = true)
        setContent()

        composeRule.onNodeWithText("¡Consumo guardado!").assertIsDisplayed()
        composeRule.onNodeWithText("El consumo se ha guardado exitosamente.").assertIsDisplayed()
    }

    @Test
    fun clicEnAceptarDeAlertaConsumoGuardadoNavegaYResetea() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        estadoFlow.value = ConsumoUiState(guardadoExitosamente = true)
        setContent()

        composeRule.onNodeWithText("Aceptar").performClick()

        verify { viewModel.onUpdateGuardadoExitoso(false) }
        verify { mockNavController.navigate("lista-movimientos") }
        verify { viewModel.limpiarCampos() }
    }

    @Test
    fun noMuestraAlertaDeConsumoGuardadoCuandoGuardadoExitosamenteEsFalse() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        estadoFlow.value = ConsumoUiState(guardadoExitosamente = false)
        setContent()

        composeRule.onAllNodesWithText("¡Consumo guardado!").assertCountEquals(0)
    }

    @Test
    fun clicEnIconoHomeNavegaAInicio() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithContentDescription("Inicio").performClick()

        verify {
            mockNavController.navigate("inicio", any<NavOptionsBuilder.() -> Unit>())
        }
    }

    @Test
    fun clicEnIconoCerrarSesionNavegaAInicioSesion() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithContentDescription("Cerrar sesión").performClick()

        verify {
            mockNavController.navigate("inicio-sesion", any<NavOptionsBuilder.() -> Unit>())
        }
    }

    @Test
    fun clicEnMovimientosNavegaAListaMovimientos() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("Movimientos").performClick()

        verify { mockNavController.navigate("lista-movimientos") }
    }

    @Test
    fun clicEnAgregarNavegaARegistrarMovimiento() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("Agregar").performClick()

        verify { mockNavController.navigate("registrar-movimiento") }
    }

    @Test
    fun clicEnEditarNavegaAListaMovimientosEditar() {
        coEvery { getTipoUsuarioOnce(any()) } returns "ADMIN"
        setContent()

        composeRule.onNodeWithText("Editar").performClick()

        verify { mockNavController.navigate("lista-movimientos-editar") }
    }
}