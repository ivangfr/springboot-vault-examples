package com.ivanfranchin.movieservice.movie.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.movieservice.movie.dto.CreateMovieRequest;
import org.junit.jupiter.api.Test;

class MovieTests {

  @Test
  void testFrom() {
    Movie movie = Movie.from(new CreateMovieRequest("Resident Evil"));

    assertThat(movie.getTitle()).isEqualTo("Resident Evil");
  }
}
