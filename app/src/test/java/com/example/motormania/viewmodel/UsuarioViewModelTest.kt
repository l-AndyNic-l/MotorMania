package com.example.motormania.viewmodel

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.motormania.data.local.UsuarioEntity
import com.example.motormania.model.UsuarioErrores
import com.example.motormania.model.UsuarioUiState
import com.example.motormania.data.local.AppDataBase
import com.example.motormania.sesion.getUsuarioUiStateOnce
import com.example.motormania.sesion.saveUserData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.mockkStatic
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
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.robolectric.annotation.Config
import org.robolectric.junit.jupiter.RobolectricExtension
import java.util.concurrent.Executor

@OptIn(ExperimentalCoroutinesApi::class)
@DisplayName("UsuarioViewModel")
@ExtendWith(RobolectricExtension::class)
@Config(sdk = [33])
class UsuarioViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val directExecutor = Executor { it.run() }
    private lateinit var app: Application
    private lateinit var db: AppDataBase
    private lateinit var viewModel: UsuarioViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        val context = ApplicationProvider.getApplicationContext<Context>()
        app = context as Application

        db = Room.inMemoryDatabaseBuilder(context, AppDataBase::class.java)
            .allowMainThreadQueries()
            .setTransactionExecutor(directExecutor)
            .setQueryExecutor(directExecutor)
            .build()

        mockkObject(AppDataBase)
        every { AppDataBase.getDataBase(any()) } returns db

        mockkStatic(::saveUserData)
        coEvery { saveUserData(any(), any()) } returns Unit
        coEvery { getUsuarioUiStateOnce(any()) } returns null

        viewModel = UsuarioViewModel(app)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
        db.close()
    }

    private fun usuarioEntityEjemplo(
        nombre: String = "Juan",
        apellido: String = "Pérez",
        nickname: String = "juanp",
        fechaNacimiento: String = "1990-01-01",
        correo: String = "juan@motormania.com",
        clave: String = "123456",
        direccion: String = "Av. Siempre Viva 123",
        promociones: String = "Suscrito",
        tipo_usuario: String = "CLIENTE"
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

    private fun llenarFormularioValido() {
        viewModel.onNombreChange("Juan")
        viewModel.onApellidoChange("Pérez")
        viewModel.onNicknameChange("juanp")
        viewModel.onFechaNacimientoChange("1990-01-01")
        viewModel.onCorreoChange("juan@motormania.com")
        viewModel.onClaveChange("123456")
        viewModel.onDireccionChange("Av. Siempre Viva 123")
    }

    @Nested
    @DisplayName("estado inicial")
    inner class EstadoInicial {

        @Test
        fun `empieza con valores por defecto`() {
            val estado = viewModel.estado.value

            assertEquals("", estado.nombre)
            assertEquals("", estado.apellido)
            assertEquals("", estado.nickname)
            assertEquals("", estado.correo)
            assertFalse(estado.promociones)
            assertFalse(estado.guardadoExitosamente)
        }

        @Test
        fun `la lista de usuarios empieza vacia`() {
            assertTrue(viewModel.usuarios.value.isEmpty())
        }
    }

    @Nested
    @DisplayName("onXxxChange()")
    inner class OnChange {

        @Test
        fun `onNombreChange actualiza y limpia el error`() {
            viewModel.onNombreChange("Juan")

            assertEquals("Juan", viewModel.estado.value.nombre)
            assertNull(viewModel.estado.value.errores.nombre)
        }

        @Test
        fun `onApellidoChange actualiza y limpia el error`() {
            viewModel.onApellidoChange("Pérez")

            assertEquals("Pérez", viewModel.estado.value.apellido)
            assertNull(viewModel.estado.value.errores.apellido)
        }

        @Test
        fun `onNicknameChange actualiza y limpia el error`() {
            viewModel.onNicknameChange("juanp")

            assertEquals("juanp", viewModel.estado.value.nickname)
            assertNull(viewModel.estado.value.errores.nickname)
        }

        @Test
        fun `onFechaNacimientoChange actualiza y limpia el error`() {
            viewModel.onFechaNacimientoChange("1990-01-01")

            assertEquals("1990-01-01", viewModel.estado.value.fechaNacimiento)
            assertNull(viewModel.estado.value.errores.fechaNacimiento)
        }

        @Test
        fun `onCorreoChange actualiza y limpia el error`() {
            viewModel.onCorreoChange("juan@motormania.com")

            assertEquals("juan@motormania.com", viewModel.estado.value.correo)
            assertNull(viewModel.estado.value.errores.correo)
        }

        @Test
        fun `onClaveChange actualiza y limpia el error`() {
            viewModel.onClaveChange("123456")

            assertEquals("123456", viewModel.estado.value.clave)
            assertNull(viewModel.estado.value.errores.clave)
        }

        @Test
        fun `onDireccionChange actualiza y limpia el error`() {
            viewModel.onDireccionChange("Av. Siempre Viva 123")

            assertEquals("Av. Siempre Viva 123", viewModel.estado.value.direccion)
            assertNull(viewModel.estado.value.errores.direccion)
        }

        @Test
        fun `onPromociones actualiza el flag`() {
            viewModel.onPromociones(true)

            assertTrue(viewModel.estado.value.promociones)
        }

        @Test
        fun `onTipoUsuarioChange actualiza y limpia el error`() {
            viewModel.onTipoUsuarioChange("ADMIN")

            assertEquals("ADMIN", viewModel.estado.value.tipo_usuario)
            assertNull(viewModel.estado.value.errores.tipo_usuario)
        }

        @Test
        fun `onUpdateGuardadoExitoso actualiza el flag`() {
            viewModel.onUpdateGuardadoExitoso(true)

            assertTrue(viewModel.estado.value.guardadoExitosamente)
        }
    }

    @Nested
    @DisplayName("validarFormulario()")
    inner class ValidarFormulario {

        @Test
        fun `retorna false con campos vacios`() {
            assertFalse(viewModel.validarFormulario())

            val errores = viewModel.estado.value.errores
            assertEquals("Campo obligatorio", errores.nombre)
            assertEquals("Campo obligatorio", errores.apellido)
            assertEquals("Campo obligatorio", errores.fechaNacimiento)
            assertEquals("Campo obligatorio", errores.direccion)
        }

        @Test
        fun `retorna false con nickname corto`() {
            llenarFormularioValido()
            viewModel.onNicknameChange("abc")

            assertFalse(viewModel.validarFormulario())
            assertEquals(
                "Debe tener al menos 3 caracteres",
                viewModel.estado.value.errores.nickname
            )
        }

        @Test
        fun `retorna false con correo de dominio no permitido`() {
            llenarFormularioValido()
            viewModel.onCorreoChange("juan@hotmail.com")

            assertFalse(viewModel.validarFormulario())
            assertEquals("Correo inválido", viewModel.estado.value.errores.correo)
        }

        @Test
        fun `acepta correo duocuc`() {
            llenarFormularioValido()
            viewModel.onCorreoChange("juan@duocuc.cl")

            assertTrue(viewModel.validarFormulario())
        }

        @Test
        fun `acepta correo gmail`() {
            llenarFormularioValido()
            viewModel.onCorreoChange("juan@gmail.com")

            assertTrue(viewModel.validarFormulario())
        }

        @Test
        fun `retorna false con clave corta`() {
            llenarFormularioValido()
            viewModel.onClaveChange("12345")

            assertFalse(viewModel.validarFormulario())
            assertEquals(
                "Debe tener al menos 6 caracteres",
                viewModel.estado.value.errores.clave
            )
        }

        @Test
        fun `retorna true con formulario valido`() {
            llenarFormularioValido()

            assertTrue(viewModel.validarFormulario())
            assertEquals(UsuarioErrores(), viewModel.estado.value.errores)
        }
    }

    @Nested
    @DisplayName("limpiarCampos()")
    inner class LimpiarCampos {

        @Test
        fun `limpia todos los campos de texto`() {
            llenarFormularioValido()

            viewModel.limpiarCampos()

            val estado = viewModel.estado.value
            assertEquals("", estado.nombre)
            assertEquals("", estado.apellido)
            assertEquals("", estado.nickname)
            assertEquals("", estado.fechaNacimiento)
            assertEquals("", estado.correo)
            assertEquals("", estado.clave)
            assertEquals("", estado.direccion)
        }

        @Test
        fun `resetea promociones a false`() {
            viewModel.onPromociones(true)

            viewModel.limpiarCampos()

            assertFalse(viewModel.estado.value.promociones)
        }

        @Test
        fun `deja tipo_usuario en CLIENTE`() {
            viewModel.onTipoUsuarioChange("ADMIN")

            viewModel.limpiarCampos()

            assertEquals("CLIENTE", viewModel.estado.value.tipo_usuario)
        }
    }

    @Nested
    @DisplayName("guardar()")
    inner class Guardar {

        @Test
        fun `guarda el usuario en la BD y llama a saveUserData`() = runTest {
            llenarFormularioValido()
            var onListoInvocado = false

            viewModel.guardar { onListoInvocado = true }
            advanceUntilIdle()

            val usuarios = db.usuarioDao().obtenerTodos()
            assertEquals(1, usuarios.size)
            assertEquals("juan@motormania.com", usuarios.first().correo)
            assertTrue(onListoInvocado)
            coVerify(exactly = 1) { saveUserData(any(), any()) }
        }

        @Test
        fun `fuerza tipo_usuario CLIENTE al guardar`() = runTest {
            llenarFormularioValido()
            viewModel.onTipoUsuarioChange("ADMIN")

            viewModel.guardar { }
            advanceUntilIdle()

            assertEquals(
                "CLIENTE",
                db.usuarioDao().obtenerPorId("juan@motormania.com")?.tipo_usuario
            )
        }

        @Test
        fun `convierte promociones true a Suscrito`() = runTest {
            llenarFormularioValido()
            viewModel.onPromociones(true)

            viewModel.guardar { }
            advanceUntilIdle()

            assertEquals(
                "Suscrito",
                db.usuarioDao().obtenerPorId("juan@motormania.com")?.promociones
            )
        }

        @Test
        fun `convierte promociones false a No Suscrito`() = runTest {
            llenarFormularioValido()
            viewModel.onPromociones(false)

            viewModel.guardar { }
            advanceUntilIdle()

            assertEquals(
                "No Suscrito",
                db.usuarioDao().obtenerPorId("juan@motormania.com")?.promociones
            )
        }

        @Test
        fun `guarda todos los campos correctamente`() = runTest {
            llenarFormularioValido()

            viewModel.guardar { }
            advanceUntilIdle()

            val entity = db.usuarioDao().obtenerPorId("juan@motormania.com")
            assertEquals("Juan", entity?.nombre)
            assertEquals("Pérez", entity?.apellido)
            assertEquals("juanp", entity?.nickname)
            assertEquals("1990-01-01", entity?.fechaNacimiento)
            assertEquals("123456", entity?.clave)
            assertEquals("Av. Siempre Viva 123", entity?.direccion)
        }

        @Test
        fun `no llama a onListo si falla la persistencia`() = runTest {
            llenarFormularioValido()
            var onListoInvocado = false

            db.usuarioDao().insertar(usuarioEntityEjemplo(correo = "juan@motormania.com"))

            viewModel.guardar { onListoInvocado = true }
            advanceUntilIdle()

            assertFalse(onListoInvocado)
        }
    }

    @Nested
    @DisplayName("actualizarUsuario()")
    inner class ActualizarUsuario {

        @Test
        fun `actualiza el usuario en la BD y marca guardadoExitosamente`() = runTest {
            db.usuarioDao().insertar(usuarioEntityEjemplo(correo = "juan@motormania.com"))
            llenarFormularioValido()
            viewModel.onDireccionChange("Nueva dirección 456")

            viewModel.actualizarUsuario()
            advanceUntilIdle()

            assertTrue(viewModel.estado.value.guardadoExitosamente)
            assertEquals(
                "Nueva dirección 456",
                db.usuarioDao().obtenerPorId("juan@motormania.com")?.direccion
            )
            coVerify(exactly = 1) { saveUserData(any(), any()) }
        }

        @Test
        fun `llama a saveUserData tras actualizar`() = runTest {
            db.usuarioDao().insertar(usuarioEntityEjemplo(correo = "juan@motormania.com"))
            llenarFormularioValido()

            viewModel.actualizarUsuario()
            advanceUntilIdle()

            coVerify(exactly = 1) { saveUserData(any(), any()) }
        }
    }

    @Nested
    @DisplayName("actualizarPerfil()")
    inner class ActualizarPerfil {

        @Test
        fun `actualiza el usuario y marca guardadoExitosamente`() = runTest {
            db.usuarioDao().insertar(usuarioEntityEjemplo(correo = "juan@motormania.com"))
            llenarFormularioValido()
            viewModel.onNicknameChange("nuevoNick")

            viewModel.actualizarPerfil()
            advanceUntilIdle()

            assertTrue(viewModel.estado.value.guardadoExitosamente)
            assertEquals(
                "nuevoNick",
                db.usuarioDao().obtenerPorId("juan@motormania.com")?.nickname
            )
        }

        @Test
        fun `no llama a saveUserData en actualizarPerfil`() = runTest {
            db.usuarioDao().insertar(usuarioEntityEjemplo(correo = "juan@motormania.com"))
            llenarFormularioValido()

            viewModel.actualizarPerfil()
            advanceUntilIdle()

            coVerify(exactly = 0) { saveUserData(any(), any()) }
        }
    }

    @Nested
    @DisplayName("obtenerUsuarios()")
    inner class ObtenerUsuarios {

        @Test
        fun `actualiza la lista de usuarios`() = runTest {
            db.usuarioDao().insertar(usuarioEntityEjemplo(correo = "a@motormania.com"))
            db.usuarioDao().insertar(usuarioEntityEjemplo(correo = "b@motormania.com"))

            viewModel.obtenerUsuarios()
            advanceUntilIdle()

            assertEquals(2, viewModel.usuarios.value.size)
        }

        @Test
        fun `deja la lista vacia si no hay usuarios`() = runTest {
            viewModel.obtenerUsuarios()
            advanceUntilIdle()

            assertTrue(viewModel.usuarios.value.isEmpty())
        }
    }

    @Nested
    @DisplayName("obtenerUsuario()")
    inner class ObtenerUsuario {

        @Test
        fun `carga el usuario en el estado si existe`() = runTest {
            db.usuarioDao().insertar(usuarioEntityEjemplo(correo = "juan@motormania.com"))

            viewModel.obtenerUsuario("juan@motormania.com")
            advanceUntilIdle()

            assertEquals("juan@motormania.com", viewModel.estado.value.correo)
            assertEquals("Juan", viewModel.estado.value.nombre)
        }

        @Test
        fun `no cambia el estado si no existe`() = runTest {
            val estadoAntes = viewModel.estado.value

            viewModel.obtenerUsuario("noexiste@motormania.com")
            advanceUntilIdle()

            assertEquals(estadoAntes, viewModel.estado.value)
        }
    }

    @Nested
    @DisplayName("eliminar()")
    inner class Eliminar {

        @Test
        fun `elimina el usuario con el correo correcto`() = runTest {
            db.usuarioDao().insertar(usuarioEntityEjemplo(correo = "juan@motormania.com"))

            viewModel.eliminar("juan@motormania.com")
            advanceUntilIdle()

            assertNull(db.usuarioDao().obtenerPorId("juan@motormania.com"))
        }
    }

    @Nested
    @DisplayName("cargarDesdeSesion()")
    inner class CargarDesdeSesion {

        @Test
        fun `carga los datos de sesión en el estado si existen`() = runTest {
            val sesion = UsuarioUiState(
                nombre = "Sesión",
                apellido = "Guardada",
                nickname = "sesion",
                fechaNacimiento = "2000-01-01",
                correo = "sesion@motormania.com",
                clave = "abcdef",
                direccion = "Calle Falsa 123",
                promociones = true,
                tipo_usuario = "CLIENTE"
            )
            coEvery { getUsuarioUiStateOnce(any()) } returns sesion

            viewModel.cargarDesdeSesion()
            advanceUntilIdle()

            assertEquals("Sesión", viewModel.estado.value.nombre)
            assertEquals("sesion@motormania.com", viewModel.estado.value.correo)
            assertTrue(viewModel.estado.value.promociones)
        }

        @Test
        fun `no cambia el estado si no hay sesión`() = runTest {
            coEvery { getUsuarioUiStateOnce(any()) } returns null
            val estadoAntes = viewModel.estado.value

            viewModel.cargarDesdeSesion()
            advanceUntilIdle()

            assertEquals(estadoAntes, viewModel.estado.value)
        }
    }
}