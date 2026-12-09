package com.example.motormania.repository

import com.example.motormania.data.remote.RetrofitInstance
import com.example.motormania.model.Producto
import com.example.motormania.model.Proveedor
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("ProveedoresRepository")
class ProveedoresRepositoryTest {

    private lateinit var repository: ProveedoresRepository

    @BeforeEach
    fun setUp() {
        repository = ProveedoresRepository()
        mockkObject(RetrofitInstance)
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(RetrofitInstance)
    }

    private fun proveedorEjemplo(
        id: Long = 1L,
        nombreComercial: String = "Repuestos ABC",
        correo: String = "contacto@abc.com",
        telefono: String = "+56912345678",
        estado: String = "ACTIVO"

    ) = Proveedor(
        id = id,
        nombreComercial = nombreComercial,
        correo = correo,
        telefono = telefono,
        estado = estado
    )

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
    @DisplayName("getProveedores()")
    inner class GetProveedores {

        @Test
        fun `retorna la lista de proveedores del API`() = runTest {
            val proveedores = listOf(
                proveedorEjemplo(id = 1L, nombreComercial = "Repuestos ABC"),
                proveedorEjemplo(id = 2L, nombreComercial = "Motors XYZ")
            )
            val api = mockk<com.example.motormania.data.remote.ApiService> {
                coEvery { getProveedores() } returns proveedores
            }
            every { RetrofitInstance.api } returns api

            val resultado = repository.getProveedores()

            assertEquals(2, resultado.size)
            assertEquals("Repuestos ABC", resultado[0].nombreComercial)
            assertEquals("Motors XYZ", resultado[1].nombreComercial)
        }

        @Test
        fun `retorna lista vacia cuando el API no tiene proveedores`() = runTest {
            val api = mockk<com.example.motormania.data.remote.ApiService> {
                coEvery { getProveedores() } returns emptyList()
            }
            every { RetrofitInstance.api } returns api

            assertTrue(repository.getProveedores().isEmpty())
        }

        @Test
        fun `llama al API getProveedores exactamente una vez`() = runTest {
            val api = mockk<com.example.motormania.data.remote.ApiService> {
                coEvery { getProveedores() } returns emptyList()
            }
            every { RetrofitInstance.api } returns api

            repository.getProveedores()

            coVerify(exactly = 1) { api.getProveedores() }
        }

        @Test
        fun `propaga todos los campos del proveedor correctamente`() = runTest {
            val proveedor = proveedorEjemplo(
                id = 99L,
                nombreComercial = "Proveedor Test",
                correo = "test@proveedor.com",
                telefono = "+56900000000",
                estado = "INACTIVO"
            )
            val api = mockk<com.example.motormania.data.remote.ApiService> {
                coEvery { getProveedores() } returns listOf(proveedor)
            }
            every { RetrofitInstance.api } returns api

            val obtenido = repository.getProveedores().first()

            assertEquals(99L, obtenido.id)
            assertEquals("Proveedor Test", obtenido.nombreComercial)
            assertEquals("test@proveedor.com", obtenido.correo)
            assertEquals("+56900000000", obtenido.telefono)
            assertEquals("INACTIVO", obtenido.estado)
        }
    }

    @Nested
    @DisplayName("getProductos()")
    inner class GetProductos {

        @Test
        fun `pasa el id correcto al API`() = runTest {
            val api = mockk<com.example.motormania.data.remote.ApiService> {
                coEvery { getProductos(any()) } returns emptyList()
            }
            every { RetrofitInstance.api } returns api

            repository.getProductos(42L)

            coVerify(exactly = 1) { api.getProductos(42L) }
        }

        @Test
        fun `retorna la lista de productos del proveedor`() = runTest {
            val productos = listOf(
                productoEjemplo(id = 1L, nombre = "Llanta", idProveedor = 1L),
                productoEjemplo(id = 2L, nombre = "Freno", idProveedor = 1L)
            )
            val api = mockk<com.example.motormania.data.remote.ApiService> {
                coEvery { getProductos(1L) } returns productos
            }
            every { RetrofitInstance.api } returns api

            val resultado = repository.getProductos(1L)

            assertEquals(2, resultado.size)
            assertEquals(1L, resultado[0].id)
            assertEquals("Llanta", resultado[0].nombre)
            assertEquals(2L, resultado[1].id)
            assertEquals("Freno", resultado[1].nombre)
        }

        @Test
        fun `retorna lista vacia cuando el proveedor no tiene productos`() = runTest {
            val api = mockk<com.example.motormania.data.remote.ApiService> {
                coEvery { getProductos(any()) } returns emptyList()
            }
            every { RetrofitInstance.api } returns api

            assertTrue(repository.getProductos(7L).isEmpty())
        }

        @Test
        fun `llama al API getProductos exactamente una vez`() = runTest {
            val api = mockk<com.example.motormania.data.remote.ApiService> {
                coEvery { getProductos(any()) } returns emptyList()
            }
            every { RetrofitInstance.api } returns api

            repository.getProductos(5L)

            coVerify(exactly = 1) { api.getProductos(any()) }
        }

        @Test
        fun `propaga todos los campos del producto correctamente`() = runTest {
            val producto = productoEjemplo(
                id = 10L,
                img = "llanta.png",
                nombre = "Llanta Premium",
                categoria = "Neumáticos",
                precio = 120,
                idProveedor = 3L
            )
            val api = mockk<com.example.motormania.data.remote.ApiService> {
                coEvery { getProductos(3L) } returns listOf(producto)
            }
            every { RetrofitInstance.api } returns api

            val obtenido = repository.getProductos(3L).first()

            assertEquals(10L, obtenido.id)
            assertEquals("llanta.png", obtenido.img)
            assertEquals("Llanta Premium", obtenido.nombre)
            assertEquals("Neumáticos", obtenido.categoria)
            assertEquals(120, obtenido.precio)
            assertEquals(3L, obtenido.idProveedor)
        }
    }
}