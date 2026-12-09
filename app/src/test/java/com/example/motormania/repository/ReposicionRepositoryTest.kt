package com.example.motormania.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.motormania.data.local.AppDataBase
import com.example.motormania.data.local.ProductoEntity
import com.example.motormania.data.local.ReposicionEntity
import com.example.motormania.model.ReposicionUiState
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

@DisplayName("ReposicionRepository")
@ExtendWith(RobolectricExtension::class)
@Config(sdk = [33])
class ReposicionRepositoryTest {

    private lateinit var db: AppDataBase
    private lateinit var repository: ReposicionRepository

    @BeforeEach
    fun setUp() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDataBase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ReposicionRepository(db)
    }

    @AfterEach
    fun tearDown() {
        db.close()
    }

    private fun reposicionEntityEjemplo(
        codigo: Int = 1,
        usuario: Int = 10,
        producto: Int = 5,
        cantidad: Int = 2
    ) = ReposicionEntity(
        codigo = codigo,
        usuario = usuario,
        producto = producto,
        cantidad = cantidad
    )

    private fun reposicionUiStateEjemplo(
        codigo: String = "1",
        usuario: String = "10",
        producto: String = "5",
        cantidad: String = "2"
    ) = ReposicionUiState(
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
            db.reposicionDao().insertar(reposicionEntityEjemplo())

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
        fun `retorna todas las reposiciones insertadas`() = runTest {
            db.reposicionDao().insertar(reposicionEntityEjemplo(codigo = 1))
            db.reposicionDao().insertar(reposicionEntityEjemplo(codigo = 2))

            assertEquals(2, repository.obtenerTodos().size)
        }
    }

    @Nested
    @DisplayName("obtenerPorId()")
    inner class ObtenerPorId {

        @Test
        fun `retorna UiState cuando existe`() = runTest {
            db.reposicionDao().insertar(reposicionEntityEjemplo(codigo = 1))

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
            db.reposicionDao().insertar(reposicionEntityEjemplo(codigo = 1, cantidad = 2))

            repository.actualizar(reposicionUiStateEjemplo(codigo = "1", cantidad = "5"))

            val actualizada = db.reposicionDao().obtenerPorId(1)
            assertEquals(5, actualizada?.cantidad)
        }

        @Test
        fun `mapea todos los campos al actualizar`() = runTest {
            db.reposicionDao().insertar(reposicionEntityEjemplo(codigo = 7))

            repository.actualizar(
                reposicionUiStateEjemplo(
                    codigo = "7",
                    usuario = "20",
                    producto = "9",
                    cantidad = "4"
                )
            )

            val actualizada = db.reposicionDao().obtenerPorId(7)
            assertEquals(20, actualizada?.usuario)
            assertEquals(9, actualizada?.producto)
            assertEquals(4, actualizada?.cantidad)
        }
    }

    @Nested
    @DisplayName("eliminar()")
    inner class Eliminar {

        @Test
        fun `elimina la reposicion con el codigo correcto`() = runTest {
            db.reposicionDao().insertar(reposicionEntityEjemplo(codigo = 7))

            repository.eliminar(7)

            assertNull(db.reposicionDao().obtenerPorId(7))
        }
    }

    @Nested
    @DisplayName("guardarVentaYReponer()")
    inner class GuardarVentaYReponer {

        @Test
        fun `retorna Producto invalido cuando producto no es numerico`() = runTest {
            val resultado = repository.guardarVentaYReponer(
                reposicionUiStateEjemplo(producto = "abc")
            )

            assertEquals("Producto inválido", resultado)
        }

        @Test
        fun `retorna Cantidad invalida cuando cantidad no es numerica`() = runTest {
            val resultado = repository.guardarVentaYReponer(
                reposicionUiStateEjemplo(cantidad = "xyz")
            )

            assertEquals("Cantidad inválida", resultado)
        }

        @Test
        fun `retorna Producto invalido antes de tocar el DAO`() = runTest {
            repository.guardarVentaYReponer(
                reposicionUiStateEjemplo(producto = "")
            )

            assertTrue(db.reposicionDao().obtenerTodos().isEmpty())
        }

        @Test
        fun `retorna Actualizado cuando todo sale bien`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))

            val resultado = repository.guardarVentaYReponer(
                reposicionUiStateEjemplo(producto = "5", cantidad = "3")
            )

            assertEquals("Actualizado", resultado)
        }

        @Test
        fun `suma la cantidad correcta al producto`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))

            repository.guardarVentaYReponer(
                reposicionUiStateEjemplo(producto = "5", cantidad = "3")
            )

            val producto = db.productoDao().obtenerPorId(5)
            assertEquals(13, producto?.cantidad)
        }

        @Test
        fun `inserta la reposicion mapeada correctamente`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))

            repository.guardarVentaYReponer(
                reposicionUiStateEjemplo(
                    codigo = "1",
                    usuario = "10",
                    producto = "5",
                    cantidad = "3"
                )
            )

            val reposicion = db.reposicionDao().obtenerPorId(1)
            assertEquals(10, reposicion?.usuario)
            assertEquals(5, reposicion?.producto)
            assertEquals(3, reposicion?.cantidad)
        }

        @Test
        fun `retorna No encontrado cuando el producto no existe`() = runTest {
            val resultado = repository.guardarVentaYReponer(
                reposicionUiStateEjemplo(producto = "5", cantidad = "1")
            )

            assertEquals("No encontrado", resultado)
        }

        @Test
        fun `no inserta reposicion cuando el producto no existe`() = runTest {
            repository.guardarVentaYReponer(
                reposicionUiStateEjemplo(producto = "5", cantidad = "1")
            )

            assertTrue(db.reposicionDao().obtenerTodos().isEmpty())
        }

        @Test
        fun `permite reponer con producto en stock cero`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 0))

            val resultado = repository.guardarVentaYReponer(
                reposicionUiStateEjemplo(producto = "5", cantidad = "5")
            )

            assertEquals("Actualizado", resultado)
            assertEquals(5, db.productoDao().obtenerPorId(5)?.cantidad)
        }

        @Test
        fun `permite reponer grandes cantidades sin validar stock maximo`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 1))

            val resultado = repository.guardarVentaYReponer(
                reposicionUiStateEjemplo(producto = "5", cantidad = "999")
            )

            assertEquals("Actualizado", resultado)
            assertEquals(1000, db.productoDao().obtenerPorId(5)?.cantidad)
        }

        @Test
        fun `retorna el mensaje de la excepcion cuando el insert de reposicion falla`() = runTest {
            db.productoDao().insertar(productoEntityEjemplo(codigo = 5, cantidad = 10))
            db.reposicionDao().insertar(reposicionEntityEjemplo(codigo = 1))

            val resultado = repository.guardarVentaYReponer(
                reposicionUiStateEjemplo(codigo = "1", producto = "5", cantidad = "1")
            )

            assertTrue(resultado != "Actualizado")
        }
    }
}