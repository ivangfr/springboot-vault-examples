package com.ivanfranchin.bookservice.book.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateBookRequestTests {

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
  void testValidationWhenAllFieldsAreValid() {
    CreateBookRequest request = new CreateBookRequest("Spring Boot in a Nutshell", "Ivan Franchin");

    Set<ConstraintViolation<CreateBookRequest>> violations = validator.validate(request);

    assertThat(violations).isEmpty();
  }

  @Test
  void testValidationWhenTitleIsNull() {
    Set<ConstraintViolation<CreateBookRequest>> violations =
        validator.validate(new CreateBookRequest(null, "Ivan Franchin"));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("title");
  }

  @Test
  void testValidationWhenTitleIsBlank() {
    Set<ConstraintViolation<CreateBookRequest>> violations =
        validator.validate(new CreateBookRequest(" ", "Ivan Franchin"));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("title");
  }

  @Test
  void testValidationWhenAuthorIsNull() {
    Set<ConstraintViolation<CreateBookRequest>> violations =
        validator.validate(new CreateBookRequest("Spring Boot in a Nutshell", null));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("author");
  }
}
