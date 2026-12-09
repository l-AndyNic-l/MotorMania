package com.example.motormania.repository

import com.example.motormania.data.remote.NewsRetrofitInstance
import com.example.motormania.model.Noticia
import com.example.motormania.model.NoticiasResponse
import com.example.motormania.model.Source
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("NoticiasRepository")
class NoticiasRepositoryTest {

    private lateinit var repository: NoticiasRepository

    @BeforeEach
    fun setUp() {
        repository = NoticiasRepository()
        mockkObject(NewsRetrofitInstance)
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(NewsRetrofitInstance)
    }

    private fun sourceEjemplo(
        id: String = "motormania",
        name: String = "MotorMania"
    ) = Source(id = id, name = name)

    private fun noticiaEjemplo(
        author: String = "Juan Pérez",
        title: String = "Nueva moto eléctrica",
        description: String = "Descripción de la noticia",
        url: String = "https://ejemplo.com/noticia",
        urlToImage: String = "https://ejemplo.com/img.png",
        publishedAt: String = "2024-01-15T10:00:00Z",
        content: String = "Contenido completo",
        source: Source = sourceEjemplo()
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

    private fun responseEjemplo(
        articles: List<Noticia>? = listOf(noticiaEjemplo())
    ) = NoticiasResponse(
        status = "ok",
        totalResults = articles?.size ?: 0,
        articles = articles
    )

    @Nested
    @DisplayName("getNoticias()")
    inner class GetNoticias {

        @Test
        fun `retorna la lista de articulos cuando articles no es null`() = runTest {
            val respuesta = responseEjemplo(
                articles = listOf(
                    noticiaEjemplo(title = "Moto 1"),
                    noticiaEjemplo(title = "Moto 2")
                )
            )
            every { NewsRetrofitInstance.api } returns mockk {
                coEvery { getNoticias() } returns respuesta
            }

            val resultado = repository.getNoticias()

            assertEquals(2, resultado.size)
            assertEquals("Moto 1", resultado[0].title)
            assertEquals("Moto 2", resultado[1].title)
        }

        @Test
        fun `retorna lista vacia cuando articles es null`() = runTest {
            val respuesta = responseEjemplo(articles = null)
            every { NewsRetrofitInstance.api } returns mockk {
                coEvery { getNoticias() } returns respuesta
            }

            val resultado = repository.getNoticias()

            assertTrue(resultado.isEmpty())
        }

        @Test
        fun `retorna lista vacia cuando articles es una lista vacia`() = runTest {
            val respuesta = responseEjemplo(articles = emptyList())
            every { NewsRetrofitInstance.api } returns mockk {
                coEvery { getNoticias() } returns respuesta
            }

            val resultado = repository.getNoticias()

            assertTrue(resultado.isEmpty())
        }

        @Test
        fun `llama al API exactamente una vez`() = runTest {
            val api = mockk<com.example.motormania.data.remote.NewsApiService> {
                coEvery { getNoticias() } returns responseEjemplo()
            }
            every { NewsRetrofitInstance.api } returns api

            repository.getNoticias()

            coVerify(exactly = 1) { api.getNoticias() }
        }

        @Test
        fun `propaga todos los campos de la noticia correctamente`() = runTest {
            val noticia = noticiaEjemplo(
                author = "Autor Test",
                title = "Título Test",
                description = "Descripción Test",
                url = "https://test.com",
                urlToImage = "https://test.com/img.png",
                publishedAt = "2024-06-01T12:00:00Z",
                content = "Contenido Test",
                source = sourceEjemplo(id = "src-test", name = "Fuente Test")
            )
            val respuesta = responseEjemplo(articles = listOf(noticia))
            every { NewsRetrofitInstance.api } returns mockk {
                coEvery { getNoticias() } returns respuesta
            }

            val resultado = repository.getNoticias()
            val obtenida = resultado.first()

            assertEquals("Autor Test", obtenida.author)
            assertEquals("Título Test", obtenida.title)
            assertEquals("Descripción Test", obtenida.description)
            assertEquals("https://test.com", obtenida.url)
            assertEquals("https://test.com/img.png", obtenida.urlToImage)
            assertEquals("2024-06-01T12:00:00Z", obtenida.publishedAt)
            assertEquals("Contenido Test", obtenida.content)
            assertEquals("src-test", obtenida.source.id)
            assertEquals("Fuente Test", obtenida.source.name)
        }
    }
}