package com.example.motormania.view.qr

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.MutableLiveData
import androidx.navigation.NavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.example.motormania.utils.CameraPermissionHelper
import com.example.motormania.view.movimiento.QrScannerMovimientoScreen
import com.example.motormania.viewmodel.QrViewModel
import com.example.motormania.viewmodel.VentaViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QrScannerScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(Manifest.permission.CAMERA)

    private lateinit var qrViewModel: QrViewModel
    private lateinit var ventaViewModel: VentaViewModel
    private lateinit var mockNavController: NavHostController
    private lateinit var qrResultLiveData: MutableLiveData<String?>

    @Before
    fun setUp() {
        qrViewModel = mockk(relaxed = true)
        ventaViewModel = mockk(relaxed = true)
        mockNavController = mockk(relaxed = true)
        qrResultLiveData = MutableLiveData(null)

        every { qrViewModel.qrResult } returns qrResultLiveData

        mockkObject(CameraPermissionHelper)
        every { CameraPermissionHelper.hasCameraPermission(any()) } returns true
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun setContent(onBack: () -> Unit = {}) {
        composeRule.setContent {
            QrScannerMovimientoScreen(
                viewModel = qrViewModel,
                onBack = onBack,
                viewModelVenta = ventaViewModel,
                navController = mockNavController
            )
        }
    }

    @Test
    fun muestraTituloEscaneaUnCodigoQrCuandoHayPermiso() {
        setContent()
        composeRule.onNodeWithText("Escanea un código QR").assertIsDisplayed()
    }

    @Test
    fun muestraInstruccionEnfocaElCodigoCuandoHayPermiso() {
        setContent()
        composeRule.onNodeWithText("Enfoca el código QR en el marco central").assertIsDisplayed()
    }

    @Test
    fun muestraTextoLaCamaraSeActivaAutomaticamenteCuandoHayPermiso() {
        setContent()
        composeRule.onNodeWithText("La cámara se activa automáticamente").assertIsDisplayed()
    }

    @Test
    fun muestraBotonVolverCuandoHayPermisoSinQr() {
        setContent()
        composeRule.onNodeWithText("Volver").assertIsDisplayed()
    }

    @Test
    fun noMuestraElMensajeDePermisoCuandoYaTienePermiso() {
        setContent()
        composeRule.onAllNodesWithText("Permiso de cámara requerido").assertCountEquals(0)
    }

    @Test
    fun noMuestraElTituloQrDetectadoCuandoNoHayResultado() {
        setContent()
        composeRule.onAllNodesWithText("QR Detectado:").assertCountEquals(0)
    }

    @Test
    fun muestraTituloQrDetectadoCuandoHayResultado() {
        qrResultLiveData = MutableLiveData("VENTA-123")
        every { qrViewModel.qrResult } returns qrResultLiveData
        setContent()

        composeRule.onNodeWithText("QR Detectado:").assertIsDisplayed()
    }

    @Test
    fun muestraBotonEditarVentaCuandoHayQrDetectado() {
        qrResultLiveData = MutableLiveData("VENTA-123")
        every { qrViewModel.qrResult } returns qrResultLiveData
        setContent()

        composeRule.onNodeWithText("Editar Venta").assertIsDisplayed()
    }

    @Test
    fun muestraBotonEscanearOtroCodigoCuandoHayQrDetectado() {
        qrResultLiveData = MutableLiveData("VENTA-123")
        every { qrViewModel.qrResult } returns qrResultLiveData
        setContent()

        composeRule.onNodeWithText("Escanear otro código QR").assertIsDisplayed()
    }

    @Test
    fun muestraBotonVolverCuandoHayQrDetectado() {
        qrResultLiveData = MutableLiveData("VENTA-123")
        every { qrViewModel.qrResult } returns qrResultLiveData
        setContent()

        composeRule.onNodeWithText("Volver").assertIsDisplayed()
    }

    @Test
    fun noMuestraElTituloEscaneaCuandoHayQrDetectado() {
        qrResultLiveData = MutableLiveData("VENTA-123")
        every { qrViewModel.qrResult } returns qrResultLiveData
        setContent()

        composeRule.onAllNodesWithText("Escanea un código QR").assertCountEquals(0)
    }

    @Test
    fun clicEnEditarVentaLlamaAObtenerVentaYNavega() {
        qrResultLiveData = MutableLiveData("VENTA-123")
        every { qrViewModel.qrResult } returns qrResultLiveData
        setContent()

        composeRule.onNodeWithText("Editar Venta").performClick()

        verify { ventaViewModel.obtenerVenta("VENTA-123") }
        verify { mockNavController.navigate("editar-venta") }
    }

    @Test
    fun clicEnEscanearOtroCodigoLlamaAClearResult() {
        qrResultLiveData = MutableLiveData("VENTA-123")
        every { qrViewModel.qrResult } returns qrResultLiveData
        setContent()

        composeRule.onNodeWithText("Escanear otro código QR").performClick()

        verify { qrViewModel.clearResult() }
    }

    @Test
    fun clicEnVolverSinQrLlamaAOnBack() {
        var onBackInvocado = false
        setContent(onBack = { onBackInvocado = true })

        composeRule.onNodeWithText("Volver").performClick()

        assert(onBackInvocado)
    }

    @Test
    fun clicEnVolverConQrLlamaAOnBack() {
        qrResultLiveData = MutableLiveData("VENTA-123")
        every { qrViewModel.qrResult } returns qrResultLiveData
        var onBackInvocado = false
        setContent(onBack = { onBackInvocado = true })

        composeRule.onNodeWithText("Volver").performClick()

        assert(onBackInvocado)
    }

    @Test
    fun alEntrarLimpiaElResultadoAnterior() {
        setContent()
        verify { qrViewModel.clearResult() }
    }
}