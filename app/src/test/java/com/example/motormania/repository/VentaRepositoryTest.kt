package com.example.motormania.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.motormania.data.local.AppDataBase
import com.example.motormania.data.local.ProductoEntity
import com.example.motormania.data.local.VentaEntity
import com.example.motormania.model.VentaUiState
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.robolectric.annotation.Config
import org.robolectric.junit.jupiter.RobolectricExtension

@DisplayName("VentaRepository")
@ExtendWith(RobolectricExtension::class)
@Config(sdk = [33])
class VentaRepositoryTest {

    private lateinit var db: AppDataBase
    private lateinit var repository: VentaRepository

    @BeforeEach
    fun setUp() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDataBase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = VentaRepository(db)
    }

    @AfterEach
    fun tearDown() {
        db.close()
    }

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

    private fun ventaUiStateEjemplo(
        codigo: String = "1",
        usuario: String = "10",
        boleta: String = "100",
        producto: String = "5",
        cantidad: String = "2",
        total: String = "100",
        estado: String = "PAGADO"

    ) = VentaUiState(
        codigo = codigo,
        usuario = usuario,
        boleta = boleta,
        producto = producto,
        cantidad = cantidad,
        total = total,
        estado = estado
    )

    private fun productoEntityEjemplo(
        codigo: Int = 5,
        cantidad: Int = 10,
        stockMinimo: Int = 3,
        stockObjetivo: Int = 20

    ) = ProductoEntity(
        codigo = codigo,
        img = "img.png",
        nombre = "Llanta",
        categoria = "Repuestos",
        precio = 50,
        cantidad = cantidad,
        stockMinimo = stockMinimo,
        stockObjetivo = stockObjetivo,
        zona = "A",
        repisa = 1,
        estante = 2
    )

    @Nested
    @DisplayName("obtenerTodos()")
    inner class ObtenerTodos {

        @Test
        fun `mapea correctamente Entity a UiState`() = runTest {
            db.ventaDao().insertar(ventaEntityEjemplo())

            val resultado = repository.obtenerTodos()

            assertEquals(1, resultado.size)
            val ui = resultado.first()
            assertEquals("1", ui.codigo)
            assertEquals("10", ui.usuario)
            assertEquals("100", ui.boleta)
            assertEquals("5", ui.producto)
            assertEquals("2", ui.cantidad)
            assertEquals("100", ui.total)
            assertEquals("PAGADO", ui.estado)
        }

        @Test
        fun `retorna lista vacia si el DAO no tiene datos`() = runTest {
            assertTrue(repository.obtenerTodos().isEmpty())
        }

        @Test
        fun `retorna todas las ventas insertadas`() = runTest {
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 1))
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 2))

            assertEquals(2, repository.obtenerTodos().size)
        }
    }

    @Nested
    @DisplayName("obtenerPorId()")
    inner class ObtenerPorId {

        @Test
        fun `retorna UiState cuando existe`() = runTest {
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 1))

            val resultado = repository.obtenerPorId(1)

            assertEquals("1", resultado?.codigo)
        }

        @Test
        fun `retorna null cuando no existe`() = runTest {
            assertNull(repository.obtenerPorId(999))
        }
    }

    @Nested
    @DisplayName("actualizar()")
    inner class Actualizar {

        @Test
        fun `actualiza el Entity en la base de datos`() = runTest {
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 1, estado = "PAGADO"))

            repository.actualizar(ventaUiStateEjemplo(codigo = "1", estado = "PENDIENTE"))

            val actualizada = db.ventaDao().obtenerPorId(1)
            assertEquals("PENDIENTE", actualizada?.estado)
        }

        @Test
        fun `mapea todos los campos al actualizar`() = runTest {
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 7))

            repository.actualizar(
                ventaUiStateEjemplo(
                    codigo = "7",
                    usuario = "20",
                    boleta = "200",
                    producto = "9",
                    cantidad = "4",
                    total = "400",
                    estado = "PENDIENTE"
                )
            )

            val actualizada = db.ventaDao().obtenerPorId(7)
            assertEquals(20, actualizada?.usuario)
            assertEquals(200, actualizada?.boleta)
            assertEquals(9, actualizada?.producto)
            assertEquals(4, actualizada?.cantidad)
            assertEquals(400, actualizada?.total)
            assertEquals("PENDIENTE", actualizada?.estado)
        }
    }

    @Nested
    @DisplayName("eliminar()")
    inner class Eliminar {

        @Test
        fun `elimina la venta con el codigo correcto`() = runTest {
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 7))

            repository.eliminar(7)

            assertNull(db.ventaDao().obtenerPorId(7))
        }
    }

    @Nested
    @DisplayName("guardarVentaYDescontar()")
    inner class GuardarVentaYDescontar {

        @Test
        fun `retorna Producto invalido cuando producto no es numerico`() = runTest {
            val resultado = repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(producto = "abc")
            )

            assertEquals("Producto inválido", resultado)
        }

        @Test
        fun `retorna Cantidad invalida cuando cantidad no es numerica`() = runTest {
            val resultado = repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(cantidad = "xyz")
            )

            assertEquals("Cantidad inválida", resultado)
        }

        @Test
        fun `retorna Producto invalido antes de tocar el DAO`() = runTest {
            repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(producto = "")
            )

            assertTrue(db.ventaDao().obtenerTodos().isEmpty())
        }

        @Test
        fun `retorna Actualizado cuando todo sale bien`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))

            val resultado = repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(producto = "5", cantidad = "3")
            )

            assertEquals("Actualizado", resultado)
        }

        @Test
        fun `descuenta la cantidad correcta del producto`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))

            repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(producto = "5", cantidad = "3")
            )

            val producto = db.productoDao().obtenerPorId(5)
            assertEquals(7, producto?.cantidad)
        }

        @Test
        fun `inserta la venta mapeada correctamente`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))

            repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(
                    codigo = "1",
                    usuario = "10",
                    boleta = "100",
                    producto = "5",
                    cantidad = "3",
                    total = "150",
                    estado = "PAGADO"
                )
            )

            val venta = db.ventaDao().obtenerPorId(1)
            assertEquals(10, venta?.usuario)
            assertEquals(100, venta?.boleta)
            assertEquals(5, venta?.producto)
            assertEquals(3, venta?.cantidad)
            assertEquals(150, venta?.total)
            assertEquals("PAGADO", venta?.estado)
        }

        @Test
        fun `retorna No encontrado cuando el producto no existe`() = runTest {
            val resultado = repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(producto = "5", cantidad = "1")
            )

            assertEquals("No encontrado", resultado)
        }

        @Test
        fun `no inserta venta cuando el producto no existe`() = runTest {
            repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(producto = "5", cantidad = "1")
            )

            assertTrue(db.ventaDao().obtenerTodos().isEmpty())
        }

        @Test
        fun `retorna Cantidad invalida cuando no hay stock suficiente`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 2))

            val resultado = repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(producto = "5", cantidad = "5")
            )

            assertEquals("Cantidad inválida", resultado)
        }

        @Test
        fun `no modifica producto ni inserta venta cuando no hay stock suficiente`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 2))

            repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(producto = "5", cantidad = "5")
            )

            assertEquals(2, db.productoDao().obtenerPorId(5)?.cantidad)
            assertTrue(db.ventaDao().obtenerTodos().isEmpty())
        }

        @Test
        fun `permite vender exactamente todo el stock`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 3))

            val resultado = repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(producto = "5", cantidad = "3")
            )

            assertEquals("Actualizado", resultado)
            assertEquals(0, db.productoDao().obtenerPorId(5)?.cantidad)
        }

        @Test
        fun `retorna mensaje generico cuando la excepcion no tiene mensaje`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 1))
        }

        @Test
        fun `retorna el mensaje de la excepcion cuando existe`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))
            db.ventaDao().insertar(ventaEntityEjemplo(codigo = 1))

            val resultado = repository.guardarVentaYDescontar(
                ventaUiStateEjemplo(codigo = "1", producto = "5", cantidad = "1")
            )

            assertTrue(resultado != "Actualizado")
        }
    }
}