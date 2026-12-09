package com.example.motormania.viewmodel

import com.example.motormania.utils.InstantTaskExecutorExtension
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@DisplayName("QrViewModel")
class QrViewModelTest {
    @JvmField
    @RegisterExtension
    val instantTaskExecutorExtension = InstantTaskExecutorExtension()

    private lateinit var viewModel: QrViewModel

    @BeforeEach
    fun setUp() {
        viewModel = QrViewModel()
    }

    @Nested
    @DisplayName("estado inicial")
    inner class EstadoInicial {

        @Test
        fun `qrResult empieza en null`() {
            assertNull(viewModel.qrResult.value)
        }
    }

    @Nested
    @DisplayName("onQrDetected()")
    inner class OnQrDetected {

        @Test
        fun `guarda el contenido detectado`() {
            viewModel.onQrDetected("https://motormania.com")

            assertEquals("https://motormania.com", viewModel.qrResult.value)
        }

        @Test
        fun `acepta texto plano`() {
            viewModel.onQrDetected("texto cualquiera")

            assertEquals("texto cualquiera", viewModel.qrResult.value)
        }

        @Test
        fun `acepta JSON`() {
            val json = """{"id":1,"nombre":"Llanta"}"""
            viewModel.onQrDetected(json)

            assertEquals(json, viewModel.qrResult.value)
        }

        @Test
        fun `acepta string vacio`() {
            viewModel.onQrDetected("")

            assertEquals("", viewModel.qrResult.value)
        }

        @Test
        fun `sobrescribe el valor anterior`() {
            viewModel.onQrDetected("primero")
            viewModel.onQrDetected("segundo")

            assertEquals("segundo", viewModel.qrResult.value)
        }

        @Test
        fun `notifica a los observers`() {
            val valores = mutableListOf<String?>()
            viewModel.qrResult.observeForever { valores.add(it) }

            viewModel.onQrDetected("detectado")

            assertEquals(listOf("detectado"), valores)
        }
    }

    @Nested
    @DisplayName("clearResult()")
    inner class ClearResult {

        @Test
        fun `deja qrResult en null`() {
            viewModel.onQrDetected("algo")

            viewModel.clearResult()

            assertNull(viewModel.qrResult.value)
        }

        @Test
        fun `funciona aunque ya este en null`() {
            viewModel.clearResult()

            assertNull(viewModel.qrResult.value)
        }

        @Test
        fun `notifica a los observers con null`() {
            val valores = mutableListOf<String?>()
            viewModel.qrResult.observeForever { valores.add(it) }

            viewModel.onQrDetected("algo")
            viewModel.clearResult()

            assertEquals(listOf("algo", null), valores)
        }
    }
}