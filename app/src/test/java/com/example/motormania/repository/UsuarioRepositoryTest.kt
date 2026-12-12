package com.example.motormania.repository

import com.example.motormania.data.local.UsuarioDao
import com.example.motormania.data.local.UsuarioEntity
import com.example.motormania.model.UsuarioUiState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("UsuarioRepository")
class UsuarioRepositoryTest {

    private lateinit var dao: UsuarioDao
    private lateinit var repository: UsuarioRepository

    @BeforeEach
    fun setUp() {
        dao = mockk()
        repository = UsuarioRepository(dao)
    }

    private fun entityEjemplo(
        nombre: String = "Juan",
        apellido: String = "Pérez",
        nickname: String = "juanp",
        fechaNacimiento: String = "1990-01-01",
        correo: String = "juan@ejemplo.com",
        clave: String = "1234",
        direccion: String = "Av. Siempre Viva 123",
        promociones: String = "Suscrito",
        tipo_usuario: String = "Cliente"
    ) = UsuarioEntity(
        nombre = nombre,
        apellido = apellido,
        nickname = nickname,
        fechaNacimiento = fechaNacimiento,
        correo = correo,
        clave = clave,
        direccion = direccion,
        promociones = promociones,
        tipo_usuario = tipo_usuario
    )

    private fun uiStateEjemplo(
        nombre: String = "Juan",
        apellido: String = "Pérez",
        nickname: String = "juanp",
        fechaNacimiento: String = "1990-01-01",
        correo: String = "juan@ejemplo.com",
        clave: String = "1234",
        direccion: String = "Av. Siempre Viva 123",
        promociones: Boolean = true,
        tipo_usuario: String = "Cliente"
    ) = UsuarioUiState(
        nombre = nombre,
        apellido = apellido,
        nickname = nickname,
        fechaNacimiento = fechaNacimiento,
        correo = correo,
        clave = clave,
        direccion = direccion,
        promociones = promociones,
        tipo_usuario = tipo_usuario
    )

    @Nested
    @DisplayName("guardar()")
    inner class Guardar {

        @Test
        fun `mapea todos los campos al Entity`() = runTest {
            val capturado = slot<UsuarioEntity>()
            coEvery { dao.insertar(capture(capturado)) } returns Unit

            repository.guardar(uiStateEjemplo())

            val enviado = capturado.captured
            assertEquals("Juan", enviado.nombre)
            assertEquals("Pérez", enviado.apellido)
            assertEquals("juanp", enviado.nickname)
            assertEquals("1990-01-01", enviado.fechaNacimiento)
            assertEquals("juan@ejemplo.com", enviado.correo)
            assertEquals("1234", enviado.clave)
            assertEquals("Av. Siempre Viva 123", enviado.direccion)
            assertEquals("Cliente", enviado.tipo_usuario)
        }

        @Test
        fun `convierte promociones true a Suscrito`() = runTest {
            val capturado = slot<UsuarioEntity>()
            coEvery { dao.insertar(capture(capturado)) } returns Unit

            repository.guardar(uiStateEjemplo(promociones = true))

            assertEquals("Suscrito", capturado.captured.promociones)
        }

        @Test
        fun `convierte promociones false a No Suscrito`() = runTest {
            val capturado = slot<UsuarioEntity>()
            coEvery { dao.insertar(capture(capturado)) } returns Unit

            repository.guardar(uiStateEjemplo(promociones = false))

            assertEquals("No Suscrito", capturado.captured.promociones)
        }

        @Test
        fun `llama al DAO insertar una vez`() = runTest {
            coEvery { dao.insertar(any()) } returns Unit

            repository.guardar(uiStateEjemplo())

            coVerify(exactly = 1) { dao.insertar(any()) }
        }
    }

    @Nested
    @DisplayName("obtenerTodos()")
    inner class ObtenerTodos {

        @Test
        fun `mapea correctamente Entity a UiState`() = runTest {
            coEvery { dao.obtenerTodos() } returns listOf(entityEjemplo())

            val resultado = repository.obtenerTodos()

            assertEquals(1, resultado.size)
            val ui = resultado.first()
            assertEquals("Juan", ui.nombre)
            assertEquals("Pérez", ui.apellido)
            assertEquals("juanp", ui.nickname)
            assertEquals("1990-01-01", ui.fechaNacimiento)
            assertEquals("juan@ejemplo.com", ui.correo)
            assertEquals("1234", ui.clave)
            assertEquals("Av. Siempre Viva 123", ui.direccion)
            assertEquals("Cliente", ui.tipo_usuario)
        }

        @Test
        fun `convierte promociones Suscrito a true`() = runTest {
            coEvery { dao.obtenerTodos() } returns
                    listOf(entityEjemplo(promociones = "Suscrito"))

            val ui = repository.obtenerTodos().first()

            assertTrue(ui.promociones)
        }

        @Test
        fun `convierte promociones No Suscrito a false`() = runTest {
            coEvery { dao.obtenerTodos() } returns
                    listOf(entityEjemplo(promociones = "No Suscrito"))

            val ui = repository.obtenerTodos().first()

            assertFalse(ui.promociones)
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
    @DisplayName("obtenerPorCorreo()")
    inner class ObtenerPorCorreo {

        @Test
        fun `retorna UiState cuando existe`() = runTest {
            coEvery { dao.obtenerPorId("juan@ejemplo.com") } returns entityEjemplo()

            val resultado = repository.obtenerPorCorreo("juan@ejemplo.com")

            assertEquals("juan@ejemplo.com", resultado?.correo)
            assertEquals("Juan", resultado?.nombre)
        }

        @Test
        fun `retorna null cuando no existe`() = runTest {
            coEvery { dao.obtenerPorId("noexiste@ejemplo.com") } returns null

            assertNull(repository.obtenerPorCorreo("noexiste@ejemplo.com"))
        }

        @Test
        fun `pasa el correo correcto al DAO`() = runTest {
            coEvery { dao.obtenerPorId(any()) } returns null

            repository.obtenerPorCorreo("test@correo.com")

            coVerify(exactly = 1) { dao.obtenerPorId("test@correo.com") }
        }
    }

    @Nested
    @DisplayName("actualizar()")
    inner class Actualizar {

        @Test
        fun `delega al DAO con el Entity mapeado`() = runTest {
            val capturado = slot<UsuarioEntity>()
            coEvery { dao.actualizar(capture(capturado)) } returns Unit

            repository.actualizar(uiStateEjemplo(correo = "nuevo@ejemplo.com"))

            assertEquals("nuevo@ejemplo.com", capturado.captured.correo)
        }

        @Test
        fun `convierte promociones true a Suscrito al actualizar`() = runTest {
            val capturado = slot<UsuarioEntity>()
            coEvery { dao.actualizar(capture(capturado)) } returns Unit

            repository.actualizar(uiStateEjemplo(promociones = true))

            assertEquals("Suscrito", capturado.captured.promociones)
        }

        @Test
        fun `convierte promociones false a No Suscrito al actualizar`() = runTest {
            val capturado = slot<UsuarioEntity>()
            coEvery { dao.actualizar(capture(capturado)) } returns Unit

            repository.actualizar(uiStateEjemplo(promociones = false))

            assertEquals("No Suscrito", capturado.captured.promociones)
        }

        @Test
        fun `llama al DAO actualizar una vez`() = runTest {
            coEvery { dao.actualizar(any()) } returns Unit

            repository.actualizar(uiStateEjemplo())

            coVerify(exactly = 1) { dao.actualizar(any()) }
        }
    }

    @Nested
    @DisplayName("eliminar()")
    inner class Eliminar {

        @Test
        fun `delega al DAO con el correo correcto`() = runTest {
            coEvery { dao.eliminar("juan@ejemplo.com") } returns Unit

            repository.eliminar("juan@ejemplo.com")

            coVerify(exactly = 1) { dao.eliminar("juan@ejemplo.com") }
        }

        @Test
        fun `funciona con cualquier correo`() = runTest {
            coEvery { dao.eliminar(any()) } returns Unit

            repository.eliminar("otro@correo.com")

            coVerify(exactly = 1) { dao.eliminar("otro@correo.com") }
        }
    }
}