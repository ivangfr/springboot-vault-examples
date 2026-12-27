package com.ivanfranchin.restaurantservice.dish.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateDishRequestTests {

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
    Set<ConstraintViolation<CreateDishRequest>> violations =
        validator.validate(new CreateDishRequest("Pizza 4 Cheese", BigDecimal.valueOf(5.90)));

    assertThat(violations).isEmpty();
  }

  @Test
  void testValidationWhenNameIsNull() {
    Set<ConstraintViolation<CreateDishRequest>> violations =
        validator.validate(new CreateDishRequest(null, BigDecimal.valueOf(5.90)));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("name");
  }

  @Test
  void testValidationWhenNameIsBlank() {
    Set<ConstraintViolation<CreateDishRequest>> violations =
        validator.validate(new CreateDishRequest(" ", BigDecimal.valueOf(5.90)));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("name");
  }

  @Test
  void testValidationWhenPriceIsNull() {
    Set<ConstraintViolation<CreateDishRequest>> violations =
        validator.validate(new CreateDishRequest("Pizza 4 Cheese", null));

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .extracting(violation -> violation.getPropertyPath().toString())
        .containsExactly("price");
  }
}
