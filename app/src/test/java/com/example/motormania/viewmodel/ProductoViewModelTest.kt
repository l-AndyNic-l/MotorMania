package com.example.motormania.viewmodel

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.motormania.data.local.AppDataBase
import com.example.motormania.data.local.ProductoEntity
import com.example.motormania.model.ProductoErrores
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
@DisplayName("ProductoViewModel")
@ExtendWith(RobolectricExtension::class)
@Config(sdk = [33])
class ProductoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val directExecutor = Executor { it.run() }

    private lateinit var app: Application
    private lateinit var db: AppDataBase
    private lateinit var viewModel: ProductoViewModel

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

        viewModel = ProductoViewModel(app)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
        db.close()
    }

    private fun productoEntityEjemplo(
        codigo: Int = 1,
        img: String = "img.png",
        nombre: String = "Llanta",
        categoria: String = "Repuestos",
        precio: Int = 50,
        cantidad: Int = 7,
        stockMinimo: Int = 3,
        stockObjetivo: Int = 10,
        zona: String = "A",
        repisa: Int = 1,
        estante: Int = 2
    ) = ProductoEntity(
        codigo = codigo,
        img = img,
        nombre = nombre,
        categoria = categoria,
        precio = precio,
        cantidad = cantidad,
        stockMinimo = stockMinimo,
        stockObjetivo = stockObjetivo,
        zona = zona,
        repisa = repisa,
        estante = estante
    )

    private fun llenarFormularioValido() {
        viewModel.onCodigoChange("1")
        viewModel.onImgChange("img.png")
        viewModel.onNombreChange("Llanta")
        viewModel.onCategoriaChange("Repuestos")
        viewModel.onPrecioChange("50")
        viewModel.onCantidadChange("7")
        viewModel.onStockMinimoChange("3")
        viewModel.onStockObjetivo("10")
        viewModel.onZonaChange("A")
        viewModel.onRepisaChange("1")
        viewModel.onEstanteChange("2")
    }

    @Nested
    @DisplayName("estado inicial")
    inner class EstadoInicial {

        @Test
        fun `empieza con valores por defecto`() {
            val estado = viewModel.estado.value

            assertEquals("", estado.codigo)
            assertEquals("", estado.nombre)
            assertEquals("", estado.zona)
            assertFalse(estado.guardadoExitosamente)
        }

        @Test
        fun `la lista de productos empieza vacia`() {
            assertTrue(viewModel.productos.value.isEmpty())
        }
    }

    @Nested
    @DisplayName("onXxxChange()")
    inner class OnChange {

        @Test
        fun `onCodigoChange actualiza y limpia el error`() {
            viewModel.onCodigoChange("1")

            assertEquals("1", viewModel.estado.value.codigo)
            assertNull(viewModel.estado.value.errores.codigo)
        }

        @Test
        fun `onImgChange actualiza y limpia el error`() {
            viewModel.onImgChange("img.png")

            assertEquals("img.png", viewModel.estado.value.img)
            assertNull(viewModel.estado.value.errores.img)
        }

        @Test
        fun `onNombreChange actualiza y limpia el error`() {
            viewModel.onNombreChange("Llanta")

            assertEquals("Llanta", viewModel.estado.value.nombre)
            assertNull(viewModel.estado.value.errores.nombre)
        }

        @Test
        fun `onCategoriaChange actualiza y limpia el error`() {
            viewModel.onCategoriaChange("Repuestos")

            assertEquals("Repuestos", viewModel.estado.value.categoria)
            assertNull(viewModel.estado.value.errores.categoria)
        }

        @Test
        fun `onPrecioChange actualiza y limpia el error`() {
            viewModel.onPrecioChange("50")

            assertEquals("50", viewModel.estado.value.precio)
            assertNull(viewModel.estado.value.errores.precio)
        }

        @Test
        fun `onCantidadChange actualiza y limpia el error`() {
            viewModel.onCantidadChange("7")

            assertEquals("7", viewModel.estado.value.cantidad)
            assertNull(viewModel.estado.value.errores.cantidad)
        }

        @Test
        fun `onStockMinimoChange actualiza y limpia el error`() {
            viewModel.onStockMinimoChange("3")

            assertEquals("3", viewModel.estado.value.stockMinimo)
            assertNull(viewModel.estado.value.errores.stockMinimo)
        }

        @Test
        fun `onStockObjetivo actualiza y limpia el error`() {
            viewModel.onStockObjetivo("10")

            assertEquals("10", viewModel.estado.value.stockObjetivo)
            assertNull(viewModel.estado.value.errores.stockObjetivo)
        }

        @Test
        fun `onZonaChange actualiza y limpia el error`() {
            viewModel.onZonaChange("A")

            assertEquals("A", viewModel.estado.value.zona)
            assertNull(viewModel.estado.value.errores.zona)
        }

        @Test
        fun `onRepisaChange actualiza y limpia el error`() {
            viewModel.onRepisaChange("1")

            assertEquals("1", viewModel.estado.value.repisa)
            assertNull(viewModel.estado.value.errores.repisa)
        }

        @Test
        fun `onEstanteChange actualiza y limpia el error`() {
            viewModel.onEstanteChange("2")

            assertEquals("2", viewModel.estado.value.estante)
            assertNull(viewModel.estado.value.errores.estante)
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
            assertEquals("Campo obligatorio", errores.codigo)
            assertEquals("Campo obligatorio", errores.img)
            assertEquals("Campo obligatorio", errores.nombre)
            assertEquals("Campo obligatorio", errores.categoria)
            assertEquals("Campo obligatorio", errores.precio)
            assertEquals("Campo obligatorio", errores.cantidad)
            assertEquals("Campo obligatorio", errores.stockMinimo)
            assertEquals("Campo obligatorio", errores.stockObjetivo)
            assertEquals("Campo obligatorio", errores.zona)
            assertEquals("Campo obligatorio", errores.repisa)
            assertEquals("Campo obligatorio", errores.estante)
        }

        @Test
        fun `retorna true con formulario valido`() {
            llenarFormularioValido()

            assertTrue(viewModel.validarFormulario())
            assertEquals(ProductoErrores(), viewModel.estado.value.errores)
        }

        @Test
        fun `retorna false con codigo no numerico`() {
            llenarFormularioValido()
            viewModel.onCodigoChange("abc")

            assertFalse(viewModel.validarFormulario())
            assertEquals("Código no válido", viewModel.estado.value.errores.codigo)
        }

        @Test
        fun `retorna false con precio negativo`() {
            llenarFormularioValido()
            viewModel.onPrecioChange("-10")

            assertFalse(viewModel.validarFormulario())
            assertEquals("Debe ser un monto válido", viewModel.estado.value.errores.precio)
        }

        @Test
        fun `acepta precio cero`() {
            llenarFormularioValido()
            viewModel.onPrecioChange("0")

            assertTrue(viewModel.validarFormulario())
        }

        @Test
        fun `retorna false con cantidad negativa`() {
            llenarFormularioValido()
            viewModel.onCantidadChange("-1")

            assertFalse(viewModel.validarFormulario())
            assertEquals(
                "Debe ser una cantidad válida",
                viewModel.estado.value.errores.cantidad
            )
        }

        @Test
        fun `retorna false con stock minimo negativo`() {
            llenarFormularioValido()
            viewModel.onStockMinimoChange("-5")

            assertFalse(viewModel.validarFormulario())
            assertEquals(
                "Debe ser un stock mínimo válido",
                viewModel.estado.value.errores.stockMinimo
            )
        }

        @Test
        fun `retorna false si stock objetivo es menor al minimo`() {
            llenarFormularioValido()
            viewModel.onStockMinimoChange("10")
            viewModel.onStockObjetivo("5")

            assertFalse(viewModel.validarFormulario())
            assertEquals(
                "Debe ser un stock objetivo mayor al minímo",
                viewModel.estado.value.errores.stockObjetivo
            )
        }

        @Test
        fun `retorna false con zona fuera de A-D`() {
            llenarFormularioValido()
            viewModel.onZonaChange("Z")

            assertFalse(viewModel.validarFormulario())
            assertEquals(
                "Las zonas deben ser A, B, C o D",
                viewModel.estado.value.errores.zona
            )
        }

        @Test
        fun `acepta zona en minuscula`() {
            llenarFormularioValido()
            viewModel.onZonaChange("a")

            assertTrue(viewModel.validarFormulario())
        }

        @Test
        fun `retorna false con repisa fuera de 1-5`() {
            llenarFormularioValido()
            viewModel.onRepisaChange("6")

            assertFalse(viewModel.validarFormulario())
            assertEquals(
                "Las repisas son de 1 a 5",
                viewModel.estado.value.errores.repisa
            )
        }

        @Test
        fun `retorna false con estante fuera de 1-9`() {
            llenarFormularioValido()
            viewModel.onEstanteChange("10")

            assertFalse(viewModel.validarFormulario())
            assertEquals(
                "Los estantes son de 1 a 9",
                viewModel.estado.value.errores.estante
            )
        }
    }

    @Nested
    @DisplayName("limpiarCampos()")
    inner class LimpiarCampos {

        @Test
        fun `limpia los once campos de texto`() {
            llenarFormularioValido()

            viewModel.limpiarCampos()

            val estado = viewModel.estado.value
            assertEquals("", estado.codigo)
            assertEquals("", estado.img)
            assertEquals("", estado.nombre)
            assertEquals("", estado.categoria)
            assertEquals("", estado.precio)
            assertEquals("", estado.cantidad)
            assertEquals("", estado.stockMinimo)
            assertEquals("", estado.stockObjetivo)
            assertEquals("", estado.zona)
            assertEquals("", estado.repisa)
            assertEquals("", estado.estante)
        }
    }

    @Nested
    @DisplayName("guardar()")
    inner class Guardar {

        @Test
        fun `guarda el producto en la BD y marca guardadoExitosamente`() = runTest {
            llenarFormularioValido()

            viewModel.guardar()
            advanceUntilIdle()

            assertTrue(viewModel.estado.value.guardadoExitosamente)
            assertEquals(1, db.productoDao().obtenerTodos().size)
        }

        @Test
        fun `guarda los campos correctamente`() = runTest {
            llenarFormularioValido()

            viewModel.guardar()
            advanceUntilIdle()

            val entity = db.productoDao().obtenerPorId(1)
            assertEquals("img.png", entity?.img)
            assertEquals("Llanta", entity?.nombre)
            assertEquals("Repuestos", entity?.categoria)
            assertEquals(50, entity?.precio)
            assertEquals(7, entity?.cantidad)
            assertEquals(3, entity?.stockMinimo)
            assertEquals(3, entity?.stockObjetivo)
            assertEquals("A", entity?.zona)
            assertEquals(1, entity?.repisa)
            assertEquals(2, entity?.estante)
        }

        @Test
        fun `no marca guardadoExitosamente si falla la persistencia`() = runTest {
            llenarFormularioValido()
            db.productoDao().insertar(productoEntityEjemplo(codigo = 1))

            viewModel.guardar()
            advanceUntilIdle()

            assertFalse(viewModel.estado.value.guardadoExitosamente)
        }
    }

    @Nested
    @DisplayName("obtenerProductos()")
    inner class ObtenerProductos {

        @Test
        fun `actualiza la lista de productos`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 1))
            db.productoDao().insertar(productoEntityEjemplo(codigo = 2))

            viewModel.obtenerProductos()
            advanceUntilIdle()

            assertEquals(2, viewModel.productos.value.size)
        }

        @Test
        fun `deja la lista vacia si no hay productos`() = runTest {
            viewModel.obtenerProductos()
            advanceUntilIdle()

            assertTrue(viewModel.productos.value.isEmpty())
        }
    }

    @Nested
    @DisplayName("obtenerTodosStockMinimo()")
    inner class ObtenerTodosStockMinimo {

        @Test
        fun `filtra solo productos con cantidad menor o igual al stock minimo`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 1, cantidad = 2, stockMinimo = 3))
            db.productoDao().insertar(productoEntityEjemplo(codigo = 2, cantidad = 10, stockMinimo = 3))

            viewModel.obtenerTodosStockMinimo()
            advanceUntilIdle()

            assertEquals(1, viewModel.productos.value.size)
            assertEquals("1", viewModel.productos.value.first().codigo)
        }
    }

    @Nested
    @DisplayName("obtenerPorUbicacionExacta()")
    inner class ObtenerPorUbicacionExacta {

        @Test
        fun `filtra por zona, repisa y estante`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 1, zona = "A", repisa = 1, estante = 2))
            db.productoDao().insertar(productoEntityEjemplo(codigo = 2, zona = "B", repisa = 1, estante = 2))

            viewModel.obtenerPorUbicacionExacta("A", "1", "2")
            advanceUntilIdle()

            assertEquals(1, viewModel.productos.value.size)
            assertEquals("1", viewModel.productos.value.first().codigo)
        }
    }

    @Nested
    @DisplayName("obtenerProducto()")
    inner class ObtenerProducto {

        @Test
        fun `carga el producto en el estado si existe`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 1))

            viewModel.obtenerProducto("1")
            advanceUntilIdle()

            assertEquals("1", viewModel.estado.value.codigo)
            assertEquals("Llanta", viewModel.estado.value.nombre)
        }

        @Test
        fun `no cambia el estado si no existe`() = runTest {
            val estadoAntes = viewModel.estado.value

            viewModel.obtenerProducto("999")
            advanceUntilIdle()

            assertEquals(estadoAntes, viewModel.estado.value)
        }
    }

    @Nested
    @DisplayName("actualizarProducto()")
    inner class ActualizarProducto {

        @Test
        fun `actualiza el producto y marca guardadoExitosamente`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 1, nombre = "Viejo"))
            llenarFormularioValido()
            viewModel.onNombreChange("Nuevo")

            viewModel.actualizarProducto()
            advanceUntilIdle()

            assertTrue(viewModel.estado.value.guardadoExitosamente)
            assertEquals("Nuevo", db.productoDao().obtenerPorId(1)?.nombre)
        }
    }

    @Nested
    @DisplayName("eliminarProducto()")
    inner class EliminarProducto {

        @Test
        fun `elimina el producto y recarga la lista`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 7))

            viewModel.eliminarProducto("7")
            advanceUntilIdle()

            assertNull(db.productoDao().obtenerPorId(7))
            assertTrue(viewModel.productos.value.isEmpty())
        }
    }
}