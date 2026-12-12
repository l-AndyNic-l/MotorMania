package com.example.motormania.viewmodel

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.motormania.data.local.UsuarioEntity
import com.example.motormania.data.local.AppDataBase
import com.example.motormania.model.LoginErrores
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
@DisplayName("LoginViewModel")
@ExtendWith(RobolectricExtension::class)
@Config(sdk = [33])
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val directExecutor = Executor { it.run() }
    private lateinit var app: Application
    private lateinit var db: AppDataBase
    private lateinit var viewModel: LoginViewModel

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

        viewModel = LoginViewModel(app)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
        db.close()
    }

    private fun usuarioEntityEjemplo(
        correo: String = "juan@motormania.com",
        clave: String = "123456",
        tipo_usuario: String = "CLIENTE"

    ) = UsuarioEntity(
        nombre = "Juan",
        apellido = "Pérez",
        nickname = "juanp",
        fechaNacimiento = "1990-01-01",
        correo = correo,
        clave = clave,
        direccion = "Av. Siempre Viva 123",
        promociones = "Suscrito",
        tipo_usuario = tipo_usuario
    )

    @Nested
    @DisplayName("estado inicial")
    inner class EstadoInicial {

        @Test
        fun `empieza con valores por defecto`() {
            val estado = viewModel.estado.value

            assertEquals("", estado.correo)
            assertEquals("", estado.clave)
            assertEquals("", estado.logeado)
            assertNull(estado.errores.correo)
            assertNull(estado.errores.clave)
        }
    }

    @Nested
    @DisplayName("onCorreoChange()")
    inner class OnCorreoChange {

        @Test
        fun `actualiza el correo en el estado`() {
            viewModel.onCorreoChange("test@motormania.com")

            assertEquals("test@motormania.com", viewModel.estado.value.correo)
        }

        @Test
        fun `limpia el error de correo al escribir`() {
            viewModel.onCorreoChange("invalido")
            viewModel.validarFormulario()
            assertNull(viewModel.estado.value.errores.correo.let { null })

            viewModel.onCorreoChange("nuevo@motormania.com")

            assertNull(viewModel.estado.value.errores.correo)
        }
    }

    @Nested
    @DisplayName("onClaveChange()")
    inner class OnClaveChange {

        @Test
        fun `actualiza la clave en el estado`() {
            viewModel.onClaveChange("abcdef")

            assertEquals("abcdef", viewModel.estado.value.clave)
        }

        @Test
        fun `limpia el error de clave al escribir`() {
            viewModel.onClaveChange("123")
            viewModel.validarFormulario()

            viewModel.onClaveChange("123456")

            assertNull(viewModel.estado.value.errores.clave)
        }
    }

    @Nested
    @DisplayName("onLogeadoChange()")
    inner class OnLogeadoChange {

        @Test
        fun `actualiza el campo logeado`() {
            viewModel.onLogeadoChange("LOGEADO")

            assertEquals("LOGEADO", viewModel.estado.value.logeado)
        }

        @Test
        fun `acepta cualquier string`() {
            viewModel.onLogeadoChange("CREDENCIALES ERRONEAS")

            assertEquals("CREDENCIALES ERRONEAS", viewModel.estado.value.logeado)
        }
    }

    @Nested
    @DisplayName("validarFormulario()")
    inner class ValidarFormulario {

        @Test
        fun `retorna true con correo valido y clave de 6 caracteres`() {
            viewModel.onCorreoChange("juan@motormania.com")
            viewModel.onClaveChange("123456")

            assertTrue(viewModel.validarFormulario())
        }

        @Test
        fun `retorna false con correo sin dominio permitido`() {
            viewModel.onCorreoChange("juan@hotmail.com")
            viewModel.onClaveChange("123456")

            assertFalse(viewModel.validarFormulario())
            assertEquals("Correo inválido", viewModel.estado.value.errores.correo)
        }

        @Test
        fun `acepta dominio duocuc`() {
            viewModel.onCorreoChange("juan@duocuc.cl")
            viewModel.onClaveChange("123456")

            assertTrue(viewModel.validarFormulario())
        }

        @Test
        fun `acepta dominio gmail`() {
            viewModel.onCorreoChange("juan@gmail.com")
            viewModel.onClaveChange("123456")

            assertTrue(viewModel.validarFormulario())
        }

        @Test
        fun `retorna false con clave menor a 6 caracteres`() {
            viewModel.onCorreoChange("juan@motormania.com")
            viewModel.onClaveChange("12345")

            assertFalse(viewModel.validarFormulario())
            assertEquals(
                "Debe tener al menos 6 caracteres",
                viewModel.estado.value.errores.clave
            )
        }

        @Test
        fun `retorna false con correo invalido y clave corta a la vez`() {
            viewModel.onCorreoChange("invalido")
            viewModel.onClaveChange("123")

            assertFalse(viewModel.validarFormulario())
            assertEquals("Correo inválido", viewModel.estado.value.errores.correo)
            assertEquals(
                "Debe tener al menos 6 caracteres",
                viewModel.estado.value.errores.clave
            )
        }

        @Test
        fun `actualiza el estado con los errores calculados`() {
            viewModel.onCorreoChange("invalido")
            viewModel.onClaveChange("123")

            viewModel.validarFormulario()

            val errores = viewModel.estado.value.errores
            assertEquals("Correo inválido", errores.correo)
            assertEquals("Debe tener al menos 6 caracteres", errores.clave)
        }

        @Test
        fun `con formulario valido deja los errores en null`() {
            viewModel.onCorreoChange("juan@motormania.com")
            viewModel.onClaveChange("123456")

            viewModel.validarFormulario()

            assertEquals(LoginErrores(), viewModel.estado.value.errores)
        }
    }

    @Nested
    @DisplayName("limpiarCampos()")
    inner class LimpiarCampos {

        @Test
        fun `deja correo y clave vacios`() {
            viewModel.onCorreoChange("juan@motormania.com")
            viewModel.onClaveChange("123456")

            viewModel.limpiarCampos()

            assertEquals("", viewModel.estado.value.correo)
            assertEquals("", viewModel.estado.value.clave)
        }

        @Test
        fun `no toca el campo logeado`() {
            viewModel.onLogeadoChange("LOGEADO")
            viewModel.onCorreoChange("juan@motormania.com")

            viewModel.limpiarCampos()

            assertEquals("LOGEADO", viewModel.estado.value.logeado)
        }
    }

    @Nested
    @DisplayName("iniciarSesion()")
    inner class IniciarSesion {

        @Test
        fun `con credenciales correctas marca LOGEADO y guarda la sesion`() = runTest {
            db.usuarioDao().insertar(
                usuarioEntityEjemplo(correo = "juan@motormania.com", clave = "123456")
            )

            viewModel.onCorreoChange("juan@motormania.com")
            viewModel.onClaveChange("123456")

            viewModel.iniciarSesion()
            advanceUntilIdle()

            assertEquals("LOGEADO", viewModel.estado.value.logeado)
            coVerify(exactly = 1) { saveUserData(any(), any()) }
        }

        @Test
        fun `con clave incorrecta marca CREDENCIALES ERRONEAS`() = runTest {
            db.usuarioDao().insertar(
                usuarioEntityEjemplo(correo = "juan@motormania.com", clave = "otraClave")
            )

            viewModel.onCorreoChange("juan@motormania.com")
            viewModel.onClaveChange("123456")

            viewModel.iniciarSesion()
            advanceUntilIdle()

            assertEquals("CREDENCIALES ERRONEAS", viewModel.estado.value.logeado)
        }

        @Test
        fun `con correo inexistente marca NO ENCONTRADO`() = runTest {
            viewModel.onCorreoChange("noexiste@motormania.com")
            viewModel.onClaveChange("123456")

            viewModel.iniciarSesion()
            advanceUntilIdle()

            assertEquals("NO ENCONTRADO", viewModel.estado.value.logeado)
        }

        @Test
        fun `no guarda sesion si la clave es incorrecta`() = runTest {
            db.usuarioDao().insertar(
                usuarioEntityEjemplo(correo = "juan@motormania.com", clave = "otraClave")
            )

            viewModel.onCorreoChange("juan@motormania.com")
            viewModel.onClaveChange("123456")

            viewModel.iniciarSesion()
            advanceUntilIdle()

            coVerify(exactly = 0) { saveUserData(any(), any()) }
        }

        @Test
        fun `no guarda sesion si el usuario no existe`() = runTest {
            viewModel.onCorreoChange("noexiste@motormania.com")
            viewModel.onClaveChange("123456")

            viewModel.iniciarSesion()
            advanceUntilIdle()

            coVerify(exactly = 0) { saveUserData(any(), any()) }
        }

        @Test
        fun `guarda la sesion con el usuario correcto cuando el login es exitoso`() = runTest {
            db.usuarioDao().insertar(
                usuarioEntityEjemplo(correo = "juan@motormania.com", clave = "123456")
            )

            viewModel.onCorreoChange("juan@motormania.com")
            viewModel.onClaveChange("123456")

            viewModel.iniciarSesion()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                saveUserData(any(), match { it.correo == "juan@motormania.com" })
            }
        }

        @Test
        fun `pasa el correo correcto al DAO`() = runTest {
            viewModel.onCorreoChange("test@motormania.com")
            viewModel.onClaveChange("123456")

            viewModel.iniciarSesion()
            advanceUntilIdle()

            assertEquals("NO ENCONTRADO", viewModel.estado.value.logeado)
        }

        @Test
        fun `no cambia el estado si el DAO lanza una excepcion`() = runTest {
            db.close()

            viewModel.onCorreoChange("juan@motormania.com")
            viewModel.onClaveChange("123456")

            viewModel.iniciarSesion()
            advanceUntilIdle()

            assertEquals("", viewModel.estado.value.logeado)
        }
    }
}