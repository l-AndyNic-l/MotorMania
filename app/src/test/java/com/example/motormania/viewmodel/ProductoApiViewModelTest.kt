package com.example.motormania.viewmodel

import com.example.motormania.model.Producto
import com.example.motormania.repository.ProveedoresRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockkConstructor
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
@DisplayName("ProductoApiViewModel")
class ProductoApiViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    private fun productoEjemplo(
        id: Long = 1L,
        img: String = "img.png",
        nombre: String = "Llanta",
        categoria: String = "Repuestos",
        precio: Int = 50,
        idProveedor: Long = 1L
    ) = Producto(
        id = id,
        img = img,
        nombre = nombre,
        categoria = categoria,
        precio = precio,
        idProveedor = idProveedor
    )

    @Nested
    @DisplayName("estado inicial")
    inner class EstadoInicial {

        @Test
        fun `productosList empieza vacia`() {
            mockkConstructor(ProveedoresRepository::class)
            val viewModel = ProductoApiViewModel()

            assertTrue(viewModel.productosList.value.isEmpty())
        }
    }

    @Nested
    @DisplayName("fetchProductos()")
    inner class FetchProductos {

        @Test
        fun `carga la lista de productos del proveedor`() = runTest {
            val productos = listOf(
                productoEjemplo(id = 1L, nombre = "Llanta"),
                productoEjemplo(id = 2L, nombre = "Freno")
            )
            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProductos(1L) } returns productos

            val viewModel = ProductoApiViewModel()
            viewModel.fetchProductos(1L)
            advanceUntilIdle()

            assertEquals(2, viewModel.productosList.value.size)
            assertEquals("Llanta", viewModel.productosList.value[0].nombre)
            assertEquals("Freno", viewModel.productosList.value[1].nombre)
        }

        @Test
        fun `pasa el id correcto al repositorio`() = runTest {
            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProductos(any()) } returns emptyList()

            val viewModel = ProductoApiViewModel()
            viewModel.fetchProductos(42L)
            advanceUntilIdle()

            coVerify(exactly = 1) {
                anyConstructed<ProveedoresRepository>().getProductos(42L)
            }
        }

        @Test
        fun `deja la lista vacia si el repositorio devuelve lista vacia`() = runTest {
            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProductos(any()) } returns emptyList()

            val viewModel = ProductoApiViewModel()
            viewModel.fetchProductos(1L)
            advanceUntilIdle()

            assertTrue(viewModel.productosList.value.isEmpty())
        }

        @Test
        fun `deja la lista vacia si el repositorio lanza excepcion`() = runTest {
            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProductos(any()) } throws
                    Exception("Fallo de red")

            val viewModel = ProductoApiViewModel()
            viewModel.fetchProductos(1L)
            advanceUntilIdle()

            assertTrue(viewModel.productosList.value.isEmpty())
        }

        @Test
        fun `reemplaza la lista al llamar varias veces con distinto id`() = runTest {
            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProductos(1L) } returns
                    listOf(productoEjemplo(id = 1L, nombre = "Llanta"))
            coEvery { anyConstructed<ProveedoresRepository>().getProductos(2L) } returns
                    listOf(
                        productoEjemplo(id = 3L, nombre = "Freno"),
                        productoEjemplo(id = 4L, nombre = "Aceite")
                    )

            val viewModel = ProductoApiViewModel()

            viewModel.fetchProductos(1L)
            advanceUntilIdle()
            assertEquals(1, viewModel.productosList.value.size)

            viewModel.fetchProductos(2L)
            advanceUntilIdle()
            assertEquals(2, viewModel.productosList.value.size)
            assertEquals("Freno", viewModel.productosList.value[0].nombre)
        }

        @Test
        fun `llama a getProductos exactamente una vez por invocacion`() = runTest {
            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProductos(any()) } returns emptyList()

            val viewModel = ProductoApiViewModel()
            viewModel.fetchProductos(1L)
            advanceUntilIdle()

            coVerify(exactly = 1) {
                anyConstructed<ProveedoresRepository>().getProductos(any())
            }
        }
    }

    @Nested
    @DisplayName("mapeo de Producto")
    inner class MapeoProducto {

        @Test
        fun `propaga todos los campos del producto correctamente`() = runTest {
            val producto = productoEjemplo(
                id = 99L,
                img = "llanta.png",
                nombre = "Llanta Premium",
                categoria = "Neumáticos",
                precio = 120,
                idProveedor = 3L
            )
            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProductos(3L) } returns
                    listOf(producto)

            val viewModel = ProductoApiViewModel()
            viewModel.fetchProductos(3L)
            advanceUntilIdle()

            val obtenido = viewModel.productosList.value.first()
            assertEquals(99L, obtenido.id)
            assertEquals("llanta.png", obtenido.img)
            assertEquals("Llanta Premium", obtenido.nombre)
            assertEquals("Neumáticos", obtenido.categoria)
            assertEquals(120, obtenido.precio)
            assertEquals(3L, obtenido.idProveedor)
        }
    }
}