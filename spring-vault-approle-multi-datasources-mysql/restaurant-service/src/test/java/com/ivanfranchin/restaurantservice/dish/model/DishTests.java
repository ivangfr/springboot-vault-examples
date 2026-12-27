package com.ivanfranchin.restaurantservice.dish.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.restaurantservice.dish.dto.CreateDishRequest;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DishTests {

  @Test
  void testFrom() {
    Dish dish = Dish.from(new CreateDishRequest("Pizza 4 Cheese", BigDecimal.valueOf(5.90)));

    assertThat(dish.getName()).isEqualTo("Pizza 4 Cheese");
    assertThat(dish.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(5.90));
  }
}
