package com.example.motormania.repository

import com.example.motormania.model.QrResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("QrRepository")
class QrRepositoryTest {

    private lateinit var repository: QrRepository

    @BeforeEach
    fun setUp() {
        repository = QrRepository()
    }

    private fun qrResultEjemplo(
        content: String = "https://ejemplo.com"

    ) = QrResult(content = content)

    @Nested
    @DisplayName("processQrContent()")
    inner class ProcessQrContent {

        @Test
        fun `retorna un QrResult con el contenido recibido`() {
            val resultado = repository.processQrContent("https://ejemplo.com")

            assertEquals("https://ejemplo.com", resultado.content)
        }

        @Test
        fun `retorna un QrResult con contenido vacio cuando recibe string vacio`() {
            val resultado = repository.processQrContent("")

            assertEquals("", resultado.content)
        }

        @Test
        fun `retorna un QrResult cuando recibe un texto plano`() {
            val resultado = repository.processQrContent("texto cualquiera")

            assertEquals("texto cualquiera", resultado.content)
        }

        @Test
        fun `retorna un QrResult cuando recibe una URL`() {
            val url = "https://motormania.com/producto/123"
            val resultado = repository.processQrContent(url)

            assertEquals(url, resultado.content)
        }

        @Test
        fun `retorna un QrResult cuando recibe un JSON`() {
            val json = """{"id":1,"nombre":"Llanta"}"""
            val resultado = repository.processQrContent(json)

            assertEquals(json, resultado.content)
        }

        @Test
        fun `retorna un QrResult cuando recibe un codigo numerico`() {
            val resultado = repository.processQrContent("1234567890")

            assertEquals("1234567890", resultado.content)
        }

        @Test
        fun `retorna un QrResult cuando recibe caracteres especiales`() {
            val especiales = "áéíóú ñ @#$%&*"
            val resultado = repository.processQrContent(especiales)

            assertEquals(especiales, resultado.content)
        }

        @Test
        fun `retorna un QrResult cuando recibe un string largo`() {
            val largo = "a".repeat(10_000)
            val resultado = repository.processQrContent(largo)

            assertEquals(largo, resultado.content)
            assertEquals(10_000, resultado.content.length)
        }

        @Test
        fun `retorna una instancia nueva de QrResult en cada llamada`() {
            val resultado1 = repository.processQrContent("uno")
            val resultado2 = repository.processQrContent("dos")

            assertEquals("uno", resultado1.content)
            assertEquals("dos", resultado2.content)
        }

        @Test
        fun `es idempotente con el mismo contenido de entrada`() {
            val contenido = "https://motormania.com"
            val resultado1 = repository.processQrContent(contenido)
            val resultado2 = repository.processQrContent(contenido)

            assertEquals(resultado1, resultado2)
            assertEquals(resultado1.content, resultado2.content)
        }

        @Test
        fun `el resultado coincide con un QrResult construido manualmente`() {
            val contenido = "https://test.com"
            val esperado = qrResultEjemplo(content = contenido)

            val resultado = repository.processQrContent(contenido)

            assertEquals(esperado, resultado)
        }
    }
}