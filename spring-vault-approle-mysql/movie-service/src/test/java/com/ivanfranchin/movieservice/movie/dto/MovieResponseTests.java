package com.ivanfranchin.movieservice.movie.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.movieservice.movie.model.Movie;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class MovieResponseTests {

  @Test
  void testFrom() {
    Movie movie = new Movie("Resident Evil");
    ReflectionTestUtils.setField(movie, "id", 1L);

    MovieResponse response = MovieResponse.from(movie);

    assertThat(response.id()).isEqualTo(1L);
    assertThat(response.title()).isEqualTo("Resident Evil");
  }
}
