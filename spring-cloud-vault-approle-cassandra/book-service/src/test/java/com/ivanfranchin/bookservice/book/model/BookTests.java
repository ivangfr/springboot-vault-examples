package com.ivanfranchin.bookservice.book.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.bookservice.book.dto.CreateBookRequest;
import org.junit.jupiter.api.Test;

class BookTests {

  @Test
  void testFrom() {
    Book book = Book.from(new CreateBookRequest("Spring Boot in a Nutshell", "Ivan Franchin"));

    assertThat(book.getId()).isNotNull();
    assertThat(book.getTitle()).isEqualTo("Spring Boot in a Nutshell");
    assertThat(book.getAuthor()).isEqualTo("Ivan Franchin");
  }
}
