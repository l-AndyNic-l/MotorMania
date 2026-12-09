package com.example.motormania.repository

import com.example.motormania.data.local.ProductoDao
import com.example.motormania.data.local.ProductoEntity
import com.example.motormania.model.ProductoUiState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("ProductoRepository")
class ProductoRepositoryTest {

    private lateinit var dao: ProductoDao
    private lateinit var repository: ProductoRepository

    @BeforeEach
    fun setUp() {
        dao = mockk()
        repository = ProductoRepository(dao)
    }

    private fun entityEjemplo(
        codigo: Int = 1,
        zona: String = "A",
        stockMinimo: Int = 3,
        stockObjetivo: Int = 10
    ) = ProductoEntity(
        codigo = codigo,
        img = "img.png",
        nombre = "Llanta",
        categoria = "Repuestos",
        precio = 50,
        cantidad = 7,
        stockMinimo = stockMinimo,
        stockObjetivo = stockObjetivo,
        zona = zona,
        repisa = 1,
        estante = 2
    )

    private fun uiStateEjemplo(
        codigo: String = "1",
        zona: String = "a",
        stockMinimo: String = "3",
        stockObjetivo: String = "10"
    ) = ProductoUiState(
        codigo = codigo,
        img = "img.png",
        nombre = "Llanta",
        categoria = "Repuestos",
        precio = "50",
        cantidad = "7",
        stockMinimo = stockMinimo,
        stockObjetivo = stockObjetivo,
        zona = zona,
        repisa = "1",
        estante = "2"
    )

    @Nested
    @DisplayName("obtenerTodos()")
    inner class ObtenerTodos {

        @Test
        fun `mapea correctamente Entity a UiState`() = runTest {
            coEvery { dao.obtenerTodos() } returns listOf(entityEjemplo())

            val resultado = repository.obtenerTodos()

            assertEquals(1, resultado.size)
            val ui = resultado.first()
            assertEquals("1", ui.codigo)
            assertEquals("50", ui.precio)
            assertEquals("7", ui.cantidad)
            assertEquals("3", ui.stockMinimo)
            assertEquals("10", ui.stockObjetivo)
            assertEquals("A", ui.zona)
            assertEquals("1", ui.repisa)
            assertEquals("2", ui.estante)
        }

        @Test
        fun `retorna lista vacia si el DAO no tiene datos`() = runTest {
            coEvery { dao.obtenerTodos() } returns emptyList()

            assertTrue(repository.obtenerTodos().isEmpty())
        }

        @Test
        fun `llama al DAO exactamente una vez`() = runTest {
            coEvery { dao.obtenerTodos() } returns emptyList()

            repository.obtenerTodos()

            coVerify(exactly = 1) { dao.obtenerTodos() }
        }
    }

    @Nested
    @DisplayName("obtenerTodosStockMinimo()")
    inner class ObtenerStockMinimo {

        @Test
        fun `delega al metodo correcto del DAO y mapea`() = runTest {
            coEvery { dao.obtenerTodosStockMinimo() } returns
                    listOf(entityEjemplo(codigo = 2, stockMinimo = 1))

            val resultado = repository.obtenerTodosStockMinimo()

            assertEquals(1, resultado.size)
            assertEquals("2", resultado.first().codigo)
            coVerify { dao.obtenerTodosStockMinimo() }
        }
    }

    @Nested
    @DisplayName("obtenerPorUbicacionExacta()")
    inner class ObtenerPorUbicacion {

        @Test
        fun `pasa los argumentos correctos al DAO`() = runTest {
            coEvery {
                dao.obtenerPorUbicacionExacta(any(), any(), any())
            } returns emptyList()

            repository.obtenerPorUbicacionExacta("A", 1, 2)

            coVerify(exactly = 1) {
                dao.obtenerPorUbicacionExacta("A", 1, 2)
            }
        }
    }

    @Nested
    @DisplayName("obtenerPorId()")
    inner class ObtenerPorId {

        @Test
        fun `retorna UiState cuando existe`() = runTest {
            coEvery { dao.obtenerPorId(1) } returns entityEjemplo(codigo = 1)

            val resultado = repository.obtenerPorId(1)

            assertEquals("1", resultado?.codigo)
        }

        @Test
        fun `retorna null cuando no existe`() = runTest {
            coEvery { dao.obtenerPorId(999) } returns null

            assertNull(repository.obtenerPorId(999))
        }
    }

    @Nested
    @DisplayName("guardar()")
    inner class Guardar {

        @Test
        @DisplayName("mapea los campos al Entity respetando el comportamiento actual del repositorio")
        fun `mapea todos los campos al Entity`() = runTest {
            val capturado = slot<ProductoEntity>()
            coEvery { dao.insertar(capture(capturado)) } returns Unit

            repository.guardar(uiStateEjemplo(stockMinimo = "3", stockObjetivo = "10"))

            val enviado = capturado.captured

            assertEquals(1, enviado.codigo)
            assertEquals(50, enviado.precio)
            assertEquals(7, enviado.cantidad)
            assertEquals(3, enviado.stockMinimo)
            assertEquals(3, enviado.stockObjetivo)
            assertEquals("A", enviado.zona)
            assertEquals(1, enviado.repisa)
            assertEquals(2, enviado.estante)
        }

        @Test
        fun `convierte la zona a mayusculas antes de guardar`() = runTest {
            val capturado = slot<ProductoEntity>()
            coEvery { dao.insertar(capture(capturado)) } returns Unit

            repository.guardar(uiStateEjemplo(zona = "bodega central"))

            assertEquals("BODEGA CENTRAL", capturado.captured.zona)
        }

        @Test
        fun `llama al DAO insertar una vez`() = runTest {
            coEvery { dao.insertar(any()) } returns Unit

            repository.guardar(uiStateEjemplo())

            coVerify(exactly = 1) { dao.insertar(any()) }
        }
    }

    @Nested
    @DisplayName("actualizar()")
    inner class Actualizar {

        @Test
        fun `delega al DAO con el Entity mapeado`() = runTest {
            val capturado = slot<ProductoEntity>()
            coEvery { dao.actualizar(capture(capturado)) } returns Unit

            repository.actualizar(uiStateEjemplo(codigo = "42"))

            assertEquals(42, capturado.captured.codigo)
        }
    }

    @Nested
    @DisplayName("eliminar()")
    inner class Eliminar {

        @Test
        fun `delega al DAO con el codigo correcto`() = runTest {
            coEvery { dao.eliminarPorCodigo(7) } returns Unit

            repository.eliminar(7)

            coVerify(exactly = 1) { dao.eliminarPorCodigo(7) }
        }
    }
}