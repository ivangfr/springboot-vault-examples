package com.ivanfranchin.restaurantservice.dish.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.restaurantservice.dish.model.Dish;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class DishResponseTests {

  @Test
  void testFrom() {
    Dish dish = new Dish("Pizza 4 Cheese", BigDecimal.valueOf(5.90));
    ReflectionTestUtils.setField(dish, "id", 1L);

    DishResponse response = DishResponse.from(dish);

    assertThat(response.id()).isEqualTo(1L);
    assertThat(response.name()).isEqualTo("Pizza 4 Cheese");
    assertThat(response.price()).isEqualByComparingTo(BigDecimal.valueOf(5.90));
  }
}
