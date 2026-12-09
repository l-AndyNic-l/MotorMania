package com.example.motormania.view.producto

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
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
import com.example.motormania.model.ProductoErrores
import com.example.motormania.model.ProductoUiState
import com.example.motormania.viewmodel.ProductoViewModel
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
class EditarScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var viewModel: ProductoViewModel
    private lateinit var mockNavController: NavHostController
    private lateinit var estadoFlow: MutableStateFlow<ProductoUiState>

    @Before
    fun setUp() {
        mockNavController = mockk(relaxed = true)
        viewModel = mockk(relaxed = true)
        estadoFlow = MutableStateFlow(ProductoUiState())

        every { viewModel.estado } returns estadoFlow
        every { viewModel.validarFormulario() } returns true
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun setContent() {
        composeRule.setContent {
            EditarScreen(
                navController = mockNavController,
                viewModel = viewModel
            )
        }
    }

    @Test
    fun muestraElTituloDelScaffold() {
        setContent()
        composeRule.onNodeWithText("MotorMania - Productos").assertIsDisplayed()
    }

    @Test
    fun muestraElTituloDelFormulario() {
        setContent()
        composeRule.onAllNodesWithText("Actualizar Producto").assertCountEquals(2)
    }

    @Test
    fun muestraLosOnceCamposDelFormulario() {
        setContent()
        composeRule.onNodeWithText("Código (ej: 123):").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Img (ej: https):").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Nombre:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Categoria:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Precio $:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Cantidad:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Stock Mínimo:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Stock Objetivo:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Zona:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Nª Repisa:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Nª Estante:").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun muestraElBotonActualizarProducto() {
        setContent()
        composeRule.onAllNodesWithText("Actualizar Producto").assertCountEquals(2)
    }

    @Test
    fun muestraLosTresItemsDeNavegacion() {
        setContent()
        composeRule.onNodeWithText("Productos").assertIsDisplayed()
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
    fun escribirEnImgLlamaAOnImgChange() {
        setContent()
        composeRule.onNodeWithText("Img (ej: https):").performScrollTo().performTextInput("img.png")
        verify { viewModel.onImgChange("img.png") }
    }

    @Test
    fun escribirEnNombreLlamaAOnNombreChange() {
        setContent()
        composeRule.onNodeWithText("Nombre:").performScrollTo().performTextInput("Llanta")
        verify { viewModel.onNombreChange("Llanta") }
    }

    @Test
    fun escribirEnCategoriaLlamaAOnCategoriaChange() {
        setContent()
        composeRule.onNodeWithText("Categoria:").performScrollTo().performTextInput("Repuestos")
        verify { viewModel.onCategoriaChange("Repuestos") }
    }

    @Test
    fun escribirEnPrecioLlamaAOnPrecioChange() {
        setContent()
        composeRule.onNodeWithText("Precio $:").performScrollTo().performTextInput("50")
        verify { viewModel.onPrecioChange("50") }
    }

    @Test
    fun escribirEnCantidadLlamaAOnCantidadChange() {
        setContent()
        composeRule.onNodeWithText("Cantidad:").performScrollTo().performTextInput("7")
        verify { viewModel.onCantidadChange("7") }
    }

    @Test
    fun escribirEnStockMinimoLlamaAOnStockMinimoChange() {
        setContent()
        composeRule.onNodeWithText("Stock Mínimo:").performScrollTo().performTextInput("3")
        verify { viewModel.onStockMinimoChange("3") }
    }

    @Test
    fun escribirEnStockObjetivoLlamaAOnStockObjetivo() {
        setContent()
        composeRule.onNodeWithText("Stock Objetivo:").performScrollTo().performTextInput("10")
        verify { viewModel.onStockObjetivo("10") }
    }

    @Test
    fun escribirEnZonaLlamaAOnZonaChange() {
        setContent()
        composeRule.onNodeWithText("Zona:").performScrollTo().performTextInput("A")
        verify { viewModel.onZonaChange("A") }
    }

    @Test
    fun escribirEnRepisaLlamaAOnRepisaChange() {
        setContent()
        composeRule.onNodeWithText("Nª Repisa:").performScrollTo().performTextInput("1")
        verify { viewModel.onRepisaChange("1") }
    }

    @Test
    fun escribirEnEstanteLlamaAOnEstanteChange() {
        setContent()
        composeRule.onNodeWithText("Nª Estante:").performScrollTo().performTextInput("2")
        verify { viewModel.onEstanteChange("2") }
    }

    @Test
    fun muestraErrorDeCodigoCuandoExiste() {
        estadoFlow.value = ProductoUiState(
            errores = ProductoErrores(codigo = "Código no válido")
        )
        setContent()
        composeRule.onNodeWithText("Código no válido")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeImgCuandoExiste() {
        estadoFlow.value = ProductoUiState(
            errores = ProductoErrores(img = "Campo obligatorio")
        )
        setContent()
        composeRule.onNodeWithText("Campo obligatorio")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeNombreCuandoExiste() {
        estadoFlow.value = ProductoUiState(
            errores = ProductoErrores(nombre = "Campo obligatorio")
        )
        setContent()
        composeRule.onNodeWithText("Campo obligatorio")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeCategoriaCuandoExiste() {
        estadoFlow.value = ProductoUiState(
            errores = ProductoErrores(categoria = "Campo obligatorio")
        )
        setContent()
        composeRule.onNodeWithText("Campo obligatorio")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraErrorDePrecioCuandoExiste() {
        estadoFlow.value = ProductoUiState(
            errores = ProductoErrores(precio = "Debe ser un monto válido")
        )
        setContent()
        composeRule.onNodeWithText("Debe ser un monto válido")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeCantidadCuandoExiste() {
        estadoFlow.value = ProductoUiState(
            errores = ProductoErrores(cantidad = "Debe ser una cantidad válida")
        )
        setContent()
        composeRule.onNodeWithText("Debe ser una cantidad válida")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeStockMinimoCuandoExiste() {
        estadoFlow.value = ProductoUiState(
            errores = ProductoErrores(stockMinimo = "Debe ser un stock mínimo válido")
        )
        setContent()
        composeRule.onNodeWithText("Debe ser un stock mínimo válido")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeStockObjetivoCuandoExiste() {
        estadoFlow.value = ProductoUiState(
            errores = ProductoErrores(stockObjetivo = "Debe ser un stock objetivo mayor al minímo")
        )
        setContent()
        composeRule.onNodeWithText("Debe ser un stock objetivo mayor al minímo")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeZonaCuandoExiste() {
        estadoFlow.value = ProductoUiState(
            errores = ProductoErrores(zona = "Las zonas deben ser A, B, C o D")
        )
        setContent()
        composeRule.onNodeWithText("Las zonas deben ser A, B, C o D")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeRepisaCuandoExiste() {
        estadoFlow.value = ProductoUiState(
            errores = ProductoErrores(repisa = "Las repisas son de 1 a 5")
        )
        setContent()
        composeRule.onNodeWithText("Las repisas son de 1 a 5")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun muestraErrorDeEstanteCuandoExiste() {
        estadoFlow.value = ProductoUiState(
            errores = ProductoErrores(estante = "Los estantes son de 1 a 9")
        )
        setContent()
        composeRule.onNodeWithText("Los estantes son de 1 a 9")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun clicEnActualizarProductoConFormularioValidoLlamaAActualizarProducto() {
        every { viewModel.validarFormulario() } returns true
        setContent()

        composeRule.onNode(hasText("Actualizar Producto") and hasClickAction())
            .performScrollTo()
            .performClick()

        verify { viewModel.validarFormulario() }
        verify { viewModel.actualizarProducto() }
    }

    @Test
    fun clicEnActualizarProductoConFormularioInvalidoNoLlamaAActualizarProducto() {
        every { viewModel.validarFormulario() } returns false
        setContent()

        composeRule.onNode(hasText("Actualizar Producto") and hasClickAction())
            .performScrollTo()
            .performClick()

        verify { viewModel.validarFormulario() }
        verify(exactly = 0) { viewModel.actualizarProducto() }
    }

    @Test
    fun muestraAlertaDeProductoActualizadoCuandoGuardadoExitosamenteEsTrue() {
        estadoFlow.value = ProductoUiState(guardadoExitosamente = true)
        setContent()

        composeRule.onNodeWithText("¡Producto actualizado!").assertIsDisplayed()
        composeRule.onNodeWithText("El producto se ha actualizado exitosamente.").assertIsDisplayed()
    }

    @Test
    fun clicEnAceptarDeAlertaProductoActualizadoNavegaYResetea() {
        estadoFlow.value = ProductoUiState(guardadoExitosamente = true)
        setContent()

        composeRule.onNodeWithText("Aceptar").performClick()

        verify { viewModel.onUpdateGuardadoExitoso(false) }
        verify { mockNavController.navigate("lista-productos") }
        verify { viewModel.limpiarCampos() }
    }

    @Test
    fun noMuestraAlertaDeProductoActualizadoCuandoGuardadoExitosamenteEsFalse() {
        estadoFlow.value = ProductoUiState(guardadoExitosamente = false)
        setContent()

        composeRule.onAllNodesWithText("¡Producto actualizado!").assertCountEquals(0)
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
    fun clicEnProductosNavegaAListaProductos() {
        setContent()
        composeRule.onNodeWithText("Productos").performClick()
        verify { mockNavController.navigate("lista-productos") }
    }

    @Test
    fun clicEnAgregarNavegaARegistrarProducto() {
        setContent()
        composeRule.onNodeWithText("Agregar").performClick()
        verify { mockNavController.navigate("registrar-producto") }
    }

    @Test
    fun clicEnEditarNavegaAListaProductosEditar() {
        setContent()
        composeRule.onNodeWithText("Editar").performClick()
        verify { mockNavController.navigate("lista-productos-editar") }
    }
}