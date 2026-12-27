package com.ivanfranchin.studentservice.student.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateStudentRequestTests {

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
    CreateStudentRequest request =
        new CreateStudentRequest("Ivan", "Franchin", "ivan.franchin@test.com");

    Set<ConstraintViolation<CreateStudentRequest>> violations = validator.validate(request);

    assertThat(violations).isEmpty();
  }

  @Test
  void testValidationWhenFirstNameIsNull() {
    Set<ConstraintViolation<CreateStudentRequest>> violations =
        validator.validate(new CreateStudentRequest(null, "Franchin", "ivan.franchin@test.com"));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("firstName");
  }

  @Test
  void testValidationWhenLastNameIsBlank() {
    Set<ConstraintViolation<CreateStudentRequest>> violations =
        validator.validate(new CreateStudentRequest("Ivan", " ", "ivan.franchin@test.com"));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("lastName");
  }

  @Test
  void testValidationWhenEmailIsNull() {
    Set<ConstraintViolation<CreateStudentRequest>> violations =
        validator.validate(new CreateStudentRequest("Ivan", "Franchin", null));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("email");
  }
}
