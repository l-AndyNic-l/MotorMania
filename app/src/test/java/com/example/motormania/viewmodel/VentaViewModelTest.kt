package com.example.motormania.viewmodel

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.motormania.data.local.AppDataBase
import com.example.motormania.data.local.ProductoEntity
import com.example.motormania.data.local.VentaEntity
import com.example.motormania.model.VentaErrores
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
@DisplayName("VentaViewModel")
@ExtendWith(RobolectricExtension::class)
@Config(sdk = [33])
class VentaViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val directExecutor = Executor { it.run() }
    private lateinit var app: Application
    private lateinit var db: AppDataBase
    private lateinit var viewModel: VentaViewModel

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

        viewModel = VentaViewModel(app)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
        db.close()
    }

    private fun productoEntityEjemplo(
        codigo: Int = 5,
        cantidad: Int = 10,
        precio: Int = 50
    ) = ProductoEntity(
        codigo = codigo,
        img = "img.png",
        nombre = "Llanta",
        categoria = "Repuestos",
        precio = precio,
        cantidad = cantidad,
        stockMinimo = 3,
        stockObjetivo = 20,
        zona = "A",
        repisa = 1,
        estante = 2
    )

    private fun ventaEntityEjemplo(
        codigo: Int = 1,
        usuario: Int = 10,
        boleta: Int = 100,
        producto: Int = 5,
        cantidad: Int = 2,
        total: Int = 100,
        estado: String = "PAGADO"
    ) = VentaEntity(
        codigo = codigo,
        usuario = usuario,
        boleta = boleta,
        producto = producto,
        cantidad = cantidad,
        total = total,
        estado = estado
    )

    private fun llenarFormularioValido() {
        viewModel.onCodigoChange("1")
        viewModel.onUsuarioChange("10")
        viewModel.onBoletaChange("100")
        viewModel.onProductoChange("5")
        viewModel.onCantidadChange("2")
        viewModel.onTotalChange("100")
        viewModel.onEstadoChange("PAGADO")
    }

    @Nested
    @DisplayName("estado inicial")
    inner class EstadoInicial {

        @Test
        fun `empieza con valores por defecto`() {
            val estado = viewModel.estado.value

            assertEquals("", estado.codigo)
            assertEquals("", estado.usuario)
            assertEquals("", estado.boleta)
            assertEquals("", estado.producto)
            assertEquals("", estado.cantidad)
            assertEquals("", estado.total)
            assertEquals("", estado.estado)
            assertFalse(estado.guardadoExitosamente)
        }

        @Test
        fun `la lista de ventas empieza vacia`() {
            assertTrue(viewModel.ventas.value.isEmpty())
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
        fun `onBoletaChange actualiza y limpia el error`() {
            viewModel.onBoletaChange("100")

            assertEquals("100", viewModel.estado.value.boleta)
            assertNull(viewModel.estado.value.errores.boleta)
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
        fun `onTotalChange actualiza y limpia el error`() {
            viewModel.onTotalChange("150")

            assertEquals("150", viewModel.estado.value.total)
            assertNull(viewModel.estado.value.errores.total)
        }

        @Test
        fun `onEstadoChange actualiza y limpia el error`() {
            viewModel.onEstadoChange("PENDIENTE")

            assertEquals("PENDIENTE", viewModel.estado.value.estado)
            assertNull(viewModel.estado.value.errores.estado)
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
            assertEquals("Campo obligatorio", errores.boleta)
            assertEquals("Campo obligatorio", errores.producto)
            assertEquals("Campo obligatorio", errores.cantidad)
            assertEquals("Campo obligatorio", errores.estado)
        }

        @Test
        fun `retorna false con codigo no numerico`() = runTest {
            viewModel.onCodigoChange("abc")
            viewModel.onUsuarioChange("10")
            viewModel.onBoletaChange("100")
            viewModel.onProductoChange("5")
            viewModel.onCantidadChange("2")
            viewModel.onEstadoChange("PAGADO")

            assertFalse(viewModel.validarFormulario())
            assertEquals("Código no válido", viewModel.estado.value.errores.codigo)
        }

        @Test
        fun `retorna false con boleta no valida`() = runTest {
            viewModel.onCodigoChange("1")
            viewModel.onUsuarioChange("10")
            viewModel.onBoletaChange("-5")
            viewModel.onProductoChange("5")
            viewModel.onCantidadChange("2")
            viewModel.onEstadoChange("PAGADO")

            assertFalse(viewModel.validarFormulario())
            assertEquals("Boleta no válido", viewModel.estado.value.errores.boleta)
        }

        @Test
        fun `retorna false con estado vacio`() = runTest {
            viewModel.onCodigoChange("1")
            viewModel.onUsuarioChange("10")
            viewModel.onBoletaChange("100")
            viewModel.onProductoChange("5")
            viewModel.onCantidadChange("2")

            assertFalse(viewModel.validarFormulario())
            assertEquals("Campo obligatorio", viewModel.estado.value.errores.estado)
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
            assertEquals(VentaErrores(), viewModel.estado.value.errores)
        }
    }

    @Nested
    @DisplayName("limpiarCampos()")
    inner class LimpiarCampos {

        @Test
        fun `deja los siete campos vacios`() {
            llenarFormularioValido()

            viewModel.limpiarCampos()

            val estado = viewModel.estado.value
            assertEquals("", estado.codigo)
            assertEquals("", estado.usuario)
            assertEquals("", estado.boleta)
            assertEquals("", estado.producto)
            assertEquals("", estado.cantidad)
            assertEquals("", estado.total)
            assertEquals("", estado.estado)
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

            assertTrue(db.ventaDao().obtenerTodos().isEmpty())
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
        fun `inserta la venta en la BD`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))
            llenarFormularioValido()

            viewModel.guardar()
            advanceUntilIdle()

            val ventas = db.ventaDao().obtenerTodos()
            assertEquals(1, ventas.size)
            assertEquals(5, ventas.first().producto)
            assertEquals(2, ventas.first().cantidad)
            assertEquals(100, ventas.first().boleta)
            assertEquals("PAGADO", ventas.first().estado)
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
    @DisplayName("obtenerVentas()")
    inner class ObtenerVentas {

        @Test
        fun `actualiza la lista de ventas`() = runTest {
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 1))
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 2))

            viewModel.obtenerVentas()
            advanceUntilIdle()

            assertEquals(2, viewModel.ventas.value.size)
            assertEquals("1", viewModel.ventas.value[0].codigo)
            assertEquals("2", viewModel.ventas.value[1].codigo)
        }
    }

    @Nested
    @DisplayName("obtenerVenta()")
    inner class ObtenerVenta {

        @Test
        fun `carga la venta en el estado si existe`() = runTest {
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 1, cantidad = 4))

            viewModel.obtenerVenta("1")
            advanceUntilIdle()

            assertEquals("1", viewModel.estado.value.codigo)
            assertEquals("4", viewModel.estado.value.cantidad)
        }

        @Test
        fun `no cambia el estado si no existe`() = runTest {
            val estadoAntes = viewModel.estado.value

            viewModel.obtenerVenta("999")
            advanceUntilIdle()

            assertEquals(estadoAntes, viewModel.estado.value)
        }
    }

    @Nested
    @DisplayName("actualizarVenta()")
    inner class ActualizarVenta {

        @Test
        fun `actualiza la venta y marca guardadoExitosamente`() = runTest {
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 1, cantidad = 2))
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
        fun `elimina la venta con el codigo correcto`() = runTest {
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 7))

            viewModel.eliminarVenta("7")
            advanceUntilIdle()

            assertNull(db.ventaDao().obtenerPorId(7))
        }
    }

    @Nested
    @DisplayName("calcularTotal()")
    inner class CalcularTotal {

        @Test
        fun `calcula el total como precio por cantidad`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, precio = 50))
            viewModel.onProductoChange("5")
            viewModel.onCantidadChange("3")

            viewModel.calcularTotal()
            advanceUntilIdle()

            assertEquals("150", viewModel.estado.value.total)
        }

        @Test
        fun `limpia el error de total al calcular`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, precio = 50))
            viewModel.onProductoChange("5")
            viewModel.onCantidadChange("2")

            viewModel.calcularTotal()
            advanceUntilIdle()

            assertNull(viewModel.estado.value.errores.total)
        }

        @Test
        fun `total es 0 si el producto no existe`() = runTest {
            viewModel.onProductoChange("999")
            viewModel.onCantidadChange("3")

            viewModel.calcularTotal()
            advanceUntilIdle()

            assertEquals("0", viewModel.estado.value.total)
        }

        @Test
        fun `total es 0 si la cantidad no es numerica`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, precio = 50))
            viewModel.onProductoChange("5")
            viewModel.onCantidadChange("abc")

            viewModel.calcularTotal()
            advanceUntilIdle()

            assertEquals("0", viewModel.estado.value.total)
        }

        @Test
        fun `total se actualiza al cambiar cantidad y recalcular`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, precio = 50))
            viewModel.onProductoChange("5")
            viewModel.onCantidadChange("2")

            viewModel.calcularTotal()
            advanceUntilIdle()
            assertEquals("100", viewModel.estado.value.total)

            viewModel.onCantidadChange("4")
            viewModel.calcularTotal()
            advanceUntilIdle()
            assertEquals("200", viewModel.estado.value.total)
        }
    }
}