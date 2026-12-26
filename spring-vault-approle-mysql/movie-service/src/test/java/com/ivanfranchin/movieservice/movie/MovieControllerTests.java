package com.ivanfranchin.movieservice.movie;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ivanfranchin.movieservice.movie.model.Movie;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@WebMvcTest(MovieController.class)
@TestPropertySource(
    properties = {
      "datasource.username=vault-movie-user",
      "datasource.password=vault-movie-secret",
      "secret.movie-service.message=My movie secret message"
    })
class MovieControllerTests {

  @Autowired private RestTestClient restTestClient;

  @MockitoBean private MovieRepository movieRepository;

  @Test
  void testGetSecretMessage() {
    restTestClient
        .get()
        .uri("/api/movies/secretMessage")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .isEqualTo("My movie secret message");
  }

  @Test
  void testGetDBCredentials() {
    restTestClient
        .get()
        .uri("/api/movies/dbcredentials")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .isEqualTo("vault-movie-user/vault-movie-secret");
  }

  @Test
  void testGetMovies() {
    when(movieRepository.findAll()).thenReturn(List.of(new Movie("Resident Evil")));

    restTestClient
        .get()
        .uri("/api/movies")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.size()")
        .isEqualTo(1)
        .jsonPath("[0].title")
        .isEqualTo("Resident Evil");
  }

  @Test
  void testCreateMovie() {
    when(movieRepository.save(any(Movie.class)))
        .thenAnswer(invocation -> {
          Movie movie = invocation.getArgument(0);
          movie.setTitle("Resident Evil");
          return movie;
        });

    restTestClient
        .post()
        .uri("/api/movies")
        .contentType(MediaType.APPLICATION_JSON)
        .body(new CreateMovieRequestBody("Resident Evil"))
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody()
        .jsonPath("$.title")
        .isEqualTo("Resident Evil");
  }

  record CreateMovieRequestBody(String title) {}
}
