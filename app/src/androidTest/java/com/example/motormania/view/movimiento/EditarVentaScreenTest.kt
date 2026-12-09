package com.example.motormania.view.movimiento

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.motormania.model.VentaErrores
import com.example.motormania.model.VentaUiState
import com.example.motormania.viewmodel.VentaViewModel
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
class EditarVentaScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var viewModel: VentaViewModel
    private lateinit var mockNavController: NavHostController
    private lateinit var estadoFlow: MutableStateFlow<VentaUiState>

    @Before
    fun setUp() {
        mockNavController = mockk(relaxed = true)
        viewModel = mockk(relaxed = true)
        estadoFlow = MutableStateFlow(VentaUiState())

        every { viewModel.estado } returns estadoFlow
        coEvery { viewModel.validarFormulario() } returns true
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun setContent() {
        composeRule.setContent {
            EditarVentaScreen(
                navController = mockNavController,
                viewModel = viewModel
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
        composeRule.onAllNodesWithText("Actualizar Venta").assertCountEquals(2)
    }

    @Test
    fun muestraLosSieteCamposDelFormulario() {
        setContent()
        composeRule.onNodeWithText("Código (ej: 123):").assertIsDisplayed()
        composeRule.onNodeWithText("Usuario (ej: 123):").assertIsDisplayed()
        composeRule.onNodeWithText("Boleta (ej: 123):").assertIsDisplayed()
        composeRule.onNodeWithText("Producto (ej: 123):").assertIsDisplayed()
        composeRule.onNodeWithText("Cantidad:").assertIsDisplayed()
        composeRule.onNodeWithText("Total $:").assertIsDisplayed()
        composeRule.onNodeWithText("Estado:").assertIsDisplayed()
    }

    @Test
    fun muestraElBotonActualizarVenta() {
        setContent()
        composeRule.onAllNodesWithText("Actualizar Venta").assertCountEquals(2)
    }

    @Test
    fun muestraLosTresItemsDeNavegacion() {
        setContent()
        composeRule.onNodeWithText("Movimientos").assertIsDisplayed()
        composeRule.onNodeWithText("Agregar").assertIsDisplayed()
        composeRule.onNodeWithText("Editar").assertIsDisplayed()
    }

    @Test
    fun elCampoProductoEstaDeshabilitado() {
        setContent()
        composeRule.onNodeWithText("Producto (ej: 123):").assertIsNotEnabled()
    }

    @Test
    fun elCampoCantidadEstaDeshabilitado() {
        setContent()
        composeRule.onNodeWithText("Cantidad:").assertIsNotEnabled()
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
    fun escribirEnBoletaLlamaAOnBoletaChange() {
        setContent()
        composeRule.onNodeWithText("Boleta (ej: 123):").performTextInput("100")
        verify { viewModel.onBoletaChange("100") }
    }

    @Test
    fun escribirEnTotalLlamaAOnTotalChange() {
        setContent()
        composeRule.onNodeWithText("Total $:").performTextInput("150")
        verify { viewModel.onTotalChange("150") }
    }

    @Test
    fun escribirEnEstadoLlamaAOnEstadoChange() {
        setContent()
        composeRule.onNodeWithText("Estado:").performTextInput("PAGADO")
        verify { viewModel.onEstadoChange("PAGADO") }
    }

    @Test
    fun muestraErrorDeCodigoCuandoExiste() {
        estadoFlow.value = VentaUiState(
            errores = VentaErrores(codigo = "Código no válido")
        )
        setContent()
        composeRule.onNodeWithText("Código no válido").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeUsuarioCuandoExiste() {
        estadoFlow.value = VentaUiState(
            errores = VentaErrores(usuario = "Usuario no válido")
        )
        setContent()
        composeRule.onNodeWithText("Usuario no válido").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeBoletaCuandoExiste() {
        estadoFlow.value = VentaUiState(
            errores = VentaErrores(boleta = "Boleta no válida")
        )
        setContent()
        composeRule.onNodeWithText("Boleta no válida").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeProductoCuandoExiste() {
        estadoFlow.value = VentaUiState(
            errores = VentaErrores(producto = "Producto no encontrado")
        )
        setContent()
        composeRule.onNodeWithText("Producto no encontrado").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeCantidadCuandoExiste() {
        estadoFlow.value = VentaUiState(
            errores = VentaErrores(cantidad = "Stock insuficiente")
        )
        setContent()
        composeRule.onNodeWithText("Stock insuficiente").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeTotalCuandoExiste() {
        estadoFlow.value = VentaUiState(
            errores = VentaErrores(total = "Total inválido")
        )
        setContent()
        composeRule.onNodeWithText("Total inválido").assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeEstadoCuandoExiste() {
        estadoFlow.value = VentaUiState(
            errores = VentaErrores(estado = "Estado inválido")
        )
        setContent()
        composeRule.onNodeWithText("Estado inválido").assertIsDisplayed()
    }

    @Test
    fun clicEnActualizarVentaConFormularioValidoLlamaAActualizarVenta() {
        coEvery { viewModel.validarFormulario() } returns true
        setContent()

        composeRule.onAllNodesWithText("Actualizar Venta")[1].performClick()
        composeRule.waitForIdle()

        coVerify { viewModel.validarFormulario() }
        verify { viewModel.actualizarVenta() }
    }

    @Test
    fun clicEnActualizarVentaConFormularioInvalidoNoLlamaAActualizarVenta() {
        coEvery { viewModel.validarFormulario() } returns false
        setContent()

        composeRule.onAllNodesWithText("Actualizar Venta")[1].performClick()
        composeRule.waitForIdle()

        coVerify { viewModel.validarFormulario() }
        verify(exactly = 0) { viewModel.actualizarVenta() }
    }

    @Test
    fun muestraAlertaDeVentaActualizadaCuandoGuardadoExitosamenteEsTrue() {
        estadoFlow.value = VentaUiState(guardadoExitosamente = true)
        setContent()

        composeRule.onNodeWithText("¡Venta actualizada!").assertIsDisplayed()
        composeRule.onNodeWithText("La venta se ha actualizado exitosamente.").assertIsDisplayed()
    }

    @Test
    fun clicEnAceptarDeAlertaVentaActualizadaNavegaYResetea() {
        estadoFlow.value = VentaUiState(guardadoExitosamente = true)
        setContent()

        composeRule.onNodeWithText("Aceptar").performClick()

        verify { viewModel.onUpdateGuardadoExitoso(false) }
        verify { mockNavController.navigate("lista-movimientos") }
        verify { viewModel.limpiarCampos() }
    }

    @Test
    fun noMuestraAlertaDeVentaActualizadaCuandoGuardadoExitosamenteEsFalse() {
        estadoFlow.value = VentaUiState(guardadoExitosamente = false)
        setContent()

        composeRule.onAllNodesWithText("¡Venta actualizada!").assertCountEquals(0)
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
}