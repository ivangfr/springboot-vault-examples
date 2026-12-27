package com.ivanfranchin.movieservice.movie.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateMovieRequestTests {

  private static ValidatorFactory validatorFactory;
  private static Validator validator;

  @BeforeAll
  static void setUp() {
    validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @AfterAll
  static void tearDown() {
    validatorFactory.close();
  }

  @Test
  void testValidationWhenFieldIsValid() {
    Set<ConstraintViolation<CreateMovieRequest>> violations =
        validator.validate(new CreateMovieRequest("Resident Evil"));

    assertThat(violations).isEmpty();
  }

  @Test
  void testValidationWhenTitleIsNull() {
    Set<ConstraintViolation<CreateMovieRequest>> violations =
        validator.validate(new CreateMovieRequest(null));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("title");
  }

  @Test
  void testValidationWhenTitleIsBlank() {
    Set<ConstraintViolation<CreateMovieRequest>> violations =
        validator.validate(new CreateMovieRequest(" "));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("title");
  }
}
