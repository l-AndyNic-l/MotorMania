package com.example.motormania.viewmodel

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.motormania.data.local.AppDataBase
import com.example.motormania.data.local.ConsumoEntity
import com.example.motormania.data.local.ProductoEntity
import com.example.motormania.model.ConsumoErrores
import io.mockk.every
import io.mockk.mockkObject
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
@DisplayName("ConsumoViewModel")
@ExtendWith(RobolectricExtension::class)
@Config(sdk = [33])
class ConsumoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val directExecutor = Executor { it.run() }

    private lateinit var app: Application
    private lateinit var db: AppDataBase
    private lateinit var viewModel: ConsumoViewModel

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

        viewModel = ConsumoViewModel(app)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
        db.close()
    }

    private fun productoEntityEjemplo(
        codigo: Int = 5,
        cantidad: Int = 10
    ) = ProductoEntity(
        codigo = codigo,
        img = "img.png",
        nombre = "Llanta",
        categoria = "Repuestos",
        precio = 50,
        cantidad = cantidad,
        stockMinimo = 3,
        stockObjetivo = 20,
        zona = "A",
        repisa = 1,
        estante = 2
    )

    private fun consumoEntityEjemplo(
        codigo: Int = 1,
        usuario: Int = 10,
        producto: Int = 5,
        cantidad: Int = 2
    ) = ConsumoEntity(
        codigo = codigo,
        usuario = usuario,
        producto = producto,
        cantidad = cantidad
    )

    private fun llenarFormularioValido() {
        viewModel.onCodigoChange("1")
        viewModel.onUsuarioChange("10")
        viewModel.onProductoChange("5")
        viewModel.onCantidadChange("2")
    }

    @Nested
    @DisplayName("estado inicial")
    inner class EstadoInicial {

        @Test
        fun `empieza con valores por defecto`() {
            val estado = viewModel.estado.value

            assertEquals("", estado.codigo)
            assertEquals("", estado.usuario)
            assertEquals("", estado.producto)
            assertEquals("", estado.cantidad)
            assertFalse(estado.guardadoExitosamente)
        }

        @Test
        fun `la lista de consumos empieza vacia`() {
            assertTrue(viewModel.consumos.value.isEmpty())
        }
    }

    @Nested
    @DisplayName("onXxxChange()")
    inner class OnChange {

        @Test
        fun `onCodigoChange actualiza y limpia el error`() = runTest {
            viewModel.onCodigoChange("abc")
            viewModel.validarFormulario()
            advanceUntilIdle()

            viewModel.onCodigoChange("1")

            assertEquals("1", viewModel.estado.value.codigo)
            assertNull(viewModel.estado.value.errores.codigo)
        }

        @Test
        fun `onUsuarioChange actualiza y limpia el error`() {
            viewModel.onUsuarioChange("10")

            assertEquals("10", viewModel.estado.value.usuario)
            assertNull(viewModel.estado.value.errores.usuario)
        }

        @Test
        fun `onProductoChange actualiza y limpia el error`() {
            viewModel.onProductoChange("5")

            assertEquals("5", viewModel.estado.value.producto)
            assertNull(viewModel.estado.value.errores.producto)
        }

        @Test
        fun `onCantidadChange actualiza y limpia el error`() {
            viewModel.onCantidadChange("3")

            assertEquals("3", viewModel.estado.value.cantidad)
            assertNull(viewModel.estado.value.errores.cantidad)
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
        fun `retorna false con campos vacios`() = runTest {
            assertFalse(viewModel.validarFormulario())

            val errores = viewModel.estado.value.errores
            assertEquals("Campo obligatorio", errores.codigo)
            assertEquals("Campo obligatorio", errores.usuario)
            assertEquals("Campo obligatorio", errores.producto)
            assertEquals("Campo obligatorio", errores.cantidad)
        }

        @Test
        fun `retorna false con codigo no numerico`() = runTest {
            viewModel.onCodigoChange("abc")
            viewModel.onUsuarioChange("10")
            viewModel.onProductoChange("5")
            viewModel.onCantidadChange("2")

            assertFalse(viewModel.validarFormulario())
            assertEquals("Código no válido", viewModel.estado.value.errores.codigo)
        }

        @Test
        fun `retorna false con usuario no valido`() = runTest {
            viewModel.onCodigoChange("1")
            viewModel.onUsuarioChange("-3")
            viewModel.onProductoChange("5")
            viewModel.onCantidadChange("2")

            assertFalse(viewModel.validarFormulario())
            assertEquals("Usuario no válido", viewModel.estado.value.errores.usuario)
        }

        @Test
        fun `retorna false con cantidad no valida`() = runTest {
            viewModel.onCodigoChange("1")
            viewModel.onUsuarioChange("10")
            viewModel.onProductoChange("5")
            viewModel.onCantidadChange("0")

            assertFalse(viewModel.validarFormulario())
            assertEquals("Debe ser una cantidad válida", viewModel.estado.value.errores.cantidad)
        }

        @Test
        fun `retorna false cuando el producto no existe en la BD`() = runTest {
            llenarFormularioValido()

            assertFalse(viewModel.validarFormulario())
            assertEquals(
                "Producto no encontrado",
                viewModel.estado.value.errores.producto
            )
        }

        @Test
        fun `retorna false cuando el stock es insuficiente`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(cantidad = 1))
            llenarFormularioValido()

            assertFalse(viewModel.validarFormulario())
            assertEquals(
                "Stock insuficiente (disponible: 1)",
                viewModel.estado.value.errores.cantidad
            )
        }

        @Test
        fun `retorna true con formulario valido y stock suficiente`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(cantidad = 10))
            llenarFormularioValido()

            assertTrue(viewModel.validarFormulario())
            assertEquals(ConsumoErrores(), viewModel.estado.value.errores)
        }
    }

    @Nested
    @DisplayName("limpiarCampos()")
    inner class LimpiarCampos {

        @Test
        fun `deja los cuatro campos vacios`() {
            llenarFormularioValido()

            viewModel.limpiarCampos()

            val estado = viewModel.estado.value
            assertEquals("", estado.codigo)
            assertEquals("", estado.usuario)
            assertEquals("", estado.producto)
            assertEquals("", estado.cantidad)
        }
    }

    @Nested
    @DisplayName("guardar()")
    inner class Guardar {

        @Test
        fun `con formulario invalido no inserta nada`() = runTest {
            viewModel.onCodigoChange("abc")

            viewModel.guardar()
            advanceUntilIdle()

            assertTrue(db.consumoDao().obtenerTodos().isEmpty())
        }

        @Test
        fun `con guardado exitoso marca guardadoExitosamente y limpia campos`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))
            llenarFormularioValido()

            viewModel.guardar()
            advanceUntilIdle()

            assertTrue(viewModel.estado.value.guardadoExitosamente)
            assertEquals("", viewModel.estado.value.codigo)
            assertEquals("", viewModel.estado.value.producto)
        }

        @Test
        fun `descuenta el stock del producto`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))
            llenarFormularioValido()

            viewModel.guardar()
            advanceUntilIdle()

            val producto = db.productoDao().obtenerPorId(5)
            assertEquals(8, producto?.cantidad)
        }

        @Test
        fun `inserta el consumo en la BD`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))
            llenarFormularioValido()

            viewModel.guardar()
            advanceUntilIdle()

            val consumos = db.consumoDao().obtenerTodos()
            assertEquals(1, consumos.size)
            assertEquals(5, consumos.first().producto)
            assertEquals(2, consumos.first().cantidad)
        }

        @Test
        fun `si el producto no existe marca error en producto`() = runTest {
            llenarFormularioValido()

            viewModel.guardar()
            advanceUntilIdle()

            assertEquals("Producto no encontrado", viewModel.estado.value.errores.producto)
            assertFalse(viewModel.estado.value.guardadoExitosamente)
        }

        @Test
        fun `si el stock es insuficiente marca error en cantidad`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 1))
            llenarFormularioValido()

            viewModel.guardar()
            advanceUntilIdle()

            assertEquals(
                "Stock insuficiente (disponible: 1)",
                viewModel.estado.value.errores.cantidad
            )
            assertFalse(viewModel.estado.value.guardadoExitosamente)
        }
    }

    @Nested
    @DisplayName("obtenerConsumos()")
    inner class ObtenerConsumos {

        @Test
        fun `actualiza la lista de consumos`() = runTest {
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 1))
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 2))

            viewModel.obtenerConsumos()
            advanceUntilIdle()

            assertEquals(2, viewModel.consumos.value.size)
            assertEquals("1", viewModel.consumos.value[0].codigo)
            assertEquals("2", viewModel.consumos.value[1].codigo)
        }
    }

    @Nested
    @DisplayName("obtenerConsumo()")
    inner class ObtenerConsumo {

        @Test
        fun `carga el consumo en el estado si existe`() = runTest {
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 1, cantidad = 4))

            viewModel.obtenerConsumo("1")
            advanceUntilIdle()

            assertEquals("1", viewModel.estado.value.codigo)
            assertEquals("4", viewModel.estado.value.cantidad)
        }

        @Test
        fun `no cambia el estado si no existe`() = runTest {
            val estadoAntes = viewModel.estado.value

            viewModel.obtenerConsumo("999")
            advanceUntilIdle()

            assertEquals(estadoAntes, viewModel.estado.value)
        }
    }

    @Nested
    @DisplayName("actualizarVenta()")
    inner class ActualizarVenta {

        @Test
        fun `actualiza el consumo y marca guardadoExitosamente`() = runTest {
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 1, cantidad = 2))
            llenarFormularioValido()

            viewModel.actualizarVenta()
            advanceUntilIdle()

            assertTrue(viewModel.estado.value.guardadoExitosamente)
        }
    }

    @Nested
    @DisplayName("eliminarVenta()")
    inner class EliminarVenta {

        @Test
        fun `elimina el consumo con el codigo correcto`() = runTest {
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 7))

            viewModel.eliminarVenta("7")
            advanceUntilIdle()

            assertNull(db.consumoDao().obtenerPorId(7))
        }
    }
}