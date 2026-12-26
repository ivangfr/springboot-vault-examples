package com.ivanfranchin.bookservice.book;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ivanfranchin.bookservice.book.model.Book;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@WebMvcTest(BookController.class)
@TestPropertySource(
    properties = {
      "spring.cloud.consul.enabled=false",
      "spring.cloud.discovery.enabled=false",
      "spring.cloud.vault.enabled=false",
      "spring.datasource.username=vault-book-user",
      "spring.datasource.password=vault-book-secret",
      "message=My book secret message"
    })
class BookControllerTests {

  @Autowired private RestTestClient restTestClient;

  @MockitoBean private BookRepository bookRepository;

  @Test
  void testGetSecretMessage() {
    restTestClient
        .get()
        .uri("/api/books/secretMessage")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .isEqualTo("My book secret message");
  }

  @Test
  void testGetDBCredentials() {
    restTestClient
        .get()
        .uri("/api/books/dbcredentials")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .isEqualTo("vault-book-user/vault-book-secret");
  }

  @Test
  void testGetBooks() {
    when(bookRepository.findAll())
        .thenReturn(
            List.of(new Book(UUID.randomUUID(), "Spring Boot in a Nutshell", "Ivan Franchin")));

    restTestClient
        .get()
        .uri("/api/books")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.size()")
        .isEqualTo(1)
        .jsonPath("[0].title")
        .isEqualTo("Spring Boot in a Nutshell")
        .jsonPath("[0].author")
        .isEqualTo("Ivan Franchin");
  }

  @Test
  void testCreateBook() {
    when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

    restTestClient
        .post()
        .uri("/api/books")
        .contentType(MediaType.APPLICATION_JSON)
        .body(new CreateBookRequestBody("Spring Boot in a Nutshell", "Ivan Franchin"))
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody()
        .jsonPath("$.id")
        .isNotEmpty()
        .jsonPath("$.title")
        .isEqualTo("Spring Boot in a Nutshell")
        .jsonPath("$.author")
        .isEqualTo("Ivan Franchin");
  }

  record CreateBookRequestBody(String title, String author) {}
}
