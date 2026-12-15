package com.example

import com.example.repositories.InMemoryBookRepository
import com.example.services.BookService
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class BookApiTest {

    private fun ApplicationTestBuilder.setupApp() {
        application {
            module(BookService(InMemoryBookRepository()))
        }
    }

    @Test
    fun `GET all books returns seeded books`() = testApplication {
        setupApp()
        val response = client.get("/api/books")
        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("The Pragmatic Programmer"))
        assertTrue(body.contains("Clean Code"))
    }

    @Test
    fun `GET book by id returns book or 404 or 400`() = testApplication {
        setupApp()
        assertEquals(HttpStatusCode.OK, client.get("/api/books/1").status)
        assertEquals(HttpStatusCode.NotFound, client.get("/api/books/999").status)
        assertEquals(HttpStatusCode.BadRequest, client.get("/api/books/abc").status)
    }

    @Test
    fun `POST creates book and rejects invalid or duplicate ISBN`() = testApplication {
        setupApp()

        val created = client.post("/api/books") {
            contentType(ContentType.Application.Json)
            setBody("""{"title":"Kotlin in Action","author":"Jemerov & Isakova","isbn":"978-1617293290","year":2017}""")
        }
        assertEquals(HttpStatusCode.Created, created.status)
        assertTrue(created.bodyAsText().contains("Kotlin in Action"))

        val duplicate = client.post("/api/books") {
            contentType(ContentType.Application.Json)
            setBody("""{"title":"Duplicate","author":"Author","isbn":"978-1617293290","year":2018}""")
        }
        assertEquals(HttpStatusCode.BadRequest, duplicate.status)
        assertTrue(duplicate.bodyAsText().contains("ISBN already exists"))

        val invalid = client.post("/api/books") {
            contentType(ContentType.Application.Json)
            setBody("""{"title":"","author":"","isbn":"","year":0}""")
        }
        assertEquals(HttpStatusCode.BadRequest, invalid.status)
        assertTrue(invalid.bodyAsText().contains("Title cannot be blank"))
    }

    @Test
    fun `PUT updates book and DELETE removes book`() = testApplication {
        setupApp()

        val updated = client.put("/api/books/1") {
            contentType(ContentType.Application.Json)
            setBody("""{"title":"Updated Title","author":"Author","isbn":"123","year":2020}""")
        }
        assertEquals(HttpStatusCode.OK, updated.status)
        assertTrue(updated.bodyAsText().contains("Updated Title"))

        val deleted = client.delete("/api/books/1")
        assertEquals(HttpStatusCode.NoContent, deleted.status)

        val missing = client.delete("/api/books/1")
        assertEquals(HttpStatusCode.NotFound, missing.status)
    }

    @Test
    fun `search by author filters case-insensitively`() = testApplication {
        setupApp()

        val found = client.get("/api/books/search?author=martin")
        assertEquals(HttpStatusCode.OK, found.status)
        assertTrue(found.bodyAsText().contains("Clean Code"))

        val missingParam = client.get("/api/books/search")
        assertEquals(HttpStatusCode.BadRequest, missingParam.status)
    }
}
