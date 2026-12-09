package com.example.motormania.viewmodel

import com.example.motormania.model.Proveedor
import com.example.motormania.repository.ProveedoresRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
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
@DisplayName("ProveedoresViewModel")
class ProveedoresViewModelTest {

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

    @Nested
    @DisplayName("init")
    inner class Init {

        @Test
        fun `carga la lista de proveedores al construirse`() = runTest {
            val proveedores = listOf(
                proveedorEjemplo(id = 1L, nombreComercial = "A"),
                proveedorEjemplo(id = 2L, nombreComercial = "B")
            )

            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProveedores() } returns proveedores

            val viewModel = ProveedoresViewModel()
            advanceUntilIdle()

            assertEquals(2, viewModel.proveedoresList.value.size)
            assertEquals("A", viewModel.proveedoresList.value[0].nombreComercial)
            assertEquals("B", viewModel.proveedoresList.value[1].nombreComercial)
        }

        @Test
        fun `empieza con lista vacia antes de que termine la corrutina`() = runTest {
            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProveedores() } returns
                    listOf(proveedorEjemplo())

            val viewModel = ProveedoresViewModel()

            assertTrue(viewModel.proveedoresList.value.isEmpty())

            advanceUntilIdle()

            assertEquals(1, viewModel.proveedoresList.value.size)
        }

        @Test
        fun `deja la lista vacia si el repositorio devuelve lista vacia`() = runTest {
            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProveedores() } returns emptyList()

            val viewModel = ProveedoresViewModel()
            advanceUntilIdle()

            assertTrue(viewModel.proveedoresList.value.isEmpty())
        }

        @Test
        fun `deja la lista vacia si el repositorio lanza excepcion`() = runTest {
            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProveedores() } throws
                    Exception("Fallo de red")

            val viewModel = ProveedoresViewModel()
            advanceUntilIdle()

            assertTrue(viewModel.proveedoresList.value.isEmpty())
        }

        @Test
        fun `llama a getProveedores exactamente una vez`() = runTest {
            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProveedores() } returns emptyList()

            ProveedoresViewModel()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                anyConstructed<ProveedoresRepository>().getProveedores()
            }
        }
    }

    @Nested
    @DisplayName("proveedoresList")
    inner class ProveedoresList {

        @Test
        fun `es un StateFlow con la lista mapeada correctamente`() = runTest {
            val proveedor = proveedorEjemplo(
                id = 99L,
                nombreComercial = "Proveedor Test",
                correo = "test@proveedor.com",
                telefono = "+56900000000",
                estado = "INACTIVO"
            )

            mockkConstructor(ProveedoresRepository::class)
            coEvery { anyConstructed<ProveedoresRepository>().getProveedores() } returns
                    listOf(proveedor)

            val viewModel = ProveedoresViewModel()
            advanceUntilIdle()

            val obtenido = viewModel.proveedoresList.value.first()
            assertEquals(99L, obtenido.id)
            assertEquals("Proveedor Test", obtenido.nombreComercial)
            assertEquals("test@proveedor.com", obtenido.correo)
            assertEquals("+56900000000", obtenido.telefono)
            assertEquals("INACTIVO", obtenido.estado)
        }
    }
}