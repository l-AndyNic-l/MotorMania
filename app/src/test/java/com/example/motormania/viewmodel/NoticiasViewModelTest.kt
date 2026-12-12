package com.example.motormania.viewmodel

import com.example.motormania.model.Noticia
import com.example.motormania.model.Source
import com.example.motormania.repository.NoticiasRepository
import io.mockk.coEvery
import io.mockk.coVerify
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
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
@DisplayName("NoticiasViewModel")
class NoticiasViewModelTest {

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

    private fun sourceEjemplo(
        id: String? = "motormania",
        name: String? = "MotorMania"
    ) = Source(id = id, name = name)

    private fun noticiaEjemplo(
        source: Source? = sourceEjemplo(),
        author: String? = "Juan Pérez",
        title: String? = "Nueva moto eléctrica",
        description: String? = "Descripción de la noticia",
        url: String? = "https://ejemplo.com/noticia",
        urlToImage: String? = "https://ejemplo.com/img.png",
        publishedAt: String? = "2024-01-15T10:00:00Z",
        content: String? = "Contenido completo"
    ) = Noticia(
        source = source,
        author = author,
        title = title,
        description = description,
        url = url,
        urlToImage = urlToImage,
        publishedAt = publishedAt,
        content = content
    )

    @Nested
    @DisplayName("estado inicial")
    inner class EstadoInicial {

        @Test
        fun `noticiasList empieza vacia antes de que termine la corrutina`() =
            runTest(testDispatcher) {
                mockkConstructor(NoticiasRepository::class)
                coEvery { anyConstructed<NoticiasRepository>().getNoticias() } returns
                        listOf(noticiaEjemplo())

                val viewModel = NoticiasViewModel()

                assertTrue(viewModel.noticiasList.value.isEmpty())

                advanceUntilIdle()

                assertEquals(1, viewModel.noticiasList.value.size)
            }
    }

    @Nested
    @DisplayName("init")
    inner class Init {

        @Test
        fun `carga la lista de noticias al construirse`() = runTest(testDispatcher) {
            val noticias = listOf(
                noticiaEjemplo(title = "Moto 1"),
                noticiaEjemplo(title = "Moto 2")
            )
            mockkConstructor(NoticiasRepository::class)
            coEvery { anyConstructed<NoticiasRepository>().getNoticias() } returns noticias

            val viewModel = NoticiasViewModel()
            advanceUntilIdle()

            assertEquals(2, viewModel.noticiasList.value.size)
            assertEquals("Moto 1", viewModel.noticiasList.value[0].title)
            assertEquals("Moto 2", viewModel.noticiasList.value[1].title)
        }

        @Test
        fun `deja la lista vacia si el repositorio devuelve lista vacia`() =
            runTest(testDispatcher) {
                mockkConstructor(NoticiasRepository::class)
                coEvery { anyConstructed<NoticiasRepository>().getNoticias() } returns emptyList()

                val viewModel = NoticiasViewModel()
                advanceUntilIdle()

                assertTrue(viewModel.noticiasList.value.isEmpty())
            }

        @Test
        fun `deja la lista vacia si el repositorio lanza excepcion`() =
            runTest(testDispatcher) {
                mockkConstructor(NoticiasRepository::class)
                coEvery { anyConstructed<NoticiasRepository>().getNoticias() } throws
                        Exception("Fallo de red")

                val viewModel = NoticiasViewModel()
                advanceUntilIdle()

                assertTrue(viewModel.noticiasList.value.isEmpty())
            }

        @Test
        fun `llama a getNoticias exactamente una vez`() = runTest(testDispatcher) {
            mockkConstructor(NoticiasRepository::class)
            coEvery { anyConstructed<NoticiasRepository>().getNoticias() } returns emptyList()

            NoticiasViewModel()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                anyConstructed<NoticiasRepository>().getNoticias()
            }
        }
    }

    @Nested
    @DisplayName("mapeo de Noticia")
    inner class MapeoNoticia {

        @Test
        fun `propaga todos los campos de la noticia correctamente`() =
            runTest(testDispatcher) {
                val noticia = noticiaEjemplo(
                    source = sourceEjemplo(id = "src-test", name = "Fuente Test"),
                    author = "Autor Test",
                    title = "Título Test",
                    description = "Descripción Test",
                    url = "https://test.com",
                    urlToImage = "https://test.com/img.png",
                    publishedAt = "2024-06-01T12:00:00Z",
                    content = "Contenido Test"
                )
                mockkConstructor(NoticiasRepository::class)
                coEvery { anyConstructed<NoticiasRepository>().getNoticias() } returns
                        listOf(noticia)

                val viewModel = NoticiasViewModel()
                advanceUntilIdle()

                val obtenida = viewModel.noticiasList.value.first()
                assertEquals("Autor Test", obtenida.author)
                assertEquals("Título Test", obtenida.title)
                assertEquals("Descripción Test", obtenida.description)
                assertEquals("https://test.com", obtenida.url)
                assertEquals("https://test.com/img.png", obtenida.urlToImage)
                assertEquals("2024-06-01T12:00:00Z", obtenida.publishedAt)
                assertEquals("Contenido Test", obtenida.content)
                assertEquals("src-test", obtenida.source?.id)
                assertEquals("Fuente Test", obtenida.source?.name)
            }

        @Test
        fun `propaga noticia con campos null sin lanzar excepcion`() =
            runTest(testDispatcher) {
                val noticiaConNulos = noticiaEjemplo(
                    source = null,
                    author = null,
                    title = null,
                    description = null,
                    url = null,
                    urlToImage = null,
                    publishedAt = null,
                    content = null
                )
                mockkConstructor(NoticiasRepository::class)
                coEvery { anyConstructed<NoticiasRepository>().getNoticias() } returns
                        listOf(noticiaConNulos)

                val viewModel = NoticiasViewModel()
                advanceUntilIdle()

                val obtenida = viewModel.noticiasList.value.first()
                assertNull(obtenida.title)
                assertNull(obtenida.author)
                assertNull(obtenida.source)
            }
    }
}