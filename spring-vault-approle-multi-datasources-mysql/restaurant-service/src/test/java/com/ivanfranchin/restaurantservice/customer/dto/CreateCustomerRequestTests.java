package com.ivanfranchin.restaurantservice.customer.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateCustomerRequestTests {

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
    Set<ConstraintViolation<CreateCustomerRequest>> violations =
        validator.validate(new CreateCustomerRequest("Ivan Franchin", "ivan.franchin@test.com"));

    assertThat(violations).isEmpty();
  }

  @Test
  void testValidationWhenNameIsNull() {
    Set<ConstraintViolation<CreateCustomerRequest>> violations =
        validator.validate(new CreateCustomerRequest(null, "ivan.franchin@test.com"));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("name");
  }

  @Test
  void testValidationWhenNameIsBlank() {
    Set<ConstraintViolation<CreateCustomerRequest>> violations =
        validator.validate(new CreateCustomerRequest(" ", "ivan.franchin@test.com"));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("name");
  }

  @Test
  void testValidationWhenEmailIsInvalid() {
    Set<ConstraintViolation<CreateCustomerRequest>> violations =
        validator.validate(new CreateCustomerRequest("Ivan Franchin", "ivan.franchin"));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("email");
  }
}
