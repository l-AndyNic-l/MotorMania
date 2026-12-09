package com.example.motormania.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.motormania.data.local.AppDataBase
import com.example.motormania.data.local.ConsumoEntity
import com.example.motormania.data.local.ProductoEntity
import com.example.motormania.model.ConsumoUiState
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

@DisplayName("ConsumoRepository")
@ExtendWith(RobolectricExtension::class)
@Config(sdk = [33])
class ConsumoRepositoryTest {

    private lateinit var db: AppDataBase
    private lateinit var repository: ConsumoRepository

    @BeforeEach
    fun setUp() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDataBase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ConsumoRepository(db)
    }

    @AfterEach
    fun tearDown() {
        db.close()
    }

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

    private fun consumoUiStateEjemplo(
        codigo: String = "1",
        usuario: String = "10",
        producto: String = "5",
        cantidad: String = "2"
    ) = ConsumoUiState(
        codigo = codigo,
        usuario = usuario,
        producto = producto,
        cantidad = cantidad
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
            db.consumoDao().insertar(consumoEntityEjemplo())

            val resultado = repository.obtenerTodos()

            assertEquals(1, resultado.size)
            val ui = resultado.first()
            assertEquals("1", ui.codigo)
            assertEquals("10", ui.usuario)
            assertEquals("5", ui.producto)
            assertEquals("2", ui.cantidad)
        }

        @Test
        fun `retorna lista vacia si el DAO no tiene datos`() = runTest {
            assertTrue(repository.obtenerTodos().isEmpty())
        }

        @Test
        fun `retorna todos los consumos insertados`() = runTest {
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 1))
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 2))

            assertEquals(2, repository.obtenerTodos().size)
        }
    }

    @Nested
    @DisplayName("obtenerPorId()")
    inner class ObtenerPorId {

        @Test
        fun `retorna UiState cuando existe`() = runTest {
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 1))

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
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 1, cantidad = 2))

            repository.actualizar(consumoUiStateEjemplo(codigo = "1", cantidad = "5"))

            val actualizado = db.consumoDao().obtenerPorId(1)
            assertEquals(5, actualizado?.cantidad)
        }

        @Test
        fun `mapea todos los campos al actualizar`() = runTest {
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 7))

            repository.actualizar(
                consumoUiStateEjemplo(
                    codigo = "7",
                    usuario = "20",
                    producto = "9",
                    cantidad = "4"
                )
            )

            val actualizado = db.consumoDao().obtenerPorId(7)
            assertEquals(20, actualizado?.usuario)
            assertEquals(9, actualizado?.producto)
            assertEquals(4, actualizado?.cantidad)
        }
    }

    @Nested
    @DisplayName("eliminar()")
    inner class Eliminar {

        @Test
        fun `elimina el consumo con el codigo correcto`() = runTest {
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 7))

            repository.eliminar(7)

            assertNull(db.consumoDao().obtenerPorId(7))
        }
    }

    @Nested
    @DisplayName("guardarConsumoYConsumir()")
    inner class GuardarConsumoYConsumir {

        @Test
        fun `retorna Producto invalido cuando producto no es numerico`() = runTest {
            val resultado = repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(producto = "abc")
            )

            assertEquals("Producto inválido", resultado)
        }

        @Test
        fun `retorna Cantidad invalida cuando cantidad no es numerica`() = runTest {
            val resultado = repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(cantidad = "xyz")
            )

            assertEquals("Cantidad inválida", resultado)
        }

        @Test
        fun `retorna Producto invalido antes de tocar el DAO`() = runTest {
            repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(producto = "")
            )

            assertTrue(db.consumoDao().obtenerTodos().isEmpty())
        }

        @Test
        fun `retorna Actualizado cuando todo sale bien`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))

            val resultado = repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(producto = "5", cantidad = "3")
            )

            assertEquals("Actualizado", resultado)
        }

        @Test
        fun `descuenta la cantidad correcta del producto`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))

            repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(producto = "5", cantidad = "3")
            )

            val producto = db.productoDao().obtenerPorId(5)
            assertEquals(7, producto?.cantidad)
        }

        @Test
        fun `inserta el consumo mapeado correctamente`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))

            repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(
                    codigo = "1",
                    usuario = "10",
                    producto = "5",
                    cantidad = "3"
                )
            )

            val consumo = db.consumoDao().obtenerPorId(1)
            assertEquals(10, consumo?.usuario)
            assertEquals(5, consumo?.producto)
            assertEquals(3, consumo?.cantidad)
        }

        @Test
        fun `retorna No encontrado cuando el producto no existe`() = runTest {
            val resultado = repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(producto = "5", cantidad = "1")
            )

            assertEquals("No encontrado", resultado)
        }

        @Test
        fun `no inserta consumo cuando el producto no existe`() = runTest {
            repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(producto = "5", cantidad = "1")
            )

            assertTrue(db.consumoDao().obtenerTodos().isEmpty())
        }

        @Test
        fun `retorna Cantidad invalida cuando no hay stock suficiente`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 2))

            val resultado = repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(producto = "5", cantidad = "5")
            )

            assertEquals("Cantidad inválida", resultado)
        }

        @Test
        fun `no modifica producto ni inserta consumo cuando no hay stock suficiente`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 2))

            repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(producto = "5", cantidad = "5")
            )

            assertEquals(2, db.productoDao().obtenerPorId(5)?.cantidad)
            assertTrue(db.consumoDao().obtenerTodos().isEmpty())
        }

        @Test
        fun `permite consumir exactamente todo el stock`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 3))

            val resultado = repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(producto = "5", cantidad = "3")
            )

            assertEquals("Actualizado", resultado)
            assertEquals(0, db.productoDao().obtenerPorId(5)?.cantidad)
        }

        @Test
        fun `retorna el mensaje de la excepcion cuando el insert de consumo falla`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))
            db.consumoDao().insertar(consumoEntityEjemplo(codigo = 1))

            val resultado = repository.guardarConsumoYConsumir(
                consumoUiStateEjemplo(codigo = "1", producto = "5", cantidad = "1")
            )

            assertTrue(resultado != "Actualizado")
        }
    }
}