package com.ivanfranchin.bookservice.book.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.bookservice.book.model.Book;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BookResponseTests {

  @Test
  void testFrom() {
    UUID id = UUID.fromString("1b2355c2-c1bd-4b2c-a1b4-2c1a2e6e5a4d");
    Book book = new Book(id, "Spring Boot in a Nutshell", "Ivan Franchin");

    BookResponse response = BookResponse.from(book);

    assertThat(response.id()).isEqualTo(id.toString());
    assertThat(response.title()).isEqualTo("Spring Boot in a Nutshell");
    assertThat(response.author()).isEqualTo("Ivan Franchin");
  }
}
